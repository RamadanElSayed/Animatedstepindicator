package com.azkar.animatedstepindicator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun canGoBack(clickedIndex: Int, current: Int): Boolean {
    return clickedIndex < current || clickedIndex == current
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StepIndicatorPlaygroundScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun StepIndicatorPlaygroundScreen(modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    val backgroundColor = Color(0xFFF8FAFC)
    val cardBackground = Color.White
    val primaryTextColor = Color(0xFF0F172A)
    val secondaryTextColor = Color(0xFF64748B)
    val dividerColor = Color(0xFFE2E8F0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Step Indicator Playground",
            style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, color = primaryTextColor),
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
        Text(
            text = "Animated multi-step progress indicator with spring bounce, progressive connectors, and custom theming.",
            style = TextStyle(fontSize = 14.sp, color = secondaryTextColor),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        PlaygroundSection("Interactive Checkout Flow", cardBackground, primaryTextColor, dividerColor) {
            InteractiveCheckoutExample()
        }

        PlaygroundSection("Step Variations", cardBackground, primaryTextColor, dividerColor) {
            TwoStepExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            ThreeStepExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            FiveStepExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            SixStepExample(secondaryTextColor)
        }

        PlaygroundSection("Color Themes", cardBackground, primaryTextColor, dividerColor) {
            DefaultThemeExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            TealThemeExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            PurpleThemeExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            OrangeThemeExample(secondaryTextColor)
        }

        PlaygroundSection("Style Variations", cardBackground, primaryTextColor, dividerColor) {
            CompactStyleExample(secondaryTextColor)
            Spacer(modifier = Modifier.height(24.dp))
            LargeStyleExample(secondaryTextColor)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InteractiveCheckoutExample() {
    val steps = listOf("Cart", "Address", "Payment", "Review", "Done")
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = steps.size

    AnimatedStepIndicator(
        steps = steps,
        currentStep = currentStep,
        onStepClick = { index ->
            if (canGoBack(index, currentStep)) currentStep = index
        }
    )

    Spacer(modifier = Modifier.height(24.dp))

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = { if (currentStep > 0) currentStep-- },
            enabled = currentStep > 0,
            modifier = Modifier.weight(1f)
        ) { Text("Previous") }

        Button(
            onClick = { if (currentStep < totalSteps) currentStep++ },
            enabled = currentStep < totalSteps,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
        ) {
            val isLastStep = currentStep == totalSteps - 1
            val isAllDone = currentStep == totalSteps
            Text(if (isAllDone) "All Done!" else if (isLastStep) "Complete" else "Next")
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF1F5F9))
            .padding(20.dp)
    ) {
        Column {
            val titleText = when (currentStep) {
                0 -> "\uD83D\uDED2 Cart"
                1 -> "\uD83D\uDCCD Shipping Address"
                2 -> "\uD83D\uDCB3 Payment Method"
                3 -> "\uD83D\uDCCB Order Review"
                4 -> "\u2705 Order Placed"
                else -> "Select a step"
            }
            val bodyText = when (currentStep) {
                0 -> "Review the items in your cart. You have 3 items totaling \$142.50."
                1 -> "Enter your shipping address for delivery. We ship to all 50 states."
                2 -> "Choose your preferred payment method. We accept Visa, Mastercard, AmEx, and PayPal."
                3 -> "Review your complete order details including items, shipping, and payment before confirming."
                4 -> "Your order has been placed successfully! You will receive a confirmation email with tracking info."
                else -> "Tap a step above to navigate."
            }
            Text(titleText, style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color(0xFF1E293B)))
            Spacer(modifier = Modifier.height(8.dp))
            Text(bodyText, style = TextStyle(fontSize = 14.sp, color = Color(0xFF64748B), lineHeight = 20.sp))
        }
    }

    if (currentStep == totalSteps) {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = { currentStep = 0 }, modifier = Modifier.fillMaxWidth()) {
            Text("Reset Demo")
        }
    }
}

@Composable
private fun TwoStepExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(1) }
    Text("Two Steps", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Verify Email", "Set Password"),
        currentStep = currentStep,
        onStepClick = { currentStep = it }
    )
}

