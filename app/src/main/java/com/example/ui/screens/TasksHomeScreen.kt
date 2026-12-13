package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.DefaultCategories
import com.example.model.NoteFilter
import com.example.model.NoteKind
import com.example.model.TaskNote
import com.example.model.ThemeMode
import com.example.ui.components.AppearanceSheet
import com.example.ui.components.NoteCard
import com.example.ui.components.NoteEditorSheet
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.viewmodel.TyzoTasksViewModel
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TasksHomeScreen(
  viewModel: TyzoTasksViewModel,
  userName: String?,
  userEmail: String?,
  themeMode: ThemeMode,
  isGridLayout: Boolean,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onToggleLightDark: () -> Unit,
  onToggleLayout: (Boolean) -> Unit,
  onSignOut: () -> Unit,
) {
  val notesState by viewModel.notesState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

  val isDark = LocalIsDarkTheme.current
  val snackbarHostState = remember { SnackbarHostState() }

  var isEditorOpen by rememberSaveable { mutableStateOf(false) }
  var editorInitialKind by rememberSaveable { mutableStateOf(NoteKind.CHECKLIST) }
  var editingNote by remember { mutableStateOf<TaskNote?>(null) }
  var isAppearanceOpen by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  fun openNewEditor(kind: NoteKind) {
    editingNote = null
    editorInitialKind = kind
    isEditorOpen = true
  }

  fun openExistingEditor(note: TaskNote) {
    editingNote = note
    editorInitialKind = note.noteKind()
    isEditorOpen = true
  }

  val formattedToday = remember {
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    bottomBar = {
      QuickCaptureDock(
        onNewChecklist = { openNewEditor(NoteKind.CHECKLIST) },
        onNewNote = { openNewEditor(NoteKind.NOTE) },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Header Bar
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 1040.dp)
            .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(21.dp),
              )
            }
          }
          Column {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = formattedToday,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          // 1-tap Light / Dark Mode Switch
          IconButton(
            onClick = onToggleLightDark,
            modifier = Modifier.size(48.dp).testTag("toggle_theme_button"),
          ) {
            Icon(
              imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          // List / Grid Layout Switch
          IconButton(
            onClick = { onToggleLayout(!isGridLayout) },
            modifier = Modifier.size(48.dp).testTag("toggle_layout_button"),
          ) {
            Icon(
              imageVector = if (isGridLayout) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
              contentDescription = if (isGridLayout) "Switch to list layout" else "Switch to grid layout",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          // Account & Appearance Sheet Trigger
          val initial =
            (userName?.firstOrNull() ?: userEmail?.firstOrNull() ?: 'T').uppercaseChar()
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .clickable { isAppearanceOpen = true }
                .testTag("appearance_menu_button"),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = CircleShape,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.size(34.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = initial.toString(),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }
      }

      // Main Content State
      when (val state = notesState) {
        UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }

        is UiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.widthIn(max = 420.dp),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "Unable to load your notes",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = state.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }

        is UiState.Success -> {
          val allNotes = state.data
          val filteredNotes =
            remember(allNotes, searchQuery, selectedFilter, selectedCategory) {
              filterNotes(allNotes, searchQuery, selectedFilter, selectedCategory)
            }

          val pinnedNotes = remember(filteredNotes) { filteredNotes.filter { it.pinned } }
          val regularNotes = remember(filteredNotes) { filteredNotes.filter { !it.pinned } }

          // Daily Focus Stats
          val todayNotes = remember(allNotes) { allNotes.filter { it.dailyTask } }
          val (todayDone, todayTotal) = remember(todayNotes) { computeTodayProgress(todayNotes) }

          BoxWithConstraints(
            modifier = Modifier.fillMaxSize().widthIn(max = 1040.dp)
          ) {
            val columnCount =
              when {
                !isGridLayout -> 1
                maxWidth >= 840.dp -> 3
                else -> 2
              }

            LazyVerticalStaggeredGrid(
              columns = StaggeredGridCells.Fixed(columnCount),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalItemSpacing = 12.dp,
              modifier = Modifier.fillMaxSize(),
            ) {
              // Daily Focus Progress Card
              item(span = StaggeredGridItemSpan.FullLine, key = "daily_progress") {
                DailyFocusBanner(
                  doneCount = todayDone,
                  totalCount = todayTotal,
                  activeTodayCards = todayNotes.count { !it.completed },
                  onClick = { viewModel.selectFilter(NoteFilter.TODAY) },
                )
              }

              // Search & Filter Strip
              item(span = StaggeredGridItemSpan.FullLine, key = "search_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    },
                    trailingIcon = {
                      if (searchQuery.isNotEmpty()) {
                        IconButton(
                          onClick = { viewModel.updateSearchQuery("") },
                          modifier = Modifier.size(48.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                          )
                        }
                      }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors =
                      OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                      ),
                    modifier = Modifier.fillMaxWidth().testTag("search_notes_input"),
                  )

                  // Primary Filters Row
                  Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    NoteFilter.entries.forEach { filter ->
                      val isSelected = selectedFilter == filter
                      FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectFilter(filter) },
                        label = { Text(filter.label) },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                          ),
                        modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                      )
                    }
                  }

                  // Category Filter Strip
                  Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    DefaultCategories.forEach { cat ->
                      val isSelected = selectedCategory == cat
                      FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectCategory(cat) },
                        label = {
                          Text(
                            text = cat,
                            style = MaterialTheme.typography.labelLarge,
                          )
                        },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                          ),
                      )
                    }
                  }
                }
              }

              // Empty State when no notes match
              if (filteredNotes.isEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine, key = "empty_state") {
                  EmptyWorkspaceState(
                    hasAnyNotes = allNotes.isNotEmpty(),
                    onCreateChecklist = { openNewEditor(NoteKind.CHECKLIST) },
                    onCreateNote = { openNewEditor(NoteKind.NOTE) },
                    onResetFilters = {
                      viewModel.updateSearchQuery("")
                      viewModel.selectFilter(NoteFilter.ALL)
                      if (selectedCategory != null) viewModel.selectCategory(selectedCategory)
                    },
                  )
                }
              } else {
                if (pinnedNotes.isNotEmpty()) {
                  item(span = StaggeredGridItemSpan.FullLine, key = "pinned_header") {
                    SectionLabel(title = stringResource(R.string.pinned_section))
                  }
                  items(items = pinnedNotes, key = { "pinned_${it.id}" }) { note ->
                    NoteCard(
                      note = note,
                      onClick = { openExistingEditor(note) },
                      onTogglePin = { viewModel.togglePin(note) },
                      onToggleComplete = { viewModel.toggleNoteComplete(note) },
                      onToggleChecklistItem = { itemId ->
                        viewModel.toggleChecklistItem(note, itemId)
                      },
                    )
                  }
                }

                if (regularNotes.isNotEmpty()) {
                  if (pinnedNotes.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine, key = "others_header") {
                      SectionLabel(title = stringResource(R.string.all_entries_section))
                    }
                  }
                  items(items = regularNotes, key = { "note_${it.id}" }) { note ->
                    NoteCard(
                      note = note,
                      onClick = { openExistingEditor(note) },
                      onTogglePin = { viewModel.togglePin(note) },
                      onToggleComplete = { viewModel.toggleNoteComplete(note) },
                      onToggleChecklistItem = { itemId ->
                        viewModel.toggleChecklistItem(note, itemId)
                      },
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (isEditorOpen) {
    NoteEditorSheet(
      existingNote = editingNote,
      initialKind = editorInitialKind,
      isSaving = isSaving,
      onDismiss = { isEditorOpen = false },
      onSave = { title, body, kind, category, priority, colorTone, pinned, dailyTask, completed, checklist ->
        viewModel.saveNote(
          existingNote = editingNote,
          title = title,
          body = body,
          kind = kind,
          category = category,
          priority = priority,
          colorTone = colorTone,
          pinned = pinned,
          dailyTask = dailyTask,
          completed = completed,
          checklist = checklist,
          onSaved = { isEditorOpen = false },
        )
      },
      onDelete =
        editingNote?.id?.takeIf { it.isNotBlank() }?.let { noteId ->
          {
            viewModel.deleteNote(noteId) { isEditorOpen = false }
          }
        },
    )
  }

  if (isAppearanceOpen) {
    AppearanceSheet(
      userName = userName,
      userEmail = userEmail,
      themeMode = themeMode,
      isGridLayout = isGridLayout,
      onSelectThemeMode = onSelectThemeMode,
      onSelectGridLayout = onToggleLayout,
      onSignOut = {
        isAppearanceOpen = false
        onSignOut()
      },
      onDismiss = { isAppearanceOpen = false },
    )
  }
}

@Composable
private fun DailyFocusBanner(
  doneCount: Int,
  totalCount: Int,
  activeTodayCards: Int,
  onClick: () -> Unit,
) {
  val progressTarget = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
  val animatedProgress by animateFloatAsState(
    targetValue = progressTarget,
    animationSpec = spring(),
    label = "today_progress",
  )

  val gradientBrush =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.surfaceContainerHigh,
        )
    )

  Surface(
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag("today_focus_banner"),
  ) {
    Column(
      modifier = Modifier.background(gradientBrush).padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(32.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Column {
            Text(
              text = stringResource(R.string.today_focus),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (totalCount == 0) "Mark a task or checklist for Today"
                else if (activeTodayCards == 0) "All daily tasks completed!"
                else "$activeTodayCards active today",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = if (totalCount == 0) "0/0" else "$doneCount/$totalCount",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        strokeCap = StrokeCap.Round,
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
      )
    }
  }
}

@Composable
private fun SectionLabel(title: String) {
  Text(
    text = title.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(top = 6.dp, start = 4.dp),
  )
}

@Composable
private fun EmptyWorkspaceState(
  hasAnyNotes: Boolean,
  onCreateChecklist: () -> Unit,
  onCreateNote: () -> Unit,
  onResetFilters: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_tasks),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 320.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(18.dp)),
      )

      Text(
        text =
          if (hasAnyNotes) stringResource(R.string.empty_filter_title)
          else stringResource(R.string.empty_state_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Text(
        text =
          if (hasAnyNotes) stringResource(R.string.empty_filter_body)
          else stringResource(R.string.empty_state_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      if (hasAnyNotes) {
        FilledTonalButton(
          onClick = onResetFilters,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp),
        ) {
          Text("Reset Filters")
        }
      } else {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(top = 4.dp),
        ) {
          Button(
            onClick = onCreateChecklist,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Checklist,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.new_checklist))
          }
          FilledTonalButton(
            onClick = onCreateNote,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Description,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.new_note))
          }
        }
      }
    }
  }
}

