package com.example.smartsignalapp.model

data class CellSignalModel(
    val operator: String,
    val networkType: String,
    val signalDbm: Int,
    val cellId: Int
)