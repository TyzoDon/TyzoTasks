package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class NoteKind(val label: String) {
  CHECKLIST("Checklist"),
  NOTE("Note"),
}

enum class TaskPriority(val label: String) {
  LOW("Low"),
  MEDIUM("Medium"),
  HIGH("High"),
}

enum class NoteTone(val label: String) {
  DEFAULT("Default"),
  COBALT("Cobalt"),
  AMBER("Amber"),
  SAGE("Sage"),
  ROSE("Rose"),
  LAVENDER("Lavender"),
}

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

enum class NoteFilter(val label: String) {
  ALL("All"),
  TODAY("Today"),
  CHECKLISTS("Checklists"),
  NOTES("Notes"),
  DONE("Done"),
}

@Keep
@IgnoreExtraProperties
data class ChecklistItem(
  val id: String = "",
  val text: String = "",
  val completed: Boolean = false,
)

@Keep
@IgnoreExtraProperties
data class TaskNote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val body: String = "",
  val kind: String = NoteKind.CHECKLIST.name,
  val category: String = "Daily",
  val priority: String = TaskPriority.MEDIUM.name,
  val colorTone: String = NoteTone.DEFAULT.name,
  val pinned: Boolean = false,
  val dailyTask: Boolean = true,
  val completed: Boolean = false,
  val dueDateKey: String = "",
  val checklist: List<ChecklistItem> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun noteKind(): NoteKind =
    enumValues<NoteKind>().firstOrNull { it.name == kind } ?: NoteKind.CHECKLIST

  fun taskPriority(): TaskPriority =
    enumValues<TaskPriority>().firstOrNull { it.name == priority } ?: TaskPriority.MEDIUM

  fun noteTone(): NoteTone =
    enumValues<NoteTone>().firstOrNull { it.name == colorTone } ?: NoteTone.DEFAULT

  fun checklistProgress(): Pair<Int, Int> {
    if (checklist.isEmpty()) return 0 to 0
    val done = checklist.count { it.completed }
    return done to checklist.size
  }
}

val DefaultCategories = listOf("Daily", "Work", "Personal", "Errands", "Ideas")
