import pickle
import json
import numpy as np
from lightfm import LightFM
from datetime import datetime, timedelta
import psycopg2
import os
from collections import Counter


# Load DB credentials
DB_HOST = os.getenv("DB_HOST")
DB_NAME = os.getenv("DB_NAME")
DB_USER = os.getenv("DB_USER")
DB_PASSWORD = os.getenv("DB_PASSWORD")
DB_PORT = os.getenv("DB_PORT", "5432")

conn = psycopg2.connect(
    host=DB_HOST,
    dbname=DB_NAME,
    user=DB_USER,
    password=DB_PASSWORD,
    port=DB_PORT
)
cursor = conn.cursor()

# Load model and mappings
with open("lightfm_model.pkl", "rb") as f:
    model = pickle.load(f)

with open("id_maps.pkl", "rb") as f:
    maps = pickle.load(f)
    vol_id_map = maps["vol_id_map"]
    opp_id_map = maps["opp_id_map"]

# Compute skill weights from all volunteers
def compute_skill_weights():
    cursor.execute("SELECT skills FROM public.volunteers")
    rows = cursor.fetchall()
    all_skills = [skill.lower() for row in rows for skill in row[0] or []]
    skill_counts = Counter(all_skills)
    total = sum(skill_counts.values())
    return {s: np.log(total / (1 + c)) for s, c in skill_counts.items()}

skill_weights = compute_skill_weights()

# Fetch volunteer profile and location
def fetch_volunteer(volunteer_id):
    cursor.execute("""
        SELECT v.skills, v.causes, v.commitment_preferences, v.modality_preferences, u.location_point
        FROM public.volunteers v
        JOIN public.users u ON v.id = u.id
        WHERE v.id = %s
    """, (volunteer_id,))
    row = cursor.fetchone()
    if not row:
        raise ValueError("Volunteer not found")

    return {
        "id": volunteer_id,
        "skills": row[0] or [],
        "causes": row[1] or [],
        "commitment_preferences": row[2] or ["ongoing"],
        "modality_preferences": row[3] or [],
        "location_point": row[4]
    }

# Fetch volunteer availability
def fetch_volunteer_availability(volunteer_id):
    cursor.execute("""
        SELECT day_of_week, start_time, end_time
        FROM public.volunteer_availability
        WHERE volunteer_id = %s
    """, (volunteer_id,))
    return cursor.fetchall()


# Fetch opportunities with organisation location and ratings
def fetch_opportunities():
    cursor.execute("""
        SELECT o.id, o.required_skills, o.cause, o.commitment_type, o.modality,
               u.location_point,
               (SELECT AVG(r.rating) FROM public.volunteer_experience_ratings r WHERE r.opportunity_id = o.id) AS avg_rating
        FROM public.opportunities o
        JOIN public.organisations org ON o.organisation_id = org.id
        LEFT JOIN public.users u ON org.id = u.id
        WHERE o.status = 'published'
    """)
    rows = cursor.fetchall()
    opportunities = []
    for row in rows:
        opportunities.append({
            "id": row[0],
            "skills_required": row[1] or [],
            "cause": row[2],
            "commitment_type": row[3],
            "modality": row[4] or [],
            "location_point": row[5],
            "avg_rating": row[6]
        })
    return opportunities

# Fetch opportunity sessions
def fetch_opportunity_sessions(opportunity_id):
    cursor.execute("""
        SELECT session_date, start_time, end_time
        FROM public.opportunity_sessions
        WHERE opportunity_id = %s AND is_cancelled = false
    """, (opportunity_id,))
    return cursor.fetchall()

# Structured CBF scoring
def skill_similarity(vol_skills, opp_skills):
    vs = set(s.lower() for s in vol_skills)
    os = set(s.lower() for s in opp_skills)
    if not vs or not os:
        return 0.0
    intersection = sum(skill_weights.get(s, 1.0) for s in vs & os)
    union = sum(skill_weights.get(s, 1.0) for s in vs | os)
    return intersection / union

def cause_similarity(vol_causes, opp_cause):
    vol_causes_lower = [c.lower() for c in vol_causes]
    opp_cause_lower = opp_cause.lower()
    match = 1.0 if opp_cause_lower in vol_causes_lower else 0.0
    
    if match == 1.0:
        print(f"      ✅Cause match: '{opp_cause}' in {vol_causes}")
    else:
        print(f"      ❌No cause match: '{opp_cause}' not in {vol_causes}")
    
    return match

def commitment_similarity(vol_commits, opp_commit):
    vol_commits_lower = [c.lower() for c in vol_commits]
    opp_commit_lower = opp_commit.lower()
    if opp_commit_lower in vol_commits_lower:
        return 1.0
    if len(vol_commits_lower) > 1:
        return 0.7
    return 0.3

