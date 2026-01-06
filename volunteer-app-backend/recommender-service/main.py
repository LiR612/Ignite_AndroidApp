from fastapi import FastAPI, Request
from pydantic import BaseModel
from recommender import cbf_recommend, store_recommendations


app = FastAPI()

class RecommendationRequest(BaseModel):
    volunteer_id: str

@app.post("/generate")
async def generate_recommendations(req: RecommendationRequest):
    print(f"Received recommendation request for {req.volunteer_id}")
    try:
        recs = cbf_recommend(req.volunteer_id)
        store_recommendations(recs)
        return {"recommendations": recs}
    except Exception as e:
        return {"error": str(e)}