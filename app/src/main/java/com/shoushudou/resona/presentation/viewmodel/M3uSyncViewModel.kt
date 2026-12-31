package com.shoushudou.resona.presentation.viewmodel

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import com.shoushudou.resona.R
import com.shoushudou.resona.data.playlist.M3uConflictChoice
import com.shoushudou.resona.data.playlist.M3uSyncConflict
import com.shoushudou.resona.data.playlist.M3uSyncRepository
import com.shoushudou.resona.data.playlist.M3uSyncState
import com.shoushudou.resona.di.AppScope
import com.shoushudou.resona.utils.UserText
import com.shoushudou.resona.utils.userText
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Everything here runs in the app's scope: a sync that stopped halfway when the user left Settings
 * would import the same files again next time, and turning it off waits for a running sync.
 */
@HiltViewModel
class M3uSyncViewModel @Inject constructor(
    private val repository: M3uSyncRepository,
    @AppScope private val appScope: CoroutineScope,
) : ViewModel() {
    val state: StateFlow<M3uSyncState> = repository.state

    private val _messages = MutableSharedFlow<UserText>(extraBufferCapacity = 1)
    val messages: SharedFlow<UserText> = _messages

    fun selectFolder(uri: Uri) {
        appScope.launch {
            runCatching { repository.configure(uri) }
                .onFailure { error ->
                    report(error, R.string.m3u_folder_error)
                }
        }
    }

    fun syncNow() {
        appScope.launch {
            runCatching { repository.syncNow() }
                .onFailure { error ->
                    report(error, R.string.m3u_sync_error)
                }
        }
    }

    fun resolve(conflict: M3uSyncConflict, choice: M3uConflictChoice) {
        appScope.launch {
            runCatching { repository.resolve(conflict, choice) }
                .onFailure { error ->
                    report(error, R.string.m3u_sync_error)
                }
        }
    }

    fun disable() {
        appScope.launch {
            runCatching { repository.disable() }
                .onFailure { error ->
                    report(error, R.string.m3u_disable_error)
                }
        }
    }

    private suspend fun report(error: Throwable, @StringRes message: Int) {
        if (error is CancellationException) throw error
        Timber.w(error, "Playlist folder sync failed")
        _messages.emit(userText(message))
    }
}
