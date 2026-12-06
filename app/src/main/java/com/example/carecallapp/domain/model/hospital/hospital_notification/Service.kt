package com.example.carecallapp.domain.model.hospital.hospital_notification
import com.example.carecallapp.domain.model.hospital.hospital_content.ServiceType
import java.io.Serializable


data class Service(
	val name:String,
	val serviceType: ServiceType,
	val id: Int?,
):Serializable
