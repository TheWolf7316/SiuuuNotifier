package com.siuuunotifier.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val overlayManager = CelebrationOverlayManager(applicationContext)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                SiuuuSetupScreen(
                    onTestCelebration = { overlayManager.showCelebration() }
                )
            }
        }
    }
}

@Composable
fun SiuuuSetupScreen(onTestCelebration: () -> Unit) {
    val context = LocalContext.current
    var selectedKit by remember { mutableStateOf(PreferencesStore.getKit(context)) }
    var soundEnabled by remember { mutableStateOf(PreferencesStore.isSoundEnabled(context)) }
    var overlayEnabled by remember { mutableStateOf(PreferencesStore.isOverlayEnabled(context)) }
    var soundLabel by remember {
        mutableStateOf(
            if (PreferencesStore.getCustomSoundUri(context) != null) "Custom audio loaded"
            else "Default SIUUUUU! shout"
        )
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            PreferencesStore.setCustomSoundUri(context, uri.toString())
            soundLabel = "Custom audio loaded"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("SIUUUUU Notifier", color = Color(0xFFFACC15), fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(
            "Triggers a 16-bit Ronaldo celebration beside your battery whenever a message arrives.",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("1. Grant Permissions", fontWeight = FontWeight.Bold, color = Color.White)
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Allow Display Over Other Apps")
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enable Notification Access")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("2. Choose 16-Bit Kit", fontWeight = FontWeight.Bold, color = Color.White)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("portugal" to "Portugal", "madrid" to "White #7", "alnassr" to "Yellow #7").forEach { (key, label) ->
                        val active = selectedKit == key
                        Button(
                            onClick = {
                                selectedKit = key
                                PreferencesStore.setKit(context, key)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) Color(0xFFFACC15) else Color(0xFF1E293B),
                                contentColor = if (active) Color.Black else Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Celebration Overlay", color = Color.White, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = overlayEnabled,
                        onCheckedChange = {
                            overlayEnabled = it
                            PreferencesStore.setOverlayEnabled(context, it)
                        }
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sound Effect ($soundLabel)", color = Color.White, fontSize = 13.sp)
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = {
                            soundEnabled = it
                            PreferencesStore.setSoundEnabled(context, it)
                        }
                    )
                }
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pick Custom SIUUU MP3/WAV")
                }
            }
        }

        Button(
            onClick = onTestCelebration,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626),
                contentColor = Color.White
            )
        ) {
            Text("TEST SIUUUUU! OVERLAY", fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
    }
}
