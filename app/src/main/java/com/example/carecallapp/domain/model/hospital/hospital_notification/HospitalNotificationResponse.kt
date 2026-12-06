package com.example.carecallapp.domain.model.hospital.hospital_notification
import com.example.carecallapp.domain.model.person_service.RequestStatus
import java.io.Serializable

data class HospitalNotificationResponse(
	val id: Int,
	val date: String?,
	val patientName: String?,
	val quantity: String?,
	val bloodType: String?,
	val phoneNumber: String?,
	val price: Int?,
	val service: Service?,
	val caseDescription: String?,
	val status: RequestStatus?,
):Serializable
