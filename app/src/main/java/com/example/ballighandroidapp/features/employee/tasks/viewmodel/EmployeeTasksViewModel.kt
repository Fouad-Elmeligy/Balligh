package com.example.ballighandroidapp.features.employee.tasks.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class EmployeeTasksUiState(
    val searchQuery: String = "",
    val selectedFilter: Int? = null, // null for All, or 1: UnderReview, 2: Waiting, 3: Completed, 4: Closed
    val reports: List<ReportEntity> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class EmployeeTasksViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<EmployeeTasksUiState> = combine(
        _searchQuery,
        _selectedFilter,
        reportRepository.getAllReports()
    ) { query, filter, allReports ->
        val filteredReports = allReports.filter { report ->
            val matchesQuery = report.title.contains(query, ignoreCase = true) ||
                    "#BAL-${report.reportID}".contains(query, ignoreCase = true)
            val matchesFilter = filter == null || report.status == filter
            matchesQuery && matchesFilter
        }
        EmployeeTasksUiState(
            searchQuery = query,
            selectedFilter = filter,
            reports = filteredReports,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EmployeeTasksUiState(isLoading = true)
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(filter: Int?) {
        _selectedFilter.value = if (_selectedFilter.value == filter) null else filter
    }
}
