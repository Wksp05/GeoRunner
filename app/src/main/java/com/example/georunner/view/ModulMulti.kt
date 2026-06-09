package com.example.georunner.view

import android.Manifest
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.georunner.R
import com.example.georunner.bluetooth.BluetoothClient
import com.example.georunner.bluetooth.BluetoothMessage
import com.example.georunner.bluetooth.BluetoothServer
import com.example.georunner.database.PrePoint
import com.example.georunner.databinding.ModulMultiBinding
import com.example.georunner.viewModel.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ModulMulti : Fragment() {
    private val vm: viewModel by activityViewModels()

    private var _binding: ModulMultiBinding? = null
    private val binding get() = _binding!!

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = requireContext().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    private var bluetoothServer: BluetoothServer? = null
    private var bluetoothClient: BluetoothClient? = null
    private var receivedRunName: String? = null
    private var receivedPoints: List<PrePoint>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ModulMultiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.back.setOnClickListener {
            bluetoothServer?.stop()
            bluetoothClient?.disconnect()
            findNavController().navigate(R.id.action_modulMulti_to_mainView)
        }

        binding.buttonStartServer.setOnClickListener {
            lifecycleScope.launch {
                val runs = vm.getRun()
                val names = runs.map { it.name }

                AlertDialog.Builder(requireContext())
                    .setTitle("Wybierz bieg")
                    .setItems(names.toTypedArray()) { _, which ->

                        val selectedRun = runs[which]

                        lifecycleScope.launch {
                            val selectedPoints = vm.getPoints(selectedRun.id)
                            val prePoints: ArrayList<PrePoint> = arrayListOf()
                            for(point in selectedPoints){
                                val prePoint = PrePoint(point.latitude, point.longitude, point.name)
                                prePoints.add(prePoint)
                            }
                            val message = BluetoothMessage("RUN", selectedRun.name, prePoints)

                            if (bluetoothAdapter != null) {
                                if (bluetoothServer == null) {
                                    bluetoothServer =
                                        BluetoothServer(requireContext(), bluetoothAdapter!!)
                                    bluetoothServer?.startServer ({ resultMsg ->
                                        if(resultMsg.type == "RESULT"){
                                            receivedRunName = resultMsg.data
                                            receivedPoints = resultMsg.points

                                            lifecycleScope.launch {
                                                vm.addPrePoint(ArrayList(receivedPoints ?: emptyList()))
                                                vm.saveResult(receivedRunName ?: "EMPTY LINE", selectedRun.id)
                                            }
                                        }

                                    lifecycleScope.launch(Dispatchers.Main) {
                                        Toast.makeText(requireContext(), "Serwer odebrał wynik: ${resultMsg.data}!", Toast.LENGTH_LONG).show()
                                    }
                                    }, message)
                                }

                                Toast.makeText(
                                    requireContext(),
                                    "Serwer uruchomiony. Wysłano trasę: ${selectedRun.name}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(requireContext(), "Urządzenie nie wspiera Bluetooth", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Anuluj", null)
                    .show()
            }
        }

        binding.buttonEndServer.setOnClickListener {
            bluetoothServer?.stop()
            bluetoothClient?.disconnect()
            Toast.makeText(requireContext(), "Serwer wyłączony", Toast.LENGTH_SHORT).show()
        }

        binding.buttonClient.setOnClickListener {

            if (bluetoothAdapter == null || !bluetoothAdapter!!.isEnabled) {
                Toast.makeText(requireContext(), "Włącz najpierw Bluetooth!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sprawdzenie uprawnień dla Android 12+ (API 31+)
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Brak uprawnień BLUETOOTH_CONNECT", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pairedDevices = bluetoothAdapter?.bondedDevices
            if (pairedDevices.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Brak sparowanych urządzeń. Najpierw sparuj się z hostem w ustawieniach systemu.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val devicesList = pairedDevices.toList()
            val deviceNames = devicesList.map { it.name ?: "Nieznane urządzenie (${it.address})" }.toTypedArray()

            AlertDialog.Builder(requireContext())
                .setTitle("Wybierz urządzenie (Serwer)")
                .setItems(deviceNames) { _, which ->
                    val selectedDevice = devicesList[which]

                    bluetoothClient = BluetoothClient(requireContext(), bluetoothAdapter!!)
                    Toast.makeText(requireContext(), "Łączenie z ${selectedDevice.name}...", Toast.LENGTH_SHORT).show()

                    bluetoothClient?.connect(selectedDevice) { receivedMsg ->
                        receivedRunName = receivedMsg.data
                        receivedPoints = receivedMsg.points

                        lifecycleScope.launch {
                            if(vm.getRun().none { run -> run.name == receivedRunName }){
                                vm.addPrePoint(ArrayList(receivedPoints ?: emptyList()))
                                vm.saveRun(receivedRunName ?: "EMPTY LINE")
                            }
                            val runs = vm.getRun()
                            val runResult = vm.getResultRun()

                            for(run in runs){
                                if(run.name != receivedRunName){
                                    continue
                                }
                                for(result in runResult){
                                    if(result.idRun != run.id){
                                        continue
                                    }
                                    val selectedPoints = vm.getPoints(result.id)
                                    val prePoints: ArrayList<PrePoint> = arrayListOf()
                                    for(point in selectedPoints){
                                        val prePoint =
                                            PrePoint(point.latitude, point.longitude, point.name)
                                        prePoints.add(prePoint)
                                    }
                                    withContext(Dispatchers.IO) {
                                        bluetoothClient?.sendResult(result.name, prePoints)
                                    }
                                }
                            }
                        }

                        activity?.runOnUiThread {
                            Toast.makeText(
                                requireContext(),
                                "Połączono! Zapisano trasę: $receivedRunName (Liczba punktów: ${receivedPoints?.size})",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
                .setNegativeButton("Anuluj", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        bluetoothServer?.stop()
        bluetoothClient?.disconnect()
        _binding = null
    }
}