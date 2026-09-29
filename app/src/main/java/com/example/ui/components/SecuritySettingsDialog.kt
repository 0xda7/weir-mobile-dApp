package com.example.ui.components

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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.UserSessionEntity
import com.example.data.model.SecuritySettings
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
fun SecuritySettingsDialog(
    session: UserSessionEntity?,
    settings: SecuritySettings,
    onSaveSettings: (SecuritySettings) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var requireBiometrics by remember { mutableStateOf(settings.requireBiometricsOrPin) }
    var antiPhishing by remember { mutableStateOf(settings.antiPhishingPhrase) }
    var selectedNetwork by remember { mutableStateOf(settings.selectedNetwork) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(WeirSurface)
                .border(1.dp, WeirBorder, RoundedCornerShape(16.dp))
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .testTag("security_settings_dialog")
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
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = WeirViolet,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Security & Network",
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

            // 1. Biometric / PIN Protection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(WeirSurfaceVariant)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = WeirViolet,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(text = "Biometric Signing Lock", color = WeirTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Require fingerprint/PIN before signing SUI transactions", color = WeirTextMuted, fontSize = 11.sp)
                    }
                }

                Switch(
                    checked = requireBiometrics,
                    onCheckedChange = { requireBiometrics = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = WeirBackground,
                        checkedTrackColor = WeirViolet,
                        uncheckedTrackColor = WeirSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Anti-Phishing Phrase
            Text(text = "ANTI-PHISHING PHRASE", color = WeirTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = antiPhishing,
                onValueChange = { antiPhishing = it },
                label = { Text("Secret Signing Phrase") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WeirTextPrimary,
                    unfocusedTextColor = WeirTextPrimary,
                    focusedBorderColor = WeirViolet,
                    unfocusedBorderColor = WeirBorder,
                    focusedContainerColor = WeirSurfaceVariant,
                    unfocusedContainerColor = WeirSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Shown on transaction sign prompts to verify they originate from your genuine wallet.",
                color = WeirTextMuted,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Network Selection
            Text(text = "SUI RPC NETWORK", color = WeirTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            val networks = listOf(
                "Sui Mainnet" to "https://fullnode.mainnet.sui.io:443",
                "Sui Testnet" to "https://fullnode.testnet.sui.io:443",
                "Weir Edge Node" to "https://weir.social/api"
            )

            networks.forEach { (netName, endpoint) ->
                val isSelected = selectedNetwork == netName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) WeirSurfaceVariant else WeirSurface)
                        .border(1.dp, if (isSelected) WeirViolet else WeirBorder, RoundedCornerShape(8.dp))
                        .clickable { selectedNetwork = netName }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = netName, color = if (isSelected) WeirViolet else WeirTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = endpoint, color = WeirTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(WeirMint))
                        Text(text = "38ms", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = WeirMint)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Soulbound Identity Verification Key
            if (session != null) {
                Text(text = "SOULBOUND ACCOUNT OBJECT", color = WeirTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WeirSurfaceVariant)
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Address", session.address))
                            Toast.makeText(context, "Address copied", Toast.LENGTH_SHORT).show()
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = session.address.take(18) + "..." + session.address.takeLast(10), color = WeirTextSecondary, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace)
                        Text(text = "Auth: ${session.authMethod} · Zero-Knowledge Protected", color = WeirMint, fontSize = 10.sp)
                    }
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = WeirTextMuted, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Save CTA
            Button(
                onClick = {
                    val rpc = networks.find { it.first == selectedNetwork }?.second ?: "https://fullnode.mainnet.sui.io:443"
                    onSaveSettings(
                        settings.copy(
                            requireBiometricsOrPin = requireBiometrics,
                            antiPhishingPhrase = antiPhishing,
                            selectedNetwork = selectedNetwork,
                            rpcEndpoint = rpc
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = WeirViolet, contentColor = WeirBackground),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("save_security_settings_button")
            ) {
                Text(text = "Apply Security Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}
