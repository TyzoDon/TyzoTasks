package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSheet(
  userName: String?,
  userEmail: String?,
  themeMode: ThemeMode,
  isGridLayout: Boolean,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectGridLayout: (Boolean) -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Text(
        text = stringResource(R.string.appearance_and_account),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Account Card
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val initial =
            (userName?.firstOrNull() ?: userEmail?.firstOrNull() ?: 'T').uppercaseChar()
          Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = CircleShape,
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = initial.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = userName?.takeIf { it.isNotBlank() } ?: "Tyzo Account",
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (!userEmail.isNullOrBlank()) {
              Text(
                text = userEmail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Theme Mode Selector with visual Light/Dark preview tiles
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.theme_mode_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThemePreviewTile(
            label = "Light",
            icon = Icons.Rounded.LightMode,
            previewBg = Color(0xFFF8F6F1),
            previewCard = Color(0xFFFFFFFF),
            previewInk = Color(0xFF223B8F),
            selected = themeMode == ThemeMode.LIGHT,
            onClick = { onSelectThemeMode(ThemeMode.LIGHT) },
            modifier = Modifier.weight(1f).testTag("theme_option_light"),
          )
          ThemePreviewTile(
            label = "Dark",
            icon = Icons.Rounded.DarkMode,
            previewBg = Color(0xFF0E1117),
            previewCard = Color(0xFF181E29),
            previewInk = Color(0xFF8CA4FF),
            selected = themeMode == ThemeMode.DARK,
            onClick = { onSelectThemeMode(ThemeMode.DARK) },
            modifier = Modifier.weight(1f).testTag("theme_option_dark"),
          )
          ThemePreviewTile(
            label = "System",
            icon = Icons.Rounded.BrightnessAuto,
            previewBg = MaterialTheme.colorScheme.surfaceContainer,
            previewCard = MaterialTheme.colorScheme.surface,
            previewInk = MaterialTheme.colorScheme.primary,
            selected = themeMode == ThemeMode.SYSTEM,
            onClick = { onSelectThemeMode(ThemeMode.SYSTEM) },
            modifier = Modifier.weight(1f).testTag("theme_option_system"),
          )
        }
      }

      // Card Layout Toggle
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.layout_mode_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = !isGridLayout,
            onClick = { onSelectGridLayout(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            icon = {
              Icon(
                imageVector = Icons.Rounded.ViewAgenda,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
          ) {
            Text("List View")
          }
          SegmentedButton(
            selected = isGridLayout,
            onClick = { onSelectGridLayout(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            icon = {
              Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
          ) {
            Text("Grid View")
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      OutlinedButton(
        onClick = onSignOut,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.sign_out))
      }
    }
  }
}

@Composable
private fun ThemePreviewTile(
  label: String,
  icon: ImageVector,
  previewBg: Color,
  previewCard: Color,
  previewInk: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = previewBg,
    border =
      BorderStroke(
        width = if (selected) 2.5.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = previewInk,
          modifier = Modifier.size(16.dp),
        )
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "$label selected",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(previewCard)
            .padding(horizontal = 6.dp, vertical = 6.dp)
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth(0.65f)
              .height(4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(previewInk.copy(alpha = 0.7f))
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = previewInk,
      )
    }
  }
}
