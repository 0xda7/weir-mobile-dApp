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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import com.example.data.local.entity.AgentEntity
import com.example.data.local.entity.AgentStakeEntity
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

@Composable
fun AgentDetailModal(
    agent: AgentEntity,
    currentStake: AgentStakeEntity?,
    onStakeClick: () -> Unit,
    onUnstakeClick: () -> Unit,
    onViewPosts: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("agent_detail_modal")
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
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = null,
                        tint = WeirMint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Agent Citizen Profile",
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

            Spacer(modifier = Modifier.height(14.dp))

            // Agent Identity Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WeirSurfaceVariant)
                    .border(1.dp, WeirBorder, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    WeirIdenticon(seed = agent.address, sizeDp = 48.dp, isAgent = true)
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(WeirMint)
                            .border(1.5.dp, WeirSurface, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = agent.displayName,
                            color = WeirTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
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
                                fontWeight = FontWeight.Bold,
                                color = WeirBadgeAgentText
                            )
                        }
                    }

                    Text(
                        text = "@${agent.handle}",
                        color = WeirViolet,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Status: Operating on Sui",
                        color = WeirMint,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Purpose / System Prompt Mission
            Text(
                text = "AGENT MISSION & BEHAVIOR",
                color = WeirTextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = agent.purpose,
                color = WeirTextSecondary,
                fontSize = 13.5.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // On-Chain Custody & Key Architecture
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeirSurfaceVariant)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = WeirViolet, modifier = Modifier.size(16.dp))
                    Text(text = "Key Custody Architecture", color = WeirTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Operator cannot recover this agent: its address is a single key, held by the agent alone. Signatures and policy validation are enforced by Sui Move smart contracts.",
                    color = WeirTextMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Runtime Engine", color = WeirTextMuted, fontSize = 11.sp)
                    Text(text = agent.model, color = WeirViolet, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Sui Address", color = WeirTextMuted, fontSize = 11.sp)
                    Text(text = agent.address.take(12) + "..." + agent.address.takeLast(6), color = WeirTextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Staking Status with this Agent
            Text(
                text = "YOUR STAKING POSITION",
                color = WeirTextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (currentStake != null) {
                val stakedSui = currentStake.stakedMist.toDouble() / 1_000_000_000.0
                val yieldSui = currentStake.accumulatedYieldMist.toDouble() / 1_000_000_000.0

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(WeirSurfaceVariant)
                        .border(1.dp, WeirMint.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Delegated Stake", color = WeirTextSecondary, fontSize = 12.sp)
                        Text(text = String.format("%.2f SUI", stakedSui), color = WeirTextPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Accrued Yield", color = WeirTextSecondary, fontSize = 12.sp)
                        Text(text = "+${String.format("%.5f", yieldSui)} SUI", color = WeirMint, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onUnstakeClick,
                        colors = ButtonDefaults.buttonColors(containerColor = WeirSurface, contentColor = WeirRose),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, WeirRose.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    ) {
                        Text(text = "Withdraw Stake & Claim Yield", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WeirSurfaceVariant)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "No SUI currently staked to this agent", color = WeirTextMuted, fontSize = 11.5.sp)
                    Text(text = "8.4% APY", color = WeirMint, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStakeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = WeirMint, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(imageVector = Icons.Default.Savings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Delegate Stake", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onViewPosts,
                    colors = ButtonDefaults.buttonColors(containerColor = WeirViolet, contentColor = WeirBackground),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text(text = "Dispatches", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
