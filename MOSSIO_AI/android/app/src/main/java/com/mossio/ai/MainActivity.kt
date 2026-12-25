package com.mossio.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mossio.ai.data.ApiClient
import com.mossio.ai.data.ApiTurn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ChatMessage(val id: Int, val text: String, val fromUser: Boolean)

@Composable
private fun MossioApp() {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1500)
        showSplash = false
    }
    if (showSplash) {
        MossioSplash()
    } else {
        MossioChat()
    }
}

@Composable
private fun MossioSplash() {
    val navy = Color(0xFF080D1C)
    Box(
        modifier = Modifier.fillMaxSize().background(navy),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.mossio_ai_splash),
            contentDescription = "MOSSIO AI splash screen",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0.0f to Color(0x22080D1C),
                    0.55f to Color.Transparent,
                    1.0f to Color(0xCC080D1C)
                )
            )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier.fillMaxSize().padding(bottom = 54.dp)
        ) {
            Text(
                "MOSSIO AI",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "YOUR IDEAS. AMPLIFIED.",
                color = Color(0xFF69B8FF),
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MossioApp() }
    }
}

@Composable
private fun MossioChat() {
    val navy = Color(0xFF080D1C)
    val panel = Color(0xFF111A31)
    val blue = Color(0xFF39A7FF)
    val violet = Color(0xFF9874FF)
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var nextId by remember { mutableIntStateOf(1) }
    val messages = remember { mutableStateListOf(ChatMessage(0, "سلام! من MOSSIO AI هستم. چه کاری از دستم برمیاد؟", false)) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun send() {
        val prompt = input.trim()
        if (prompt.isEmpty() || busy) return
        val context = messages.map { ApiTurn(if (it.fromUser) "user" else "model", it.text) }.takeLast(20)
        messages.add(ChatMessage(nextId++, prompt, true))
        input = ""
        error = null
        busy = true
        scope.launch {
            try {
                messages.add(ChatMessage(nextId++, ApiClient.sendMessage(prompt, context), false))
            } catch (e: Exception) {
                error = e.message ?: "ارتباط با سرور برقرار نشد."
            } finally { busy = false }
        }
    }

    LaunchedEffect(messages.size, busy, error) {
        val count = messages.size + if (busy || error != null) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    MaterialTheme(colorScheme = darkColorScheme(background = navy, surface = panel, primary = blue, secondary = violet)) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF101A35), navy, Color(0xFF080B16))))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MOSSIO AI", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("YOUR IDEAS. AMPLIFIED.", color = blue, fontSize = 10.sp, letterSpacing = 1.5.sp)
                }
                Surface(color = Color(0xFF18294A), shape = CircleShape) {
                    Text("0.1 BETA", color = violet, modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start) {
                        Surface(
                            color = if (msg.fromUser) Color(0xFF173B65) else panel,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Text(msg.text, color = Color.White, modifier = Modifier.padding(14.dp), fontSize = 15.sp, lineHeight = 23.sp)
                        }
                    }
                }
                if (busy) item { Text("MOSSIO در حال فکر کردنه…", color = violet, fontSize = 13.sp) }
                error?.let { problem -> item { Text(problem, color = Color(0xFFFF8B8B), fontSize = 12.sp) } }
            }
            Row(
                Modifier.fillMaxWidth().background(panel, RoundedCornerShape(24.dp)).padding(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
                    placeholder = { Text("پیامت رو بنویس…", color = Color(0xFF9AA8C4)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent, focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White, cursorColor = blue,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                    ),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() })
                )
                Button(
                    onClick = { send() }, enabled = !busy && input.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = blue, disabledContainerColor = Color(0xFF33435C)),
                    shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) { Text("ارسال", color = Color(0xFF07111F), fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            Text("MOSSIO AI  •  BUILT TO GROW", color = Color(0xFF7583A5), fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
