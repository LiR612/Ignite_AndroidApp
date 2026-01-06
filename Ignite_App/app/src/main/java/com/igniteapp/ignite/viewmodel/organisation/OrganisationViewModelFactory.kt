package com.igniteapp.ignite.viewmodel.organisation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.igniteapp.ignite.state.AppState

class OrganisationViewModelFactory(
    private val appState: AppState
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrganisationViewModel::class.java)) {
            return OrganisationViewModel(appState) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}