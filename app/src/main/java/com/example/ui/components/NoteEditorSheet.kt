package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChecklistItem
import com.example.model.DefaultCategories
import com.example.model.NoteKind
import com.example.model.NoteTone
import com.example.model.TaskNote
import com.example.model.TaskPriority
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteToneStyle
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorSheet(
  existingNote: TaskNote?,
  initialKind: NoteKind,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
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
  ) -> Unit,
  onDelete: ((String) -> Unit)?,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isDark = LocalIsDarkTheme.current

  var title by remember(existingNote) { mutableStateOf(existingNote?.title ?: "") }
  var body by remember(existingNote) { mutableStateOf(existingNote?.body ?: "") }
  var kind by remember(existingNote, initialKind) {
    mutableStateOf(existingNote?.noteKind() ?: initialKind)
  }
  var category by remember(existingNote) { mutableStateOf(existingNote?.category ?: "Daily") }
  var priority by remember(existingNote) {
    mutableStateOf(existingNote?.taskPriority() ?: TaskPriority.MEDIUM)
  }
  var colorTone by remember(existingNote) {
    mutableStateOf(existingNote?.noteTone() ?: NoteTone.DEFAULT)
  }
  var pinned by remember(existingNote) { mutableStateOf(existingNote?.pinned ?: false) }
  var dailyTask by remember(existingNote) { mutableStateOf(existingNote?.dailyTask ?: true) }
  var completed by remember(existingNote) { mutableStateOf(existingNote?.completed ?: false) }

  val checklistItems = remember(existingNote) {
    mutableStateListOf<ChecklistItem>().apply {
      existingNote?.checklist?.let { addAll(it) }
    }
  }
  var newItemText by remember { mutableStateOf("") }

  fun addNewChecklistItem() {
    val trimmed = newItemText.trim()
    if (trimmed.isNotBlank() && checklistItems.size < 50) {
      checklistItems.add(
        ChecklistItem(
          id = UUID.randomUUID().toString(),
          text = trimmed.take(300),
          completed = false,
        )
      )
      newItemText = ""
    }
  }

  val toneStyle = noteToneStyle(colorTone, isDark)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = toneStyle.container,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
    ) {
      // Top Action Toolbar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.size(48.dp).testTag("editor_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close editor",
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { pinned = !pinned },
            modifier = Modifier.size(48.dp).testTag("editor_pin_button"),
          ) {
            Icon(
              imageVector = if (pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
              contentDescription = if (pinned) "Unpin" else "Pin",
              tint =
                if (pinned) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (existingNote != null && existingNote.id.isNotBlank() && onDelete != null) {
            IconButton(
              onClick = { onDelete(existingNote.id) },
              modifier = Modifier.size(48.dp).testTag("delete_note_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }

          Spacer(modifier = Modifier.width(4.dp))

          Button(
            onClick = {
              if (newItemText.isNotBlank()) {
                addNewChecklistItem()
              }
              onSave(
                title,
                body,
                kind,
                category,
                priority,
                colorTone,
                pinned,
                dailyTask,
                completed,
                checklistItems.toList(),
              )
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(44.dp).testTag("save_note_button"),
          ) {
            if (isSaving) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
              )
            } else {
              Text(text = stringResource(R.string.save))
            }
          }
        }
      }

      HorizontalDivider(color = toneStyle.border)

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Kind Switcher (Checklist vs Note)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          NoteKind.entries.forEachIndexed { index, entry ->
            SegmentedButton(
              selected = kind == entry,
              onClick = { kind = entry },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = NoteKind.entries.size),
              icon = {
                Icon(
                  imageVector =
                    if (entry == NoteKind.CHECKLIST) Icons.Rounded.Checklist
                    else Icons.Rounded.Description,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
            ) {
              Text(entry.label)
            }
          }
        }

        // Title Input
        OutlinedTextField(
          value = title,
          onValueChange = { if (it.length <= 160) title = it },
          placeholder = {
            Text(
              text = if (kind == NoteKind.CHECKLIST) "Checklist or daily task title" else "Note title",
              style = MaterialTheme.typography.titleLarge,
            )
          },
          textStyle = MaterialTheme.typography.titleLarge,
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Sentences,
              imeAction = ImeAction.Next,
            ),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = toneStyle.border,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("editor_title_input"),
        )

        // Body / Notes Area
        OutlinedTextField(
          value = body,
          onValueChange = { if (it.length <= 5000) body = it },
          placeholder = {
            Text(
              text =
                if (kind == NoteKind.NOTE) "Write your thoughts, meeting notes, or daily plan…"
                else "Optional details or context…",
            )
          },
          textStyle = MaterialTheme.typography.bodyLarge,
          minLines = if (kind == NoteKind.NOTE) 5 else 2,
          maxLines = 10,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = toneStyle.border,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("editor_body_input"),
        )

        // Checklist Section (always visible in CHECKLIST mode, or expandable in NOTE mode)
        if (kind == NoteKind.CHECKLIST || checklistItems.isNotEmpty()) {
          Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.45f else 0.72f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, toneStyle.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Checklist Items",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${checklistItems.count { it.completed }}/${checklistItems.size}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              checklistItems.forEachIndexed { index, item ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  IconButton(
                    onClick = {
                      checklistItems[index] = item.copy(completed = !item.completed)
                    },
                    modifier = Modifier.size(48.dp),
                  ) {
                    Icon(
                      imageVector =
                        if (item.completed) Icons.Rounded.CheckBox
                        else Icons.Outlined.CheckBoxOutlineBlank,
                      contentDescription = "Toggle item",
                      tint =
                        if (item.completed) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  BasicTextField(
                    value = item.text,
                    onValueChange = { next ->
                      if (next.length <= 300) {
                        checklistItems[index] = item.copy(text = next)
                      }
                    },
                    textStyle =
                      MaterialTheme.typography.bodyLarge.copy(
                        color =
                          if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant
                          else MaterialTheme.colorScheme.onSurface,
                        textDecoration =
                          if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                      ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                  )

                  IconButton(
                    onClick = { checklistItems.removeAt(index) },
                    modifier = Modifier.size(48.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = "Remove checklist item",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }

              // Add new checklist item row
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                OutlinedTextField(
                  value = newItemText,
                  onValueChange = { if (it.length <= 300) newItemText = it },
                  placeholder = { Text("Add checklist item…") },
                  singleLine = true,
                  keyboardOptions =
                    KeyboardOptions(
                      capitalization = KeyboardCapitalization.Sentences,
                      imeAction = ImeAction.Done,
                    ),
                  keyboardActions = KeyboardActions(onDone = { addNewChecklistItem() }),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).testTag("new_checklist_item_input"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                  onClick = { addNewChecklistItem() },
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.primaryContainer)
                      .testTag("add_checklist_item_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add checklist item",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
          }
        } else {
          TextButton(
            onClick = { kind = NoteKind.CHECKLIST },
            modifier = Modifier.align(Alignment.Start),
          ) {
            Icon(
              imageVector = Icons.Rounded.Checklist,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add checklist items")
          }
        }

        // Daily Focus & Completed toggles
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.45f else 0.72f),
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, toneStyle.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WbSunny,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text("Daily Focus (Today)", style = MaterialTheme.typography.titleSmall)
                  Text(
                    "Pin into Today's daily progress",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = dailyTask,
                onCheckedChange = { dailyTask = it },
                modifier = Modifier.testTag("editor_daily_switch"),
              )
            }

            if (existingNote != null) {
              HorizontalDivider(
                color = toneStyle.border,
                modifier = Modifier.padding(vertical = 8.dp),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Marked Completed", style = MaterialTheme.typography.titleSmall)
                Switch(
                  checked = completed,
                  onCheckedChange = { completed = it },
                  modifier = Modifier.testTag("editor_completed_switch"),
                )
              }
            }
          }
        }

        // Category Selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Category",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            DefaultCategories.forEach { cat ->
              FilterChip(
                selected = category == cat,
                onClick = { category = cat },
                label = { Text(cat) },
              )
            }
          }
        }

        // Priority Selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Priority",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskPriority.entries.forEach { level ->
              FilterChip(
                selected = priority == level,
                onClick = { priority = level },
                label = { Text(level.label) },
              )
            }
          }
        }

        // Adaptive Note Color Tone Picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Card Tone",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            NoteTone.entries.forEach { tone ->
              val swatchStyle = noteToneStyle(tone, isDark)
              val selected = colorTone == tone
              Box(
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .clickable { colorTone = tone }
                    .testTag("tone_${tone.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.size(34.dp)
                      .clip(CircleShape)
                      .background(swatchStyle.container)
                      .border(
                        width = if (selected) 2.5.dp else 1.5.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else swatchStyle.border,
                        shape = CircleShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "${tone.label} selected",
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}
