package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.CalculatorEvent
import com.example.viewmodel.CalculatorViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onNavigateToVault: () -> Unit,
    onNavigateToSetup: () -> Unit
) {
    val displayValue by viewModel.displayValue.collectAsState()
    val expression by viewModel.expression.collectAsState()
    
    val unlockVault by viewModel.unlockVaultTrigger.collectAsState()
    val setupVault by viewModel.setupVaultTrigger.collectAsState()

    if (unlockVault) {
        viewModel.resetTriggers()
        onNavigateToVault()
    }
    if (setupVault) {
        viewModel.resetTriggers()
        onNavigateToSetup()
    }

    val currentDate = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F0F7))
    ) {
        // Top-left radial gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE9E1F9).copy(alpha = 0.6f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(200f, 200f),
                        radius = 800f
                    )
                )
        )
        // Bottom-right radial gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFDF8F0).copy(alpha = 0.6f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(800f, 1500f),
                        radius = 800f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Header Section
            Column(modifier = Modifier.padding(24.dp).padding(top = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = currentDate.uppercase(),
                            color = Color(0xFF8A7EA6),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Good morning",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2D2833)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.6f))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = "Vault", tint = Color(0xFF6D5A9C))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Vault Storage Card (Mock UI matching theme)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.4f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("VAULT STORAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8A7EA6))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("78.4 GB", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4E3D77))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("of 128 GB", fontSize = 12.sp, color = Color(0xFF4E3D77).copy(alpha = 0.5f))
                            }
                        }
                        Text("62% used", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF9D85D1))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE5DFF2))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF9D85D1), Color(0xFFD4B3F7))))
                        )
                    }
                }
            }

            // Text Display Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF8A7EA6).copy(alpha = 0.6f),
                    textAlign = TextAlign.End,
                )
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedContent(
                    targetState = displayValue,
                    label = "DisplayValue"
                ) { targetValue ->
                    Text(
                        text = targetValue,
                        fontSize = if (targetValue.length > 8) 48.sp else 60.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF4E3D77),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }

            Keypad(onEvent = { event -> viewModel.onEvent(event) })
            BottomNav()
        }
    }
}

@Composable
fun Keypad(onEvent: (CalculatorEvent) -> Unit) {
    val buttonSpacing = 12.dp
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(buttonSpacing)
    ) {
        val rows = listOf(
            listOf("AC" to CalculatorEvent.Clear, "()" to CalculatorEvent.ToggleSign, "%" to CalculatorEvent.Percent, "÷" to CalculatorEvent.Operation("÷")),
            listOf("7" to CalculatorEvent.Number("7"), "8" to CalculatorEvent.Number("8"), "9" to CalculatorEvent.Number("9"), "×" to CalculatorEvent.Operation("×")),
            listOf("4" to CalculatorEvent.Number("4"), "5" to CalculatorEvent.Number("5"), "6" to CalculatorEvent.Number("6"), "-" to CalculatorEvent.Operation("-")),
            listOf("1" to CalculatorEvent.Number("1"), "2" to CalculatorEvent.Number("2"), "3" to CalculatorEvent.Number("3"), "+" to CalculatorEvent.Operation("+")),
            listOf("0" to CalculatorEvent.Number("0"), "." to CalculatorEvent.Number("."), "=" to CalculatorEvent.Calculate)
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                row.forEach { (symbol, event) ->
                    CalculatorButton(
                        symbol = symbol,
                        isWide = symbol == "=",
                        modifier = if (symbol == "=") Modifier.weight(2.1f) else Modifier.weight(1f),
                        onClick = { onEvent(event) }
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = when (symbol) {
        "AC", "()", "%" -> Color(0xFFEAE3F2).copy(alpha = 0.8f)
        "÷", "×", "-", "+" -> Color(0xFF9D85D1).copy(alpha = 0.1f)
        "=" -> Color(0xFF9D85D1)
        else -> Color.White.copy(alpha = 0.6f)
    }
    
    val textColor = when (symbol) {
        "AC" -> Color(0xFFFF7070)
        "()", "%" -> Color(0xFF6D5A9C)
        "÷", "×", "-", "+" -> Color(0xFF6D5A9C)
        "=" -> Color.White
        else -> Color(0xFF4E3D77)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = if (symbol in listOf("-", "+", "=", "÷", "×", "()")) 28.sp else 24.sp,
            fontWeight = if (symbol == "=") FontWeight.Medium else FontWeight.Normal,
            color = textColor
        )
    }
}

@Composable
fun BottomNav() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Color.White.copy(alpha = 0.3f))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem("Calc", isActive = true)
        BottomNavItem("History", isActive = false)
        BottomNavItem("Vault", isActive = false)
        BottomNavItem("Menu", isActive = false)
    }
}

@Composable
fun BottomNavItem(label: String, isActive: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(4.dp)
    ) {
        val color = if (isActive) Color(0xFF6D5A9C) else Color(0xFF8A7EA6)
        val bgColor = if (isActive) Color(0xFF9D85D1).copy(alpha = 0.2f) else Color.Transparent
        
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                letterSpacing = 1.sp
            )
        }
    }
}

