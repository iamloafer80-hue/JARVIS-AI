package com.jarvis.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Bg = Color(0xFF05070B)
private val Panel = Color(0xFF111722)
private val Cyan = Color(0xFF00D9FF)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingListen by mutableStateOf(false)
    private var recognizedText by mutableStateOf("")

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            recognizedText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull().orEmpty()
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) startSpeechRecognition() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent {
            var input by remember { mutableStateOf("") }
            var reply by remember { mutableStateOf("नमस्ते सर। JARVIS तैयार है।") }
            var history by remember { mutableStateOf(listOf("JARVIS: नमस्ते सर। मैं आपकी क्या मदद करूँ?")) }

            LaunchedEffect(recognizedText) {
                if (recognizedText.isNotBlank()) {
                    input = recognizedText
                    recognizedText = ""
                }
            }

            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Cyan,
                onBackground = Color.White, onSurface = Color.White
            )) {
                Column(
                    Modifier.fillMaxSize().background(Bg).padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(18.dp))
                    Text("J.A.R.V.I.S", color = Cyan, fontSize = 28.sp)
                    Text("PERSONAL AI ASSISTANT", color = Color.Gray, fontSize = 11.sp)
                    Spacer(Modifier.height(22.dp))
                    Box(
                        Modifier.size(150.dp).background(Color(0xFF0B2430), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("J", color = Cyan, fontSize = 76.sp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(reply, color = Color.White, fontSize = 17.sp)
                    Spacer(Modifier.height(18.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { line ->
                            Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                                Text(line, Modifier.fillMaxWidth().padding(12.dp), color = Color.White)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("हिंदी या English में लिखें…") },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan, unfocusedBorderColor = Color.DarkGray
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { requestMic() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF123344))
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice")
                            Spacer(Modifier.width(6.dp)); Text("बोलें")
                        }
                        Button(
                            onClick = {
                                val command = input.trim()
                                if (command.isNotEmpty()) {
                                    val answer = handleCommand(command)
                                    reply = answer
                                    history = history + "आप: $command" + "JARVIS: $answer"
                                    speak(answer)
                                    input = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send")
                            Spacer(Modifier.width(6.dp)); Text("भेजें")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Voice features require Android speech services and microphone permission.",
                        color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale("hi", "IN")
        }
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun requestMic() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED) startSpeechRecognition()
        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS को अपना आदेश दें")
        }
        try { speechLauncher.launch(intent) }
        catch (_: Exception) { speak("इस फोन में speech recognition उपलब्ध नहीं है।") }
    }

    private fun handleCommand(raw: String): String {
        val command = raw.lowercase(Locale.ROOT)
        if (command.contains("google") || command.contains("सर्च") ||
            command.contains("खोज") || command.contains("search")) {
            val query = raw.replace(Regex("(?i)google|search|सर्च|खोजो|खोज"), "").trim()
            val q = if (query.isBlank()) raw else query
            startActivity(Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", q))
            return "ठीक है सर, वेब सर्च खोल रहा हूँ।"
        }
        if (command.contains("youtube")) {
            openUrl("https://www.youtube.com")
            return "YouTube खोल रहा हूँ।"
        }
        if (command.contains("chrome")) {
            openUrl("https://www.google.com")
            return "ब्राउज़र खोल रहा हूँ।"
        }
        if (command.contains("समय") || command.contains("time")) {
            val now = java.text.SimpleDateFormat("hh:mm a", Locale("hi", "IN")).format(java.util.Date())
            return "अभी समय है $now"
        }
        if (command.contains("नमस्ते") || command.contains("hello") || command.contains("हेलो"))
            return "नमस्ते सर। बताइए, मैं क्या कर सकता हूँ?"
        return "मैंने आपका आदेश सुना: $raw। इस काम के लिए अगले चरण में AI backend जोड़ना होगा।"
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
