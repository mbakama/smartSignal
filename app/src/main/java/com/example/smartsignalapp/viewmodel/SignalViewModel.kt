package com.example.smartsignalapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsignalapp.model.CellSignalModel
import com.example.smartsignalapp.service.SignalQuality
import com.example.smartsignalapp.service.SignalService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SignalViewModel(application: Application) : AndroidViewModel(application) {
    
    private val signalService = SignalService(application)
    
    // Current signal data
    private val _signalData = MutableStateFlow(CellSignalModel("Unknown", "No Signal", -1, -1))
    val signalData: StateFlow<CellSignalModel> = _signalData.asStateFlow()
    
    // Signal quality
    private val _signalQuality = MutableStateFlow(SignalQuality.VERY_POOR)
    val signalQuality: StateFlow<SignalQuality> = _signalQuality.asStateFlow()
    
    // Permissions state
    private val _hasPermissions = MutableStateFlow(false)
    val hasPermissions: StateFlow<Boolean> = _hasPermissions.asStateFlow()
    
    // Auto-refresh state
    private val _isAutoRefreshEnabled = MutableStateFlow(true)
    val isAutoRefreshEnabled: StateFlow<Boolean> = _isAutoRefreshEnabled.asStateFlow()
    
    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Signal history list
    private val _signalHistory = MutableStateFlow<List<SignalHistoryEntry>>(emptyList())
    val signalHistory: StateFlow<List<SignalHistoryEntry>> = _signalHistory.asStateFlow()
    
    init {
        // Load saved history
        loadHistory()
        // Start collecting signal data
        startSignalCollection()
    }
    
    private fun startSignalCollection() {
        viewModelScope.launch {
            while (true) {
                if (_isAutoRefreshEnabled.value) {
                    refreshSignalData()
                }
                delay(3000) // Update every 3 seconds
            }
        }
    }
    
    fun refreshSignalData() {
        viewModelScope.launch {
            _isLoading.value = true
            
            val newData = signalService.getSignalData()
            _signalData.value = newData
            
            val quality = signalService.getSignalQuality(newData.signalDbm)
            _signalQuality.value = quality
            
            // Add to history if valid signal
            if (newData.signalDbm != -1) {
                addToHistory(newData, quality)
            }
            
            _isLoading.value = false
        }
    }
    
    private fun addToHistory(data: CellSignalModel, quality: SignalQuality) {
        val entry = SignalHistoryEntry(
            id = System.currentTimeMillis(),
            timestamp = Date(),
            signalDbm = data.signalDbm,
            networkType = data.networkType,
            operator = data.operator,
            cellId = data.cellId,
            quality = quality
        )
        
        val currentList = _signalHistory.value.toMutableList()
        currentList.add(0, entry) // Add to beginning
        
        // Keep only last 100 entries
        if (currentList.size > 100) {
            currentList.removeAt(currentList.size - 1)
        }
        
        _signalHistory.value = currentList
        
        // Save to preferences
        saveHistory(currentList)
    }
    
    fun toggleAutoRefresh() {
        _isAutoRefreshEnabled.value = !_isAutoRefreshEnabled.value
    }
    
    fun getHistoryForDate(date: Date): List<SignalHistoryEntry> {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.time
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.time
        
        return _signalHistory.value.filter { entry ->
            entry.timestamp >= startOfDay && entry.timestamp < endOfDay
        }
    }
    
    fun setPermissionsGranted(granted: Boolean) {
        _hasPermissions.value = granted
        if (granted) {
            refreshSignalData()
        }
    }
    
    fun startAutoRefresh() {
        viewModelScope.launch {
            while (_isAutoRefreshEnabled.value && _hasPermissions.value) {
                delay(3000)
                refreshSignalData()
            }
        }
    }
    
    fun clearHistory() {
        _signalHistory.value = emptyList()
        saveHistory(emptyList())
    }
    
    private fun saveHistory(history: List<SignalHistoryEntry>) {
        val prefs = getApplication<Application>().getSharedPreferences("signal_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        
        // Convert to string for simple storage (in production, use Room database)
        val historyString = history.take(50).joinToString("||") { entry ->
            "${entry.id},${entry.timestamp.time},${entry.signalDbm},${entry.networkType},${entry.operator},${entry.cellId},${entry.quality.name}"
        }
        
        editor.putString("history", historyString)
        editor.apply()
    }
    
    private fun loadHistory() {
        val prefs = getApplication<Application>().getSharedPreferences("signal_prefs", Context.MODE_PRIVATE)
        val historyString = prefs.getString("history", "") ?: ""
        
        if (historyString.isNotEmpty()) {
            val entries = historyString.split("||").mapNotNull { line ->
                try {
                    val parts = line.split(",")
                    SignalHistoryEntry(
                        id = parts[0].toLong(),
                        timestamp = Date(parts[1].toLong()),
                        signalDbm = parts[2].toInt(),
                        networkType = parts[3],
                        operator = parts[4],
                        cellId = parts[5].toInt(),
                        quality = SignalQuality.valueOf(parts[6])
                    )
                } catch (e: Exception) {
                    null
                }
            }
            _signalHistory.value = entries
        }
    }
}

data class SignalHistoryEntry(
    val id: Long,
    val timestamp: Date,
    val signalDbm: Int,
    val networkType: String,
    val operator: String,
    val cellId: Int,
    val quality: SignalQuality
) {
    fun getFormattedTime(): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(timestamp)
    }
    
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(timestamp)
    }
    
    fun getDayOfMonth(): Int {
        val calendar = Calendar.getInstance()
        calendar.time = timestamp
        return calendar.get(Calendar.DAY_OF_MONTH)
    }
}
