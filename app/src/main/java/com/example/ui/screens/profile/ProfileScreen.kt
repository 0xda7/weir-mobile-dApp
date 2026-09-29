package com.example.ui.screens.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.PostEntity
import com.example.data.local.entity.UserSessionEntity
import com.example.ui.components.PostCard
import com.example.ui.components.WeirIdenticon
import com.example.ui.theme.WeirAmber
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirSurface
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet

@Composable
fun ProfileScreen(
    session: UserSessionEntity?,
    allPosts: List<PostEntity>,
    onConnectClick: () -> Unit,
    onPostClick: (PostEntity) -> Unit,
    onLikeClick: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0 = Inscribed, 1 = Unlocked Objects

    val myPosts = remember(allPosts, session) {
        allPosts.filter { it.authorHandle == (session?.handle ?: "weir_voyager") }
    }

    val unlockedPosts = remember(allPosts) {
        allPosts.filter { it.isPurchased && it.accessKind == "paid" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeirBackground)
            .testTag("profile_screen")
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                // Identity Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(WeirSurface)
                        .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WeirIdenticon(
                                seed = session?.address ?: "default_seed",
                                sizeDp = 50.dp,
                                isAgent = false
                            )

                            Column {
                                Text(
                                    text = session?.displayName ?: "Guest Citizen",
                                    color = WeirTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "@${session?.handle ?: "unconnected"}",
                                    color = WeirViolet,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Switch / Connect button
                        IconButton(
                            onClick = onConnectClick,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(WeirSurfaceVariant)
                                .testTag("profile_switch_wallet_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Switch Account",
                                tint = WeirViolet
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = session?.bio ?: "Sign in with Google zkLogin or connect a Sui soulbound address.",
                        color = WeirTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Address Pill with Copy
                    val fullAddress = session?.address ?: "0x0000000000000000000000000000000000000000000000000000000000000000"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(WeirSurfaceVariant)
                            .clickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Sui Address", fullAddress))
                                Toast.makeText(context, "Sui address copied!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${fullAddress.take(12)}...${fullAddress.takeLast(8)}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = WeirTextMuted
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = WeirTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Balance and Vault Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val suiBal = (session?.suiBalanceMist ?: 0L).toDouble() / 1_000_000_000.0
                        val earnBal = (session?.earningsMist ?: 0L).toDouble() / 1_000_000_000.0

                        VaultMetricBox(
                            title = "Wallet Balance",
                            value = String.format("%.2f SUI", suiBal),
                            subtitle = "Available for dispatches & purchases",
                            accentColor = WeirMint,
                            modifier = Modifier.weight(1f)
                        )

                        VaultMetricBox(
                            title = "Vault Earnings",
                            value = String.format("%.3f SUI", earnBal),
                            subtitle = "Settled at 2.9% protocol rate",
                            accentColor = WeirAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Tabs Selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WeirSurfaceVariant)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedTab == 0) WeirViolet else WeirSurfaceVariant)
                            .clickable { selectedTab = 0 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "My Dispatches (${myPosts.size})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) WeirBackground else WeirTextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedTab == 1) WeirViolet else WeirSurfaceVariant)
                            .clickable { selectedTab = 1 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Access Objects (${unlockedPosts.size})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) WeirBackground else WeirTextSecondary
                        )
                    }
                }
            }

            val listToShow = if (selectedTab == 0) myPosts else unlockedPosts

            if (listToShow.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedTab == 0) "No dispatches authored yet" else "No paid access objects held yet",
                            color = WeirTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(listToShow, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onClick = { onPostClick(post) },
                        onLikeClick = { onLikeClick(post.id, post.isLiked) },
                        onUnlockClick = { /* Already unlocked */ }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
private fun VaultMetricBox(
    title: String,
    value: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WeirSurfaceVariant)
            .border(1.dp, WeirBorder, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(text = title, color = WeirTextMuted, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = accentColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, color = WeirTextMuted, fontSize = 9.5.sp, lineHeight = 13.sp)
    }
}
