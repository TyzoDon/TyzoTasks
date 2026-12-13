package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChecklistItem
import com.example.model.NoteKind
import com.example.model.NoteTone
import com.example.model.TaskNote
import com.example.model.TaskPriority
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TaskNoteRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeNotes(userId: String): Flow<List<TaskNote>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user does not match requested collection owner." }
    val path = "users/$uid/notes"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("notes")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            TaskNote::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun createNote(note: TaskNote): Result<String> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes"
    return try {
      val uid = requireUserId()
      val sanitized = sanitizeNoteForRules(note)
      val docRef = db.collection("users").document(uid).collection("notes").document()
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "title" to sanitized.title,
          "body" to sanitized.body,
          "kind" to sanitized.kind,
          "category" to sanitized.category,
          "priority" to sanitized.priority,
          "colorTone" to sanitized.colorTone,
          "pinned" to sanitized.pinned,
          "dailyTask" to sanitized.dailyTask,
          "completed" to sanitized.completed,
          "dueDateKey" to sanitized.dueDateKey,
          "checklist" to checklistToMaps(sanitized.checklist),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateNote(note: TaskNote): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/${note.id}"
    return try {
      val uid = requireUserId()
      require(note.id.isNotBlank()) { "Note ID must not be blank for update." }
      val sanitized = sanitizeNoteForRules(note)
      val docRef = db.collection("users").document(uid).collection("notes").document(note.id)
      docPath = docRef.path
      val updates =
        mapOf(
          "title" to sanitized.title,
          "body" to sanitized.body,
          "kind" to sanitized.kind,
          "category" to sanitized.category,
          "priority" to sanitized.priority,
          "colorTone" to sanitized.colorTone,
          "pinned" to sanitized.pinned,
          "dailyTask" to sanitized.dailyTask,
          "completed" to sanitized.completed,
          "dueDateKey" to sanitized.dueDateKey,
          "checklist" to checklistToMaps(sanitized.checklist),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun togglePin(noteId: String, pinned: Boolean): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
    return try {
      val uid = requireUserId()
      require(noteId.isNotBlank()) { "Note ID must not be blank." }
      val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "pinned" to pinned,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleCompleteAndChecklist(
    noteId: String,
    completed: Boolean,
    checklist: List<ChecklistItem>,
  ): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
    return try {
      val uid = requireUserId()
      require(noteId.isNotBlank()) { "Note ID must not be blank." }
      val sanitizedList = sanitizeChecklist(checklist)
      val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "completed" to completed,
          "checklist" to checklistToMaps(sanitizedList),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteNote(noteId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notes/$noteId"
    return try {
      val uid = requireUserId()
      require(noteId.isNotBlank()) { "Note ID must not be blank for delete." }
      val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  private fun sanitizeNoteForRules(note: TaskNote): TaskNote {
    val cleanTitle = note.title.trim().take(160)
    val cleanBody = note.body.trimEnd().take(5000)
    val cleanKind =
      enumValues<NoteKind>().firstOrNull { it.name == note.kind }?.name ?: NoteKind.CHECKLIST.name
    val cleanCategory = note.category.trim().ifBlank { "Daily" }.take(30)
    val cleanPriority =
      enumValues<TaskPriority>().firstOrNull { it.name == note.priority }?.name
        ?: TaskPriority.MEDIUM.name
    val cleanTone =
      enumValues<NoteTone>().firstOrNull { it.name == note.colorTone }?.name ?: NoteTone.DEFAULT.name
    val cleanDueDate = note.dueDateKey.trim().take(16)
    val cleanChecklist = sanitizeChecklist(note.checklist)
    return note.copy(
      title = cleanTitle,
      body = cleanBody,
      kind = cleanKind,
      category = cleanCategory,
      priority = cleanPriority,
      colorTone = cleanTone,
      dueDateKey = cleanDueDate,
      checklist = cleanChecklist,
    )
  }

  private fun sanitizeChecklist(items: List<ChecklistItem>): List<ChecklistItem> {
    return items.take(50).map { item ->
      ChecklistItem(
        id = item.id.ifBlank { UUID.randomUUID().toString() }.take(64),
        text = item.text.trim().take(300),
        completed = item.completed,
      )
    }
  }

  private fun checklistToMaps(items: List<ChecklistItem>): List<Map<String, Any>> {
    return items.map { item ->
      mapOf(
        "id" to item.id,
        "text" to item.text,
        "completed" to item.completed,
      )
    }
  }
}
