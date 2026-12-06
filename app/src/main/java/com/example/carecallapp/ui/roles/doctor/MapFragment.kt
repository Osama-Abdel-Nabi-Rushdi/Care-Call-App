package com.example.carecallapp.ui.roles.doctor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.example.carecallapp.R
import com.example.carecallapp.data.repository.view_models.MapViewModel
import com.example.carecallapp.data.repository.view_models.MyPersonViewModel
import com.example.carecallapp.data.repository.view_models.PersonStateShow
import com.example.carecallapp.databinding.FragmentMapBinding
import com.example.carecallapp.domain.model.auth.Role
import com.example.carecallapp.ui.utils.calculateDistance
import com.example.carecallapp.ui.utils.getBitmapFromVector
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {

    // Constants
    companion object {
        private const val ROUTE_COLOR = Color.BLUE
        private const val ROUTE_WIDTH = 12f
        private const val DEFAULT_ZOOM_LEVEL = 15f
        private const val CAMERA_PADDING = 100
        private const val SIMULATION_DELAY = 1000L // 1 second
    }

    // Views and bindings
    private lateinit var binding: FragmentMapBinding

    // Map related
    private lateinit var map: GoogleMap
    private var personMarker: Marker? = null
    private var routePolyline: Polyline? = null
    private var patientMarker: Marker? = null

    // Location related
    private lateinit var locationPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var currentLocation: Location? = null

    // Route simulation
    private var simulationJob: Job? = null
    private var routePath: List<LatLng> = emptyList()
    private var currentRouteIndex = 0

    // Data
    private var getPatientLong: Float = 0.0f
    private var getPatientLat: Float = 0.0f

    // ViewModels
    private val personViewModel: MyPersonViewModel by viewModels()
    private val mapViewModel: MapViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapBinding.inflate(inflater, container, false)
        setupLocationPermissionLauncher()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getPatientLocation()
        initMap()
        initLocationClient()
        setupObservers()
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        if (hasLocationPermission()) {
            startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
        simulationJob?.cancel()
    }

    private fun setupObservers() {
        observeRouteUpdates()
        observePersonState()
    }

    private fun observeRouteUpdates() {
        mapViewModel.routePath.observe(viewLifecycleOwner) { route ->
            route?.path?.let { path ->
                if (path.isNotEmpty()) {
                    routePath = path
                    drawRoute(path)
                    startPersonMovementOnRoute()
                } else {
                    // showToast("No route found")
                }
            }
        }

        mapViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                // showToast(it)
            }
        }
    }

    private fun observePersonState() {
        personViewModel.personState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is PersonStateShow.IsUpdateSuccess -> {}
                is PersonStateShow.ShowError -> {
                //    showToast("Error: ${state.errorMessage}")
                }
                is PersonStateShow.Loading -> Log.d("MapFragment", "Loading...")
                else -> {}
            }
        }
    }

    private fun setupLocationPermissionLauncher() {
        locationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                if (::map.isInitialized) {
                    enableMyLocation()
                    startLocationUpdates()
                }
            } else {
                showToast("Location permission required")
            }
        }
    }

    private fun initLocationClient() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        createLocationCallback()
    }

    private fun createLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                currentLocation = locationResult.lastLocation
                currentLocation?.let { location ->
                    updatePersonLocation(location)
                    updateUserLocationInDatabase(location)
                }
            }
        }
    }

    private fun updateUserLocationInDatabase(location: Location) {
        lifecycleScope.launch {
            when (personViewModel.getUserRole()) {
                Role.Doctor.name -> {
                    personViewModel.updateDoctorLocation(location.latitude, location.longitude)
                }

                Role.Ambulance.name -> {
                    personViewModel.updateAmbulanceLocation(location.latitude, location.longitude)
                }
            }

            // Check if arrived at patient location
            if (location.longitude == getPatientLong.toDouble() &&
                location.latitude == getPatientLat.toDouble()
            ) {
                showToast("You have arrived at the patient's location")
                simulationJob?.cancel()
            }
        }
    }

    private fun getPatientLocation() {
        if (requireActivity().intent.hasExtra("demo_dest")) {
            getPatientLat = 30.0444f
            getPatientLong = 31.2357f
            return
        }
        val safeArgs: MapFragmentArgs by navArgs()
        getPatientLong = safeArgs.longtude
        getPatientLat = safeArgs.latitude
    }

    private fun initMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setupMapSettings()
        if (requireActivity().intent.hasExtra("demo_dest")) {
            val start = LatLng(30.0330, 31.2200)
            val end = LatLng(30.0444, 31.2357)
            map.addMarker(MarkerOptions().position(start).title("Ambulance Unit #4").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)))
            map.addMarker(MarkerOptions().position(end).title("Patient Emergency Location").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)))
            map.addPolyline(PolylineOptions().add(start, LatLng(30.0375, 31.2260), LatLng(30.0412, 31.2305), end).color(ROUTE_COLOR).width(ROUTE_WIDTH))
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(30.0387, 31.2280), 14.5f))
            return
        }
        if (checkAndRequestLocationPermission()) {
            enableMyLocation()
            startLocationUpdates()
        }
        addPatientMarker()
    }

    private fun setupMapSettings() {
        with(map) {
          //uiSettings.isZoomControlsEnabled = true
            uiSettings.apply {
                isCompassEnabled = true
                isMyLocationButtonEnabled = true
               isRotateGesturesEnabled = true
                isZoomGesturesEnabled=true
            }

            setOnMyLocationButtonClickListener {
                if (checkAndRequestLocationPermission()) {
                    moveToCurrentLocation()
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun moveToCurrentLocation() {
        currentLocation?.let {
            val latLng = LatLng(it.latitude, it.longitude)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, DEFAULT_ZOOM_LEVEL))
        }
    }

    private fun checkAndRequestLocationPermission(): Boolean {
        return if (hasLocationPermission()) {
            true
        } else {
            requestLocationPermission()
            false
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun enableMyLocation() {
        if (checkAndRequestLocationPermission()) {
            try {
                map.isMyLocationEnabled = true
            } catch (e: SecurityException) {
                showToast("Location permission error")
            }
        }
    }

    private fun startLocationUpdates() {
        if (!hasLocationPermission()) return

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(3000)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
            )
        } catch (e: SecurityException) {
            showToast("Security exception: ${e.message}")
        }
    }

    private fun stopLocationUpdates() {
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            Log.e("MapFragment", "Error stopping location updates", e)
        }
    }

    private fun addPatientMarker() {
        val patientLatLng = LatLng(getPatientLat.toDouble(), getPatientLong.toDouble())
        patientMarker = map.addMarker(
            MarkerOptions()
                .position(patientLatLng)
                .title("Patient")
                .icon(
                    BitmapDescriptorFactory.fromBitmap(
                        getBitmapFromVector(
                            requireContext(),
                            R.drawable.ic_patient,
                            120,
                            120
                        )
                    )
                )
        )
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(patientLatLng, DEFAULT_ZOOM_LEVEL))
    }

    private fun updateUIElements(
        remainingTime: Int,
        remainingDistance: Float,
        bearing: Float,
        speed: Float,
        progress: Int
    ) {
        // Time remaining
        binding.timeRemainingText.text = formatRemainingTime(remainingTime)

        // Distance remaining
        binding.distanceRemainingText.text = formatDistance(remainingDistance)

        // Direction
        binding.directionArrow.rotation = bearing
        binding.directionText.text = getDirectionInstruction(bearing)

        // Speed
        binding.speedText.text = formatSpeed(speed)

        // Progress
        binding.routeProgressBar.progress = progress
        "$progress% " + requireContext().getString(R.string.complete).let {
            binding.progressText.text = it
        }

        requireContext().getString(R.string.arrived_time) + calculateArrivedTime(remainingTime).let {
            binding.etaText.text = it
        }
    }

    private fun updatePersonLocation(location: Location) {
        val personLatLng = LatLng(location.latitude, location.longitude)

        if (personMarker == null) {
            personMarker = map.addMarker(
                MarkerOptions()
                    .position(personLatLng)
                    .title("You")
                    .icon(
                        BitmapDescriptorFactory.fromBitmap(
                            getBitmapFromVector(
                                requireContext(),
                                R.drawable.ic_person,
                                110,
                                110
                            )
                        )
                    )
            )
        } else {
            personMarker?.position = personLatLng
        }

        fetchRouteFromOSRM(
            personLatLng,
            LatLng(getPatientLat.toDouble(), getPatientLong.toDouble())
        )
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE)
                as ConnectivityManager
        return connectivityManager.activeNetworkInfo?.isConnected == true
    }

    private fun fetchRouteFromOSRM(start: LatLng, end: LatLng) {
        if (!isNetworkAvailable()) {
            showToast("No internet connection")
            return
        }

        mapViewModel.fetchRoute(start, end)
    }

    private fun drawRoute(path: List<LatLng>) {
        routePolyline?.remove()
        routePolyline = map.addPolyline(
            PolylineOptions()
                .addAll(path)
                .color(ROUTE_COLOR)
                .width(ROUTE_WIDTH)
        )

        val bounds = LatLngBounds.builder()
        path.forEach { bounds.include(it) }
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), CAMERA_PADDING))
    }

    private fun startPersonMovementOnRoute() {
        simulationJob?.cancel()
        currentRouteIndex = 0

        if (routePath.isEmpty()) return

        // Average speed in m/s (adjust as needed)
        val averageSpeed = 13.89 // ~50 km/h

        simulationJob = lifecycleScope.launch {
            while (currentRouteIndex < routePath.size && isActive) {
                val currentPoint = routePath[currentRouteIndex]

                // Calculate all parameters
                val remainingDistance = calculateRemainingDistance(currentRouteIndex, routePath)
                val remainingTime = (remainingDistance / averageSpeed).toInt()
                val progress = calculateProgress(currentRouteIndex, routePath.size)
                val bearing = if (currentRouteIndex > 0) {
                    calculateBearing(routePath[currentRouteIndex - 1], currentPoint).toFloat()
                } else {
                    0f
                }
                val speed = currentLocation?.speed?.times(3.6f) ?: 0f // Convert to km/h

                // Update UI on main thread
                withContext(Dispatchers.Main) {
                    updateUIElements(
                        remainingTime = remainingTime,
                        remainingDistance = remainingDistance,
                        bearing = bearing,
                        speed = speed,
                        progress = progress
                    )

                    // Update marker position
                    personMarker?.position = currentPoint
                    personMarker?.rotation = bearing
                }

                currentRouteIndex++
                delay(SIMULATION_DELAY)
            }

            // Route completed
            withContext(Dispatchers.Main) {
                updateUIElements(
                    remainingTime = 0,
                    remainingDistance = 0f,
                    bearing = personMarker?.rotation ?: 0f,
                    speed = 0f,
                    progress = 100
                )
                showToast("Arrived at destination")
            }
        }
    }

    private fun setupButtons() {
        // 1. Refresh Route Button
        binding.refreshFab.setOnClickListener {
            if (!isNetworkAvailable()) {
                showToast("No internet connection")
                return@setOnClickListener
            }

            currentLocation?.let { location ->
                // Show loading state
                binding.refreshFab.isEnabled = false
                binding.refreshFab.alpha = 0.5f

                fetchRouteFromOSRM(
                    LatLng(location.latitude, location.longitude),
                    LatLng(getPatientLat.toDouble(), getPatientLong.toDouble())
                )

                // Re-enable button after 3 seconds to prevent spamming
                binding.refreshFab.postDelayed({
                    binding.refreshFab.isEnabled = true
                    binding.refreshFab.alpha = 1f
                }, 3000)
            } ?: showToast("Waiting for GPS signal...")
        }

        // 2. Map Type Toggle Button
        binding.mapTypeFab.setOnClickListener {
            map.mapType = when (map.mapType) {
                GoogleMap.MAP_TYPE_NORMAL -> {
                    binding.mapTypeFab.setImageResource(R.drawable.ic_map_normal)
                    GoogleMap.MAP_TYPE_SATELLITE
                }
                GoogleMap.MAP_TYPE_SATELLITE -> {
                    binding.mapTypeFab.setImageResource(R.drawable.ic_map_hybrid)
                    GoogleMap.MAP_TYPE_HYBRID
                }
                else -> {
                    binding.mapTypeFab.setImageResource(R.drawable.ic_map_satellite)
                    GoogleMap.MAP_TYPE_NORMAL
                }
            }
        }

    }

    private fun calculateRemainingDistance(currentIndex: Int, path: List<LatLng>): Float {
        var remaining = 0f
        for (i in currentIndex until path.size - 1) {
            remaining += calculateDistance(path[i], path[i + 1])
        }
        return remaining
    }

    private fun calculateProgress(currentIndex: Int, totalPoints: Int): Int {
        return ((currentIndex.toFloat() / totalPoints) * 100).toInt()
    }

    private fun calculateBearing(start: LatLng, end: LatLng): Double {
        val lat1 = start.latitude.toRadians()
        val lon1 = start.longitude.toRadians()
        val lat2 = end.latitude.toRadians()
        val lon2 = end.longitude.toRadians()

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return atan2(y, x).toDegrees()
    }

    private fun calculateArrivedTime(remainingTimeInSeconds: Int): String {
        val arrivalTime = System.currentTimeMillis() + remainingTimeInSeconds * 1000L
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(arrivalTime))
    }

    private fun formatDistance(distance: Float): String {
        return if (distance > 1000) {
            "%.1f km".format(distance / 1000)
        } else {
            "%.0f m".format(distance)
        }
    }

    private fun formatSpeed(speed: Float): String {
        return if (speed < 0) "N/A"
        else "%.1f km/h".format(speed * 3.6f) // Convert m/s to km/h
    }

    private fun formatRemainingTime(seconds: Int): String {
        return when {
            seconds > 3600 -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
            seconds > 60 -> "${seconds / 60}m ${seconds % 60}s"
            else -> "$seconds seconds"
        }
    }

    private fun getDirectionInstruction(bearing: Float): String {
        return when (bearing) {
            in 45f..135f -> getString(R.string.turn_right)
            in 135f..225f -> getString(R.string.u_turn)
            in 225f..315f -> getString(R.string.turn_left)
            else -> getString(R.string.go_straight)
        }
    }

    private fun Double.toRadians() = this * PI / 180
    private fun Double.toDegrees() = this * 180 / PI

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}