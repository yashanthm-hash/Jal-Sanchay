package com.example.raincollector.ui.screens.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.raincollector.R
import com.example.raincollector.data.local.entities.RainLog
import com.example.raincollector.data.repository.RainRepository
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    repository: RainRepository,
    onNavigateToHistory: () -> Unit,
    onNavigateToTips: () -> Unit
) {
    val viewModel: DashboardViewModel = viewModel { DashboardViewModel(repository) }
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val totalLiters by viewModel.totalLitersSaved.collectAsStateWithLifecycle()
    val logs by viewModel.rainLogs.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.water_wealth), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = onNavigateToTips) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = "Tips", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Rounded.History, contentDescription = "History", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddLogDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Rainfall")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                DashboardHeader(totalLiters, userProfile?.tankCapacity ?: 1.0)
            }

            item {
                ImpactScoreCard(totalLiters)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recent_logs),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToHistory) {
                        Text("See All")
                    }
                }
            }

            items(logs.take(5)) { log ->
                RainLogItem(log, onDelete = { viewModel.deleteLog(log) })
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        if (viewModel.showAddLogDialog) {
            AddRainLogDialog(
                rainfall = viewModel.rainfallInput,
                onRainfallChange = viewModel::onRainfallInputChange,
                onDismiss = { viewModel.showAddLogDialog = false },
                onConfirm = viewModel::addRainLog
            )
        }
    }
}

@Composable
fun DashboardHeader(totalLiters: Double, tankCapacity: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        WaterTankVisual(
            modifier = Modifier.size(160.dp),
            fillPercentage = (totalLiters / tankCapacity).coerceIn(0.0, 1.0).toFloat()
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.total_saved),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "%.1f L".format(totalLiters),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "of %.0f L capacity".format(tankCapacity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun WaterTankVisual(modifier: Modifier = Modifier, fillPercentage: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val tankPath = Path().apply {
            moveTo(width * 0.1f, height * 0.1f)
            lineTo(width * 0.9f, height * 0.1f)
            lineTo(width * 0.9f, height * 0.9f)
            quadraticTo(width * 0.9f, height, width * 0.8f, height)
            lineTo(width * 0.2f, height)
            quadraticTo(width * 0.1f, height, width * 0.1f, height * 0.9f)
            close()
        }

        // Draw Tank Outline
        drawPath(
            path = tankPath,
            color = Color.LightGray.copy(alpha = 0.3f)
        )

        clipPath(tankPath) {
            val fillHeight = height * (1f - fillPercentage)
            
            // Draw Water
            val waterPath = Path().apply {
                moveTo(0f, fillHeight)
                val waveHeight = 8.dp.toPx()
                val waveLength = width
                
                for (x in 0..width.toInt()) {
                    val y = fillHeight + sin(x.toFloat() / waveLength * 2 * Math.PI.toFloat() + waveOffset) * waveHeight
                    lineTo(x.toFloat(), y)
                }
                
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }

            drawPath(
                path = waterPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.7f))
                )
            )
        }
    }
}

@Composable
fun ImpactScoreCard(totalLiters: Double) {
    val waterDays = totalLiters / 150.0 // 150L = 1 household day
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Opacity,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column {
                Text(
                    text = stringResource(R.string.impact_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "%.1f Days".format(waterDays),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "of household water saved",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun RainLogItem(log: RainLog, onDelete: () -> Unit) {
    val date = remember(log.date) {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(log.date))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = date, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "${log.rainfallMm} mm Rainfall",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "+%.1f L".format(log.litersSaved),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun AddRainLogDialog(
    rainfall: String,
    onRainfallChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Rainfall") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter the measured rainfall in millimeters.")
                OutlinedTextField(
                    value = rainfall,
                    onValueChange = onRainfallChange,
                    label = { Text("Rainfall (mm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = rainfall.isNotEmpty() && (rainfall.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text("Save Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
