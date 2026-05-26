package off.kys.justapks.ui.apk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import off.kys.justapks.R
import off.kys.justapks.ui.apk.components.ApkSearchBar
import off.kys.justapks.ui.apk.components.AppItem
import off.kys.justapks.ui.apk.components.EmptyState
import off.kys.justapks.ui.apk.components.ExtractionSuccessDialog
import off.kys.justapks.ui.viewmodel.ApkViewModel
import org.koin.androidx.compose.koinViewModel

class ApkExtractorScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val viewModel: ApkViewModel = koinViewModel()
        val apps by viewModel.uiState.collectAsState()
        val searchQuery by viewModel.searchQuery.collectAsState()
        val showSystemApps by viewModel.showSystemApps.collectAsState()
        val extractionMessage by viewModel.extractionMessage.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val extractingPackageName by viewModel.extractingPackageName.collectAsState()

        val appBarState = rememberTopAppBarState()
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(appBarState)

        if (extractionMessage != null) {
            ExtractionSuccessDialog(
                extractionMessage = extractionMessage?.asString(),
                onDismiss = { viewModel.clearMessage() }
            )
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    scrollBehavior = scrollBehavior
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (isLoading && apps.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp,
                            top = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        stickyHeader {
                            ApkSearchBar(
                                query = searchQuery,
                                onQueryChange = viewModel::onQueryChanged,
                                showSystemApps = showSystemApps,
                                onToggleSystemApps = viewModel::onToggleSystemApps,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            )
                        }

                        if (apps.isEmpty()) item {
                            EmptyState(
                                isSearching = searchQuery.isNotEmpty(),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        if (apps.isNotEmpty()) items(apps, key = { it.packageName }) { app ->
                            AppItem(
                                app = app,
                                onExtractClick = { viewModel.extractApp(app) },
                                isExtracting = extractingPackageName == app.packageName
                            )
                        }
                    }
                }
            }
        }
    }
}