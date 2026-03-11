package com.example.smartsignalapp.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.*
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.smartsignalapp.model.CellSignalModel

class SignalService(private val context: Context) {

    fun getSignalData(): CellSignalModel {
        
        if (!hasRequiredPermissions()) {
            return CellSignalModel("Unknown", "No Permission", -1, -1)
        }

        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val operator = telephonyManager.networkOperatorName ?: "Unknown"
            val cellInfos = telephonyManager.allCellInfo ?: return CellSignalModel(operator, "No Signal", -1, -1)

            for (cellInfo in cellInfos) {
                when (cellInfo) {
                    is CellInfoLte -> {
                        val signal = cellInfo.cellSignalStrength.dbm
                        val asu = cellInfo.cellSignalStrength.asuLevel
                        // Log signal values for debugging
                        android.util.Log.d("SmartSignal", "LTE Signal - dBm: $signal, ASU: $asu, Quality: ${getSignalQuality(signal)}")
                        // For LTE, try to get cell ID but fallback to -1 if not available
                        val cellId = try {
                            val method = cellInfo.cellIdentity.javaClass.getMethod("getCi")
                            method.invoke(cellInfo.cellIdentity) as? Int ?: -1
                        } catch (e: Exception) {
                            -1
                        }
                        return CellSignalModel(operator, "4G LTE", signal, cellId)
                    }
                    is CellInfoNr -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            val signal = cellInfo.cellSignalStrength.dbm
                            // For NR, try to get cell ID but fallback to -1 if not available
                            val cellId = try {
                                val method = cellInfo.cellIdentity.javaClass.getMethod("getNci")
                                method.invoke(cellInfo.cellIdentity) as? Int ?: -1
                            } catch (e: Exception) {
                                -1
                            }
                            return CellSignalModel(operator, "5G NR", signal, cellId)
                        }
                    }
                    is CellInfoWcdma -> {
                        val signal = cellInfo.cellSignalStrength.dbm
                        // For WCDMA, try to get cell ID but fallback to -1 if not available
                        val cellId = try {
                            val method = cellInfo.cellIdentity.javaClass.getMethod("getCid")
                            method.invoke(cellInfo.cellIdentity) as? Int ?: -1
                        } catch (e: Exception) {
                            -1
                        }
                        return CellSignalModel(operator, "3G WCDMA", signal, cellId)
                    }
                    is CellInfoGsm -> {
                        val signal = cellInfo.cellSignalStrength.dbm
                        // For GSM, try to get cell ID but fallback to -1 if not available
                        val cellId = try {
                            val method = cellInfo.cellIdentity.javaClass.getMethod("getCid")
                            method.invoke(cellInfo.cellIdentity) as? Int ?: -1
                        } catch (e: Exception) {
                            -1
                        }
                        return CellSignalModel(operator, "2G GSM", signal, cellId)
                    }
                }
            }

            CellSignalModel(operator, "No Signal", -1, -1)
        } catch (e: SecurityException) {
            CellSignalModel("Unknown", "Security Error", -1, -1)
        } catch (e: Exception) {
            CellSignalModel("Unknown", "Error", -1, -1)
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
    }

    fun getSignalQuality(signalDbm: Int): SignalQuality {
        return when {
            signalDbm >= 0 -> SignalQuality.EXCELLENT    // Very strong signal (> 0 dBm)
            signalDbm >= -50 -> SignalQuality.EXCELLENT  // Excellent (-50 to 0 dBm)
            signalDbm >= -60 -> SignalQuality.GOOD       // Good (-60 to -49 dBm)
            signalDbm >= -75 -> SignalQuality.FAIR       // Fair (-75 to -59 dBm)
            signalDbm >= -90 -> SignalQuality.POOR       // Poor (-90 to -74 dBm)
            else -> SignalQuality.VERY_POOR              // Very poor (< -90 dBm)
        }
    }
}

enum class SignalQuality(val displayName: String, val color: String) {
    EXCELLENT("Excellent", "#4CAF50"),
    GOOD("Good", "#8BC34A"),
    FAIR("Fair", "#FFC107"),
    POOR("Poor", "#FF9800"),
    VERY_POOR("Very Poor", "#F44336")
}