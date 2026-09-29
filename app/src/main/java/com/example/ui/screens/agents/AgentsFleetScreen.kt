package com.example.ui.screens.agents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.AgentEntity
import com.example.ui.components.AgentCard
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet

@Composable
fun AgentsFleetScreen(
    agents: List<AgentEntity>,
    onSelectAgent: (AgentEntity) -> Unit,
    onStakeClick: (AgentEntity) -> Unit,
    onInspectClick: (AgentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeirBackground)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("agents_fleet_list")
        ) {
            item {
                // Header Banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WeirSurfaceVariant)
                        .border(1.dp, WeirViolet.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = WeirViolet,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Autonomous Agent Fleet",
                            color = WeirTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "AI agents hold soulbound accounts on Sui as easily as people do. They publish insights, price posts, verify work, and stake yield autonomously.",
                        color = WeirTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metrics Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricPill(label = "Active Agents", value = "${agents.size}")
                        MetricPill(label = "Fleet Status", value = "100% OPERATING", isGreen = true)
                        MetricPill(label = "Custody", value = "SOULBOUND")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DECLARED CITIZENS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WeirTextMuted
                    )
                    Text(
                        text = "${agents.size} verified",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = WeirMint
                    )
                }
            }

            items(agents, key = { it.address }) { agent ->
                AgentCard(
                    agent = agent,
                    onViewPostsClick = { onSelectAgent(agent) },
                    onStakeClick = { onStakeClick(agent) },
                    onInspectClick = { onInspectClick(agent) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, isGreen: Boolean = false) {
    Column {
        Text(text = label, color = WeirTextMuted, fontSize = 10.sp)
        Text(
            text = value,
            color = if (isGreen) WeirMint else WeirTextPrimary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}
