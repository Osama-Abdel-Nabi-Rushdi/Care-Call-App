package com.example.carecallapp.data.repository.view_models

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carecallapp.domain.model.person_service.LocationRequest
import com.example.carecallapp.domain.model.person_service.ambulance.AmbulanceProfile
import com.example.carecallapp.domain.model.person_service.doctor.DoctorProfile
import com.example.carecallapp.domain.repository.MyRepository
import com.example.carecallapp.domain.use_cases.UserSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPersonViewModel @Inject constructor(
    private val repository: MyRepository,
    private val userSessionManager: UserSessionManager
) : ViewModel() {

    val personState = MutableLiveData<PersonStateShow>()

    fun getUserRole(): String {
        return userSessionManager.getUserRole()
    }

    fun getDoctorProfile() {
        val doctorId = userSessionManager.getUserId()
        viewModelScope.launch {
            personState.postValue(PersonStateShow.Loading)
            try {
                val profile = repository.getDoctorDetails(doctorId)
                if (profile == null) {
                    personState.postValue(PersonStateShow.IsNotFound)
                } else {
                    personState.postValue(PersonStateShow.IsGetSuccess(profile))
                }
            } catch (e: Exception) {
                personState.postValue(PersonStateShow.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun updateDoctorProfile(doctorProfile: DoctorProfile) {
        val doctorId = userSessionManager.getUserId()
        viewModelScope.launch {
            personState.postValue(PersonStateShow.Loading)
            try {
                val success = repository.updateDoctorDetails(doctorId, doctorProfile)
                personState.postValue(PersonStateShow.IsUpdateSuccess(success))
            } catch (e: Exception) {
                personState.postValue(PersonStateShow.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun updateDoctorLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                val success = repository.updateDoctorLocation(
                    locationRequest = LocationRequest(
                        latitude = latitude,
                        longitude = longitude
                    )
                )
                personState.postValue(
                    PersonStateShow.IsUpdateSuccess(success)
                )

            } catch (e: Exception) {
                personState.postValue(
                    PersonStateShow.ShowError(
                        e.message ?: "Failed to update location"
                    )
                )
            }
        }
    }

    fun getAmbulanceProfile() {
        val ambulanceId = userSessionManager.getUserId()
        viewModelScope.launch {
            personState.postValue(PersonStateShow.Loading)
            try {
                val profile = repository.getAmbulanceDetails(ambulanceId)
                if (profile == null) {
                    personState.postValue(PersonStateShow.IsNotFound)
                } else {
                    personState.postValue(PersonStateShow.IsGetSuccess(profile))
                }
            } catch (e: Exception) {
                personState.postValue(PersonStateShow.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun updateAmbulanceProfile(profile: AmbulanceProfile) {
        val ambulanceId = userSessionManager.getUserId()
        viewModelScope.launch {
            personState.postValue(PersonStateShow.Loading)
            try {
                val success = repository.updateAmbulanceDetails(ambulanceId, profile)
                personState.postValue(PersonStateShow.IsUpdateSuccess(success))
            } catch (e: Exception) {
                personState.postValue(PersonStateShow.ShowError(e.message ?: "Unknown error"))
            }
        }
    }

    fun updateAmbulanceLocation(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                repository.updateAmbulanceLocation(
                    LocationRequest(
                        latitude = latitude,
                        longitude = longitude
                    )
                )
            } catch (e: Exception) {
                personState.postValue(PersonStateShow.ShowError(e.message ?: "Failed to update location"))
            }
        }
    }

}

sealed class PersonStateShow {
    data object Loading : PersonStateShow()
    data object IsNotFound : PersonStateShow()
    class IsGetSuccess(val profile: Any) : PersonStateShow()
    class IsUpdateSuccess(val isSuccess: Boolean) : PersonStateShow()
    class ShowError(val errorMessage: String) : PersonStateShow()
}

