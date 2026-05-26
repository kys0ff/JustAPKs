package off.kys.justapks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import off.kys.justapks.R
import off.kys.justapks.model.AppInfo
import off.kys.justapks.repository.ApkRepository
import off.kys.justapks.ui.util.UiText

class ApkViewModel(
    private val repository: ApkRepository
) : ViewModel() {

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showSystemApps = MutableStateFlow(false)
    val showSystemApps: StateFlow<Boolean> = _showSystemApps.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _extractingPackageName = MutableStateFlow<String?>(null)
    val extractingPackageName: StateFlow<String?> = _extractingPackageName.asStateFlow()

    private val _extractionMessage = MutableStateFlow<UiText?>(null)
    val extractionMessage: StateFlow<UiText?> = _extractionMessage.asStateFlow()

    val uiState: StateFlow<List<AppInfo>> = combine(
        _allApps, _searchQuery, _showSystemApps
    ) { apps, query, showSystem ->
        apps.filter { app ->
            val matchesFilter = showSystem || !app.isSystem
            val matchesQuery = app.name.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            val cachedApps = repository.getCachedApps()
            if (cachedApps.isNotEmpty()) {
                _allApps.value = cachedApps
            }
            _allApps.value = repository.getInstalledApps()
            _isLoading.value = false
        }
    }

    fun onQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onToggleSystemApps(show: Boolean) {
        _showSystemApps.value = show
    }

    fun extractApp(appInfo: AppInfo) {
        viewModelScope.launch {
            _extractingPackageName.value = appInfo.packageName
            repository.extractApk(appInfo)
                .onSuccess { path ->
                    _extractionMessage.value = UiText.StringResource(R.string.extraction_success_message, path)
                }
                .onFailure { error ->
                    _extractionMessage.value = UiText.StringResource(R.string.extraction_failure_message, error.localizedMessage ?: "")
                }
            _extractingPackageName.value = null
        }
    }

    fun clearMessage() {
        _extractionMessage.value = null
    }
}