@Composable
private fun QuickCaptureDock(
  onNewChecklist: () -> Unit,
  onNewNote: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    tonalElevation = 4.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = onNewChecklist,
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier = Modifier.weight(1f).height(50.dp).testTag("create_checklist_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.new_checklist),
          style = MaterialTheme.typography.titleSmall,
        )
      }

      FilledTonalButton(
        onClick = onNewNote,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f).height(50.dp).testTag("create_note_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Description,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.new_note),
          style = MaterialTheme.typography.titleSmall,
        )
      }
    }
  }
}

private fun filterNotes(
  notes: List<TaskNote>,
  query: String,
  filter: NoteFilter,
  category: String?,
): List<TaskNote> {
  val trimmed = query.trim().lowercase(Locale.getDefault())
  return notes.filter { note ->
    val matchesFilter =
      when (filter) {
        NoteFilter.ALL -> true
        NoteFilter.TODAY -> note.dailyTask
        NoteFilter.CHECKLISTS -> note.noteKind() == NoteKind.CHECKLIST || note.checklist.isNotEmpty()
        NoteFilter.NOTES -> note.noteKind() == NoteKind.NOTE && note.checklist.isEmpty()
        NoteFilter.DONE -> note.completed
      }

    val matchesCategory = category == null || note.category.equals(category, ignoreCase = true)

    val matchesQuery =
      trimmed.isEmpty() ||
        note.title.lowercase(Locale.getDefault()).contains(trimmed) ||
        note.body.lowercase(Locale.getDefault()).contains(trimmed) ||
        note.category.lowercase(Locale.getDefault()).contains(trimmed) ||
        note.checklist.any { it.text.lowercase(Locale.getDefault()).contains(trimmed) }

    matchesFilter && matchesCategory && matchesQuery
  }
}

private fun computeTodayProgress(todayNotes: List<TaskNote>): Pair<Int, Int> {
  if (todayNotes.isEmpty()) return 0 to 0
  var done = 0
  var total = 0
  todayNotes.forEach { note ->
    if (note.checklist.isNotEmpty()) {
      total += note.checklist.size
      done += note.checklist.count { it.completed }
    } else {
      total += 1
      if (note.completed) done += 1
    }
  }
  return done to total
}
