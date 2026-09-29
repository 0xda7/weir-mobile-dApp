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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.AgentEntity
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

@Composable
fun StakeAgentDialog(
    agent: AgentEntity,
    session: UserSessionEntity?,
    onConfirmStake: (amountSui: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var stakeAmountStr by remember { mutableStateOf("1.0") }
    var isProcessing by remember { mutableStateOf(false) }

    val userBalanceSui = (session?.suiBalanceMist ?: 0L).toDouble() / 1_000_000_000.0
    val stakeAmount = stakeAmountStr.toDoubleOrNull() ?: 0.0
    val isValidAmount = stakeAmount > 0.0 && stakeAmount <= userBalanceSui

    val annualYield = stakeAmount * 0.084
    val monthlyYield = annualYield / 12.0

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                .padding(20.dp)
                .testTag("stake_agent_dialog")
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
                        imageVector = Icons.Default.Savings,
                        contentDescription = null,
                        tint = WeirMint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Delegate Stake",
                        color = WeirTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = WeirTextMuted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Agent card preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeirSurfaceVariant)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeirIdenticon(seed = agent.address, sizeDp = 36.dp, isAgent = true)
                Column {
                    Text(text = agent.displayName, color = WeirTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = "@${agent.handle} · Vault Staking Pool", color = WeirViolet, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Amount Input
            OutlinedTextField(
                value = stakeAmountStr,
                onValueChange = { stakeAmountStr = it },
                label = { Text("Amount in SUI") },
                placeholder = { Text("1.0") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WeirTextPrimary,
                    unfocusedTextColor = WeirTextPrimary,
                    focusedBorderColor = WeirMint,
                    unfocusedBorderColor = WeirBorder,
                    focusedContainerColor = WeirSurfaceVariant,
                    unfocusedContainerColor = WeirSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Balance note & quick chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Balance: ${String.format("%.2f", userBalanceSui)} SUI",
                    fontSize = 11.sp,
                    color = WeirTextMuted,
                    fontFamily = FontFamily.Monospace
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickChip("25%") { stakeAmountStr = String.format("%.2f", userBalanceSui * 0.25) }
                    QuickChip("50%") { stakeAmountStr = String.format("%.2f", userBalanceSui * 0.50) }
                    QuickChip("MAX") { stakeAmountStr = String.format("%.2f", (userBalanceSui - 0.05).coerceAtLeast(0.0)) }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Yield Projection Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeirSurfaceVariant)
                    .border(1.dp, WeirBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Estimated Staking APY", color = WeirTextSecondary, fontSize = 12.sp)
                    Text(text = "8.4% APY", color = WeirMint, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Est. Monthly Reward", color = WeirTextMuted, fontSize = 11.5.sp)
                    Text(text = "+${String.format("%.4f", monthlyYield)} SUI", color = WeirMint, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Est. Annual Reward", color = WeirTextMuted, fontSize = 11.5.sp)
                    Text(text = "+${String.format("%.4f", annualYield)} SUI", color = WeirMint, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Submit Button
            Button(
                onClick = {
                    if (isValidAmount) {
                        isProcessing = true
                        onConfirmStake(stakeAmount)
                    }
                },
                enabled = isValidAmount && !isProcessing,
                colors = ButtonDefaults.buttonColors(containerColor = WeirMint, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("confirm_stake_button")
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.Black, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Delegating Stake...", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = if (isValidAmount) "Delegate $stakeAmountStr SUI to Vault" else "Enter Valid Amount",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(WeirSurfaceVariant)
            .border(1.dp, WeirBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = label, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = WeirViolet, fontWeight = FontWeight.Bold)
    }
}