def compute_cbf_scores(volunteer, opportunities):
    scores = []
    for opp in opportunities:
        skill_sim = skill_similarity(volunteer["skills"], opp["skills_required"])
        cause_sim = cause_similarity(volunteer["causes"], opp["cause"])
        commit_sim = commitment_similarity(volunteer["commitment_preferences"], opp["commitment_type"])
        
        print(f"  CBF for {opp['id'][:8]}...")
        print(f"    Vol causes: {volunteer['causes']}, Opp cause: {opp['cause']}")
        print(f"    Cause match: {cause_sim}")
        print(f"    Skill sim: {skill_sim:.4f}, Cause sim: {cause_sim:.4f}, Commit sim: {commit_sim:.4f}")
        
        # Skills 70%, Cause 20%, Commitment 10%
        score = 0.70 * skill_sim + 0.20 * cause_sim + 0.10 * commit_sim
        print(f"    Raw CBF: {score:.4f}")
        scores.append(score)
    return np.array(scores)

# Time availability filter
def is_time_compatible(vol_availability, sessions):
    for day, v_start, v_end in vol_availability:
        for s_date, s_start, s_end in sessions:
            if s_date.strftime("%A").lower() == day.lower():
                if v_start <= s_start < v_end or v_start < s_end <= v_end:
                    return True
    return False

# CBF Recommendation Logic
def cbf_recommend(volunteer_id, topn=10, distance_weight=0.15):
    print(f"Starting CBF recommendation for volunteer_id={volunteer_id}")

    volunteer = fetch_volunteer(volunteer_id)
    print(f" Volunteer profile: {volunteer}")

    vol_availability = fetch_volunteer_availability(volunteer_id)
    if not vol_availability:
        print(f" No availability set for volunteer {volunteer_id}")
    else:
        print(f" Availability: {vol_availability}")

    opportunities = fetch_opportunities()
    print(f" Fetched {len(opportunities)} opportunities")

    if not opportunities:
        print(" No opportunities available. Returning empty recommendation list.")
        return []

    cbf_scores = compute_cbf_scores(volunteer, opportunities)

    MINIMUM_CBF_THRESHOLD = 0.30  # at least 30% raw content match

    recs = []
    for i, opp in enumerate(opportunities):
        print(f"\n Evaluating opportunity {opp['id']}")

        if cbf_scores[i] < MINIMUM_CBF_THRESHOLD:
            print(f" Skipped: CBF too low ({cbf_scores[i]:.4f} < {MINIMUM_CBF_THRESHOLD})")
            continue

        opp_modality = set(m.lower() for m in opp["modality"])
        vol_modality = set(m.lower() for m in volunteer["modality_preferences"])
        if not opp_modality & vol_modality:
            print(f" Skipped: Modality mismatch ({opp_modality} vs {vol_modality})")
            continue

        vol_wants_in_person = "in-person" in vol_modality
        opp_offers_in_person = "in-person" in opp_modality
        opp_offers_remote = "remote" in opp_modality

        if vol_wants_in_person and opp_offers_in_person:
            if volunteer["location_point"] and opp["location_point"]:
                radius_meters = float(30000)
                cursor.execute("""
                    SELECT ST_DWithin(%s::geography, %s::geography, %s),
                           ST_Distance(%s::geography, %s::geography)
                """, (
                    volunteer["location_point"], opp["location_point"], radius_meters,
                    volunteer["location_point"], opp["location_point"]
                ))
                result = cursor.fetchone()
                within_radius, distance = result[0], result[1]
                
                if not within_radius:
                    print(f" Skipped: Distance {distance/1000:.1f}km > 30km")
                    continue
                
                opp["distance"] = distance
                print(f"In-person distance: {distance/1000:.2f}km")
            else:
                print(f"Warning: Missing location data")
                opp["distance"] = 999999.0
                
        elif opp_offers_remote and not opp_offers_in_person:
            opp["distance"] = 0.0
            print(f"Remote-only opportunity (distance=0)")
            
        elif opp_offers_in_person and opp_offers_remote:
            opp["distance"] = 0.0
            print(f"Hybrid opportunity, volunteer choosing remote (distance=0)")
            
        else:
            print(f" Unexpected modality combination")
            opp["distance"] = 999999.0

        sessions = fetch_opportunity_sessions(opp["id"])
        if not sessions:
            print(f" No sessions found for opportunity {opp['id']}")
        if not is_time_compatible(vol_availability, sessions):
            print(f" Skipped: Time incompatibility")
            continue

        max_distance = 30000.0
        distance_score = max(0.0, 1.0 - (opp["distance"] / max_distance))
        
        cbf_weight = 1.0 - distance_weight
        final_score = (cbf_weight * cbf_scores[i]) + (distance_weight * distance_score)

        print(f"Passed filters. Final score: {final_score:.4f}, Distance: {opp['distance']:.2f}m")
        print(f"   - Raw CBF: {cbf_scores[i]:.4f}, Distance score: {distance_score:.4f}")

        recs.append({
            "volunteer_id": volunteer_id,
            "opportunity_id": opp["id"],
            "score": round(final_score, 4),
            "distance": round(opp["distance"], 2),
            "factors": {
                "cbf": round(cbf_scores[i], 4),
                "distance_score": round(distance_score, 4)
            },
            "expires_at": (datetime.utcnow() + timedelta(days=7)).isoformat(),
            "model_version": "CBF-only",
            "status": "active",
            "generated_at": datetime.utcnow().isoformat()
        })

    print(f"\nGenerated {len(recs)} CBF recommendations")
    return sorted(recs, key=lambda x: x["score"], reverse=True)[:topn]

