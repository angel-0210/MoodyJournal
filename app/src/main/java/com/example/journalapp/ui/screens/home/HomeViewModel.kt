package com.example.journalapp.ui.screens.home

import androidx.lifecycle.ViewModel
import com.example.journalapp.domain.repository.JournalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: JournalRepository
) : ViewModel() {
    val entries = repository.getAllEntries()
}
