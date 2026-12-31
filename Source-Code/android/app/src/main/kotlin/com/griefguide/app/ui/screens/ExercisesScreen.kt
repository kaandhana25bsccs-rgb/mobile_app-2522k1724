package com.griefguide.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.griefguide.app.domain.CopingExercise
import com.griefguide.app.domain.ExerciseKind
import com.griefguide.app.domain.LocalCopingExercises
import com.griefguide.app.ui.components.GriefGuideCard
import com.griefguide.app.ui.components.GriefGuidePrimaryButton
import com.griefguide.app.ui.components.GriefGuideSecondaryButton
import com.griefguide.app.ui.components.GriefGuideTextField
import com.griefguide.app.ui.components.Spacing
import kotlinx.coroutines.delay

@Composable
fun ExercisesScreen(modifier: Modifier = Modifier) {
    var activeExercise by remember { mutableStateOf<CopingExercise?>(null) }

    val selected = activeExercise
    if (selected == null) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            item {
                Text(
                    text = "Choose any exercise at your own pace. You can pause or stop anytime.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
            }
            items(LocalCopingExercises.all, key = { it.id }) { exercise ->
                ExerciseSummaryCard(
                    exercise = exercise,
                    onClick = { activeExercise = exercise }
                )
            }
        }
    } else {
        InteractiveExerciseView(
            exercise = selected,
            onClose = { activeExercise = null },
            modifier = modifier
        )
    }
}

@Composable
private fun ExerciseSummaryCard(
    exercise: CopingExercise,
    onClick: () -> Unit
) {
    GriefGuideCard(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Icon(
                imageVector = exerciseIcon(exercise.kind),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = exercise.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = exercise.durationLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = exercise.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InteractiveExerciseView(
    exercise: CopingExercise,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isCompleted by remember(exercise.id) { mutableStateOf(false) }

    if (isCompleted) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(
                text = "Well done",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = "Thank you for taking this gentle moment for yourself.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(Spacing.xl))
            GriefGuidePrimaryButton(
                text = "Back to Exercises",
                onClick = onClose,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    when (exercise.kind) {
        ExerciseKind.BREATHING -> BreathingExercisePlayer(
            exercise = exercise,
            onComplete = { isCompleted = true },
            onBack = onClose,
            modifier = modifier
        )
        ExerciseKind.WRITING -> WritingExercisePlayer(
            exercise = exercise,
            onComplete = { isCompleted = true },
            onBack = onClose,
            modifier = modifier
        )
        else -> StepByStepExercisePlayer(
            exercise = exercise,
            onComplete = { isCompleted = true },
            onBack = onClose,
            modifier = modifier
        )
    }
}

@Composable
private fun BreathingExercisePlayer(
    exercise: CopingExercise,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val totalSeconds = 300

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                isRunning = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isRunning) {
        while (isRunning && elapsedSeconds < totalSeconds) {
            delay(1_000L)
            elapsedSeconds += 1
        }
        if (elapsedSeconds >= totalSeconds) {
            isRunning = false
            onComplete()
        }
    }

    val cycleSecond = elapsedSeconds % 14
    val phaseLabel = when {
        !isRunning && elapsedSeconds == 0 -> "Ready"
        cycleSecond < 4 -> "Inhale"
        cycleSecond < 8 -> "Hold"
        else -> "Exhale"
    }
    val targetScale = when (phaseLabel) {
        "Inhale", "Hold" -> 1.25f
        else -> 0.85f
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 1_000),
        label = "breathing_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = exercise.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "${(totalSeconds - elapsedSeconds) / 60}:${((totalSeconds - elapsedSeconds) % 60).toString().padStart(2, '0')} remaining",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Box(
            modifier = Modifier
                .size(180.dp)
                .scale(animatedScale)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                GriefGuidePrimaryButton(
                    text = if (isRunning) "Pause" else "Start",
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier.weight(1f)
                )
                GriefGuideSecondaryButton(
                    text = "Restart",
                    onClick = {
                        isRunning = false
                        elapsedSeconds = 0
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            GriefGuideSecondaryButton(
                text = "Finish Early",
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            )
            GriefGuideSecondaryButton(
                text = "Back",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StepByStepExercisePlayer(
    exercise: CopingExercise,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stepIndex by remember(exercise.id) { mutableIntStateOf(0) }
    val steps = exercise.steps

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(text = exercise.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Step ${stepIndex + 1} of ${steps.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            GriefGuideCard {
                Text(
                    text = steps[stepIndex],
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            if (stepIndex < steps.lastIndex) {
                GriefGuidePrimaryButton(
                    text = "Next Step",
                    onClick = { stepIndex += 1 },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                GriefGuidePrimaryButton(
                    text = "Complete",
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            GriefGuideSecondaryButton(
                text = "Back",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun WritingExercisePlayer(
    exercise: CopingExercise,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var reflection by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(text = exercise.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = exercise.steps.firstOrNull().orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GriefGuideTextField(
                value = reflection,
                onValueChange = { reflection = it },
                label = "Write freely...",
                minLines = 6
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            GriefGuidePrimaryButton(
                text = "Finish",
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            )
            GriefGuideSecondaryButton(
                text = "Back",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun exerciseIcon(kind: ExerciseKind): ImageVector = when (kind) {
    ExerciseKind.BREATHING -> Icons.Outlined.Air
    ExerciseKind.GROUNDING -> Icons.Outlined.Visibility
    ExerciseKind.MINDFULNESS -> Icons.Outlined.SelfImprovement
    ExerciseKind.GRATITUDE -> Icons.Outlined.FavoriteBorder
    ExerciseKind.WRITING -> Icons.Outlined.EditNote
    ExerciseKind.SELF_CARE -> Icons.Outlined.Spa
}
