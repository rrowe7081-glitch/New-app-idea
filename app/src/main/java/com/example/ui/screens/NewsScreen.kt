package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.NewsArticle
import com.example.data.NewsPreferences
import com.example.data.NewsTopic
import com.example.ui.components.ManageNewsFollowsSheet
import com.example.ui.components.NewsArticleReaderSheet
import com.example.ui.components.newsTopicColor
import com.example.ui.viewmodel.UiState

@Composable
fun NewsScreen(
    newsState: UiState<List<NewsArticle>>,
    filteredArticles: List<NewsArticle>,
    newsPreferences: NewsPreferences,
    availableSources: List<String>,
    query: String,
    selectedTopic: NewsTopic?,
    followingOnly: Boolean,
    isRefreshing: Boolean,
    isSavingPreferences: Boolean,
    onEnsureLoaded: () -> Unit,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectTopic: (NewsTopic?) -> Unit,
    onSetFollowingOnly: (Boolean) -> Unit,
    onToggleFollowTopic: (NewsTopic) -> Unit,
    onToggleFollowSource: (String) -> Unit,
    onSavePreferences: (Set<NewsTopic>, Set<String>, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var showManageSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onEnsureLoaded()
    }

    val followedCount = newsPreferences.followedTopics.size + newsPreferences.followedSources.size
    val followedTopicsSet = remember(newsPreferences.followedTopics) {
        newsPreferences.followedTopics.map { it.uppercase() }.toSet()
    }
    val followedSourcesSet = remember(newsPreferences.followedSources) {
        newsPreferences.followedSources.map { it.trim().lowercase() }.toSet()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Search & Refresh Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.news_search_hint),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("news_search_input")
                )

                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("news_refresh_button")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(id = R.string.news_refresh),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Filter & Follow Controls: Follows | Following | All | Policy | Strains | Science | Culture
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { showManageSheet = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            if (followedCount > 0) {
                                "${stringResource(id = R.string.news_manage_button)} ($followedCount)"
                            } else {
                                stringResource(id = R.string.news_manage_button)
                            }
                        )
                    },
                    modifier = Modifier.testTag("news_manage_follows_button")
                )

                FilterChip(
                    selected = followingOnly,
                    onClick = { onSetFollowingOnly(!followingOnly) },
                    leadingIcon = if (followingOnly) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = { Text(stringResource(id = R.string.news_filter_following)) },
                    modifier = Modifier.testTag("news_filter_following")
                )

                FilterChip(
                    selected = !followingOnly && selectedTopic == null,
                    onClick = {
                        onSetFollowingOnly(false)
                        onSelectTopic(null)
                    },
                    label = { Text("All") },
                    modifier = Modifier.testTag("news_topic_all")
                )
                NewsTopic.entries.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic,
                        onClick = {
                            onSelectTopic(if (selectedTopic == topic) null else topic)
                        },
                        label = { Text(topic.label) },
                        modifier = Modifier.testTag("news_topic_${topic.name.lowercase()}")
                    )
                }
            }

            when (newsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Fetching latest cannabis headlines…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.news_title),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = stringResource(id = R.string.news_error_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.testTag("news_retry_button")
                                ) {
                                    Text(stringResource(id = R.string.retry))
                                }
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    if (filteredArticles.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Newspaper,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    val showFollowEmpty = followingOnly && !newsPreferences.hasAnyFollows
                                    Text(
                                        text = stringResource(
                                            id = if (showFollowEmpty) R.string.news_empty_following_title
                                            else R.string.news_empty_title
                                        ),
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = stringResource(
                                            id = if (showFollowEmpty) R.string.news_empty_following_body
                                            else R.string.news_empty_body
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (showFollowEmpty) {
                                            FilledTonalButton(onClick = { showManageSheet = true }) {
                                                Text(stringResource(id = R.string.news_follow_prompt_cta))
                                            }
                                        }
                                        if (query.isNotBlank() || selectedTopic != null || followingOnly) {
                                            TextButton(
                                                onClick = {
                                                    onQueryChange("")
                                                    onSelectTopic(null)
                                                    onSetFollowingOnly(false)
                                                }
                                            ) {
                                                Text("Reset filters")
                                            }
                                        }
                                        if (!showFollowEmpty) {
                                            TextButton(onClick = onRefresh) {
                                                Text(stringResource(id = R.string.news_refresh))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            itemsIndexed(filteredArticles, key = { _, item -> item.id }) { index, article ->
                                val isFollowed = article.topic.name in followedTopicsSet ||
                                    article.sourceName.trim().lowercase() in followedSourcesSet
                                NewsArticleCard(
                                    article = article,
                                    isFollowed = isFollowed,
                                    onClick = { selectedArticle = article },
                                    modifier = Modifier.testTag("news_card_$index")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedArticle?.let { article ->
        NewsArticleReaderSheet(
            article = article,
            isSourceFollowed = article.sourceName.trim().lowercase() in followedSourcesSet,
            isTopicFollowed = article.topic.name in followedTopicsSet,
            onToggleFollowSource = { onToggleFollowSource(article.sourceName) },
            onToggleFollowTopic = { onToggleFollowTopic(article.topic) },
            onDismiss = { selectedArticle = null }
        )
    }

    if (showManageSheet) {
        ManageNewsFollowsSheet(
            preferences = newsPreferences,
            availableSources = availableSources,
            isSaving = isSavingPreferences,
            onDismiss = { showManageSheet = false },
            onSave = { topics, sources ->
                onSavePreferences(topics, sources) {
                    showManageSheet = false
                }
            }
        )
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    isFollowed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = newsTopicColor(article.topic)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = article.topic.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${article.sourceName} · ${article.publishedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isFollowed) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Following",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (article.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }
        }
    }
}
