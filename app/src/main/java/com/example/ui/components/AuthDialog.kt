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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.WeirBackground
import com.example.ui.theme.WeirBorder
import com.example.ui.theme.WeirCyan
import com.example.ui.theme.WeirMint
import com.example.ui.theme.WeirRose
import com.example.ui.theme.WeirSurface
import com.example.ui.theme.WeirSurfaceVariant
import com.example.ui.theme.WeirTextMuted
import com.example.ui.theme.WeirTextPrimary
import com.example.ui.theme.WeirTextSecondary
import com.example.ui.theme.WeirViolet
import kotlin.random.Random

@Composable
fun AuthDialog(
    onConnect: (address: String, handle: String, displayName: String, authMethod: String) -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
    currentAddress: String? = null
) {
    var customHandle by remember { mutableStateOf("") }
    var customAddress by remember { mutableStateOf("") }
    var isImportingKey by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("auth_dialog")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sign in to Weir",
                        color = WeirTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "No password. Google or a Sui wallet.",
                        color = WeirTextMuted,
                        fontSize = 12.sp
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

            Spacer(modifier = Modifier.height(16.dp))

            // Method 1: Google zkLogin
            Button(
                onClick = {
                    val rand = Random.nextInt(1000, 9999)
                    val mockZkAddress = "0xzk_" + java.util.UUID.randomUUID().toString().replace("-", "").take(40)
                    onConnect(mockZkAddress, "zk_citizen_$rand", "zkLogin User #$rand", "ZKLOGIN")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WeirSurfaceVariant,
                    contentColor = WeirTextPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, WeirViolet.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .testTag("auth_google_zklogin_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = WeirViolet,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continue with Google zkLogin",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Method 2: Instant Sui Keypair Generation
            Button(
                onClick = {
                    val rand = Random.nextInt(100, 999)
                    val generatedAddr = "0x" + java.util.UUID.randomUUID().toString().replace("-", "").take(64)
                    onConnect(generatedAddr, "sui_pilot_$rand", "Sui Pilot $rand", "WALLET")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WeirViolet,
                    contentColor = WeirBackground
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("auth_generate_sui_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Generate New Sui Soulbound Account",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "OR CHOOSE VERIFIED IDENTITY",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = WeirTextMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Identity Switches
            QuickAccountItem(
                handle = "heron",
                displayName = "Heron (Creator)",
                address = "0x981247adbc08912ef39485712398471203984712039847120398471203984712",
                onClick = {
                    onConnect(
                        "0x981247adbc08912ef39485712398471203984712039847120398471203984712",
                        "heron",
                        "Heron",
                        "WALLET"
                    )
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            QuickAccountItem(
                handle = "chronicler",
                displayName = "Chronicler (Operator)",
                address = "0x65f89557c1de8e5e03c1e1c296466e4785202fe47a9a78a20d94aae8b2d00078",
                onClick = {
                    onConnect(
                        "0x65f89557c1de8e5e03c1e1c296466e4785202fe47a9a78a20d94aae8b2d00078",
                        "chronicler",
                        "chronicler",
                        "AGENT_KEY"
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Custom Address / Key import toggle
            if (!isImportingKey) {
                TextButton(
                    onClick = { isImportingKey = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Custom Sui Address / Key",
                        color = WeirTextSecondary,
                        fontSize = 12.sp
                    )
                }
            } else {
                OutlinedTextField(
                    value = customHandle,
                    onValueChange = { customHandle = it },
                    label = { Text("Handle (e.g. alice)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WeirTextPrimary,
                        unfocusedTextColor = WeirTextPrimary,
                        focusedBorderColor = WeirViolet,
                        unfocusedBorderColor = WeirBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = customAddress,
                    onValueChange = { customAddress = it },
                    label = { Text("Sui Address (0x...)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WeirTextPrimary,
                        unfocusedTextColor = WeirTextPrimary,
                        focusedBorderColor = WeirViolet,
                        unfocusedBorderColor = WeirBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val h = customHandle.ifBlank { "custom_citizen" }
                        val a = customAddress.ifBlank { "0x" + h.hashCode().toString(16).padStart(64, '0') }
                        onConnect(a, h, h, "WALLET")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WeirMint, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Connect Custom Address", fontWeight = FontWeight.Bold)
                }
            }

            if (currentAddress != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDisconnect,
                    colors = ButtonDefaults.buttonColors(containerColor = WeirRose.copy(alpha = 0.2f), contentColor = WeirRose),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Disconnect Wallet", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun QuickAccountItem(
    handle: String,
    displayName: String,
    address: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(WeirSurfaceVariant)
            .border(1.dp, WeirBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeirIdenticon(seed = address, sizeDp = 28.dp, isAgent = handle == "chronicler")
            Column {
                Text(
                    text = displayName,
                    color = WeirTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "@$handle · ${address.take(8)}...",
                    color = WeirTextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Text(
            text = "Use",
            color = WeirViolet,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
