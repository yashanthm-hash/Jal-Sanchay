package com.example.raincollector.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.repository.RainRepository
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.*

data class MonthlySummary(
    val monthName: String,
    val totalLiters: Double,
    val logs: List<RainLog>
)

class HistoryViewModel(private val repository: RainRepository) : ViewModel() {

    val monthlySummaries: StateFlow<List<MonthlySummary>> = repository.allRainLogs
        .map { logs ->
            logs.groupBy { log ->
                val date = Date(log.date)
                val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                format.format(date)
            }.map { (month, logsInMonth) ->
                MonthlySummary(
                    monthName = month,
                    totalLiters = logsInMonth.sumOf { it.litersSaved },
                    logs = logsInMonth
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
