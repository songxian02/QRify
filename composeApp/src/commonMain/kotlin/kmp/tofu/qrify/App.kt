package kmp.tofu.qrify

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import qrgenerator.QRCodeImage

private val NavyBlue = Color(0xFF1A237E)
private val LightNavy = Color(0xFF3F51B5)
private val NavyAccent = Color(0xFF303F9F)
private val LightBlue = Color(0xFFE8EAF6)

@Composable
@Preview
fun App() {
    // Create custom dark color scheme for Material3
    val navyTheme = darkColorScheme(
        primary = NavyBlue,
        secondary = LightNavy,
        tertiary = NavyAccent,
        background = Color(0xFF0A0E27),
        surface = Color(0xFF1E2147),
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color.White,
        onSurface = Color.White
    )

    MaterialTheme(colorScheme = navyTheme) {
        var userInput by remember { mutableStateOf("") }
        var qrCodeUrl by remember { mutableStateOf("") }
        var shouldGenerateQR by remember { mutableStateOf(false) }
        var isGenerating by remember { mutableStateOf(false) }

        val scope = rememberCoroutineScope()

        // URL validation function
        fun isValidUrl(url: String): Boolean {
            return try {
                val trimmedUrl = url.trim()
                // Check if it's a valid URL pattern
                val urlPattern = Regex(
                    "^(https?://)?" + // Optional protocol
                            "([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}" + // Domain
                            "(/.*)?$" // Optional path
                )
                urlPattern.matches(trimmedUrl) ||
                        // Also allow simple domain patterns like "google.com"
                        Regex("^[a-zA-Z0-9-]+\\.[a-zA-Z]{2,}(/.*)?$").matches(trimmedUrl)
            } catch (e: Exception) {
                false
            }
        }

        val isUrlValid = isValidUrl(userInput)

        // Animation states
        val buttonScale by animateFloatAsState(
            targetValue = if (isUrlValid) 1f else 0.95f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "button_scale"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A0E27),
                            Color(0xFF1A237E),
                            Color(0xFF0A0E27)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                Spacer(modifier = Modifier.height(24.dp))

                // Animated Header
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = tween(1000)
                    ) + fadeIn(animationSpec = tween(1000))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "QR Code Generator",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Create QR codes instantly",
                            style = MaterialTheme.typography.titleMedium,
                            color = LightBlue
                        )
                    }
                }

                // Input Field Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E2147)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        OutlinedTextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            label = { Text("Enter valid URL", color = LightBlue) },
                            placeholder = { Text("https://google.com", color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Go
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    if (isUrlValid && !isGenerating) {
                                        scope.launch {
                                            isGenerating = true
                                            qrCodeUrl = userInput
                                            shouldGenerateQR = true
                                            delay(300)
                                            isGenerating = false
                                        }
                                    }
                                }
                            ),
                            singleLine = true,
                            isError = userInput.isNotEmpty() && !isUrlValid,
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = if (userInput.isNotEmpty() && !isUrlValid) Color.Red else LightNavy,
                                unfocusedIndicatorColor = if (userInput.isNotEmpty() && !isUrlValid) Color.Red else NavyAccent,
                                cursorColor = LightNavy,
                                errorIndicatorColor = Color.Red
                            ),
                            trailingIcon = {
                                if (userInput.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            userInput = ""
                                            shouldGenerateQR = false
                                            qrCodeUrl = ""
                                        }
                                    ) {
                                        Text(
                                            text = "✕",
                                            color = LightBlue,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }
                            }
                        )

                        // Error message for invalid URL
                        if (userInput.isNotEmpty() && !isUrlValid) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Please enter a valid URL (e.g., https://google.com)",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Generate Button with Animation
                Button(
                    onClick = {
                        if (!isGenerating) {
                            scope.launch {
                                isGenerating = true
                                // Update QR code URL immediately
                                qrCodeUrl = userInput
                                shouldGenerateQR = isUrlValid
                                // Simulate generation delay for better UX
                                delay(300)
                                isGenerating = false
                            }
                        }
                    },
                    enabled = isUrlValid && !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .scale(buttonScale),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightNavy,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(28.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = if (isGenerating) "Generating..." else "Generate QR Code",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // QR Code Display with Animation
                AnimatedVisibility(
                    visible = shouldGenerateQR && qrCodeUrl.isNotEmpty(),
                    enter = scaleIn(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { /* Add functionality like save/share */ },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            // Add key to force recomposition when URL changes
                            key(qrCodeUrl) {
                                QRCodeImage(
                                    url = qrCodeUrl,
                                    contentScale = ContentScale.Fit,
                                    contentDescription = "Generated QR Code for $qrCodeUrl",
                                    modifier = Modifier
                                        .size(220.dp)
                                        .padding(8.dp),
                                    onSuccess = { qrImage ->
                                        println("QR Code generated successfully for: $qrCodeUrl")
                                    }
                                )
                            }
                        }
                    }
                }

                // URL Display
                AnimatedVisibility(
                    visible = shouldGenerateQR && qrCodeUrl.isNotEmpty(),
                    enter = slideInVertically(
                        initialOffsetY = { it },
                        animationSpec = tween(600)
                    ) + fadeIn()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF1E2147)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "QR Code for: $qrCodeUrl",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = LightBlue,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}