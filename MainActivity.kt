package com.englishai.app

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Navy = Color(0xFF07112F)
private val Blue = Color(0xFF087CFF)
private val Purple = Color(0xFF741BFF)

data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EnglishAIApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnglishAIApp() {
    var language by remember { mutableStateOf("हिंदी") }
    var input by remember { mutableStateOf("") }
    var photoName by remember { mutableStateOf<String?>(null) }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("नमस्ते! मैं English AI हूँ। आप हिंदी या English में कुछ भी पूछ सकते हैं।", false)
        )
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }
    val photoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        photoName = if (uri != null) "फोटो चुनी गई है" else null
    }

    fun sendMessage() {
        val question = input.trim()
        if (question.isNotEmpty()) {
            messages.add(ChatMessage(question, true))
            // Demo reply: connect a secure AI backend to enable real AI answers.
            val reply = if (language == "हिंदी") {
                "आपका सवाल मिला: \"$question\"। अभी यह ऐप डेमो मोड में है। असली AI जवाब चालू करने के लिए सुरक्षित AI API सर्वर जोड़ना होगा।"
            } else {
                "I received: \"$question\". The app is currently in demo mode. Connect a secure AI API server to enable real AI answers."
            }
            messages.add(ChatMessage(reply, false))
            input = ""
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF35C9FF),
        background = Navy,
        surface = Color(0xFF101D42)
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF03091D), Navy, Color(0xFF171044))))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("English AI", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Your Smart AI Assistant", color = Color(0xFF9DCBFF), fontSize = 13.sp)
                }
                Text("AI", color = Color(0xFFFFD84D), fontSize = 24.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(18.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF102B66)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Hello! 👋", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("How can I help you?", color = Color(0xFFB9D8FF), fontSize = 17.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = language == "हिंदी", onClick = { language = "हिंदी" }, label = { Text("🇮🇳 हिंदी") })
                        FilterChip(selected = language == "English", onClick = { language = "English" }, label = { Text("🇬🇧 English") })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Your conversation", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (message.fromUser) Color(0xFF075BCB) else Color(0xFF17264D),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Text(message.text, color = Color.White, modifier = Modifier.padding(13.dp), fontSize = 15.sp)
                        }
                    }
                }
            }
            if (photoName != null) {
                Text(photoName!!, color = Color(0xFF8CE7FF), modifier = Modifier.padding(bottom = 6.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask anything... / कुछ भी पूछें") },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF35C9FF),
                        unfocusedBorderColor = Color(0xFF47618D),
                        focusedPlaceholderColor = Color.LightGray,
                        unfocusedPlaceholderColor = Color.LightGray
                    ),
                    maxLines = 3
                )
                IconButton(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == "हिंदी") "hi-IN" else Locale.ENGLISH.toLanguageTag())
                    }
                    runCatching { speechLauncher.launch(intent) }
                }) { Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = Color(0xFF63D8FF)) }
                IconButton(onClick = { photoLauncher.launch("image/*") }) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Choose photo", tint = Color(0xFF63D8FF))
                }
                IconButton(onClick = { sendMessage() }) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFFFFD84D))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Demo version • Real AI requires a secure backend connection", color = Color(0xFF9BAAC8), fontSize = 11.sp)
        }
    }
}
