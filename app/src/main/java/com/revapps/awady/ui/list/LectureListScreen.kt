package com.revapps.awady.ui.list

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.revapps.awady.R
import com.revapps.awady.data.local.LectureEntity
import com.revapps.awady.util.youtubeThumbnailUrl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LectureListScreen(
    viewModel: LectureListViewModel,
    onLectureClick: (String) -> Unit,
) {
    DisposableEffect(Unit) {
        onDispose { viewModel.onCleared() }
    }

    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "تحديث")
                    }
                },
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isSyncing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text("ابحث عن موضوع، مثل: تكيس المبايض") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                )

                state.syncMessage?.let { message ->
                    Text(message, modifier = Modifier.padding(horizontal = 16.dp))
                }

                LazyColumn {
                    items(state.lectures, key = { it.id }) { lecture ->
                        LectureRow(
                            lecture = lecture,
                            onClick = { onLectureClick(lecture.id) },
                            onDownload = { viewModel.download(lecture) },
                            onToggleFavorite = { viewModel.toggleFavorite(lecture) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LectureRow(
    lecture: LectureEntity,
    onClick: () -> Unit,
    onDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val videoId = lecture.sourceVideoId

    ListItem(
        headlineContent = { Text(lecture.title) },
        supportingContent = {
            if (lecture.keywordsBlob.isNotBlank()) {
                Text(lecture.keywordsBlob, maxLines = 1)
            }
        },
        // Only shown when this lecture has a known YouTube source -- audio-only
        // lectures (no source video, or one that isn't a YouTube link) show
        // no leading visual at all, unchanged from before.
        leadingContent = videoId?.let { id ->
            {
                SubcomposeAsyncImage(
                    model = youtubeThumbnailUrl(id),
                    contentDescription = stringResource(R.string.watch_on_youtube),
                    contentScale = ContentScale.Crop,
                    error = {
                        Image(
                            painter = painterResource(R.drawable.ic_youtube_fallback),
                            contentDescription = stringResource(R.string.watch_on_youtube),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    },
                    modifier = Modifier
                        .size(width = 64.dp, height = 48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(lecture.sourceUrl)))
                            } catch (e: Exception) {
                                Toast.makeText(context, context.getString(R.string.watch_on_youtube), Toast.LENGTH_SHORT).show()
                            }
                        },
                )
            }
        },
        trailingContent = {
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (lecture.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "مفضلة",
                    )
                }
                if (!lecture.isDownloaded) {
                    IconButton(onClick = onDownload) {
                        Icon(Icons.Default.Download, contentDescription = "تنزيل")
                    }
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    )
}
