package com.igniteapp.ignite.viewmodel.organisation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.uploadImageToSupabase
import com.igniteapp.ignite.data.repository.OrganisationRepository
import com.igniteapp.ignite.state.AppState
import io.ktor.client.request.headers
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class OrganisationViewModel(private val appState: AppState) : ViewModel() {

    // Representative Details
    val repName = MutableStateFlow("")
    val repPhone = MutableStateFlow("")
    val repRole = MutableStateFlow("")

    // Organisation Details
    val orgName = MutableStateFlow("")
    val orgDescription = MutableStateFlow("")
    val orgPhone = MutableStateFlow("")
    val orgWebsite = MutableStateFlow("")
    val orgRegistrationNumber = MutableStateFlow("")

    fun loadExistingRepresentativeDetails() {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val profile = OrganisationRepository(appState).getOrganisationProfile(userId)

            profile?.let {
                repName.value = it.name
                repPhone.value = it.phone ?: ""
                repRole.value = it.organisation.orgProfileRole
            }
        }
    }

    fun loadExistingOrganisationDetails() {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val profile = OrganisationRepository(appState).getOrganisationProfile(userId)

            profile?.let { p ->
                orgName.value = p.organisation.organisationName
                orgDescription.value = p.organisation.description ?: ""
                orgPhone.value = p.organisation.organisationPhoneNo
                orgWebsite.value = p.organisation.website ?: ""
                orgRegistrationNumber.value = p.organisation.registrationNumber ?: ""
            }
        }
    }

    fun updateRepresentativeDetails(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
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
                        "name": "${repName.value}",
                        "phone": "${repPhone.value}"
                    }""")
                }

                // Update organisations table
                val orgResponse = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{"org_profile_role": "${repRole.value}"}""")
                }

                if (userResponse.status.value in 200..299 && orgResponse.status.value in 200..299) {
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

    fun updateOrganisationDetails(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch

            try {
                val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?id=eq.$userId") {
                    headers {
                        append("Authorization", "Bearer ${appState.accessToken}")
                        append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                        append("Content-Type", "application/json")
                    }
                    setBody("""{
                        "organisation_name": "${orgName.value}",
                        "description": "${orgDescription.value}",
                        "organisation_phone_no": "${orgPhone.value}",
                        "website": "${orgWebsite.value}",
                        "registration_number": "${orgRegistrationNumber.value}"
                    }""")
                }

                if (response.status.value in 200..299) {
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

    fun updateRepProfilePicture(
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
                folder = "organisation-user-pics",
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

    fun updateOrganisationLogo(
        context: Context,
        imageUri: Uri,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            val userId = appState.currentUserInfo?.id ?: return@launch
            val orgId = appState.currentUserInfo?.id ?: return@launch

            val uploadedUrl = uploadImageToSupabase(
                context = context,
                httpClient = appState.httpClient,
                imageUri = imageUri,
                fileName = orgId,
                folder = "org_logos",
                bucket = "organisation-logos"
            )

            if (uploadedUrl != null) {
                try {
                    val response = appState.httpClient.patch("${BuildConfig.SUPABASE_URL}/rest/v1/organisations?id=eq.$userId") {
                        headers {
                            append("Authorization", "Bearer ${appState.accessToken}")
                            append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                            append("Content-Type", "application/json")
                        }
                        setBody("""{"logo_url": "$uploadedUrl"}""")
                    }

                    if (response.status.value in 200..299) {
                        appState.refreshCurrentUserInfo()
                        onSuccess()
                    } else {
                        onFailure("Failed to update logo in database.")
                    }
                } catch (e: Exception) {
                    onFailure("Error: ${e.message}")
                }
            } else {
                onFailure("Logo upload failed.")
            }
        }
    }

    fun updateOrganisationLocation(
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
}