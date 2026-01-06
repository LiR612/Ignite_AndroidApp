package com.igniteapp.ignite.viewmodel.volunteer

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.AvailabilitySlot
import com.igniteapp.ignite.data.model.Cause
import com.igniteapp.ignite.data.model.Opportunity
import com.igniteapp.ignite.data.model.VolunteerFilterState
import com.igniteapp.ignite.data.model.Skill
import com.igniteapp.ignite.data.model.TimeSlot
import com.igniteapp.ignite.data.model.uploadImageToSupabase
import com.igniteapp.ignite.data.repository.CauseRepository
import com.igniteapp.ignite.data.repository.OpportunityRepository
import com.igniteapp.ignite.data.repository.SkillRepository
import com.igniteapp.ignite.data.repository.VolunteerRepository
import com.igniteapp.ignite.state.AppState
import io.ktor.client.request.delete
import io.ktor.client.request.headers
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalTime
import java.time.format.DateTimeFormatter


class VolunteerViewModel(private val appState: AppState) : ViewModel() {

    // Profile Picture
    private val _profilePictureUri = MutableStateFlow<Uri?>(null)
    val profilePictureUri: StateFlow<Uri?> = _profilePictureUri

    fun updateVolunteerProfilePicture(
        context: Context,
        imageUri: Uri,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val email = appState.currentUserInfo?.email ?: return@launch

            val uploadedUrl = uploadImageToSupabase(
                context = context,
                httpClient = appState.httpClient,
                imageUri = imageUri,
                fileName = email,
                folder = "volunteer-user-pics",
                bucket = "profile-pictures"
            )

            if (uploadedUrl != null) {
                try {
                    val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/users?id=eq.$userId") {
                        headers {
                            append("Authorization", "Bearer ${appState.accessToken}")
                            append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                            append("Content-Type", "application/json")
                        }
                        setBody("""{"profile_picture_url": "$uploadedUrl"}""")
                    }

                    if (response.status.value in 200..299) {
                        appState.refreshCurrentUserInfo()
                        onSuccess()
                    } else {
                        onFailure("Failed to update profile picture in database.")
                    }
                } catch (e: Exception) {
                    onFailure("Error: ${e.message}")
                }
            } else {
                onFailure("Image upload failed.")
            }
        }
    }

    // Skills
    private val skillRepository = SkillRepository(appState.httpClient)

    val selectedSkills = MutableStateFlow<List<String>>(emptyList())
    val searchQuery = MutableStateFlow("")
    val filteredSkills = MutableStateFlow<List<Skill>>(emptyList())
    val isLoading = MutableStateFlow(false)

    private val allSkills = MutableStateFlow<List<Skill>>(emptyList())

    val selectedCauses = MutableStateFlow<List<String>>(emptyList())
    val searchQueryCauses = MutableStateFlow("")
    val filteredCauses = MutableStateFlow<List<Cause>>(emptyList())
    val isLoadingCauses = MutableStateFlow(false)

    private val allCauses = MutableStateFlow<List<Cause>>(emptyList())



    fun fetchSkills() {
        viewModelScope.launch {
            isLoading.value = true
            val result = skillRepository.getSkills()
            allSkills.value = result
            filteredSkills.value = result
            isLoading.value = false
        }
    }


    fun updateSearchQuerySkills(query: String) {
        searchQuery.value = query
        filteredSkills.value = if (query.isBlank()) {
            allSkills.value
        } else {
            allSkills.value.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    fun toggleSkill(skill: String) {
        selectedSkills.value = if (skill in selectedSkills.value)
            selectedSkills.value - skill
        else
            selectedSkills.value + skill
    }

    fun loadExistingVolunteerSkills() {
        viewModelScope.launch {
            val volunteer = appState.currentUserInfo?.id?.let {
                VolunteerRepository(appState).getVolunteerDetails(it)
            }
            selectedSkills.value = volunteer?.skills ?: emptyList()
        }
    }

    fun updateVolunteerSkills(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            try {
                val skillArray = selectedSkills.value.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }

                val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{"skills": $skillArray}""")
                }

                if (response.status.value in 200..299) {
                    appState.refreshCurrentUserInfo()
                    onSuccess()
                } else {
                    onFailure("Failed to update skills.")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    fun fetchCauses() {
        viewModelScope.launch {
            isLoadingCauses.value = true
            val result = CauseRepository(appState.httpClient).getCauses()
            allCauses.value = result
            filteredCauses.value = result
            isLoadingCauses.value = false
        }
    }

    fun updateSearchQueryCauses(query: String) {
        searchQueryCauses.value = query
        filteredCauses.value = if (query.isBlank()) {
            allCauses.value
        } else {
            allCauses.value.filter { it.name.contains(query, ignoreCase = true) }
        }
    }


    fun toggleCause(cause: String) {
        selectedCauses.value = if (cause in selectedCauses.value)
            selectedCauses.value - cause
        else
            selectedCauses.value + cause
    }

    fun loadExistingVolunteerCauses() {
        viewModelScope.launch {
            val volunteer = appState.currentUserInfo?.id?.let {
                VolunteerRepository(appState).getVolunteerDetails(it)
            }
            selectedCauses.value = volunteer?.causes ?: emptyList()
        }
    }

    fun updateVolunteerCauses(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            try {
                val causeArray = selectedCauses.value.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }

                val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{"causes": $causeArray}""")
                }

                if (response.status.value in 200..299) {
                    appState.refreshCurrentUserInfo()
                    onSuccess()
                } else {
                    onFailure("Failed to update causes.")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    val selectedCommitmentTypes = MutableStateFlow<List<String>>(emptyList())
    val selectedModalityTypes = MutableStateFlow<List<String>>(emptyList())


    fun toggleCommitmentType(type: String) {
        selectedCommitmentTypes.value = if (type in selectedCommitmentTypes.value)
            selectedCommitmentTypes.value - type
        else
            selectedCommitmentTypes.value + type
    }
    fun toggleModalityType(type: String) {
        selectedModalityTypes.value = if (type in selectedModalityTypes.value)
            selectedModalityTypes.value - type
        else
            selectedModalityTypes.value + type
    }

    fun loadExistingVolunteerCommitmentandModality() {
        viewModelScope.launch {
            val volunteer = appState.currentUserInfo?.id?.let {
                VolunteerRepository(appState).getVolunteerDetails(it)
            }
            selectedCommitmentTypes.value = volunteer?.commitmentPreferences ?: emptyList()
            selectedModalityTypes.value = volunteer?.modalityPreferences ?: emptyList()
        }
    }

    fun updateVolunteerPreferences(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch

            try {
                val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{
                        "commitment_preferences": ${selectedCommitmentTypes.value.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }},
                        "modality_preferences": ${selectedModalityTypes.value.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }}
                    }""")

                }

                if (response.status.value in 200..299) {
                    appState.refreshCurrentUserInfo()
                    onSuccess()
                } else {
                    onFailure("Failed to update preferences.")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    val name = MutableStateFlow("")
    val phone = MutableStateFlow("")
    val bio = MutableStateFlow("")
    val emergencyPhone = MutableStateFlow("")

    fun loadExistingPersonalDetails() {
        viewModelScope.launch {
            val user = appState.currentUserInfo
            val volunteer = user?.id?.let {
                VolunteerRepository(appState).getVolunteerDetails(it)
            }

            name.value = user?.name ?: ""
            phone.value = user?.phone ?: ""
            bio.value = volunteer?.bio ?: ""
            emergencyPhone.value = volunteer?.emergencyPhone ?: ""
        }
    }

    fun updatePersonalDetails(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch

            try {
                // Update users table
                val userResponse = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/users?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{
                    "name": "${name.value}",
                    "phone": "${phone.value}"
                }""")
                }

                // Update volunteers table
                val volunteerResponse = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/volunteers?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{
                    "bio": "${bio.value}",
                    "emergency_phone": "${emergencyPhone.value}"
                }""")
                }

                if (userResponse.status.value in 200..299 && volunteerResponse.status.value in 200..299) {
                    appState.refreshCurrentUserInfo()
                    onSuccess()
                } else {
                    onFailure("Failed to update details.")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    fun updateUserLocation(
        latLng: LatLng,
        address: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val locationPoint = "POINT(${latLng.longitude} ${latLng.latitude})"

            try {
                val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/users?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{
                    "location_address": "$address",
                    "location_point": "$locationPoint"
                }""")
                }

                if (response.status.value in 200..299) {
                    appState.refreshCurrentUserInfo()
                    onSuccess()
                } else {
                    onFailure("Failed to update location.")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    val daysOfWeek = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")

    private val _selectedDay = MutableStateFlow("monday")
    val selectedDay: StateFlow<String> = _selectedDay

    private val _availability = MutableStateFlow<Map<String, List<TimeSlot>>>(emptyMap())
    val availability: StateFlow<Map<String, List<TimeSlot>>> = _availability

    fun selectDay(day: String) { _selectedDay.value = day }

    fun addSlot(day: String) {
        val current = _availability.value[day].orEmpty()
        _availability.value = _availability.value.toMutableMap().apply {
            put(day, current + TimeSlot(LocalTime.of(9, 0), LocalTime.of(17, 0)))
        }
    }

    fun updateSlotStart(day: String, index: Int, newStart: LocalTime) {
        val current = _availability.value[day].orEmpty()
        val updated = current.toMutableList().apply {
            this[index] = this[index].copy(start = newStart)
        }
        _availability.value = _availability.value.toMutableMap().apply {
            put(day, updated)
        }
    }

    fun updateSlotEnd(day: String, index: Int, newEnd: LocalTime) {
        val current = _availability.value[day].orEmpty()
        val updated = current.toMutableList().apply {
            this[index] = this[index].copy(end = newEnd)
        }
        _availability.value = _availability.value.toMutableMap().apply {
            put(day, updated)
        }
    }

    fun removeSlot(day: String, index: Int) {
        val updated = _availability.value[day].orEmpty().toMutableList().apply {
            removeAt(index)
        }
        _availability.value = _availability.value.toMutableMap().apply {
            put(day, updated)
        }
    }

    fun loadExistingAvailability() {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val slots: List<AvailabilitySlot> = VolunteerRepository(appState).getAvailabilitySlots(userId)

            val grouped = slots.groupBy { it.day_of_week }
                .mapValues { entry ->
                    entry.value.map {
                        TimeSlot(
                            start = LocalTime.parse(it.start_time),
                            end = LocalTime.parse(it.end_time)
                        )
                    }
                }

            _availability.value = grouped
        }
    }
    fun updateAvailability(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch

            try {
                // Step 1: Delete existing slots
                val deleteResponse = appState.httpClient.delete("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_availability?volunteer_id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    }
                }

                println("🔹 DELETE status: ${deleteResponse.status}")
                println("🔹 DELETE body: ${deleteResponse.bodyAsText()}")

                // Step 2: Prepare new slots
                val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
                val slots = _availability.value.flatMap { (day, list) ->
                    list.map {
                        mapOf(
                            "volunteer_id" to userId,
                            "day_of_week" to day,
                            "start_time" to it.start.format(formatter),
                            "end_time" to it.end.format(formatter)
                        )
                    }
                }

                println("🔹 Prepared slots: ${Json.encodeToString(slots)}")

                // Step 3: Insert new slots
                val postResponse = appState.httpClient.post("${BuildConfig.SUPABASE_URL}/rest/v1/volunteer_availability") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody(slots)
                }

                println("🔹 POST status: ${postResponse.status}")
                println("🔹 POST body: ${postResponse.bodyAsText()}")

                if (postResponse.status.value in 200..299) {
                    onSuccess()
                } else {
                    onFailure("Failed to update availability. Status: ${postResponse.status}")
                }
            } catch (e: Exception) {
                onFailure("Error: ${e.message}")
            }
        }
    }

    var selectedOpportunity: MutableState<Opportunity?> = mutableStateOf(null)

    var activeFilterState by mutableStateOf<VolunteerFilterState?>(null)
        private set

    fun setFilterState(state: VolunteerFilterState?) {
        activeFilterState = state
    }

}