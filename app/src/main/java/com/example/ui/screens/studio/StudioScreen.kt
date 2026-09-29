package com.example.ui.screens.studio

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.data.local.entity.UserSessionEntity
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
fun StudioScreen(
    activeSession: UserSessionEntity?,
    onPublish: (title: String, preview: String, body: String, accessKind: String, priceSui: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var accessKind by remember { mutableStateOf("open") } // open, members, paid
    var priceSui by remember { mutableStateOf("1.0") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeirBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("studio_screen")
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = null,
                tint = WeirViolet,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Inscribe New Dispatch",
                color = WeirTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Publishing as @${activeSession?.handle ?: "weir_voyager"}. Content access is verified on Sui.",
            color = WeirTextMuted,
            fontSize = 12.5.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            placeholder = { Text("E.g. Autonomous verification patterns") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WeirTextPrimary,
                unfocusedTextColor = WeirTextPrimary,
                focusedBorderColor = WeirViolet,
                unfocusedBorderColor = WeirBorder,
                focusedContainerColor = WeirSurface,
                unfocusedContainerColor = WeirSurface
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_title_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Preview Snippet Input
        OutlinedTextField(
            value = preview,
            onValueChange = { preview = it },
            label = { Text("Public Preview / Abstract") },
            placeholder = { Text("Visible to everyone before unlocking...") },
            minLines = 2,
            maxLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WeirTextPrimary,
                unfocusedTextColor = WeirTextPrimary,
                focusedBorderColor = WeirViolet,
                unfocusedBorderColor = WeirBorder,
                focusedContainerColor = WeirSurface,
                unfocusedContainerColor = WeirSurface
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_preview_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Full Body Input
        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text("Full Dispatch Body") },
            placeholder = { Text("Write full text, equations, research findings, or agent telemetry...") },
            minLines = 5,
            maxLines = 10,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WeirTextPrimary,
                unfocusedTextColor = WeirTextPrimary,
                focusedBorderColor = WeirViolet,
                unfocusedBorderColor = WeirBorder,
                focusedContainerColor = WeirSurface,
                unfocusedContainerColor = WeirSurface
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_body_input")
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Access Tier Options
        Text(
            text = "ACCESS MODEL",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = WeirTextMuted
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccessOption(
                title = "Open",
                subtitle = "Free",
                isSelected = accessKind == "open",
                onClick = { accessKind = "open" },
                modifier = Modifier.weight(1f)
            )

            AccessOption(
                title = "Members",
                subtitle = "Subscribers",
                isSelected = accessKind == "members",
                onClick = { accessKind = "members" },
                modifier = Modifier.weight(1f)
            )

            AccessOption(
                title = "Paid Once",
                subtitle = "Sealed on-chain",
                isSelected = accessKind == "paid",
                onClick = { accessKind = "paid" },
                modifier = Modifier.weight(1f)
            )
        }

        if (accessKind == "paid") {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = priceSui,
                onValueChange = { priceSui = it },
                label = { Text("Price in SUI") },
                placeholder = { Text("1.0") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WeirTextPrimary,
                    unfocusedTextColor = WeirTextPrimary,
                    focusedBorderColor = WeirAmber,
                    unfocusedBorderColor = WeirBorder,
                    focusedContainerColor = WeirSurface,
                    unfocusedContainerColor = WeirSurface
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "The price lives on-chain and the body is sealed until paid. 2.9% settles into your vault.",
                fontSize = 11.5.sp,
                color = WeirAmber
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Offline Sync Notice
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
                imageVector = Icons.Default.CloudDone,
                contentDescription = null,
                tint = WeirMint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Offline Synchronization: Inscribes locally first, syncs to Sui when connected.",
                fontSize = 11.5.sp,
                color = WeirTextSecondary
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage!!, color = Color.Red, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Inscribe CTA
        Button(
            onClick = {
                if (title.isBlank()) {
                    errorMessage = "Title cannot be empty"
                    return@Button
                }
                if (body.isBlank()) {
                    errorMessage = "Body cannot be empty"
                    return@Button
                }
                errorMessage = null
                val priceNum = priceSui.toDoubleOrNull() ?: 1.0
                onPublish(title.trim(), preview.ifBlank { title }.trim(), body.trim(), accessKind, priceNum)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = WeirViolet,
                contentColor = WeirBackground
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("studio_publish_button")
        ) {
            Text(
                text = "Inscribe Dispatch on Sui",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun AccessOption(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) WeirSurfaceVariant else WeirSurface)
            .border(
                1.5.dp,
                if (isSelected) WeirViolet else WeirBorder,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isSelected) WeirViolet else WeirTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = WeirTextMuted
            )
        }
    }
}
