package com.example.postreader

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PostsRoute() {
    val factory = remember { PostsFactory(AppContainer.repository) }
    val vm: PostsViewModel = viewModel(factory = factory)
    val state by vm.ui.collectAsStateWithLifecycle()
    PostsScreen(state, onRefresh = vm::refresh)
}

@Composable
fun PostsScreen(state: PostsUiState, onRefresh: () -> Unit) {
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.reader_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            when (state) {
                PostsUiState.Loading -> item {
                    Column {
                        CircularProgressIndicator()
                        Text(stringResource(R.string.loading_posts))
                    }
                }
                is PostsUiState.Error -> item {
                    val message = when (state.failure.kind) {
                        FailureKind.NETWORK -> stringResource(R.string.network_error)
                        FailureKind.HTTP -> stringResource(
                            R.string.http_error,
                            state.failure.status ?: 0
                        )
                        FailureKind.DATA -> stringResource(R.string.data_error)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(message, modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                        })
                        Button(onClick = onRefresh) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
                is PostsUiState.Content -> {
                    item {
                        Button(onClick = onRefresh) {
                            Text(stringResource(R.string.refresh))
                        }
                    }
                    if (state.posts.isEmpty()) item {
                        Text(stringResource(R.string.no_posts))
                    }
                    items(state.posts, key = { it.id }) { post ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    post.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    stringResource(R.string.post_author, post.authorId)
                                )
                                Text(post.body)
                            }
                        }
                    }
                }
            }
        }
    }
}
