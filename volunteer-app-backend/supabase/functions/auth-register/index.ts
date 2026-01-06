import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

// Create Supabase client with the service role key
const supabaseClient = createClient(
  Deno.env.get("SUPABASE_URL") ?? "",
  Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? ""
);

serve(async (req: Request): Promise<Response> => {
  try {
    const {
      email,
      password,
      name,
      phone,
      user_type,
      location_lat,
      location_lng,
      location_address,
      // Volunteer-specific
      skills,
      causes,
      commitment_preference,
      modality_preference,
      bio,
      emergency_phone,
      availability,
      // Organisation-specific
      description,
      primary_cause,
      website,
      registration_number,
      logo_url,
      organisation_name,
      organisation_phone_no,
      org_profile_role
    } = await req.json();

    console.log("Incoming user_type:", user_type);

    const safeUserType = user_type;

    if (!safeUserType || (safeUserType !== "volunteer" && safeUserType !== "organisation")) {
      return new Response(JSON.stringify({ error: "Missing or invalid user_type" }), { status: 400 });
    }

    // 1. Create user in Supabase Auth
    const { data: authUser, error: authError } = await supabaseClient.auth.admin.createUser({
      email,
      password,
      email_confirm: true,
    });

    if (authError || !authUser.user) {
      return new Response(JSON.stringify({ error: authError?.message ?? "Auth creation failed" }), {
        status: 400,
      });
    }

    const userId = authUser.user.id;

    // 2. Insert into users table
    const { error: userError } = await supabaseClient.from("users").insert({
      id: userId,
      email,
      name,
      phone,
      user_type: safeUserType,
      location_address: location_address ?? null,
      location_point:
        location_lat && location_lng
          ? `SRID=4326;POINT(${location_lng} ${location_lat})`
          : null,
    });

    if (userError) {
      await supabaseClient.auth.admin.deleteUser(userId);
      return new Response(JSON.stringify({ error: userError.message }), { status: 400 });
    }

    // 3. Insert into volunteers or organisations
    if (safeUserType === "volunteer") {
      const { error: volunteerError } = await supabaseClient.from("volunteers").insert({
        id: userId,
        skills: skills ?? [],
        causes: causes ?? [],
        commitment_preferences: Array.isArray(commitment_preference)
          ? commitment_preference
          : [commitment_preference ?? "one-time"],
        modality_preferences: Array.isArray(modality_preference)
          ? modality_preference
          : [modality_preference ?? "in-person"],
        bio: bio ?? null,
        emergency_phone: emergency_phone ?? null,
      });

      if (volunteerError) {
        await supabaseClient.auth.admin.deleteUser(userId);
        await supabaseClient.from("users").delete().eq("id", userId);
        return new Response(JSON.stringify({ error: volunteerError.message }), { status: 400 });
      }

      // 4. Insert availability slots
      if (Array.isArray(availability)) {
        const availabilityRows = availability.map((slot: any) => ({
          volunteer_id: userId,
          day_of_week: slot.day_of_week,
          start_time: slot.start_time,
          end_time: slot.end_time,
        }));

        const { error: availabilityError } = await supabaseClient
          .from("volunteer_availability")
          .insert(availabilityRows);

        if (availabilityError) {
          await supabaseClient.auth.admin.deleteUser(userId);
          await supabaseClient.from("users").delete().eq("id", userId);
          await supabaseClient.from("volunteers").delete().eq("id", userId);
          return new Response(JSON.stringify({ error: availabilityError.message }), { status: 400 });
        }
      }
    } else if (safeUserType === "organisation") {
      try {
        const insertPayload = {
          id: userId,
          description: description ?? null,
          primary_cause: typeof primary_cause === "string" && primary_cause.length > 0 ? primary_cause : null,
          website: website ?? null,
          registration_number: registration_number ?? null,
          logo_url: logo_url ?? null,
          organisation_name: organisation_name ?? name ?? "",
          organisation_phone_no: organisation_phone_no ?? phone ?? "",
          org_profile_role: org_profile_role ?? "",
        };

        const { data: orgData, error: orgError } = await supabaseClient
          .from("organisations")
          .insert(insertPayload)
          .select();

        console.log("Organisation insert debug:", {
          orgData,
          orgError,
          insertPayload,
        });

        if (!orgData || orgError) {
          await supabaseClient.auth.admin.deleteUser(userId);
          await supabaseClient.from("users").delete().eq("id", userId);

          const fallbackMessage =
            orgError?.message ??
            "Insert failed silently — check RLS, constraints, or schema mismatch";

          return new Response(JSON.stringify({ error: fallbackMessage }), { status: 400 });
        }

        //  Future-proof rollback block
        try {
          // await supabaseClient.from("organisation_tags").insert([...]);
        } catch (futureError: unknown) {
          await supabaseClient.auth.admin.deleteUser(userId);
          await supabaseClient.from("users").delete().eq("id", userId);
          await supabaseClient.from("organisations").delete().eq("id", userId);

          const errorMessage =
            futureError instanceof Error ? futureError.message : "Unknown error during organisation registration";

          return new Response(JSON.stringify({ error: errorMessage }), { status: 400 });
        }
      } catch (orgInsertCrash: unknown) {
        console.error("Organisation insert crashed:", orgInsertCrash);
        await supabaseClient.auth.admin.deleteUser(userId);
        await supabaseClient.from("users").delete().eq("id", userId);
        return new Response(JSON.stringify({ error: "Organisation insert crashed" }), { status: 500 });
      }
    } else {
      console.log("not organisation:", { safeUserType });
    }

    return new Response(JSON.stringify({ message: "User registered successfully", userId }), {
      status: 200,
    });
  } catch (err: unknown) {
    if (err instanceof Error) {
      return new Response(JSON.stringify({ error: err.message }), { status: 500 });
    }
    return new Response(JSON.stringify({ error: "Unexpected server error" }), { status: 500 });
  }
});