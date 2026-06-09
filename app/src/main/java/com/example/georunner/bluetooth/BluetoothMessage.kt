package com.example.georunner.bluetooth

import com.example.georunner.database.PrePoint

data class BluetoothMessage(val type: String,
                            val data: String? = null,
                            val points: List<PrePoint>? = null
)

