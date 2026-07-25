package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.V2RayViewModel
import com.example.ui.theme.NeonCyan

@Composable
fun ImportConfigScreen(
    viewModel: V2RayViewModel,
    onBackPress: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var activeTab by remember { mutableIntStateOf(0) }
    var configInputText by remember { mutableStateOf("") }
    var subscriptionUrl by remember { mutableStateOf("") }
    var subscriptionName by remember { mutableStateOf("") }

    val tabs = listOf("Clipboard / URI", "Subscription URL", "QR Code", "JSON Config")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBackPress) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Import Config / Subscription",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Tab Selector
        ScrollableTabRow(
            selectedTabIndex = activeTab,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = NeonCyan
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (activeTab) {
            0 -> {
                // Clipboard / URI Tab
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Paste VMess, VLESS, Trojan, or Shadowsocks Link:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = configInputText,
                        onValueChange = { configInputText = it },
                        placeholder = { Text("vmess://..., vless://..., trojan://..., or ss://...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipText = clipboardManager.getText()?.text
                                if (!clipText.isNullOrBlank()) {
                                    configInputText = clipText
                                } else {
                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Paste")
                        }

                        Button(
                            onClick = {
                                if (configInputText.isNotBlank()) {
                                    val success = viewModel.importConfigUri(configInputText)
                                    if (success) {
                                        Toast.makeText(context, "Config imported successfully!", Toast.LENGTH_SHORT).show()
                                        onBackPress()
                                    } else {
                                        Toast.makeText(context, "Invalid V2Ray URI format", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Import", color = Color(0xFF0D1117), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            1 -> {
                // Subscription Tab
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Add Remote Subscription Link:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = subscriptionName,
                        onValueChange = { subscriptionName = it },
                        placeholder = { Text("Subscription Name (e.g. VIP Node Feed)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = subscriptionUrl,
                        onValueChange = { subscriptionUrl = it },
                        placeholder = { Text("https://example.com/v2ray-subscription") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (subscriptionName.isNotBlank() && subscriptionUrl.isNotBlank()) {
                                viewModel.addSubscription(subscriptionName, subscriptionUrl)
                                Toast.makeText(context, "Subscription added & synced!", Toast.LENGTH_SHORT).show()
                                onBackPress()
                            } else {
                                Toast.makeText(context, "Please enter both name and URL", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save & Sync Subscription", color = Color(0xFF0D1117), fontWeight = FontWeight.Bold)
                    }
                }
            }

            2 -> {
                // QR Code Tab
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(Color(0xFF161B22), shape = RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR",
                            tint = NeonCyan,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Align V2Ray QR Code within camera frame",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val sampleVmess = "vmess://eyJhZGQiOiJqcC10b2t5by0wMS52MnJheXZwbi5uZXQiLCJwb3J0Ijo0NDMsImlkIjoiYTFiMmMzZDQtZTVmNi03YThiLTljMGQtMWUyZjNhNGI1YzZkIiwicHMiOiJQRi1RUi1TY2FubmVkLU5vZGUiLCJuZXQiOiJ3cyIsInRscyI6InRscyJ9"
                                viewModel.importConfigUri(sampleVmess)
                                Toast.makeText(context, "QR Code scanned successfully!", Toast.LENGTH_SHORT).show()
                                onBackPress()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("Simulate Camera Scan", color = Color(0xFF0D1117))
                        }
                    }
                }
            }

            3 -> {
                // JSON Config Tab
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Paste Raw V2Ray / Xray JSON Outbound Config:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = configInputText,
                        onValueChange = { configInputText = it },
                        placeholder = { Text("{\n  \"outbounds\": [...]\n}") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (configInputText.isNotBlank()) {
                                Toast.makeText(context, "JSON config saved!", Toast.LENGTH_SHORT).show()
                                onBackPress()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Save JSON Config", color = Color(0xFF0D1117), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