def store_recommendations(recs):
    print(f"Storing {len(recs)} recommendations to DB")
    for rec in recs:
        # Defensive casting to native Python types
        score = float(rec["score"])
        cbf = float(rec["factors"]["cbf"])
        distance_score = float(rec["factors"]["distance_score"])

        factors = {
            "cbf": cbf,
            "distance_score": distance_score
        }

        cursor.execute("""
            INSERT INTO public.recommendation_cache (
                volunteer_id, opportunity_id, score, factors,
                expires_at, model_version, status, generated_at
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
            ON CONFLICT (volunteer_id, opportunity_id) DO UPDATE
            SET score = EXCLUDED.score,
                factors = EXCLUDED.factors,
                expires_at = EXCLUDED.expires_at,
                model_version = EXCLUDED.model_version,
                status = EXCLUDED.status,
                generated_at = EXCLUDED.generated_at
        """, (
            rec["volunteer_id"],
            rec["opportunity_id"],
            score,
            json.dumps(factors),
            rec["expires_at"],
            rec["model_version"],
            rec["status"],
            rec["generated_at"]
        ))
    conn.commit()
    print(" DB commit complete")


# Hybrid recommendation with filters and rating influence
def hybrid_recommend(volunteer_id, topn=10, alpha=0.5, rating_weight=0.05):
    print(f" Starting recommendation for volunteer_id={volunteer_id}")
    
    volunteer = fetch_volunteer(volunteer_id)
    print(f" Volunteer profile: {volunteer}")
    
    vol_availability = fetch_volunteer_availability(volunteer_id)
    print(f" Availability: {vol_availability}")
    
    opportunities = fetch_opportunities()
    print(f" Fetched {len(opportunities)} opportunities")
    
    uid = vol_id_map.get(volunteer_id)
    if uid is None:
        print(f" Volunteer ID {volunteer_id} not found in LightFM index")
        raise ValueError("Volunteer ID not found in model index")
    
    print(f" LightFM UID: {uid}")
    
    n_items = len(opportunities)
    cf_scores = model.predict(uid, np.arange(n_items))
    cbf_scores = compute_cbf_scores(volunteer, opportunities)
    
    cf_norm = (cf_scores - cf_scores.min()) / (cf_scores.max() - cf_scores.min() + 1e-6)
    cbf_norm = (cbf_scores - cbf_scores.min()) / (cbf_scores.max() - cbf_scores.min() + 1e-6)
    hybrid_scores = alpha * cf_norm + (1 - alpha) * cbf_norm
    
    recs = []
    for i, opp in enumerate(opportunities):
        print(f"\n🔍 Evaluating opportunity {opp['id']}")
        
        if not set(opp["modality"]) & set(volunteer["modality_preferences"]):
            print(f" Skipped due to modality mismatch: {opp['modality']} vs {volunteer['modality_preferences']}")
            continue
        
        if "remote" not in opp["modality"]:
            if volunteer["location_point"] and opp["location_point"]:
                cursor.execute("""
                    SELECT ST_DWithin(%s::geography, %s::geography, %s)
                """, (volunteer["location_point"], opp["location_point"], 30000))
                if not cursor.fetchone()[0]:
                    print(f" Skipped due to location mismatch")
                    continue
        
        sessions = fetch_opportunity_sessions(opp["id"])
        if not is_time_compatible(vol_availability, sessions):
            print(f" Skipped due to time incompatibility")
            continue
        
        avg_rating = opp.get("avg_rating")
        rating_score = (float(avg_rating) - 1) / 4 if avg_rating else 0
        final_score = hybrid_scores[i] + rating_weight * rating_score

        print(f" Passed filters. Final score: {final_score:.4f}")

        recs.append({
            "volunteer_id": volunteer_id,
            "opportunity_id": opp["id"],
            "score": round(final_score, 4),
            "factors": {
                "cf": round(cf_norm[i], 4),
                "cbf": round(cbf_norm[i], 4),
                "rating": round(float(avg_rating), 2) if avg_rating else None
            },
            "expires_at": (datetime.utcnow() + timedelta(days=7)).isoformat(),
            "model_version": "2.0",
            "status": "active",
            "generated_at": datetime.utcnow().isoformat()
        })

    print(f"\n Generated {len(recs)} recommendations")
    # return sorted(recs, key=lambda x: x["score"], reverse=True)[:topn]