@Composable
private fun ThreeStepExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(2) }
    Text("Three Steps", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Sign Up", "Verify", "Complete"),
        currentStep = currentStep,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun FiveStepExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(3) }
    Text("Five Steps", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Info", "Address", "Payment", "Review", "Done"),
        currentStep = currentStep,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun SixStepExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(2) }
    Text("Six Steps", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Start", "Plan", "Build", "Test", "Review", "Launch"),
        currentStep = currentStep,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun DefaultThemeExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(2) }
    Text("Default Theme (Green + Blue)", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Upload", "Process", "Review", "Publish"),
        currentStep = currentStep,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun TealThemeExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(1) }
    val tealColors = StepIndicatorDefaults.colors(
        completedBackground = Color(0xFFE0F2F1),
        completedBorder = Color(0xFF009688),
        completedText = Color(0xFF00695C),
        currentBackground = Color(0xFFE0F7FA),
        currentBorder = Color(0xFF00BCD4),
        currentText = Color(0xFF00838F),
        upcomingBackground = Color(0xFFF5F5F5),
        upcomingBorder = Color(0xFFB0BEC5),
        upcomingText = Color(0xFF90A4AE),
        connectorBackground = Color(0xFFE0E0E0),
        connectorFilled = Color(0xFF009688)
    )
    Text("Teal Theme", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Select", "Configure", "Confirm"),
        currentStep = currentStep,
        colors = tealColors,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun PurpleThemeExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(2) }
    val purpleColors = StepIndicatorDefaults.colors(
        completedBackground = Color(0xFFF3E5F5),
        completedBorder = Color(0xFF9C27B0),
        completedText = Color(0xFF7B1FA2),
        currentBackground = Color(0xFFEDE7F6),
        currentBorder = Color(0xFF673AB7),
        currentText = Color(0xFF512DA8),
        upcomingBackground = Color(0xFFF5F5F5),
        upcomingBorder = Color(0xFFBDBDBD),
        upcomingText = Color(0xFF9E9E9E),
        connectorBackground = Color(0xFFE0E0E0),
        connectorFilled = Color(0xFF9C27B0)
    )
    Text("Purple Theme", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Draft", "Edit", "Review", "Publish"),
        currentStep = currentStep,
        colors = purpleColors,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun OrangeThemeExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(3) }
    val orangeColors = StepIndicatorDefaults.colors(
        completedBackground = Color(0xFFFFF3E0),
        completedBorder = Color(0xFFFF9800),
        completedText = Color(0xFFE65100),
        currentBackground = Color(0xFFFBE9E7),
        currentBorder = Color(0xFFFF5722),
        currentText = Color(0xFFBF360C),
        upcomingBackground = Color(0xFFFAFAFA),
        upcomingBorder = Color(0xFFBDBDBD),
        upcomingText = Color(0xFF9E9E9E),
        connectorBackground = Color(0xFFE0E0E0),
        connectorFilled = Color(0xFFFF9800)
    )
    Text("Orange Theme", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Order", "Prepare", "Ship", "Deliver", "Rate"),
        currentStep = currentStep,
        colors = orangeColors,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun CompactStyleExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(2) }
    val compactStyle = StepIndicatorDefaults.style(
        circleSize = 32.dp,
        borderWidth = 2.dp,
        iconSize = 16.dp,
        connectorHeight = 2.dp
    )
    Text("Compact Style", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Step 1", "Step 2", "Step 3", "Step 4"),
        currentStep = currentStep,
        style = compactStyle,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun LargeStyleExample(textColor: Color) {
    var currentStep by remember { mutableIntStateOf(1) }
    val largeStyle = StepIndicatorDefaults.style(
        circleSize = 52.dp,
        borderWidth = 3.dp,
        iconSize = 26.dp,
        connectorHeight = 4.dp
    )
    Text("Large Style", style = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = textColor))
    Spacer(modifier = Modifier.height(8.dp))
    AnimatedStepIndicator(
        steps = listOf("Start", "Middle", "End"),
        currentStep = currentStep,
        style = largeStyle,
        onStepClick = { index -> if (canGoBack(index, currentStep)) currentStep = index }
    )
}

@Composable
private fun PlaygroundSection(
    title: String,
    cardBackground: Color,
    textColor: Color,
    dividerColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(title, style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor))
            HorizontalDivider(color = dividerColor)
            content()
        }
    }
}