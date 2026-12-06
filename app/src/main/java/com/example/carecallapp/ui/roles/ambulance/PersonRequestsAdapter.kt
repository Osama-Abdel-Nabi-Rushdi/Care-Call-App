package com.example.carecallapp.ui.roles.ambulance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.carecallapp.databinding.HospitalRequestsItemBinding
import com.example.carecallapp.databinding.PersonRequestsItemBinding
import com.example.carecallapp.domain.model.person_service.PersonNotificationResponse
import com.example.carecallapp.domain.model.person_service.RequestStatus
import com.example.carecallapp.ui.utils.formatDateToRequests

class PersonRequestsAdapter(
    private val onConfirmClick: (Int) -> Unit,
    private val onCompleteClick: (Int) -> Unit,
    private val onCancelClick: (Int) -> Unit,
    private val showDetails:(PersonNotificationResponse)->Unit
) : ListAdapter<PersonNotificationResponse, PersonRequestsAdapter.ViewHolder>(DiffUtilCallback()) {

    class ViewHolder(val binding: PersonRequestsItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemCount(): Int = currentList.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            PersonRequestsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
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

            btnConfirm.setOnClickListener { request.id?.let { onConfirmClick(it) } }
            btnCancel.setOnClickListener { request.id?.let { onCancelClick(it) } }
            btnComplete.setOnClickListener { request.id?.let { onCompleteClick(it) } }
            root.setOnClickListener { showDetails(request) }
            textViewName.text = request.patientName ?: "Unknown"
            textViewDate.text = formatDateToRequests(request.date ?: "-")
            textViewQuantity.text = request.quantity ?: "-"
            textViewPhone.text = request.phoneNumber ?: "-"
        }
    }}
    private fun PersonRequestsItemBinding.buttonVisibility(
        rejectVisible: Boolean = true,
        acceptVisible: Boolean = true,
        confirmVisible: Boolean = true
    ) {
        btnCancel.isVisible = rejectVisible
        btnConfirm.isVisible = acceptVisible
        btnComplete.isVisible = confirmVisible
    }

class DiffUtilCallback : DiffUtil.ItemCallback<PersonNotificationResponse>() {
    override fun areItemsTheSame(
        oldItem: PersonNotificationResponse,
        newItem: PersonNotificationResponse
    ): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: PersonNotificationResponse,
        newItem: PersonNotificationResponse
    ): Boolean =
        oldItem == newItem
}
