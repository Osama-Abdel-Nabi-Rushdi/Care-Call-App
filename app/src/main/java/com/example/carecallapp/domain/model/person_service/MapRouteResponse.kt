package com.example.carecallapp.domain.model.person_service

import com.google.android.gms.maps.model.LatLng

data class MapRouteDomain(
    val path: List<LatLng>
)
