package com.azkar.animatedstepindicator

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ═══════════════════════════════════════════════════════════════════
// Step State
// ═══════════════════════════════════════════════════════════════════

enum class StepState {
    COMPLETED,
    CURRENT,
    UPCOMING
}

private fun getStepState(stepIndex: Int, currentStep: Int): StepState = when {
    stepIndex < currentStep -> StepState.COMPLETED
    stepIndex == currentStep -> StepState.CURRENT
    else -> StepState.UPCOMING
}

// ═══════════════════════════════════════════════════════════════════
// Animation Values
// ═══════════════════════════════════════════════════════════════════

private data class StepAnimationValues(
    val circleScale: Float,
    val circleColor: Color,
    val borderColor: Color,
    val checkmarkAlpha: Float
)

@Composable
private fun rememberStepAnimations(
    stepIndex: Int,
    stepState: StepState,
    hasUserInteracted: Boolean,
    animationDuration: Int,
    colors: StepIndicatorColors
): StepAnimationValues {
    val circleScale by animateFloatAsState(
        targetValue = if (stepState == StepState.CURRENT) 1.15f else 1f,
        animationSpec = if (hasUserInteracted) spring(
            dampingRatio = 0.6f,
            stiffness = 300f
        ) else snap(),
        label = "scale_$stepIndex"
    )

    val circleColor by animateColorAsState(
        targetValue = when (stepState) {
            StepState.COMPLETED -> colors.completedBackground
            StepState.CURRENT -> colors.currentBackground
            StepState.UPCOMING -> colors.upcomingBackground
        },
        animationSpec = if (hasUserInteracted) tween(animationDuration) else snap(),
        label = "bg_$stepIndex"
    )

    val borderColor by animateColorAsState(
        targetValue = when (stepState) {
            StepState.COMPLETED -> colors.completedBorder
            StepState.CURRENT -> colors.currentBorder
            StepState.UPCOMING -> colors.upcomingBorder
        },
        animationSpec = if (hasUserInteracted) tween(animationDuration) else snap(),
        label = "border_$stepIndex"
    )

    val checkmarkAlpha by animateFloatAsState(
        targetValue = if (stepState == StepState.COMPLETED) 1f else 0f,
        animationSpec = if (hasUserInteracted) tween(animationDuration / 2) else snap(),
        label = "check_$stepIndex"
    )

    return StepAnimationValues(circleScale, circleColor, borderColor, checkmarkAlpha)
}

// ═══════════════════════════════════════════════════════════════════
// Sub-Components
// ═══════════════════════════════════════════════════════════════════

@Composable
private fun StepCircle(
    stepIndex: Int,
    stepState: StepState,
    anim: StepAnimationValues,
    style: StepIndicatorStyle,
    onStepClick: (() -> Unit)?
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(style.circleSize)
            .graphicsLayer {
                scaleX = anim.circleScale
                scaleY = anim.circleScale
            }
            .border(
                width = style.borderWidth,
                color = anim.borderColor,
                shape = CircleShape
            )
            .background(
                color = anim.circleColor,
                shape = CircleShape
            )
            .then(
                if (onStepClick != null && stepState != StepState.UPCOMING) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onStepClick() }
                } else {
                    Modifier
                }
            )
    ) {
        // Crossfade between number and checkmark
        Box(contentAlignment = Alignment.Center) {
            // Checkmark (visible when completed)
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Completed",
                tint = anim.borderColor,
                modifier = Modifier
                    .size(style.iconSize)
                    .alpha(anim.checkmarkAlpha)
            )

            // Step number (visible when not completed)
            Text(
                text = "${stepIndex + 1}",
                style = StepTypography.stepNumber,
                color = anim.borderColor,
                modifier = Modifier.alpha(1f - anim.checkmarkAlpha)
            )
        }
    }
}

@Composable
private fun AnimatedConnectorLine(
    stepIndex: Int,
    currentStep: Int,
    hasUserInteracted: Boolean,
    colors: StepIndicatorColors,
    animationDuration: Int,
    modifier: Modifier = Modifier
) {
    val fillProgress by animateFloatAsState(
        targetValue = if (stepIndex < currentStep) 1f else 0f,
        animationSpec = if (hasUserInteracted) tween(
            durationMillis = animationDuration,
            easing = FastOutSlowInEasing
        ) else snap(),
        label = "fill_$stepIndex"
    )

    Box(modifier = modifier.height(3.dp)) {
        // Background track
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(colors.connectorBackground, RoundedCornerShape(1.5.dp))
        )
        // Filled track
        Box(
            Modifier
                .fillMaxWidth(fraction = fillProgress)
                .fillMaxHeight()
                .background(colors.connectorFilled, RoundedCornerShape(1.5.dp))
        )
    }
}

// ═══════════════════════════════════════════════════════════════════
// Main Component
// ═══════════════════════════════════════════════════════════════════

