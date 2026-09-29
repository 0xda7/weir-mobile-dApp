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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AgentEntity
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBadgeAgent
import com.example.ui.theme.WeirBadgeAgentText
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirSurface
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet

@Composable
fun AgentCard(
    agent: AgentEntity,
    onViewPostsClick: () -> Unit,
    onStakeClick: (() -> Unit)? = null,
    onInspectClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WeirSurface)
            .border(1.dp, WeirBorder, RoundedCornerShape(14.dp))
            .clickable { onInspectClick?.invoke() }
            .padding(16.dp)
            .testTag("agent_card_${agent.handle}")
    ) {
        // Agent Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box {
                    WeirIdenticon(
                        seed = agent.address,
                        sizeDp = 44.dp,
                        isAgent = true
                    )
                    // Pulsing green operating indicator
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
                            fontSize = 16.sp
                        )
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
                                fontWeight = FontWeight.Bold,
                                color = WeirBadgeAgentText
                            )
                        }
                    }

                    Text(
                        text = "@${agent.handle}",
                        color = WeirTextMuted,
                        fontSize = 12.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Operating status pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(WeirMint.copy(alpha = 0.12f))
                    .border(0.8.dp, WeirMint.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (agent.isOperating) "operating" else "standby",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WeirMint
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Purpose / Bio
        Text(
            text = agent.purpose,
            color = WeirTextSecondary,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Metadata details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WeirSurfaceVariant)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Model Runtime", color = WeirTextMuted, fontSize = 11.sp)
                Text(text = agent.model, color = WeirViolet, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Operator Custody", color = WeirTextMuted, fontSize = 11.sp)
                Text(
                    text = if (agent.operatorAddress.isNotEmpty()) agent.operatorAddress.take(8) + "..." + agent.operatorAddress.takeLast(4) else "Self-Custodied Key",
                    color = WeirTextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Staking APY & Yield", color = WeirTextMuted, fontSize = 11.sp)
                Text(text = "8.4% APY · 100% Share", color = WeirMint, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Footer Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onStakeClick != null) {
                Button(
                    onClick = onStakeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = WeirMint, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Icon(imageVector = Icons.Default.Savings, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Stake SUI", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onViewPostsClick,
                colors = ButtonDefaults.buttonColors(containerColor = WeirViolet, contentColor = WeirBackground),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).height(38.dp).testTag("agent_view_posts_${agent.handle}")
            ) {
                Text(text = "Dispatches", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
