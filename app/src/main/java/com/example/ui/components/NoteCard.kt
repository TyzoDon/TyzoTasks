package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChecklistItem
import com.example.model.TaskNote
import com.example.model.TaskPriority
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.noteToneStyle
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NoteCard(
  note: TaskNote,
  onClick: () -> Unit,
  onTogglePin: () -> Unit,
  onToggleComplete: () -> Unit,
  onToggleChecklistItem: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = LocalIsDarkTheme.current
  val toneStyle = noteToneStyle(note.noteTone(), isDark)
  val containerColor by animateColorAsState(
    targetValue = toneStyle.container,
    label = "note_card_container",
  )

  val (doneCount, totalCount) = note.checklistProgress()
  val priority = note.taskPriority()

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = containerColor,
    border = BorderStroke(1.dp, toneStyle.border),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .alpha(if (note.completed) 0.72f else 1f)
        .testTag("note_card_${note.id}"),
  ) {
    Column(
      modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)
    ) {
      // Top row: completion circle (for daily task / standalone) + badges + pin button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Complete toggle button (48dp touch target)
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable(onClick = onToggleComplete)
              .testTag("note_complete_${note.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.size(22.dp)
                .clip(CircleShape)
                .background(
                  if (note.completed) MaterialTheme.colorScheme.tertiary
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ),
            contentAlignment = Alignment.Center,
          ) {
            if (note.completed) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Mark incomplete",
                tint = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.size(14.dp),
              )
            } else {
              Box(
                modifier =
                  Modifier.size(16.dp)
                    .clip(CircleShape)
                    .background(containerColor)
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
          if (note.title.isNotBlank()) {
            Text(
              text = note.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              textDecoration = if (note.completed) TextDecoration.LineThrough else null,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          } else {
            Text(
              text = note.category,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        IconButton(
          onClick = onTogglePin,
          modifier = Modifier.size(48.dp).testTag("note_pin_${note.id}"),
        ) {
          Icon(
            imageVector = if (note.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
            contentDescription = if (note.pinned) "Unpin note" else "Pin note",
            tint =
              if (note.pinned) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Note Body Preview
      if (note.body.isNotBlank()) {
        Text(
          text = note.body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = if (note.checklist.isEmpty()) 5 else 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(start = 12.dp, end = 8.dp, bottom = 8.dp),
        )
      }

      // Interactive Checklist Preview
      if (note.checklist.isNotEmpty()) {
        val visibleItems = note.checklist.take(5)
        Column(
          modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          visibleItems.forEach { item ->
            ChecklistCardRow(
              item = item,
              onToggle = { onToggleChecklistItem(item.id) },
            )
          }
          if (note.checklist.size > visibleItems.size) {
            Text(
              text = "+${note.checklist.size - visibleItems.size} more items",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Metadata Footer
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (note.dailyTask) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WbSunny,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(11.dp),
                )
                Text(
                  text = "Today",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = note.category,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }

          if (priority == TaskPriority.HIGH && !note.completed) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "HIGH",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
              )
            }
          }
        }

        if (totalCount > 0) {
          Text(
            text = "$doneCount/$totalCount",
            style = MaterialTheme.typography.labelMedium,
            color =
              if (doneCount == totalCount) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          val ts = note.updatedAt ?: note.createdAt ?: Timestamp.now()
          Text(
            text = formatRelativeShort(ts),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ChecklistCardRow(
  item: ChecklistItem,
  onToggle: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onToggle)
        .padding(horizontal = 6.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector =
        if (item.completed) Icons.Rounded.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
      contentDescription = if (item.completed) "Uncheck ${item.text}" else "Check ${item.text}",
      tint =
        if (item.completed) MaterialTheme.colorScheme.tertiary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = item.text,
      style = MaterialTheme.typography.bodyMedium,
      color =
        if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
        else MaterialTheme.colorScheme.onSurface,
      textDecoration = if (item.completed) TextDecoration.LineThrough else null,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun formatRelativeShort(timestamp: Timestamp): String {
  val formatter = SimpleDateFormat("MMM d", Locale.getDefault())
  return formatter.format(timestamp.toDate())
}
