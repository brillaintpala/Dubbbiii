package com.brilliantpala.dubbbiii

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("dubbbiii_settings", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFB8C7FF),
                secondary = Color(0xFF8BD5CA),
                background = Color(0xFF101116),
                surface = Color(0xFF191B22)
            )) {
                DubbbiiiHome(
                    prefs.getBoolean("captions", true),
                    prefs.getBoolean("original_audio", true),
                    prefs.getBoolean("auto_load", true)
                ) { key, value -> prefs.edit().putBoolean(key, value).apply() }
            }
        }
    }
}

@Composable
private fun DubbbiiiHome(
    initialCaptions: Boolean,
    initialOriginalAudio: Boolean,
    initialAutoLoad: Boolean,
    onSettingChanged: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var captions by remember { mutableStateOf(initialCaptions) }
    var originalAudio by remember { mutableStateOf(initialOriginalAudio) }
    var autoLoad by remember { mutableStateOf(initialAutoLoad) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            selectedVideo = uri
        }
    }
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    LaunchedEffect(selectedVideo, autoLoad) {
        selectedVideo?.let {
            exoPlayer.setMediaItem(MediaItem.fromUri(it))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = autoLoad
        } ?: run {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }
    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(18.dp))
                Text("DUBBBIII", style = MaterialTheme.typography.headlineMedium)
                Text("Your video. Your language. Your control.", color = Color.LightGray)
            }
            item {
                Card {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("VIDEO PLAYER", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(10.dp))
                        if (selectedVideo == null) {
                            Column(
                                Modifier.fillMaxWidth().height(210.dp).background(Color(0xFF090A0E)),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Choose a video to start", color = Color.LightGray)
                                Spacer(Modifier.height(10.dp))
                                Button(onClick = { picker.launch(arrayOf("video/*")) }) { Text("Open video") }
                            }
                        } else {
                            AndroidView(
                                modifier = Modifier.fillMaxWidth().height(230.dp),
                                factory = { viewContext ->
                                    PlayerView(viewContext).apply {
                                        player = exoPlayer
                                        useController = true
                                    }
                                },
                                update = { it.player = exoPlayer }
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Local video loaded", color = Color(0xFF8BD5CA))
                            OutlinedButton(onClick = { picker.launch(arrayOf("video/*")) }) {
                                Text("Choose another video")
                            }
                        }
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("PLAYBACK & CAPTIONS", style = MaterialTheme.typography.titleMedium)
                        SettingSwitch("Captions", captions) {
                            captions = it; onSettingChanged("captions", it)
                        }
                        SettingSwitch("Original audio", originalAudio) {
                            originalAudio = it; onSettingChanged("original_audio", it)
                            exoPlayer.volume = if (it) 1f else 0f
                        }
                        SettingSwitch("Auto-play after loading", autoLoad) {
                            autoLoad = it; onSettingChanged("auto_load", it)
                        }
                        Text(
                            "Dubbed audio and translated captions will be added when the dubbing pipeline is connected.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("AI DUBBING", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Online NVIDIA AI and offline model processing are planned integration stages. This starter build does not yet generate dubbed audio.")
                        Spacer(Modifier.height(10.dp))
                        Text("Pipeline: transcription → translation → voice generation → synchronized playback.")
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text("MEDIA LIBRARY", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (selectedVideo == null) "No video selected yet."
                            else selectedVideo?.lastPathSegment ?: "Selected video",
                            color = Color.LightGray
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(20.dp))
                Text("Dubbbiii • Early development build", color = Color.Gray)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
