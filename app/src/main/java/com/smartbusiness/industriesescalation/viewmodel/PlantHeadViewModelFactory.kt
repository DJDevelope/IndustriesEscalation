package com.smartbusiness.industriesescalation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartbusiness.industriesescalation.data.AppDatabase

class PlantHeadViewModelFactory(
    private val db: AppDatabase,
    private val plantHeadId: String,
    private val currentUserFullName: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlantHeadViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlantHeadViewModel(db, plantHeadId, currentUserFullName) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
