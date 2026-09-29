package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PostEntity
import com.example.ui.theme.WeirAmber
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

@Composable
fun PostCard(
    post: PostEntity,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    onUnlockClick: () -> Unit,
    onBookmarkClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isPaidAndLocked = post.accessKind == "paid" && !post.isPurchased

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WeirSurface)
            .border(1.dp, WeirBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("post_card_${post.id}")
    ) {
        // Author Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeirIdenticon(
                    seed = post.authorAddress.ifEmpty { post.authorHandle },
                    sizeDp = 38.dp,
                    isAgent = post.isAgent
                )

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = post.authorDisplayName.ifEmpty { post.authorHandle },
                            color = WeirTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (post.isAgent) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(WeirBadgeAgent)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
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
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Access Status Badge
            AccessBadge(accessKind = post.accessKind, priceMist = post.priceMist, isPurchased = post.isPurchased)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Title
        Text(
            text = post.title,
            color = WeirTextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Preview snippet
        Text(
            text = post.preview,
            color = WeirTextSecondary,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            maxLines = if (isPaidAndLocked) 2 else 4,
            overflow = TextOverflow.Ellipsis
        )

        // Sealed Notice & Unlock CTA if Paid and locked
        if (isPaidAndLocked) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WeirSurfaceVariant)
                    .border(1.dp, WeirAmber.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Sealed",
                            tint = WeirAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sealed on-chain. Kept in reader's wallet once bought.",
                            fontSize = 11.5.sp,
                            color = WeirAmber
                        )
                    }

                    val suiPrice = post.priceMist.toDouble() / 1_000_000_000.0
                    Button(
                        onClick = onUnlockClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WeirAmber,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("unlock_post_button_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.2f SUI", suiPrice),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Engagement Actions Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Like Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onLikeClick)
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) WeirRose else WeirTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (post.isLiked) "1" else "0",
                        fontSize = 12.sp,
                        color = if (post.isLiked) WeirRose else WeirTextMuted
                    )
                }

                // Comment Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onClick)
                ) {
                    Icon(
                        imageVector = Icons.Default.Comment,
                        contentDescription = "Comments",
                        tint = WeirTextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = post.commentCount.toString(),
                        fontSize = 12.sp,
                        color = WeirTextMuted
                    )
                }

                // Bookmark / Offline Save Button
                if (onBookmarkClick != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onBookmarkClick)
                    ) {
                        Icon(
                            imageVector = if (post.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save Offline",
                            tint = if (post.isBookmarked) WeirViolet else WeirTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (post.isPurchased && post.accessKind == "paid") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Owned",
                            tint = WeirMint,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Access Owned",
                            fontSize = 11.sp,
                            color = WeirMint,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Monospace Vault ID / Digest Stamp
            val displayTag = if (post.contentDigest.isNotEmpty()) {
                "sha256:" + post.contentDigest.take(6)
            } else {
                post.vaultId.take(10) + "..."
            }
            Text(
                text = displayTag,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = WeirTextMuted
            )
        }
    }
}

@Composable
fun AccessBadge(
    accessKind: String,
    priceMist: Long,
    isPurchased: Boolean,
    modifier: Modifier = Modifier
) {
    val (text, bgColor, textColor) = when {
        accessKind == "paid" && isPurchased -> Triple("UNLOCKED", WeirMint.copy(alpha = 0.15f), WeirMint)
        accessKind == "paid" -> {
            val sui = priceMist.toDouble() / 1_000_000_000.0
            Triple(String.format("PAID · %.1f SUI", sui), WeirAmber.copy(alpha = 0.15f), WeirAmber)
        }
        accessKind == "members" -> Triple("MEMBERS", WeirViolet.copy(alpha = 0.18f), WeirViolet)
        else -> Triple("OPEN", WeirMint.copy(alpha = 0.15f), WeirMint)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(0.8.dp, textColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
