package ch.srgssr.dataprovider.demo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import ch.srg.dataProvider.integrationlayer.data.remote.Media
import ch.srgssr.dataprovider.demo.ui.theme.DemoTheme
import kotlinx.coroutines.flow.flowOf
import java.io.IOException
import java.text.DateFormat

/**
 * Lists the latest TV episodes. Pull the list down to reload it; scroll to the bottom to load more.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LatestEpisodesScreen(
    medias: LazyPagingItems<Media>,
    modifier: Modifier = Modifier,
) {
    val refreshState = medias.loadState.refresh
    val appendState = medias.loadState.append

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.latest_episodes_title)) })
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = refreshState is LoadState.Loading,
            onRefresh = medias::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // The content must always be scrollable, even when empty, so that it can be pulled.
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (refreshState is LoadState.Error) {
                    item(key = "refresh_error") {
                        ErrorItem(
                            title = stringResource(R.string.latest_episodes_error),
                            error = refreshState.error,
                        )
                    }
                }

                items(count = medias.itemCount, key = medias.itemKey { it.urn }) { index ->
                    medias[index]?.let { media ->
                        MediaItem(media = media)
                        HorizontalDivider()
                    }
                }

                when (appendState) {
                    is LoadState.Loading -> item(key = "append_loading") {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .wrapContentSize(),
                        )
                    }

                    is LoadState.Error -> item(key = "append_error") {
                        ErrorItem(
                            title = stringResource(R.string.latest_episodes_next_page_error),
                            error = appendState.error,
                            onRetry = medias::retry,
                        )
                    }

                    is LoadState.NotLoading -> Unit
                }

                if (medias.itemCount == 0 && refreshState is LoadState.NotLoading && appendState.endOfPaginationReached) {
                    item(key = "empty") {
                        Text(
                            text = stringResource(R.string.latest_episodes_empty),
                            modifier = Modifier
                                .fillParentMaxSize()
                                .wrapContentSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaItem(media: Media) {
    val formattedDate = remember(media.date) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(media.date)
    }

    ListItem(
        overlineContent = media.show?.title?.let { showTitle -> { Text(showTitle) } },
        supportingContent = { Text(formattedDate) },
    ) {
        Text(media.title)
    }
}

@Composable
private fun ErrorItem(
    title: String,
    error: Throwable,
    onRetry: (() -> Unit)? = null,
) {
    ListItem(
        modifier = Modifier.padding(vertical = 8.dp),
        supportingContent = { Text(error.message ?: error.toString()) },
        trailingContent = onRetry?.let { retry ->
            {
                TextButton(onClick = retry) {
                    Text(stringResource(R.string.retry))
                }
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            headlineColor = MaterialTheme.colorScheme.onErrorContainer,
            supportingColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Text(title)
    }
}

@Composable
private fun PreviewLatestEpisodesScreen(loadStates: LoadStates) {
    val medias = remember(loadStates) {
        flowOf(PagingData.empty<Media>(sourceLoadStates = loadStates))
    }.collectAsLazyPagingItems()

    DemoTheme {
        LatestEpisodesScreen(medias = medias)
    }
}

@Preview
@Composable
private fun LatestEpisodesScreenErrorPreview() {
    PreviewLatestEpisodesScreen(
        loadStates = LoadStates(
            refresh = LoadState.Error(IOException("Unable to resolve host")),
            prepend = LoadState.NotLoading(endOfPaginationReached = true),
            append = LoadState.NotLoading(endOfPaginationReached = true),
        ),
    )
}

@Preview
@Composable
private fun LatestEpisodesScreenRefreshingPreview() {
    PreviewLatestEpisodesScreen(
        loadStates = LoadStates(
            refresh = LoadState.Loading,
            prepend = LoadState.NotLoading(endOfPaginationReached = true),
            append = LoadState.NotLoading(endOfPaginationReached = false),
        ),
    )
}
