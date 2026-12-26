package com.shuvo.banglishtrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BanglishTrainerScreen()
            }
        }
    }
}

private val levels = listOf(
    "ami banglay kotha boli",
    "tumi kemon acho bondhu",
    "ajke akash khub sundor",
    "amar sonar bangla ami tomai valobashi"
)

private fun targetForLevel(level: Int): String {
    val idx = (level - 1).coerceAtLeast(0)
    return if (idx < levels.size) {
        levels[idx]
    } else {
        "level $level practice banglish typing"
    }
}

private fun filterEnglishOnly(input: String): String {
    return input.filter { ch ->
        ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == ' '
    }
}

@Composable
fun BanglishTrainerScreen() {
    var level by remember { mutableIntStateOf(1) }
    var typed by remember { mutableStateOf("") }
    val target = targetForLevel(level)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "BanglishTrainer • Level $level / 150",
            style = MaterialTheme.typography.titleMedium
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = buildAnnotatedString {
                    target.forEachIndexed { i, ch ->
                        val color = when {
                            i >= typed.length -> Color.Gray
                            typed[i].lowercaseChar() == ch.lowercaseChar() -> Color(0xFF1B5E20)
                            else -> Color(0xFFB71C1C)
                        }
                        withStyle(SpanStyle(color = color)) {
                            append(ch)
                        }
                    }
                },
                fontSize = 20.sp,
                lineHeight = 28.sp,
                maxLines = 2,
                modifier = Modifier.padding(14.dp)
            )
        }

        OutlinedTextField(
            value = typed,
            onValueChange = { raw ->
                val clean = filterEnglishOnly(raw).take(target.length)
                typed = clean
                if (clean.equals(target, ignoreCase = true) && level < 150) {
                    level += 1
                    typed = ""
                }
            },
            label = { Text("Type English / Banglish only") },
            singleLine = false,
            maxLines = 2,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    typed = ""
                    if (level < 150) level += 1
                }
            ) {
                Text("Next Level")
            }
            OutlinedButton(onClick = { typed = "" }) {
                Text("Clear")
            }
        }
    }
}
