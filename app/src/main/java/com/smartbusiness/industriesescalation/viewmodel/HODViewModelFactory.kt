package com.smartbusiness.industriesescalation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartbusiness.industriesescalation.data.AppDatabase

class HODViewModelFactory(
    private val db: AppDatabase,
    private val hodId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HODViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HODViewModel(db, hodId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
