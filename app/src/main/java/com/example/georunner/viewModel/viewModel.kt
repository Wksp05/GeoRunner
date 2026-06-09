package com.example.georunner.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.georunner.database.AppDatabase
import com.example.georunner.database.Point
import com.example.georunner.database.PointDao
import com.example.georunner.database.PrePoint
import com.example.georunner.database.RunData
import com.example.georunner.database.RunDataDao
import kotlinx.coroutines.launch
import org.osmdroid.views.overlay.Marker

class viewModel(application: Application)
    : AndroidViewModel(application) {

    private val pointRepository: PointDao = AppDatabase
        .getDatabase(application)
        .PointDao()

    private val runRepository: RunDataDao = AppDatabase
        .getDatabase(application)
        .RunDataDao()


    fun addPointDb(latitude: Double, longitude: Double, name: String, runId: Int) {
        viewModelScope.launch {
            pointRepository.insert(Point(latitude = latitude, longitude = longitude, name=name, runId = runId))
        }
    }
    suspend fun addRun(name: String): Int {
        val runData = RunData(name = name, result = false)
        val id = runRepository.insert(runData).toInt()
        return id
    }
    suspend fun addRunResult(name: String, runId: Int): Int{
        val runData = RunData(name=name, result = true,  idRun = runId)
        lastRun = runData.id;
        val id = runRepository.insert(runData).toInt()
        return id
    }
    suspend fun getPoints(): List<Point>{
        return pointRepository.getAll()
    }

    suspend fun getPoints(id: Int): List<Point>{
        return pointRepository.getAll().filter{ point -> point.runId == id  }
    }
    suspend fun getRun(): List<RunData> {
        return runRepository.getAll().filter{ runData -> !runData.result}
    }
    suspend fun getResultRun(): List<RunData>{
        return runRepository.getAll().filter{ runData -> runData.result}
    }

    private var listPoints: ArrayList<PrePoint> = arrayListOf()
    private var pointCounter: Int = 0
    var lastRun: Int = -1

    fun addPoint(marker: Marker?){
        marker?.let {
            val point = PrePoint(it.position.latitude, it.position.longitude, marker.title)
            listPoints.add(point)
        }
    }

    fun removePoint(id: String){
        listPoints = listPoints.filter { point ->  id != point.name }.toCollection(ArrayList())
    }

    fun getCounter(): Int{
       return pointCounter
    }
    fun updateCounter(){
        pointCounter++
    }

    fun addPrePoint(listOfPrepoints: ArrayList<PrePoint>){
        listPoints = listOfPrepoints
    }

    fun saveRun(name: String) {
        viewModelScope.launch {
            val runId = addRun(name)
            for (points in listPoints) {
                addPointDb(
                    points.latitude,
                    points.longitude,
                    points.name,
                    runId = runId
                )
            }
            listPoints.clear()
            pointCounter = 0
        }
    }

    suspend fun saveResult(name: String, runId: Int): Int{
        val runResultId = addRunResult(name, runId)
        for (points in listPoints) {
            addPointDb(
                points.latitude,
                points.longitude,
                points.name,
                runId = runResultId
            )
        }
        listPoints.clear()
        return runResultId
    }
    private val _selectedRun = MutableLiveData<RunData>()
    val selectedRun: LiveData<RunData> = _selectedRun

    fun selectRun(run: RunData) {
        _selectedRun.value = run
    }

}