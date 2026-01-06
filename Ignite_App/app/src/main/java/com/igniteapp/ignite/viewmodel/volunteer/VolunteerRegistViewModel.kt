package com.igniteapp.ignite.viewmodel.volunteer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.igniteapp.ignite.data.model.*
import com.igniteapp.ignite.data.repository.*
import io.ktor.client.HttpClient
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.igniteapp.ignite.BuildConfig
import java.time.LocalTime


class VolunteerRegistViewModel(
    private val skillRepository: SkillRepository,
    private val causeRepository: CauseRepository
): ViewModel() {

    // Field values
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _phone = MutableStateFlow("")
    val phone: StateFlow<String> = _phone

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword

    private val _isOver18 = MutableStateFlow(false)
    val isOver18: StateFlow<Boolean> = _isOver18

    // Error states
    private val _nameError = MutableStateFlow<String?>(null)
    val nameError: StateFlow<String?> = _nameError

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError

    private val _confirmPasswordError = MutableStateFlow<String?>(null)
    val confirmPasswordError: StateFlow<String?> = _confirmPasswordError

    private val _ageError = MutableStateFlow<String?>(null)
    val ageError: StateFlow<String?> = _ageError

    //  Touched flags
    private val _nameTouched = MutableStateFlow(false)
    val nameTouched: StateFlow<Boolean> = _nameTouched

    private val _emailTouched = MutableStateFlow(false)
    val emailTouched: StateFlow<Boolean> = _emailTouched

    private val _phoneTouched = MutableStateFlow(false)
    val phoneTouched: StateFlow<Boolean> = _phoneTouched

    private val _passwordTouched = MutableStateFlow(false)
    val passwordTouched: StateFlow<Boolean> = _passwordTouched

    private val _confirmPasswordTouched = MutableStateFlow(false)
    val confirmPasswordTouched: StateFlow<Boolean> = _confirmPasswordTouched

    private val _ageTouched = MutableStateFlow(false)
    val ageTouched: StateFlow<Boolean> = _ageTouched

    private val _location = MutableStateFlow<LatLng?>(null)
    val location: StateFlow<LatLng?> = _location

    private val _locationAddress = MutableStateFlow<String?>(null)
    val locationAddress: StateFlow<String?> = _locationAddress

    private val _skills = MutableStateFlow<List<Skill>>(emptyList())
    val skills: StateFlow<List<Skill>> = _skills

    private val _selectedSkills = MutableStateFlow<List<String>>(emptyList())
    val selectedSkills: StateFlow<List<String>> = _selectedSkills

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _causes = MutableStateFlow<List<Cause>>(emptyList())
    val causes: StateFlow<List<Cause>> = _causes

    private val _selectedCauses = MutableStateFlow<List<String>>(emptyList())
    val selectedCauses: StateFlow<List<String>> = _selectedCauses

    private val _commitmentTypes = MutableStateFlow<List<String>>(emptyList())
    val commitmentTypes: StateFlow<List<String>> = _commitmentTypes

    private val _modalityTypes = MutableStateFlow<List<String>>(emptyList())
    val modalityTypes: StateFlow<List<String>> = _modalityTypes

    val daysOfWeek = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")

    private val _selectedDay = MutableStateFlow("monday")
    val selectedDay: StateFlow<String> = _selectedDay

    private val _availability = MutableStateFlow<Map<String, List<TimeSlot>>>(emptyMap())
    val availability: StateFlow<Map<String, List<TimeSlot>>> = _availability


    // Form validity
    val isFormValid: StateFlow<Boolean> = combine(
        listOf(name, email, phone, password, confirmPassword, isOver18)
    ) { values ->
        val name = values[0] as String
        val email = values[1] as String
        val phone = values[2] as String
        val password = values[3] as String
        val confirmPassword = values[4] as String
        val isOver18 = values[5] as Boolean

        validateName(name)
        validateEmail(email)
        validatePhone(phone)
        validatePassword(password)
        validateConfirmPassword(password, confirmPassword)
        validateAge(isOver18)

        name.isNotBlank() &&
                email.contains("@") &&
                phone.isNotBlank() &&
                password.length >= 6 &&
                password == confirmPassword &&
                isOver18
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )

    // Update functions
    fun updateName(value: String) {
        _name.value = value
        _nameTouched.value = true
        validateName(value)
    }

    fun updateEmail(value: String) {
        _email.value = value
        _emailTouched.value = true
        validateEmail(value)
    }

    fun updatePhone(value: String) {
        _phone.value = value
        _phoneTouched.value = true
        validatePhone(value)
    }

    fun updatePassword(value: String) {
        _password.value = value
        _passwordTouched.value = true
        validatePassword(value)
        validateConfirmPassword(value, _confirmPassword.value)
    }

    fun updateConfirmPassword(value: String) {
        _confirmPassword.value = value
        _confirmPasswordTouched.value = true
        validateConfirmPassword(_password.value, value)
    }

    fun updateIsOver18(value: Boolean) {
        _isOver18.value = value
        _ageTouched.value = true
        validateAge(value)
    }

    fun updateLocation(latLng: LatLng) {
        _location.value = latLng
    }

    fun updateLocationAddress(address: String?) {
        _locationAddress.value = address
    }

    // Validation logic
    private fun validateName(value: String) {
        _nameError.value = if (value.isBlank()) "Name cannot be empty" else null
    }

    private fun validateEmail(value: String) {
        _emailError.value = if (!value.contains("@")) "Invalid email address" else null
    }

    private fun validatePhone(value: String) {
        _phoneError.value = if (value.isBlank()) "Phone number is required" else null
    }

    private fun validatePassword(value: String) {
        _passwordError.value = if (value.length < 6) "Password must be at least 6 characters" else null
    }

    private fun validateConfirmPassword(password: String, confirm: String) {
        _confirmPasswordError.value = if (password != confirm) "Passwords do not match" else null
    }

    private fun validateAge(value: Boolean) {
        _ageError.value = if (!value) "You must confirm you are 18 or older" else null
    }

    fun fetchSkills() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = skillRepository.getSkills()
            _skills.value = result
            _isLoading.value = false
        }
    }

    fun toggleSkill(skill: String) {
        _selectedSkills.value = _selectedSkills.value.toMutableList().apply {
            if (contains(skill)) remove(skill) else add(skill)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val filteredSkills: StateFlow<List<Skill>> = combine(_skills, _searchQuery) { skills, query ->
        if (query.isBlank()) skills
        else skills.filter { it.name.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredCauses: StateFlow<List<Cause>> = combine(_causes, _searchQuery) { causes, query ->
        if (query.isBlank()) causes
        else causes.filter { it.name.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun fetchCauses() {
        viewModelScope.launch {
            _isLoading.value = true
            _causes.value = causeRepository.getCauses()
            _isLoading.value = false
        }
    }

    fun toggleCause(name: String) {
        _selectedCauses.value = _selectedCauses.value.toMutableList().apply {
            if (contains(name)) remove(name) else add(name)
        }
    }

    fun updateCommitmentTypes(types: List<String>) {
        _commitmentTypes.value = types
    }

    fun updateModalityTypes(types: List<String>) {
        _modalityTypes.value = types
    }

    fun selectDay(day: String) {
        _selectedDay.value = day
    }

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


    fun registerVolunteer(
        httpClient: HttpClient,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true

            val location = _location.value
            val availabilitySlots = _availability.value.flatMap { (day, slots) ->
                slots.map { slot ->
                    AvailabilitySlot(
                        day_of_week = day,
                        start_time = slot.start.toString(), // "HH:mm"
                        end_time = slot.end.toString()
                    )
                }
            }
            println("Skills: ${_selectedSkills.value}")
            println("Interests: ${_selectedCauses.value}")
            println("Availability: $availabilitySlots")

            val payload = VolunteerRegistrationPayload(
                email = _email.value,
                password = _password.value,
                name = _name.value,
                phone = _phone.value,
                user_type = "volunteer",
                location_lat = location?.latitude,
                location_lng = location?.longitude,
                location_address = _locationAddress.value,
                skills = _selectedSkills.value,
                causes = _selectedCauses.value.map { it.lowercase() },
                commitment_preference = _commitmentTypes.value.firstOrNull() ?: "both",
                modality_preference = _modalityTypes.value.firstOrNull() ?: "in-person",
                bio = null,
                emergency_phone = null,
                availability = availabilitySlots
            )
            println("Payload: $payload")

            try {
                val response = httpClient.post("https://dpbqgqbjxdigkgtjjdyl.supabase.co/functions/v1/auth-register") {
                    contentType(io.ktor.http.ContentType.Application.Json)
                    headers {
                        append("Authorization", "Bearer ${BuildConfig.SUPABASE_SERVICE_ROLE_KEY}")
                    }
                    setBody(payload)
                }

                if (response.status.value == 200) {
                    onSuccess()
                } else {
                    onError("Registration failed: ${response.bodyAsText()}")
                }
            } catch (e: Exception) {
                onError("Error during registration: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }



}