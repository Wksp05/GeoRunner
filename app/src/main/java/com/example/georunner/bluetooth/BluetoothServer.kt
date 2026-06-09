package com.example.georunner.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter

class BluetoothServer(
    private val context: Context,
    private val adapter: BluetoothAdapter
) {

    private val clients = mutableListOf<BluetoothSocket>()

    @Volatile
    private var running = true

    fun stop() {
        running = false
        clients.forEach { it.close() }
    }

    fun startServer(
        onResult: (BluetoothMessage) -> Unit,
        msg: BluetoothMessage
    ) {
        Thread {
            if (
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) return@Thread

            val serverSocket =
                adapter.listenUsingRfcommWithServiceRecord(
                    "GeoRunner",
                    BluetoothConstants.APP_UUID
                )
            try {
                running = true
                while (running) {
                    val socket = serverSocket.accept()
                    clients.add(socket)

                    startReader(socket, onResult)
                    send(socket, msg)
                }
            } finally {
                serverSocket.close()
            }

        }.start()
    }

    private fun startReader(
        socket: BluetoothSocket,
        onResult: (BluetoothMessage) -> Unit
    ) {

        Thread {
            try {
                val reader =
                    BufferedReader(
                        InputStreamReader(socket.inputStream)
                    )
                while (true) {
                    val line = reader.readLine() ?: break
                    val msg = Gson().fromJson(line, BluetoothMessage::class.java)
                    if (msg.type == "RESULT") {
                        onResult(msg)
                    }
                }
            } catch (_: Exception) {

            } finally {
                clients.remove(socket)
                socket.close()
            }

        }.start()
    }

    fun send(socket: BluetoothSocket, msg: BluetoothMessage) {

        val json = Gson().toJson(msg)

        PrintWriter(
            socket.outputStream,
            true
        ).println(json)
    }

}