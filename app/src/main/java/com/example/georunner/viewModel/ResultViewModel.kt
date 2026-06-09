package com.example.georunner.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.georunner.database.RunData
import android.location.Location

class ResultViewModel(application: Application)
    : AndroidViewModel(application) {

    var runRegistered = RunData(id = -1, name = "Brak aktywności")

    var runResultRegistered = RunData(id = -1, name = "Brak aktywności");

    fun register(run: RunData, runResult: RunData){
        runRegistered = run
        runResultRegistered = runResult
    }
    fun getRun(): RunData{
        return runRegistered
    }
    fun getResultRun(): RunData{
        return runResultRegistered
    }

    fun arePointsClose(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Boolean {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0] < 15f
    }


}
