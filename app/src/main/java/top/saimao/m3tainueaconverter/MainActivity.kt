package top.saimao.m3tainueaconverter

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import it.saimao.shan_language_tools.converters.TaiNueaConverter

val cherry = FontFamily(
    fonts = listOf(Font(R.font.cherry))
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Tai Nuea Converter") }
                    )
                }
            ) { innerPadding ->
                ConverterScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

enum class ConversionMode {
    SHN_TO_TDD,
    TDD_TO_SHN
}

@Composable
fun ConverterScreen(modifier: Modifier = Modifier) {

    val (inputText, setInputText) = remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(ConversionMode.SHN_TO_TDD) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // 🔘 Mode Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { mode = ConversionMode.SHN_TO_TDD },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == ConversionMode.SHN_TO_TDD)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Shan → Tai Nuea")
            }

            Button(
                onClick = { mode = ConversionMode.TDD_TO_SHN },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mode == ConversionMode.TDD_TO_SHN)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Tai Nuea → Shan")
            }
        }

        // 📝 Input
        Text(
            text = "Input",
            style = MaterialTheme.typography.labelLarge
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = {
                    setInputText(it)
                    outputText = if (it.isNotBlank()) {
                        if (mode == ConversionMode.SHN_TO_TDD)
                            TaiNueaConverter.shn2tdd(it)
                        else
                            TaiNueaConverter.tdd2shn(it)
                    } else ""
                },
                textStyle = TextStyle(fontFamily = cherry),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrect = false,
                    imeAction = ImeAction.Done
                ),
                placeholder = {
                    Text(
                        if (mode == ConversionMode.SHN_TO_TDD)
                            "Enter Shan text..."
                        else
                            "Enter Tai Nuea text..."
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }

        // 🔽 Arrow
        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(32.dp)
                .align(Alignment.CenterHorizontally)
        )

        // 📤 Output
        Text(
            text = "Output",
            style = MaterialTheme.typography.labelLarge
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Crossfade(targetState = outputText) { text ->
                TextField(
                    value = text,
                    onValueChange = {},
                    readOnly = true,
                    textStyle = TextStyle(fontFamily = cherry),
                    placeholder = {
                        Text(
                            if (mode == ConversionMode.SHN_TO_TDD)
                                "Tai Nuea result..."
                            else
                                "Shan result..."
                        )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }

        ActionSection(
            text = outputText,
            onClear = {
                setInputText("")
                outputText = ""
            }
        )
    }
}

@Composable
fun ActionSection(
    text: String,
    onClear: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current
    val context = LocalContext.current

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // 📋 Copy Button
        Button(
            onClick = {
                clipboardManager.setText(AnnotatedString(text))
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Face, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Copy")
        }

        // 🔗 Share Button
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(
                    Intent.createChooser(intent, "Share text via")
                )
            },
            enabled = text.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Share, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Share")
        }

        // 🧹 Clear Button
        OutlinedButton(
            onClick = onClear,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear")
        }
    }
}