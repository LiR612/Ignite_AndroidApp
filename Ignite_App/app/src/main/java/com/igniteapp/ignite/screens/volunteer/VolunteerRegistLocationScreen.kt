package com.igniteapp.ignite.screens.volunteer

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.igniteapp.ignite.ui.components.RegistrationScaffold
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerRegistViewModel
import java.util.Locale

@Composable
fun VolunteerRegistLocationScreen(
    viewModel: VolunteerRegistViewModel,
    onConfirmLocation: (LatLng) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val lifecycle = activity.lifecycle
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var selectedLocation by remember { mutableStateOf<LatLng?>(null) }
    var selectedAddress by remember { mutableStateOf<String?>(null) }
    var permissionGranted by remember { mutableStateOf(false) }
    val googleMapRef = remember { mutableStateOf<GoogleMap?>(null) }

    // Reverse geocoding
    // TODO: migrate to GeocodeListener for API 33+
    fun fetchAddress(latLng: LatLng) {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
        val address = addresses?.firstOrNull()?.getAddressLine(0)
        selectedAddress = address
        viewModel.updateLocation(latLng)
        viewModel.updateLocationAddress(address)
    }

    // Initial permission check and request
    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        permissionGranted = fineGranted || coarseGranted


        if (!permissionGranted) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                1001
            )
        }
    }

    // Re-check permission when app resumes
    DisposableEffect(Unit) {
        val observer = object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                val fineGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                val coarseGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                permissionGranted = fineGranted || coarseGranted
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    // Reactively center map when permission is granted
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    val userLatLng = LatLng(it.latitude, it.longitude)
                    selectedLocation = userLatLng
                    fetchAddress(userLatLng)

                    googleMapRef.value?.let { map ->
                        map.clear()
                        map.addMarker(
                            MarkerOptions()
                                .position(userLatLng)
                                .title("Your Location")
                        )
                        map.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f))
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RegistrationScaffold(
            currentStep = 1,
            totalSteps = 7,
            titleText = "Volunteer Registration",
            subtitleText = "Select Your Location",
            onBackClick = onBackClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                val mapView = remember { MapView(context) }

                AndroidView(
                    factory = {
                        mapView.apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            onCreate(Bundle())
                            getMapAsync { googleMap ->
                                googleMapRef.value = googleMap
                                googleMap.uiSettings.isZoomControlsEnabled = true

                                googleMap.setOnMapClickListener { latLng ->
                                    selectedLocation = latLng
                                    fetchAddress(latLng)
                                    googleMap.clear()
                                    googleMap.addMarker(
                                        MarkerOptions()
                                            .position(latLng)
                                            .title("Selected Location")
                                    )
                                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LocalConfiguration.current.screenHeightDp.dp * 0.35f)
                )

                DisposableEffect(lifecycle, mapView) {
                    val observer = object : DefaultLifecycleObserver {
                        override fun onStart(owner: LifecycleOwner) = mapView.onStart()
                        override fun onResume(owner: LifecycleOwner) = mapView.onResume()
                        override fun onPause(owner: LifecycleOwner) = mapView.onPause()
                        override fun onStop(owner: LifecycleOwner) = mapView.onStop()
                        override fun onDestroy(owner: LifecycleOwner) = mapView.onDestroy()
                    }
                    lifecycle.addObserver(observer)
                    onDispose { lifecycle.removeObserver(observer) }
                }
            }
        }

        // Bottom CTA container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedLocation != null) {
                    selectedAddress?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    } ?: Text(
                        text = "Street Number, Sector Number, City Name, State, Country",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "Coord: %.6f, %.6f",
                            selectedLocation?.latitude,
                            selectedLocation?.longitude
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondary
                    )

                    Button(
                        onClick = { onConfirmLocation(selectedLocation!!) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = "Confirm Location",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                } else {
                    Text(
                        text = "Tap on the map to select your location",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}