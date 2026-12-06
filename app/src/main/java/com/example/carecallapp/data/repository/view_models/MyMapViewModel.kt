package com.example.carecallapp.data.repository.view_models

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carecallapp.domain.model.person_service.MapRouteDomain
import com.example.carecallapp.domain.use_cases.GetRouteUseCase
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val getRouteUseCase: GetRouteUseCase
) : ViewModel() {

    val routePath = MutableLiveData<MapRouteDomain>()
    val errorMessage = MutableLiveData<String>()

    fun fetchRoute(start: LatLng, end: LatLng) {
        viewModelScope.launch {
            val result = getRouteUseCase.execute(start, end)
            result.onSuccess {
                routePath.postValue(it)
            }.onFailure {
                errorMessage.postValue("Route error: ${it.message}")
            }
        }
    }
}
