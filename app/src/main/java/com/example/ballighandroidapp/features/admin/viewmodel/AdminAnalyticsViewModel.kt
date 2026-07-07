package com.example.ballighandroidapp.features.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballighandroidapp.BuildConfig
import com.example.ballighandroidapp.helpers.local.data.entities.ReportEntity
import com.example.ballighandroidapp.helpers.local.data.repository.ReportRepository
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DistrictStat(val name: String, val count: Int, val percentage: Int)
data class CategoryStat(val name: String, val count: Int)

data class AnalyticsUiState(
    val totalReports: Int = 0,
    val resolvedCount: Int = 0,
    val pendingCount: Int = 0,
    val criticalCount: Int = 0,
    val completionRate: Int = 0,
    val categoryStats: List<CategoryStat> = emptyList(),
    val districtStats: List<DistrictStat> = emptyList(),
    val criticalDistricts: List<DistrictStat> = emptyList(),
    val geminiInsights: String = "",
    val isLoadingInsights: Boolean = false,
    val isLoadingData: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class AdminAnalyticsViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingData = true)
            try {
                val reports = reportRepository.getAllReports().first()
                val stats = computeStats(reports)
                _uiState.value = stats.copy(isLoadingData = false)
                fetchGeminiInsights(reports)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingData = false,
                    error = e.message
                )
            }
        }
    }

    private fun computeStats(reports: List<ReportEntity>): AnalyticsUiState {
        val total = reports.size
        val resolved = reports.count { it.status == 3 }
        val pending = reports.count { it.status == 1 }
        val critical = reports.count { it.severity == 3 }
        val completionRate = if (total > 0) (resolved * 100) / total else 0

        // Category stats
        val categoryMap = reports.groupBy { it.problemType }
            .map { CategoryStat(it.key, it.value.size) }
            .sortedByDescending { it.count }

        // District stats
        val districtMap = reports.groupBy { it.district }
        val districtStats = districtMap.map { (district, reps) ->
            DistrictStat(
                name = district,
                count = reps.size,
                percentage = if (total > 0) (reps.size * 100) / total else 0
            )
        }.sortedByDescending { it.count }

        // Critical districts = districts with most critical severity reports
        val criticalDistricts = reports.filter { it.severity == 3 }
            .groupBy { it.district }
            .map { (district, reps) ->
                DistrictStat(
                    name = district,
                    count = reps.size,
                    percentage = if (critical > 0) (reps.size * 100) / critical else 0
                )
            }.sortedByDescending { it.count }.take(5)

        return AnalyticsUiState(
            totalReports = total,
            resolvedCount = resolved,
            pendingCount = pending,
            criticalCount = critical,
            completionRate = completionRate,
            categoryStats = categoryMap,
            districtStats = districtStats,
            criticalDistricts = criticalDistricts
        )
    }

    private fun fetchGeminiInsights(reports: List<ReportEntity>) {
        if (reports.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingInsights = true)
            try {
                val model = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = BuildConfig.GEMINI_API_KEY
                )

                // Build a text summary of the reports for Gemini
                val summary = buildString {
                    appendLine("تحليل بيانات بلاغات الأحياء:")
                    appendLine("إجمالي البلاغات: ${reports.size}")
                    appendLine("المحلوله: ${reports.count { it.status == 3 }}")
                    appendLine("قيد المراجعة: ${reports.count { it.status == 1 }}")
                    appendLine("الحرجة: ${reports.count { it.severity == 3 }}")
                    appendLine()
                    appendLine("توزيع الأنواع:")
                    reports.groupBy { it.problemType }.forEach { (type, reps) ->
                        appendLine("- $type: ${reps.size} بلاغ")
                    }
                    appendLine()
                    appendLine("توزيع الأحياء:")
                    reports.groupBy { it.district }.forEach { (district, reps) ->
                        appendLine("- $district: ${reps.size} بلاغ")
                    }
                }

                val prompt = """
                    بناءً على هذه البيانات:
                    $summary
                    
                    اكتب تحليلاً موجزاً من 3 نقاط فقط باللغة العربية يوضح:
                    1. أبرز مشكلة تحتاج تدخلاً عاجلاً
                    2. الحي الأكثر احتياجاً للاهتمام
                    3. توصية واحدة للإدارة
                    
                    اكتب كل نقطة في سطر واحد مختصر.
                """.trimIndent()

                val response = model.generateContent(prompt)
                _uiState.value = _uiState.value.copy(
                    geminiInsights = response.text ?: "",
                    isLoadingInsights = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingInsights = false,
                    geminiInsights = ""
                )
            }
        }
    }
}
