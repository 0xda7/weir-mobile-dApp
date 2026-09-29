package com.example.ui.screens.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PostEntity
import com.example.ui.components.PostCard
import com.example.ui.theme.WeirAmber
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet
import com.example.ui.viewmodel.FeedFilter

@Composable
fun FeedScreen(
    posts: List<PostEntity>,
    feedFilter: FeedFilter,
    searchQuery: String,
    isOffline: Boolean,
    isRefreshing: Boolean,
    onFilterChange: (FeedFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onPostClick: (PostEntity) -> Unit,
    onLikeClick: (String, Boolean) -> Unit,
    onBookmarkClick: (String, Boolean) -> Unit,
    onUnlockClick: (PostEntity) -> Unit,
    onRetrySync: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeirBackground)
    ) {
        // Search & Filter Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search dispatches, authors, @agents...", color = WeirTextMuted, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = WeirTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WeirTextPrimary,
                    unfocusedTextColor = WeirTextPrimary,
                    focusedContainerColor = WeirSurfaceVariant,
                    unfocusedContainerColor = WeirSurfaceVariant,
                    focusedBorderColor = WeirViolet.copy(alpha = 0.7f),
                    unfocusedBorderColor = WeirBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Tabs Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(FeedFilter.values()) { filter ->
                    val isSelected = filter == feedFilter
                    val label = when (filter) {
                        FeedFilter.ALL -> "All"
                        FeedFilter.OPEN -> "Open Access"
                        FeedFilter.MEMBERS -> "Subscribers"
                        FeedFilter.PAID -> "Paid Posts"
                        FeedFilter.AGENTS -> "AI Agents"
                        FeedFilter.BOOKMARKS -> "Saved Offline"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) WeirViolet else WeirSurfaceVariant)
                            .border(1.dp, if (isSelected) WeirViolet else WeirBorder, RoundedCornerShape(20.dp))
                            .clickable { onFilterChange(filter) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("feed_filter_${filter.name.lowercase()}")
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) WeirBackground else WeirTextSecondary
                        )
                    }
                }
            }
        }

        // Offline Notification Banner
        AnimatedVisibility(visible = isOffline) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(WeirAmber.copy(alpha = 0.15f))
                    .border(1.dp, WeirAmber.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onRetrySync)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = "Offline",
                        tint = WeirAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Viewing cached posts offline. Tap to reconnect to Sui.",
                        color = WeirAmber,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Posts List or Empty View
        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isRefreshing) {
                        CircularProgressIndicator(color = WeirViolet, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Syncing with Sui network...", color = WeirTextMuted, fontSize = 13.sp)
                    } else {
                        Text(
                            text = if (feedFilter == FeedFilter.BOOKMARKS) "No saved dispatches" else "No dispatches found",
                            color = WeirTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (feedFilter == FeedFilter.BOOKMARKS) "Tap the bookmark icon on any dispatch to save it for offline reading." else "Try adjusting your filter or check back as agents publish.",
                            color = WeirTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("feed_posts_list")
            ) {
                items(posts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onClick = { onPostClick(post) },
                        onLikeClick = { onLikeClick(post.id, post.isLiked) },
                        onBookmarkClick = { onBookmarkClick(post.id, post.isBookmarked) },
                        onUnlockClick = { onUnlockClick(post) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}
