package com.igniteapp.ignite.viewmodel.organisation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igniteapp.ignite.data.model.Cause
import com.igniteapp.ignite.data.model.OrganisationRegistrationPayload
import com.igniteapp.ignite.data.repository.CauseRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.http.contentType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.igniteapp.ignite.BuildConfig
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json


class OrganisationRegistViewModel(
    private val causeRepository: CauseRepository
) : ViewModel() {

    // Representative details
    val representativeName = MutableStateFlow("")
    val representativeEmail = MutableStateFlow("")
    val representativePhone = MutableStateFlow("")
    val password = MutableStateFlow("")
    val confirmPassword = MutableStateFlow("")

    // Organisation details
    val organisationName = MutableStateFlow("")
    val organisationPhone = MutableStateFlow("")
    val registrationNumber = MutableStateFlow("")
    val website = MutableStateFlow("")
    val description = MutableStateFlow("")

    // Location
    val locationAddress = MutableStateFlow("")
    val locationLat = MutableStateFlow<Double?>(null)
    val locationLng = MutableStateFlow<Double?>(null)

    // Role
    val profileRole = MutableStateFlow("")

    // Causes
    val availableCauses = MutableStateFlow<List<Cause>>(emptyList())
    val selectedPrimaryCause = MutableStateFlow<String?>(null)

    // Touched states
    val nameTouched = MutableStateFlow(false)
    val emailTouched = MutableStateFlow(false)
    val phoneTouched = MutableStateFlow(false)
    val passwordTouched = MutableStateFlow(false)
    val confirmPasswordTouched = MutableStateFlow(false)
    val logoUri = MutableStateFlow<Uri?>(null)



    // Error states
    val nameError = MutableStateFlow<String?>(null)
    val emailError = MutableStateFlow<String?>(null)
    val phoneError = MutableStateFlow<String?>(null)
    val passwordError = MutableStateFlow<String?>(null)
    val confirmPasswordError = MutableStateFlow<String?>(null)

    val organisationNameError = MutableStateFlow<String?>(null)
    val registrationNumberError = MutableStateFlow<String?>(null)

    val organisationNameTouched = MutableStateFlow(false)
    val registrationNumberTouched = MutableStateFlow(false)

    // Form validity
    val isFormValid = combine(
        representativeName,
        representativeEmail,
        representativePhone,
        password,
        confirmPassword
    ) { name, email, phone, pass, confirm ->
        name.isNotBlank() &&
                email.isNotBlank() &&
                phone.isNotBlank() &&
                pass.length >= 6 &&
                confirm == pass
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isOrgDetailsValid = combine(
        organisationName,
        registrationNumber
    ) { name, reg ->
        name.isNotBlank() && reg.isNotBlank()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        fetchCauses()
    }

    private fun fetchCauses() {
        viewModelScope.launch {
            val causes = causeRepository.getCauses()
            availableCauses.value = causes
        }
    }

    // Update functions
    fun updateRepresentativeName(value: String) {
        representativeName.value = value
        nameTouched.value = true
        nameError.value = if (value.isBlank()) "Name is required" else null
    }

    fun updateRepresentativeEmail(value: String) {
        representativeEmail.value = value
        emailTouched.value = true
        emailError.value = if (value.isBlank()) "Email is required" else null
    }

    fun updateRepresentativePhone(value: String) {
        representativePhone.value = value
        phoneTouched.value = true
        phoneError.value = if (value.isBlank()) "Phone number is required" else null
    }

    fun updatePassword(value: String) {
        password.value = value
        passwordTouched.value = true
        passwordError.value = when {
            value.isBlank() -> "Password is required"
            value.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    fun updateConfirmPassword(value: String) {
        confirmPassword.value = value
        confirmPasswordTouched.value = true
        confirmPasswordError.value = when {
            value.isBlank() -> "Please confirm your password"
            value != password.value -> "Passwords do not match"
            else -> null
        }
    }

    fun updateOrganisationName(value: String) {
        organisationName.value = value
        organisationNameTouched.value = true
        organisationNameError.value = if (value.isBlank()) "Organisation name is required" else null
    }

    fun updateRegistrationNumber(value: String) {
        registrationNumber.value = value
        registrationNumberTouched.value = true
        registrationNumberError.value = if (value.isBlank()) "Registration number is required" else null
    }
    fun updateOrganisationPhone(value: String) { organisationPhone.value = value }
    fun updateWebsite(value: String) { website.value = value }
    fun updateDescription(value: String) { description.value = value }

    fun updateLogo(uri: Uri) {
        logoUri.value = uri
    }

    fun updateLocation(address: String, lat: Double?, lng: Double?) {
        locationAddress.value = address
        locationLat.value = lat
        locationLng.value = lng
    }

    fun updateProfileRole(value: String) { profileRole.value = value }

    fun updateSelectedPrimaryCause(cause: String) {
        selectedPrimaryCause.value = cause
    }


    fun registerOrganisation(
        httpClient: HttpClient,
        logoUrlOverride: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val payload = OrganisationRegistrationPayload(
                    email = representativeEmail.value,
                    password = password.value,
                    name = representativeName.value,
                    phone = representativePhone.value,
                    user_type = "organisation",
                    location_lat = locationLat.value,
                    location_lng = locationLng.value,
                    location_address = locationAddress.value,
                    organisation_name = organisationName.value,
                    organisation_phone_no = organisationPhone.value,
                    registration_number = registrationNumber.value,
                    website = website.value.ifBlank { null },
                    description = description.value.ifBlank { null },
                    logo_url = logoUrlOverride
                        ?: logoUri.value?.toString()
                        ?: "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/organisation-logos/default/org_default.png",
                    org_profile_role = profileRole.value,
                    primary_cause = selectedPrimaryCause.value ?: "general"
                )

                val json = Json {
                    ignoreUnknownKeys = true
                    explicitNulls = true // force all fields to appear
                }

                val rawJson = json.encodeToString(OrganisationRegistrationPayload.serializer(), payload)
                println("Raw JSON: $rawJson")

                println("Organisation Payload: $payload")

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
            }
        }
    }
}