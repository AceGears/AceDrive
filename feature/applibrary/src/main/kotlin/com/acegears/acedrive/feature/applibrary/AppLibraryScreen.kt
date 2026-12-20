package com.acegears.acedrive.feature.applibrary

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acegears.acedrive.core.designsystem.component.AppIcon
import com.acegears.acedrive.core.designsystem.component.launchPackage
import com.acegears.acedrive.core.designsystem.theme.Ace
import com.acegears.acedrive.core.domain.apps.AppCategory
import com.acegears.acedrive.core.domain.apps.IntegrationLevel
import com.acegears.acedrive.core.domain.safety.SafetyPolicy
import kotlinx.coroutines.delay

@Composable
fun AppLibraryScreen(modifier: Modifier = Modifier, viewModel: AppLibraryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val p = Ace.ui.palette
    var notice by remember { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    LaunchedEffect(notice) {
        if (notice != null) {
            delay(4_000)
            notice = null
        }
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search apps") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.category == null,
                    onClick = { viewModel.onCategorySelected(null) },
                    label = { Text("All") },
                )
            }
            items(state.availableCategories) { category ->
                FilterChip(
                    selected = state.category == category,
                    onClick = { viewModel.onCategorySelected(if (state.category == category) null else category) },
                    label = { Text(category.displayName()) },
                )
            }
            if (state.hiddenCount > 0 || state.showHidden) {
                item {
                    FilterChip(
                        selected = state.showHidden,
                        onClick = { viewModel.onShowHiddenChange(!state.showHidden) },
                        label = { Text("Hidden (${state.hiddenCount})") },
                    )
                }
            }
        }
        notice?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = p.warning,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(Modifier.height(8.dp))

        when {
            state.loading -> CenteredMessage { CircularProgressIndicator() }

            state.loadFailed -> CenteredMessage {
                Text("The app list could not be loaded.", color = p.textPrimary)
                TextButton(onClick = viewModel::refresh) { Text("Try again") }
            }

            state.apps.isEmpty() -> CenteredMessage {
                Text(
                    if (state.query.isNotBlank()) "No apps match \"${state.query.trim()}\"." else "No apps to show.",
                    color = p.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.apps, key = { it.entry.packageName }) { item ->
                    val locked = !SafetyPolicy.canLaunch(item.entry.category, state.drivingState)
                    AppCell(
                        item = item,
                        locked = locked,
                        onOpen = {
                            notice = when {
                                locked -> "${item.entry.label} is available when parked."
                                !context.launchPackage(item.entry.packageName) ->
                                    "${item.entry.label} could not be opened."
                                else -> null
                            }
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(item.entry.packageName) },
                        onToggleHidden = { viewModel.toggleHidden(item.entry.packageName) },
                        onAppInfo = {
                            if (!context.openAppInfo(item.entry.packageName)) {
                                notice = "App info is not available on this device."
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppCell(
    item: AppItem,
    locked: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onAppInfo: () -> Unit,
) {
    val ui = Ace.ui
    val p = ui.palette
    var menuOpen by remember { mutableStateOf(false) }
    val shape = ui.shapeOf(ui.spec.cornerRadius * 0.75f)

    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(p.surface.copy(alpha = 0.8f))
                .combinedClickable(
                    onClick = onOpen,
                    onLongClick = { menuOpen = true },
                    onLongClickLabel = "More options",
                )
                .alpha(if (item.hidden) 0.5f else 1f)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                if (locked) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Locked while driving",
                        tint = p.textSecondary,
                        modifier = Modifier.size(56.dp).padding(12.dp),
                    )
                } else {
                    AppIcon(item.entry.packageName, contentDescription = null, modifier = Modifier.size(56.dp))
                }
                if (item.favorite) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Favourite",
                        tint = p.accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                item.entry.label,
                style = MaterialTheme.typography.labelLarge,
                color = p.textPrimary,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                item.entry.integration.badge(),
                style = MaterialTheme.typography.labelSmall,
                color = if (item.entry.integration == IntegrationLevel.LAUNCH_ONLY) p.textSecondary else p.accent,
                maxLines = 1,
            )
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(if (item.favorite) "Remove from favourites" else "Add to favourites") },
                onClick = {
                    menuOpen = false
                    onToggleFavorite()
                },
            )
            DropdownMenuItem(
                text = { Text(if (item.hidden) "Unhide" else "Hide") },
                onClick = {
                    menuOpen = false
                    onToggleHidden()
                },
            )
            DropdownMenuItem(
                text = { Text("App info") },
                onClick = {
                    menuOpen = false
                    onAppInfo()
                },
            )
        }
    }
}

private fun AppCategory.displayName(): String = when (this) {
    AppCategory.NAVIGATION -> "Navigation"
    AppCategory.AUDIO -> "Audio"
    AppCategory.COMMUNICATION -> "Communication"
    AppCategory.VIDEO -> "Video"
    AppCategory.GAME -> "Games"
    AppCategory.BROWSER -> "Browsers"
    AppCategory.PRODUCTIVITY -> "Productivity"
    AppCategory.OTHER -> "Other"
}

/** What the app itself exposes. Launch-only apps are labelled as such, never oversold. */
private fun IntegrationLevel.badge(): String = when (this) {
    IntegrationLevel.MEDIA_BROWSER -> "Media-ready"
    IntegrationLevel.NAVIGATION_INTENT -> "Nav-ready"
    IntegrationLevel.LAUNCH_ONLY -> "Launch only"
}

private fun Context.openAppInfo(packageName: String): Boolean = runCatching {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}.isSuccess
