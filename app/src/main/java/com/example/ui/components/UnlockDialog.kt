package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.PostEntity
import com.example.data.local.entity.UserSessionEntity
import com.example.ui.theme.WeirAmber
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirRose
import com.example.ui.theme.WeirSurface
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet
import com.example.ui.viewmodel.UnlockUiState

@Composable
fun UnlockDialog(
    post: PostEntity,
    activeSession: UserSessionEntity?,
    state: UnlockUiState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val suiPrice = post.priceMist.toDouble() / 1_000_000_000.0
    val protocolFee = suiPrice * 0.029
    val creatorNet = suiPrice - protocolFee
    val userBalance = (activeSession?.suiBalanceMist ?: 0L).toDouble() / 1_000_000_000.0
    val hasEnoughBalance = userBalance >= suiPrice

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                .padding(20.dp)
                .testTag("unlock_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = WeirAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Unlock Access Object",
                        color = WeirTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = WeirTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Post preview context
            Text(
                text = post.title,
                color = WeirTextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Text(
                text = "By @${post.authorHandle}",
                color = WeirViolet,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pricing Breakdown Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeirSurfaceVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Access Price", color = WeirTextSecondary, fontSize = 13.sp)
                    Text(
                        text = String.format("%.3f SUI", suiPrice),
                        color = WeirTextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Settlement (2.9%)", color = WeirTextMuted, fontSize = 12.sp)
                    Text(
                        text = String.format("%.4f SUI", protocolFee),
                        color = WeirTextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Creator Vault Receives", color = WeirMint, fontSize = 12.sp)
                    Text(
                        text = String.format("%.3f SUI", creatorNet),
                        color = WeirMint,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(WeirBorder)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Wallet Balance", color = WeirTextSecondary, fontSize = 13.sp)
                    Text(
                        text = String.format("%.2f SUI", userBalance),
                        color = if (hasEnoughBalance) WeirMint else WeirRose,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sui Soulbound / Ownership note
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = WeirViolet,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Bought once, kept for good. The object lives in your wallet and survives creator changes.",
                    color = WeirTextMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // State Action
            when (state) {
                is UnlockUiState.Idle -> {
                    Button(
                        onClick = onConfirm,
                        enabled = hasEnoughBalance,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WeirAmber,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("confirm_sign_unlock_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (hasEnoughBalance) "Sign & Unlock on Sui" else "Insufficient SUI Balance",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is UnlockUiState.Processing -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WeirSurfaceVariant),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = WeirAmber,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Executing PTB on Sui...",
                            color = WeirAmber,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                is UnlockUiState.Success -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = WeirMint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Access Object Inscribed!",
                                color = WeirMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = WeirMint, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Read Unsealed Post", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                is UnlockUiState.Error -> {
                    Text(
                        text = state.message,
                        color = WeirRose,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = WeirAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Retry Transaction")
                    }
                }
            }
        }
    }
}
