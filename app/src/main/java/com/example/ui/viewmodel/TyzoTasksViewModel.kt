package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TaskNoteRepository
import com.example.model.ChecklistItem
import com.example.model.NoteFilter
import com.example.model.NoteKind
import com.example.model.NoteTone
import com.example.model.TaskNote
import com.example.model.TaskPriority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

class TyzoTasksViewModel(
  private val repository: TaskNoteRepository,
  private val currentUserId: String,
) : ViewModel() {

  val notesState: StateFlow<UiState<List<TaskNote>>> =
    repository
      .observeNotes(currentUserId)
      .map<List<TaskNote>, UiState<List<TaskNote>>> { notes ->
        val sorted =
          notes.sortedWith(
            compareByDescending<TaskNote> { it.pinned }
              .thenBy { it.completed }
              .thenByDescending { (it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)).seconds }
              .thenByDescending { (it.updatedAt ?: it.createdAt ?: Timestamp(0, 0)).nanoseconds }
          )
        UiState.Success(sorted)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing notes", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load notes and tasks"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedFilter = MutableStateFlow(NoteFilter.ALL)
  val selectedFilter: StateFlow<NoteFilter> = _selectedFilter.asStateFlow()

  private val _selectedCategory = MutableStateFlow<String?>(null)
  val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectFilter(filter: NoteFilter) {
    _selectedFilter.value = filter
  }

  fun selectCategory(category: String?) {
    _selectedCategory.value = if (_selectedCategory.value == category) null else category
  }

  fun todayDateKey(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return formatter.format(Date())
  }

  fun saveNote(
    existingNote: TaskNote?,
    title: String,
    body: String,
    kind: NoteKind,
    category: String,
    priority: TaskPriority,
    colorTone: NoteTone,
    pinned: Boolean,
    dailyTask: Boolean,
    completed: Boolean,
    checklist: List<ChecklistItem>,
    onSaved: () -> Unit,
  ) {
    val cleanChecklist = checklist.filter { it.text.isNotBlank() }
    val trimmedTitle = title.trim()
    val trimmedBody = body.trimEnd()
    if (trimmedTitle.isBlank() && trimmedBody.isBlank() && cleanChecklist.isEmpty()) {
      _messages.tryEmit("Add a title, note, or checklist item first.")
      return
    }

    val effectiveCompleted =
      if (kind == NoteKind.CHECKLIST && cleanChecklist.isNotEmpty()) {
        cleanChecklist.all { it.completed }
      } else {
        completed
      }

    val dueKey =
      when {
        dailyTask && (existingNote?.dueDateKey.isNullOrBlank()) -> todayDateKey()
        dailyTask -> existingNote?.dueDateKey ?: todayDateKey()
        else -> ""
      }

    viewModelScope.launch {
      _isSaving.value = true
      val draft =
        TaskNote(
          id = existingNote?.id ?: "",
          userId = currentUserId,
          title = trimmedTitle,
          body = trimmedBody,
          kind = kind.name,
          category = category.ifBlank { "Daily" },
          priority = priority.name,
          colorTone = colorTone.name,
          pinned = pinned,
          dailyTask = dailyTask,
          completed = effectiveCompleted,
          dueDateKey = dueKey,
          checklist = cleanChecklist,
          createdAt = existingNote?.createdAt,
          updatedAt = existingNote?.updatedAt,
        )

      val result =
        if (existingNote == null || existingNote.id.isBlank()) {
          repository.createNote(draft).map { }
        } else {
          repository.updateNote(draft)
        }

      _isSaving.value = false
      result
        .onSuccess { onSaved() }
        .onFailure { err ->
          _messages.tryEmit(err.localizedMessage ?: "Couldn't save changes. Please try again.")
        }
    }
  }

  fun togglePin(note: TaskNote) {
    if (note.id.isBlank()) return
    viewModelScope.launch {
      repository.togglePin(note.id, !note.pinned).onFailure { err ->
        _messages.tryEmit(err.localizedMessage ?: "Couldn't update pin state.")
      }
    }
  }

  fun toggleNoteComplete(note: TaskNote) {
    if (note.id.isBlank()) return
    val nextCompleted = !note.completed
    val updatedChecklist =
      if (note.checklist.isNotEmpty()) {
        note.checklist.map { it.copy(completed = nextCompleted) }
      } else {
        note.checklist
      }
    viewModelScope.launch {
      repository
        .toggleCompleteAndChecklist(note.id, nextCompleted, updatedChecklist)
        .onFailure { err ->
          _messages.tryEmit(err.localizedMessage ?: "Couldn't update task status.")
        }
    }
  }

  fun toggleChecklistItem(note: TaskNote, itemId: String) {
    if (note.id.isBlank()) return
    val updatedChecklist =
      note.checklist.map { item ->
        if (item.id == itemId) item.copy(completed = !item.completed) else item
      }
    val allDone = updatedChecklist.isNotEmpty() && updatedChecklist.all { it.completed }
    viewModelScope.launch {
      repository
        .toggleCompleteAndChecklist(note.id, allDone, updatedChecklist)
        .onFailure { err ->
          _messages.tryEmit(err.localizedMessage ?: "Couldn't update checklist item.")
        }
    }
  }

  fun deleteNote(noteId: String, onDeleted: () -> Unit = {}) {
    if (noteId.isBlank()) return
    viewModelScope.launch {
      repository
        .deleteNote(noteId)
        .onSuccess {
          onDeleted()
          _messages.tryEmit("Entry deleted")
        }
        .onFailure { err ->
          _messages.tryEmit(err.localizedMessage ?: "Couldn't delete entry.")
        }
    }
  }

  private companion object {
    const val TAG = "TyzoTasksVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
