package com.nicolas.microinternships.feature.detail

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nicolas.microinternships.R
import com.nicolas.microinternships.core.ui.components.CategoriaChip
import com.nicolas.microinternships.core.ui.components.ErrorState
import com.nicolas.microinternships.core.ui.components.LoadingState
import com.nicolas.microinternships.core.ui.state.UiState
import com.nicolas.microinternships.core.ui.util.formatCop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val userId by viewModel.currentUserId.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(deleted) { if (deleted) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.nav_back))
                    }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> LoadingState()
            is UiState.Error -> ErrorState(message = s.message)
            is UiState.Success -> {
                val tarea = s.data
                val isOwner = userId?.id == tarea.publicadorId
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()) {
                        CategoriaChip(tarea.categoria)
                        Text(formatCop(tarea.pago),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    Text(tarea.titulo, style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    DetailInfoRow(
                        label = stringResource(R.string.detail_publisher_label),
                        value = tarea.publicadorNombre
                    )
                    DetailInfoRow(
                        label = stringResource(R.string.detail_status_label),
                        value = if (tarea.completada)
                            stringResource(R.string.detail_status_completed)
                        else stringResource(R.string.detail_status_available)
                    )
                    HorizontalDivider()
                    Text("Descripción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text(tarea.descripcion,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    if (!isOwner) {
                        Button(
                            onClick = {
                                Toast.makeText(context,
                                    context.getString(R.string.detail_applied_toast),
                                    Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(stringResource(R.string.detail_action_apply),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedButton(
                        onClick = viewModel::toggle,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(
                            if (tarea.completada) Icons.Outlined.RadioButtonUnchecked
                            else Icons.Default.CheckCircle,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (tarea.completada)
                            stringResource(R.string.detail_action_mark_undone)
                            else stringResource(R.string.detail_action_mark_done))
                    }
                    if (isOwner) {
                        OutlinedButton(
                            onClick = viewModel::delete,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.detail_action_delete))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium)
    }
}
