package com.example.carecallapp.ui.roles.hospital.requests

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.carecallapp.databinding.HospitalRequestsItemBinding
import com.example.carecallapp.domain.model.person_service.RequestStatus
import com.example.carecallapp.domain.model.hospital.hospital_notification.HospitalNotificationResponse

class HospitalRequestsAdapter(
    private val onConfirmClick: (Int) -> Unit,
    private val onCompleteClick: (Int) -> Unit,
    private val onCancelClick: (Int) -> Unit,
    private val onShowDetailsClick: (request: HospitalNotificationResponse) -> Unit
) : ListAdapter<HospitalNotificationResponse, HospitalRequestsAdapter.HospitalRequestsViewHolder>(
    DiffUtilCallback()
) {

    class HospitalRequestsViewHolder(val binding: HospitalRequestsItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HospitalRequestsViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = HospitalRequestsItemBinding.inflate(inflater, parent, false)
        return HospitalRequestsViewHolder(binding)
    }

    override fun getItemCount(): Int = currentList.size

    override fun onBindViewHolder(holder: HospitalRequestsViewHolder, position: Int) {
        val request = getItem(position)
        holder.binding.apply {
            when (request.status) {
                RequestStatus.Pending -> {
                    buttonVisibility(confirmVisible = false)
                }

                RequestStatus.Accepted -> {
                    buttonVisibility(rejectVisible = false, acceptVisible = false)
                }

                RequestStatus.Rejected -> {
                    buttonVisibility(
                        rejectVisible = false,
                        acceptVisible = false,
                        confirmVisible = false
                    )
                }

                RequestStatus.Completed -> {
                    buttonVisibility(
                        rejectVisible = false,
                        acceptVisible = false,
                        confirmVisible = false
                    )
                }

                RequestStatus.Canceled -> {
                    buttonVisibility(
                        rejectVisible = false,
                        acceptVisible = false,
                        confirmVisible = false
                    )
                }

                RequestStatus.Confirmed -> {
                    buttonVisibility(
                        rejectVisible = false,
                        acceptVisible = false
                    )
                }

                null -> TODO()
            }
            acceptBtn.setOnClickListener { onConfirmClick(request.id) }
            rejectBtn.setOnClickListener { onCancelClick(request.id) }
            completeBtn.setOnClickListener { onCompleteClick(request.id) }
            countOfBagsTvVar.text = request.quantity ?: "-"
            requestTypeVar.text = request.bloodType ?: "-"
            patientName.text = request.patientName ?: "Unknown"
            root.setOnClickListener {
                onShowDetailsClick(request)
            }
        }
        holder.binding.apply {

//            btnDelete.setOnClickListener { request.id.let { onDeleteClick(it) } }
//            btnComplete.setOnClickListener { request.id.let { onCompleteClick(it) } }
//            "Date: ${request.date ?: "-"}".let { textViewDate.text = it }

//            "Phone: ${request.phoneNumber ?: "-"}".let { textViewPhone.text = it }
//            "Price: ${request.price?.toString() ?: "-"} EGP".let { textViewPrice.text = it }
//            "National ID: ${request.id }".let { textViewNationalId.text = it }
//            "Description: ${request.caseDescription ?: "-"}".let { textViewDescription.text = it }
//            "Status: ${request.status?.name}".let { textViewStatus.text = it }

        }
    }

    private fun HospitalRequestsItemBinding.buttonVisibility(
        rejectVisible: Boolean = true,
        acceptVisible: Boolean = true,
        confirmVisible: Boolean = true
    ) {
        rejectBtn.isVisible = rejectVisible
        acceptBtn.isVisible = acceptVisible
        completeBtn.isVisible = confirmVisible
    }

    class DiffUtilCallback : DiffUtil.ItemCallback<HospitalNotificationResponse>() {
        override fun areItemsTheSame(
            oldItem: HospitalNotificationResponse,
            newItem: HospitalNotificationResponse
        ): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: HospitalNotificationResponse,
            newItem: HospitalNotificationResponse
        ): Boolean =
            oldItem == newItem
    }
}