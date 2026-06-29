package com.example.journalapp.ui.screens.entry_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.journalapp.data.local.entity.JournalEntry
import com.example.journalapp.domain.repository.JournalRepository
import com.example.journalapp.util.AudioPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class EntryDetailViewModel @Inject constructor(
    private val repository: JournalRepository,
    private val audioPlayer: AudioPlayer,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val entryId: Long = checkNotNull(savedStateHandle["entryId"])

    private val _entry = MutableStateFlow<JournalEntry?>(null)
    val entry: StateFlow<JournalEntry?> = _entry.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState = _playbackState.asStateFlow()

    private var playbackJob: Job? = null

    init {
        loadEntry()
    }

    private fun loadEntry() {
        viewModelScope.launch {
            _entry.value = repository.getEntryById(entryId)
        }
    }

    fun deleteEntry(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _entry.value?.let {
                repository.deleteEntry(it)
                onDeleted()
            }
        }
    }

    fun togglePlayback() {
        val entry = _entry.value ?: return
        val path = entry.voiceFilePath ?: return
        val file = File(path)
        if (!file.exists()) return

        if (_playbackState.value.isPlaying) {
            audioPlayer.pause()
            _playbackState.update { it.copy(isPlaying = false) }
            stopPlaybackJob()
        } else {
            if (_playbackState.value.currentPosition > 0 && _playbackState.value.currentPosition < _playbackState.value.duration) {
                audioPlayer.resume()
            } else {
                audioPlayer.playFile(file)
            }
            _playbackState.update { it.copy(isPlaying = true, duration = audioPlayer.duration) }
            startPlaybackJob()
        }
    }

    fun seekTo(position: Float) {
        val pos = position.toInt()
        audioPlayer.seekTo(pos)
        _playbackState.update { it.copy(currentPosition = pos) }
    }

    private fun startPlaybackJob() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (audioPlayer.isPlaying || _playbackState.value.currentPosition < _playbackState.value.duration) {
                _playbackState.update { it.copy(
                    currentPosition = audioPlayer.currentPosition,
                    duration = audioPlayer.duration
                ) }
                if (!audioPlayer.isPlaying && _playbackState.value.currentPosition >= _playbackState.value.duration - 100) {
                    _playbackState.update { it.copy(isPlaying = false, currentPosition = 0) }
                    break
                }
                delay(100)
            }
        }
    }

    private fun stopPlaybackJob() {
        playbackJob?.cancel()
        playbackJob = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}

data class PlaybackState(
    val isPlaying: Boolean = false,
    val currentPosition: Int = 0,
    val duration: Int = 0
)
