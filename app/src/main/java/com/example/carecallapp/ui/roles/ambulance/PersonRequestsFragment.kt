package com.example.carecallapp.ui.roles.ambulance

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.carecallapp.data.repository.view_models.MyPersonRequestsViewModel
import com.example.carecallapp.data.repository.view_models.RequestsStateShow
import com.example.carecallapp.databinding.FragmentPersonRequestsBinding
import com.example.carecallapp.domain.model.person_service.PersonNotificationResponse
import com.example.carecallapp.domain.model.person_service.RequestStatus
import com.example.carecallapp.domain.model.auth.Role
import com.example.carecallapp.domain.model.hospital.hospital_notification.HospitalNotificationResponse
import com.example.carecallapp.domain.use_cases.UserSessionManager
import com.example.carecallapp.ui.MainActivity.Companion.updateRequestsCount
import com.example.carecallapp.ui.roles.hospital.requests.HospitalRequestsAdapter
import com.example.carecallapp.ui.utils.Constants
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PersonRequestsFragment : Fragment() {
    private lateinit var binding: FragmentPersonRequestsBinding
    private val viewModel: MyPersonRequestsViewModel by viewModels()
    private lateinit var personAdapter: PersonRequestsAdapter
    private lateinit var hospitalAdapter: HospitalRequestsAdapter
    private lateinit var personRequestsTabs: Map<String, Int>
    private lateinit var hospitalRequestsTabs: Map<String, Int>

    var currentTab = -1

    @Inject
    lateinit var sessionManager: UserSessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?

    ): View {
        binding = FragmentPersonRequestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.loading.root.isVisible = false
        binding.notFoundItems.root.isVisible = false
        personRequestsTabs = Constants.getMapPersonOfTabs(requireContext())
        hospitalRequestsTabs = Constants.getMapHospitalOfTabs(requireContext())
        initRecyclerView()
        getAllRequests()

        if (sessionManager.getUserRole() != Role.Hospital.name)
            viewModel.getCurrentRequest()

        observeViewModel()
        initListeners()
        initTabs()
    }

    private fun initTabs() {
        if (sessionManager.getUserRole() == Role.Hospital.name) {
            hospitalRequestsTabs.forEach { tab ->
                val newTab = binding.requestsTabLayout.newTab()
                newTab.text = tab.key
                newTab.tag = tab.value

                binding.requestsTabLayout.addTab(newTab)
            }
        } else {
            personRequestsTabs.forEach { tab ->
                val newTab = binding.requestsTabLayout.newTab()
                newTab.text = tab.key
                newTab.tag = tab.value

                binding.requestsTabLayout.addTab(newTab)
            }
        }

    }

    private fun initListeners() {
        binding.requestsTabLayout.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {

            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: -1
                showRequestsOnTabSelected(tab)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {

            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                showRequestsOnTabSelected(tab)
            }
        })
    }

    private fun showRequestsOnTabSelected(tab: TabLayout.Tab?) {
        when (tab?.position) {
            0 -> {
                if (sessionManager.getUserRole() == Role.Hospital.name) {
                    viewModel.getHospitalRequests()
                } else
                    viewModel.getCurrentRequest()
            }

            1 -> viewModel.filterRequestsByStatus(RequestStatus.Completed)
            2 -> viewModel.filterRequestsByStatus(RequestStatus.Canceled)
            3 -> viewModel.filterRequestsByStatus(RequestStatus.Pending)
            4 -> viewModel.filterRequestsByStatus(RequestStatus.Confirmed)
        }
    }

    private fun initRecyclerView() {
        if (sessionManager.getUserRole() == Role.Hospital.name) {
            hospitalAdapter =
                HospitalRequestsAdapter(
                    onConfirmClick = { id -> viewModel.confirmRequest(id) },
                    onCompleteClick = { id -> viewModel.completeRequest(id) },
                    onCancelClick = { id -> viewModel.cancelRequest(id) },
                    onShowDetailsClick = { request ->
                        val action =
                            PersonRequestsFragmentDirections.actionPersonRequestsFragmentToShowHospitalRequestDetailsDialogSheet(
                                request
                            )
                        findNavController().navigate(action)
                    }
                )

            binding.personRequestsRecyclerView.adapter = hospitalAdapter

        } else {
            personAdapter =
                PersonRequestsAdapter(
                    onConfirmClick = { id -> viewModel.confirmRequest(id) },
                    onCompleteClick = { id -> viewModel.completeRequest(id) },
                    onCancelClick = { id -> viewModel.cancelRequest(id) },
                    showDetails = {
                        val action =
                            PersonRequestsFragmentDirections.actionPersonRequestsFragmentToShowPersonRequestDetailsDialogSheet(
                                it
                            )
                        findNavController().navigate(action)
                    }
                )
            binding.personRequestsRecyclerView.adapter = personAdapter
        }
    }

    private fun observeViewModel() {
        initAdapterObserve()
        if (sessionManager.getUserRole() == Role.Hospital.name) {
            viewModel.requestState.observe(viewLifecycleOwner) { state ->
                observeHospitalRole(state)
            }
        } else {
            viewModel.requestState.observe(viewLifecycleOwner) { state ->
                observePersonRole(state)
            }
        }
    }

    private fun observePersonRole(state: RequestsStateShow?) {
        when (state) {
            is RequestsStateShow.Loading -> {
                binding.loading.root.isVisible = true
                binding.notFoundItems.root.isVisible = false
                binding.personRequestsRecyclerView.isVisible = false
            }

            is RequestsStateShow.IsDeleteSuccess -> {
                if (state.isSuccess) {
                    binding.notFoundItems.root.isVisible = false
                    Toast.makeText(
                        requireContext(),
                        "Deleted successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    getAllRequests()
                }
            }

            is RequestsStateShow.IsActionSuccess -> {
                if (state.isSuccess) {
                    binding.loading.root.isVisible = false
                    binding.notFoundItems.root.isVisible = false
                    Toast.makeText(
                        requireContext(),
                        "${state.action} done",
                        Toast.LENGTH_SHORT
                    ).show()
                    getAllRequests()
                }
            }

            is RequestsStateShow.IsNotFound -> {
                binding.loading.root.isVisible = false
                binding.notFoundItems.root.isVisible = true
                binding.personRequestsRecyclerView.isVisible = false
            }

            is RequestsStateShow.ShowError -> {
                binding.loading.root.isVisible = false
                binding.notFoundItems.root.isVisible = false
                Log.d("kkk", "RequestsStateShow: ${state.errorMessage}")

//                Toast.makeText(
//                    requireContext(),
//                    state.errorMessage,
//                    Toast.LENGTH_LONG
//                ).show()
            }

            is RequestsStateShow.IsUpdateSuccess -> {
                updateRequestsCount.value = state.requests.size
                updateTabBadge(0, state.requests.size)
                showPersonCurrentList(state.requests)
            }

            is RequestsStateShow.IsPersonFilterSuccess -> {
                if (state.filtered.isEmpty()) {
                    binding.loading.root.isVisible = false
                    binding.notFoundItems.root.isVisible = true
                    binding.personRequestsRecyclerView.isVisible = false
                } else {
                    showPersonRequestList(state.filtered)
                }
            }

            is RequestsStateShow.IsGetPersonRequestSuccess -> {
            }

            else -> {}
        }
    }

    private fun observeHospitalRole(state: RequestsStateShow?) {
        when (state) {
            is RequestsStateShow.Loading -> {
                binding.loading.root.isVisible = true
                binding.notFoundItems.root.isVisible = false
                binding.personRequestsRecyclerView.isVisible = false
            }

            is RequestsStateShow.IsDeleteSuccess -> {
                if (state.isSuccess) {
                    Toast.makeText(
                        requireContext(),
                        "Deleted successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    getAllRequests()
                }
            }

            is RequestsStateShow.IsActionSuccess -> {
                if (state.isSuccess) {
                    binding.loading.root.isVisible = false
                    binding.notFoundItems.root.isVisible = false
                    Toast.makeText(
                        requireContext(),
                        "${state.action} done",
                        Toast.LENGTH_SHORT
                    ).show()
                    getAllRequests()
                }
            }

            is RequestsStateShow.IsNotFound -> {
                binding.loading.root.isVisible = false
                binding.notFoundItems.root.isVisible = true
                binding.personRequestsRecyclerView.isVisible = false
            }

            is RequestsStateShow.ShowError -> {
                binding.loading.root.isVisible = false
                binding.notFoundItems.root.isVisible = false
                Log.d("kkk", "RequestsStateShow: ${state.errorMessage}")
                Toast.makeText(
                    requireContext(),
                    state.errorMessage,
                    Toast.LENGTH_LONG
                ).show()
            }

            is RequestsStateShow.IsGetHospitalRequestSuccess -> {
                updateRequestsCount.value = state.requests.size
                showHospitalRequestList(state.requests)
            }

            is RequestsStateShow.IsHospitalFilterSuccess -> {
                if (state.filteredHospital.isEmpty()) {
                    binding.loading.root.isVisible = false
                    binding.notFoundItems.root.isVisible = true
                    binding.personRequestsRecyclerView.isVisible = false
                } else {
                    showHospitalRequestList(state.filteredHospital)
                }
            }

            else -> {}
        }
    }

    private fun getAllRequests() {
        if (sessionManager.getUserRole() == Role.Hospital.name) {
            viewModel.getHospitalRequests()
        } else
            viewModel.getPersonRequests()
    }

    private fun initAdapterObserve() {

        viewModel.initCompleteRequestsAdapter.observe(viewLifecycleOwner) {
            updateTabBadge(1, it?.size ?: 0)
            binding.notFoundItems.root.isVisible = it!!.isEmpty()
            binding.loading.root.isVisible = false
        }
        viewModel.initCanceledRequestsAdapter.observe(viewLifecycleOwner) {
            updateTabBadge(2, it?.size ?: 0)
            binding.notFoundItems.root.isVisible = it!!.isEmpty()
            binding.loading.root.isVisible = false
        }
        viewModel.initPendingRequestsAdapter.observe(viewLifecycleOwner) {
            updateTabBadge(3, it?.size ?: 0)
            binding.notFoundItems.root.isVisible = it!!.isEmpty()
            binding.loading.root.isVisible = false
        }
        viewModel.initConfirmedRequestsAdapter.observe(viewLifecycleOwner) {
            updateTabBadge(4, it?.size ?: 0)
            binding.notFoundItems.root.isVisible = it!!.isEmpty()
            binding.loading.root.isVisible = false
        }
    }

    private fun updateTabBadge(position: Int, count: Int) {
        val tab = binding.requestsTabLayout.getTabAt(position)
        val badge = tab?.orCreateBadge
        badge?.number = count
        badge?.isVisible = count > 0
    }

    private fun showPersonRequestList(requests: List<PersonNotificationResponse?>?) {
        binding.loading.root.isVisible = false
        binding.notFoundItems.root.isVisible = true
        binding.personRequestsRecyclerView.isVisible = true
        if (personAdapter.currentList != requests) {
            personAdapter.submitList(requests)
        }
    }

    private fun showHospitalRequestList(requests: List<HospitalNotificationResponse?>?) {
        binding.loading.root.isVisible = false
        binding.notFoundItems.root.isVisible = true
        binding.personRequestsRecyclerView.isVisible = true
        if (hospitalAdapter.currentList != requests) {
            hospitalAdapter.submitList(requests)
        }
    }

    private fun showPersonCurrentList(requests: List<PersonNotificationResponse?>?) {
        binding.loading.root.isVisible = false
        binding.notFoundItems.root.isVisible = true
        binding.personRequestsRecyclerView.isVisible = true
        if ((personAdapter.currentList != requests) && (currentTab == 0))
            personAdapter.submitList(requests)
    }

    override fun onResume() {
        super.onResume()
//        if (sessionManager.getUserRole() == Role.Hospital.name) {
////            viewModel.getHospitalRequests()
//        } else {
//            viewModel.startPollingRequests()
//        }
    }

    override fun onPause() {
        super.onPause()
//        if (sessionManager.getUserRole() != Role.Hospital.name)
//            viewModel.stopPollingRequests()
    }
}
