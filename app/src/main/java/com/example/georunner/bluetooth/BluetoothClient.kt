package com.example.georunner.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.example.georunner.database.PrePoint
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

class BluetoothClient(
    private val context: Context,
    private val adapter: BluetoothAdapter
) {

    private var socket: BluetoothSocket? = null

    fun connect(
        device: BluetoothDevice,
        onRunReceived: (BluetoothMessage) -> Unit
    ) {

        Thread {
            if (
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) return@Thread

            socket =
                device.createRfcommSocketToServiceRecord(
                    BluetoothConstants.APP_UUID
                )

            socket?.connect()

            val reader =
                BufferedReader(
                    InputStreamReader(
                        socket!!.inputStream
                    )
                )

            try {
                while (true) {
                    val line = reader.readLine() ?: break
                    val msg = Gson().fromJson(line, BluetoothMessage::class.java)
                    if (msg.type == "RUN") {
                        onRunReceived(msg)
                    }
                }
            } catch (_: Exception) {

            } finally {
                socket?.close()
            }
        }.start()
    }

    fun sendResult(
        name: String,
        points: List<PrePoint>
    ) {

        val s = socket ?: return

        val msg = BluetoothMessage(
            type = "RESULT",
            data = name,
            points = points
        )

        val json = Gson().toJson(msg)

        PrintWriter(
            s.outputStream,
            true
        ).println(json)
    }

    fun disconnect() {
        socket?.close()
        socket = null
    }
}