/**
 * A fully animated multi-step progress indicator (stepper) with smooth animations,
 * progressive connector lines, and a complete theming system.
 *
 * @param modifier Modifier for customizing the component
 * @param steps List of step labels to display (2–7 items)
 * @param currentStep Index of the current step (0 = first step active, steps.size = all completed)
 * @param onStepClick Optional callback when a step is tapped (only completed and current steps are clickable)
 * @param colors Color scheme for the component
 * @param style Dimension configuration for the component
 */
@Composable
fun AnimatedStepIndicator(
    modifier: Modifier = Modifier,
    steps: List<String>,
    currentStep: Int,
    onStepClick: ((Int) -> Unit)? = null,
    colors: StepIndicatorColors = StepIndicatorDefaults.colors(),
    style: StepIndicatorStyle = StepIndicatorDefaults.style()
) {
    require(steps.size in 2..7) { "StepIndicator must contain between 2 and 7 steps" }
    require(currentStep in 0..steps.size) { "currentStep must be between 0 and ${steps.size}" }

    val animationDuration = 350
    var hasUserInteracted by remember { mutableStateOf(false) }
    var previousStep by remember { mutableIntStateOf(currentStep) }

    LaunchedEffect(currentStep) {
        if (currentStep != previousStep) {
            hasUserInteracted = true
            previousStep = currentStep
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Circles + Connectors row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val stepState = getStepState(index, currentStep)
                val anim = rememberStepAnimations(
                    stepIndex = index,
                    stepState = stepState,
                    hasUserInteracted = hasUserInteracted,
                    animationDuration = animationDuration,
                    colors = colors
                )

                StepCircle(
                    stepIndex = index,
                    stepState = stepState,
                    anim = anim,
                    style = style,
                    onStepClick = onStepClick?.let { click ->
                        remember(index) { { click(index) } }
                    }
                )

                // Connector line (not after the last step)
                if (index < steps.size - 1) {
                    AnimatedConnectorLine(
                        stepIndex = index,
                        currentStep = currentStep,
                        hasUserInteracted = hasUserInteracted,
                        colors = colors,
                        animationDuration = animationDuration,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Labels row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, label ->
                val stepState = getStepState(index, currentStep)

                val labelColor by animateColorAsState(
                    targetValue = when (stepState) {
                        StepState.COMPLETED -> colors.completedText
                        StepState.CURRENT -> colors.currentText
                        StepState.UPCOMING -> colors.upcomingText
                    },
                    animationSpec = if (hasUserInteracted) tween(animationDuration) else snap(),
                    label = "label_$index"
                )

                Text(
                    text = label,
                    color = labelColor,
                    fontWeight = if (stepState == StepState.CURRENT) FontWeight.SemiBold
                    else FontWeight.Normal,
                    style = StepTypography.stepLabel,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════
// Theming
// ═══════════════════════════════════════════════════════════════════

data class StepIndicatorColors(
    val completedBackground: Color,
    val completedBorder: Color,
    val completedText: Color,
    val currentBackground: Color,
    val currentBorder: Color,
    val currentText: Color,
    val upcomingBackground: Color,
    val upcomingBorder: Color,
    val upcomingText: Color,
    val connectorBackground: Color,
    val connectorFilled: Color
)

data class StepIndicatorStyle(
    val circleSize: Dp,
    val borderWidth: Dp,
    val iconSize: Dp,
    val connectorHeight: Dp
)

object StepIndicatorDefaults {

    @Composable
    fun colors(
        completedBackground: Color = Color(0xFFE8F5E9),
        completedBorder: Color = Color(0xFF4CAF50),
        completedText: Color = Color(0xFF2E7D32),
        currentBackground: Color = Color(0xFFE3F2FD),
        currentBorder: Color = Color(0xFF2563EB),
        currentText: Color = Color(0xFF1565C0),
        upcomingBackground: Color = Color(0xFFF5F5F5),
        upcomingBorder: Color = Color(0xFFBDBDBD),
        upcomingText: Color = Color(0xFF9E9E9E),
        connectorBackground: Color = Color(0xFFE0E0E0),
        connectorFilled: Color = Color(0xFF4CAF50)
    ) = StepIndicatorColors(
        completedBackground = completedBackground,
        completedBorder = completedBorder,
        completedText = completedText,
        currentBackground = currentBackground,
        currentBorder = currentBorder,
        currentText = currentText,
        upcomingBackground = upcomingBackground,
        upcomingBorder = upcomingBorder,
        upcomingText = upcomingText,
        connectorBackground = connectorBackground,
        connectorFilled = connectorFilled
    )

    fun style(
        circleSize: Dp = 40.dp,
        borderWidth: Dp = 2.5.dp,
        iconSize: Dp = 20.dp,
        connectorHeight: Dp = 3.dp
    ) = StepIndicatorStyle(
        circleSize = circleSize,
        borderWidth = borderWidth,
        iconSize = iconSize,
        connectorHeight = connectorHeight
    )
}

object StepTypography {
    val stepNumber = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        letterSpacing = 0.sp
    )
    val stepLabel = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.sp
    )
}