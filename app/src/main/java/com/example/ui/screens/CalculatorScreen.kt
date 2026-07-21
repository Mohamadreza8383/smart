package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.VaultViewModel
import com.example.ui.theme.ImmersiveBackground
import com.example.ui.theme.ImmersiveActionText

@Composable
fun CalculatorScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val input by viewModel.calcInput.collectAsState()
    val result by viewModel.calcResult.collectAsState()
    val isPasswordSet by viewModel.isPasswordSetState.collectAsState()
    val setupStep by viewModel.setupStep.collectAsState()

    val buttons = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // High-fidelity Luxury Obsidian Dark Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF050508),
                            Color(0xFF0A0A10),
                            Color(0xFF030305)
                        )
                    )
                )
        ) {
            // Sleek ambient security-glow effects
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1E9D4EDD), Color.Transparent),
                                radius = size.minDimension * 0.9f
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.25f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x1400F5D4), Color.Transparent),
                                radius = size.minDimension * 0.8f
                            ),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.75f)
                        )
                    }
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Upper instruction bar (Cyan/Purple Cyberpunk Badge)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isPasswordSet) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x1A9D4EDD))
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0x409D4EDD), Color(0x1000F5D4))
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = Color(0xFF00F5D4),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = when {
                                    setupStep == VaultViewModel.SetupStep.ENTER_PIN -> {
                                        "برای راه‌اندازی، ۴ تا ۸ رقم وارد کرده و = را بزنید"
                                    }
                                    setupStep == VaultViewModel.SetupStep.CONFIRM_PIN -> {
                                        "مجدداً همان رقم‌ها را برای تأیید وارد کرده و = را بزنید"
                                    }
                                    else -> ""
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Calculation Screen Display Area (Glassy Backdrop Panel)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Typing sequence
                Text(
                    text = input.ifEmpty { "0" },
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_display_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Evaluated result
                Text(
                    text = result,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF00F5D4), // Clean glow tone
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_display_result")
                )
            }

            // Keypad grid wrapped in an immersive glassmorphic panel
            val keypadBgBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x1C0C0C12),
                    Color(0x2E050508)
                )
            )
            val keypadBorderBrush = Brush.verticalGradient(
                colors = listOf(
                    Color(0x22FFFFFF),
                    Color(0x05FFFFFF)
                )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp))
                    .background(keypadBgBrush)
                    .border(1.dp, keypadBorderBrush, RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp))
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (row in buttons) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        for (buttonText in row) {
                            val weight = if (buttonText == "0") 2f else 1f
                            GlassyButton(
                                text = buttonText,
                                onClick = { viewModel.onCalculatorButtonClick(buttonText) },
                                modifier = Modifier
                                    .weight(weight)
                                    .aspectRatio(if (buttonText == "0") 2f else 1f)
                                    .testTag("btn_$buttonText")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOperator = listOf("+", "-", "×", "÷").contains(text)
    val isAction = listOf("C", "⌫", "%").contains(text)
    val isEqual = text == "="

    val bgBrush = when {
        isEqual -> Brush.verticalGradient(listOf(Color(0xFF9D4EDD), Color(0xFF7B2CBF)))
        isOperator -> Brush.verticalGradient(listOf(Color(0x1F9D4EDD), Color(0x0D9D4EDD)))
        isAction -> Brush.verticalGradient(listOf(Color(0x1A00F5D4), Color(0x0A00F5D4)))
        else -> Brush.verticalGradient(listOf(Color(0x1EFFFFFF), Color(0x08FFFFFF)))
    }

    val borderBrush = when {
        isEqual -> Brush.verticalGradient(listOf(Color(0xFFC77DFF), Color(0xFF5A189A)))
        isOperator -> Brush.verticalGradient(listOf(Color(0x409D4EDD), Color(0x109D4EDD)))
        isAction -> Brush.verticalGradient(listOf(Color(0x4000F5D4), Color(0x1000F5D4)))
        else -> Brush.verticalGradient(listOf(Color(0x2AFFFFFF), Color(0x04FFFFFF)))
    }

    val textColor = when {
        isEqual -> Color.White
        isOperator -> Color(0xFFD0BCFF)
        isAction -> Color(0xFF00F5D4)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgBrush)
            .border(1.dp, borderBrush, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = if (isEqual) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor
        )
    }
}

