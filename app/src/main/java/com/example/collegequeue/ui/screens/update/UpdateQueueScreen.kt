package com.example.collegequeue.ui.screens.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegequeue.ui.components.QueueStatusBadge
import com.example.collegequeue.utils.QueueUtils
import com.example.collegequeue.viewmodel.UpdateQueueViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateQueueScreen(
    viewModel: UpdateQueueViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val place by viewModel.place.collectAsState()
    val queueLength by viewModel.queueLength.collectAsState()
    val countersOpen by viewModel.countersOpen.collectAsState()
    val remarks by viewModel.remarks.collectAsState()
    val updatedBy by viewModel.updatedBy.collectAsState()

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            delay(800) // Brief delay to show Snackbar before closing
            onSuccess()
        }
    }

    val currentQLen = queueLength.toIntOrNull() ?: 0
    val currentCounters = countersOpen.toIntOrNull() ?: 1
    val calculatedStatus = QueueUtils.calculateQueueStatus(currentQLen).label
    val calculatedWaitTime = QueueUtils.calculateWaitingTime(
        queueLength = currentQLen,
        averageServiceTime = place?.averageServiceTime ?: 2,
        countersOpen = currentCounters
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Update Queue: ${place?.name ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Live Preview Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live Calculated Status:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        QueueStatusBadge(statusLabel = calculatedStatus)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Est. Waiting Time: ~$calculatedWaitTime mins",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Queue Length Input
            OutlinedTextField(
                value = queueLength,
                onValueChange = { viewModel.queueLength.value = it },
                label = { Text("Current People in Queue *") },
                placeholder = { Text("0, 5, 12...") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Open Counters Input
            OutlinedTextField(
                value = countersOpen,
                onValueChange = { viewModel.countersOpen.value = it },
                label = { Text("Number of Open Counters *") },
                placeholder = { Text("1, 2, 3...") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Remarks Input
            OutlinedTextField(
                value = remarks,
                onValueChange = { viewModel.remarks.value = it },
                label = { Text("Remarks / Notes") },
                placeholder = { Text("e.g. Counter 2 open, lunch rush moving fast") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Updated By Input
            OutlinedTextField(
                value = updatedBy,
                onValueChange = { viewModel.updatedBy.value = it },
                label = { Text("Your Name / Student ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = { viewModel.updateQueue() },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(text = "Submit Queue Update", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
