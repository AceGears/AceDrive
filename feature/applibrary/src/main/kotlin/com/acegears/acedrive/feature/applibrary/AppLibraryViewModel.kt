package com.acegears.acedrive.feature.applibrary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acegears.acedrive.core.domain.apps.AppCatalog
import com.acegears.acedrive.core.domain.apps.AppCategory
import com.acegears.acedrive.core.domain.apps.AppEntry
import com.acegears.acedrive.core.domain.device.DrivingStateSource
import com.acegears.acedrive.core.domain.safety.DrivingState
import com.acegears.acedrive.core.domain.settings.SettingsRepository
import com.acegears.acedrive.core.domain.settings.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppItem(val entry: AppEntry, val favorite: Boolean, val hidden: Boolean)

data class AppLibraryUiState(
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val query: String = "",
    val category: AppCategory? = null,
    val showHidden: Boolean = false,
    val hiddenCount: Int = 0,
    val availableCategories: List<AppCategory> = emptyList(),
    val apps: List<AppItem> = emptyList(),
    val drivingState: DrivingState = DrivingState.UNKNOWN,
)

private data class Filters(val query: String = "", val category: AppCategory? = null, val showHidden: Boolean = false)

private data class Catalog(val loading: Boolean = true, val failed: Boolean = false, val apps: List<AppEntry> = emptyList())

@HiltViewModel
class AppLibraryViewModel @Inject constructor(
    private val appCatalog: AppCatalog,
    private val settingsRepository: SettingsRepository,
    drivingStateSource: DrivingStateSource,
) : ViewModel() {

    private val catalog = MutableStateFlow(Catalog())
    private val filters = MutableStateFlow(Filters())

    val uiState: StateFlow<AppLibraryUiState> = combine(
        catalog,
        filters,
        settingsRepository.settings,
        drivingStateSource.status,
    ) { catalog, filters, settings, motion ->
        val visible = catalog.apps.asSequence()
            .map { AppItem(it, favorite = it.packageName in settings.favorites, hidden = it.packageName in settings.hidden) }
            .filter { filters.showHidden || !it.hidden }
            .toList()
        val query = filters.query.trim()
        AppLibraryUiState(
            loading = catalog.loading,
            loadFailed = catalog.failed,
            query = filters.query,
            category = filters.category,
            showHidden = filters.showHidden,
            hiddenCount = catalog.apps.count { it.packageName in settings.hidden },
            availableCategories = AppCategory.entries.filter { c -> visible.any { it.entry.category == c } },
            apps = visible
                .filter { filters.category == null || it.entry.category == filters.category }
                .filter { query.isEmpty() || it.entry.label.contains(query, ignoreCase = true) }
                .sortedWith(compareByDescending<AppItem> { it.favorite }.thenBy { it.entry.label.lowercase() }),
            drivingState = motion.state,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLibraryUiState())

    fun refresh() {
        viewModelScope.launch {
            runCatching { appCatalog.installedApps() }
                .onSuccess { apps -> catalog.value = Catalog(loading = false, apps = apps) }
                .onFailure { catalog.update { it.copy(loading = false, failed = true) } }
        }
    }

    fun onQueryChange(query: String) = filters.update { it.copy(query = query) }

    fun onCategorySelected(category: AppCategory?) = filters.update { it.copy(category = category) }

    fun onShowHiddenChange(show: Boolean) = filters.update { it.copy(showHidden = show) }

    fun toggleFavorite(packageName: String) = updateSettings { s ->
        s.copy(favorites = if (packageName in s.favorites) s.favorites - packageName else s.favorites + packageName)
    }

    fun toggleHidden(packageName: String) = updateSettings { s ->
        if (packageName in s.hidden) {
            s.copy(hidden = s.hidden - packageName)
        } else {
            // A hidden app should not linger on the dashboard as a favourite.
            s.copy(hidden = s.hidden + packageName, favorites = s.favorites - packageName)
        }
    }

    private fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }
}
