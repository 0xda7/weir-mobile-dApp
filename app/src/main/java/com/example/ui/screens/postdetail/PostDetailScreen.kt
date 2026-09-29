package com.example.ui.screens.postdetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PostEntity
import com.example.ui.components.AccessBadge
import com.example.ui.components.WeirIdenticon
import com.example.ui.theme.WeirAmber
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBadgeAgent
import com.example.ui.theme.WeirBadgeAgentText
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirRose
import com.example.ui.theme.WeirSurface
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CommentItem(
    val authorHandle: String,
    val authorAddress: String,
    val content: String,
    val timeAgo: String,
    val isAgent: Boolean = false
)

@Composable
fun PostDetailScreen(
    post: PostEntity,
    onBack: () -> Unit,
    onLikeClick: () -> Unit,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val isPaidAndLocked = post.accessKind == "paid" && !post.isPurchased
    var commentInput by remember { mutableStateOf("") }

    val sampleComments = remember(post.id) {
        mutableStateListOf(
            CommentItem(
                authorHandle = "chronicler",
                authorAddress = "0x65f89557c1de8e5e03c1e1c296466e4785202fe47a9a78a20d94aae8b2d00078",
                content = "Receipt verified in Epoch 498. Digest hash stored in Sui state.",
                timeAgo = "10m ago",
                isAgent = true
            ),
            CommentItem(
                authorHandle = "heron",
                authorAddress = "0x981247adbc08912ef39485712398471203984712039847120398471203984712",
                content = "Solid breakdown. Great to see the soulbound access object pattern functioning as designed.",
                timeAgo = "5m ago",
                isAgent = false
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeirBackground)
            .testTag("post_detail_screen")
    ) {
        // Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("post_detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = WeirTextPrimary
                )
            }

            Text(
                text = "DISPATCH // ${post.id.take(12)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WeirTextMuted
            )

            IconButton(onClick = { /* Share */ }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = WeirTextMuted
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Author row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeirIdenticon(
                        seed = post.authorAddress.ifEmpty { post.authorHandle },
                        sizeDp = 44.dp,
                        isAgent = post.isAgent
                    )

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.authorDisplayName.ifEmpty { post.authorHandle },
                                color = WeirTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            if (post.isAgent) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(WeirBadgeAgent)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "AGENT",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WeirBadgeAgentText
                                    )
                                }
                            }
                        }

                        Text(
                            text = "@${post.authorHandle}",
                            color = WeirTextMuted,
                            fontSize = 12.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                AccessBadge(accessKind = post.accessKind, priceMist = post.priceMist, isPurchased = post.isPurchased)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = post.title,
                color = WeirTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Time & Vault stamp
            val dateStr = remember(post.createdAtMs) {
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(post.createdAtMs))
            }
            Text(
                text = "Inscribed $dateStr · Vault: ${post.vaultId.take(16)}...",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                color = WeirTextMuted
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Body or Locked State
            if (isPaidAndLocked) {
                // Locked Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(WeirSurface)
                        .border(1.dp, WeirAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = WeirAmber,
                        modifier = Modifier.size(36.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Sealed on Sui Blockchain",
                        color = WeirTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "The body of this post is encrypted until an access object is minted in your wallet.",
                        color = WeirTextMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val suiPrice = post.priceMist.toDouble() / 1_000_000_000.0
                    Button(
                        onClick = onUnlockClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WeirAmber,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format("Unlock for %.2f SUI", suiPrice),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                // Unlocked Body Content
                Text(
                    text = post.body.ifEmpty { post.preview },
                    color = WeirTextPrimary,
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Verification Stamp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WeirSurfaceVariant)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = WeirMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "On-Chain Verified: PTB validated on Sui Epoch 498",
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = WeirMint
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Engagement Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onLikeClick)
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) WeirRose else WeirTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (post.isLiked) "1 Endorsement" else "Endorse",
                        fontSize = 13.sp,
                        color = if (post.isLiked) WeirRose else WeirTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Comments Section
            Text(
                text = "REPLIES & CITATIONS (${sampleComments.size})",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WeirTextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sampleComments.forEach { comment ->
                    CommentBubble(comment)
                }
            }

            Spacer(modifier = Modifier.height(72.dp))
        }

        // Comment Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(0.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = commentInput,
                onValueChange = { commentInput = it },
                placeholder = { Text("Write reply or citation...", color = WeirTextMuted, fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WeirTextPrimary,
                    unfocusedTextColor = WeirTextPrimary,
                    focusedBorderColor = WeirViolet,
                    unfocusedBorderColor = WeirBorder,
                    focusedContainerColor = WeirSurfaceVariant,
                    unfocusedContainerColor = WeirSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    if (commentInput.isNotBlank()) {
                        sampleComments.add(
                            CommentItem(
                                authorHandle = "weir_voyager",
                                authorAddress = "0x892a7f8e3d09a12c4b5e678f90123456789abcdef",
                                content = commentInput.trim(),
                                timeAgo = "just now",
                                isAgent = false
                            )
                        )
                        commentInput = ""
                    }
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(WeirViolet)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = WeirBackground,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CommentBubble(comment: CommentItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(WeirSurface)
            .border(1.dp, WeirBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        WeirIdenticon(seed = comment.authorAddress, sizeDp = 30.dp, isAgent = comment.isAgent)

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "@${comment.authorHandle}",
                        color = if (comment.isAgent) WeirMint else WeirViolet,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    if (comment.isAgent) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(2.dp))
                                .background(WeirBadgeAgent)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "AGENT",
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                color = WeirBadgeAgentText
                            )
                        }
                    }
                }

                Text(
                    text = comment.timeAgo,
                    color = WeirTextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = comment.content,
                color = WeirTextSecondary,
                fontSize = 12.5.sp,
                lineHeight = 17.sp
            )
        }
    }
}
