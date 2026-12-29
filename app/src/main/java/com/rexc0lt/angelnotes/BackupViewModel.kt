package com.rexc0lt.angelnotes

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rexc0lt.angelnotes.data.BackupStore
import com.rexc0lt.angelnotes.data.NotesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BackupUiState(
    val isRunning: Boolean = false,
    val message: String? = null,
    val errorMessage: String? = null,
)

class BackupViewModel(
    private val notesRepository: NotesRepository,
    private val backupStore: BackupStore,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = mutableUiState.asStateFlow()

    fun exportLibrary(uri: Uri) {
        runBackupOperation {
            val notes = notesRepository.observeNotes().first()
            backupStore.exportLibrary(notes, uri)
            "EXPORTED ${notes.size} RECORDS // バックアップ完了"
        }
    }

    fun importLibrary(uri: Uri) {
        runBackupOperation {
            val count = backupStore.importLibrary(uri) { notes ->
                notesRepository.replaceAll(notes)
            }
            "RESTORED $count RECORDS // 復元完了"
        }
    }

    fun clearMessages() {
        mutableUiState.update { it.copy(message = null, errorMessage = null) }
    }

    private fun runBackupOperation(operation: suspend () -> String) {
        if (mutableUiState.value.isRunning) return
        viewModelScope.launch {
            mutableUiState.update {
                it.copy(isRunning = true, message = null, errorMessage = null)
            }
            try {
                val message = operation()
                mutableUiState.update { it.copy(isRunning = false, message = message) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                mutableUiState.update {
                    it.copy(
                        isRunning = false,
                        errorMessage = exception.localizedMessage ?: "BACKUP OPERATION FAILED // 操作失敗",
                    )
                }
            }
        }
    }
}

class BackupViewModelFactory(
    private val notesRepository: NotesRepository,
    private val backupStore: BackupStore,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(BackupViewModel::class.java))
        @Suppress("UNCHECKED_CAST")
        return BackupViewModel(notesRepository, backupStore) as T
    }
}
