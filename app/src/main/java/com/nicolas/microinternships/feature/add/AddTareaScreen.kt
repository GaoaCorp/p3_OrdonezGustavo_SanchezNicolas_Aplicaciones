package com.nicolas.microinternships.feature.add

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nicolas.microinternships.R
import com.nicolas.microinternships.core.domain.model.Categoria

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTareaScreen(
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: AddTareaViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.success) { if (state.success) onCreated() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.nav_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = state.titulo, onValueChange = viewModel::onTitulo,
                label = { Text(stringResource(R.string.add_field_title)) },
                placeholder = { Text(stringResource(R.string.add_field_title_hint)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.descripcion, onValueChange = viewModel::onDescripcion,
                label = { Text(stringResource(R.string.add_field_description)) },
                placeholder = { Text(stringResource(R.string.add_field_description_hint)) },
                minLines = 4, maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )
            CategoryDropdown(
                selected = state.categoria,
                onSelect = viewModel::onCategoria
            )
            OutlinedTextField(
                value = state.pago, onValueChange = viewModel::onPago,
                label = { Text(stringResource(R.string.add_field_payment)) },
                placeholder = { Text(stringResource(R.string.add_field_payment_hint)) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                prefix = { Text("$ ") }
            )
            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::submit,
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (state.loading) CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp
                )
                else Text(stringResource(R.string.add_action_publish),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.add_action_cancel))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selected: Categoria,
    onSelect: (Categoria) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            readOnly = true,
            value = "${selected.emoji} ${selected.label}",
            onValueChange = {},
            label = { Text(stringResource(R.string.add_field_category)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Categoria.entries.forEach { cat ->
                DropdownMenuItem(
                    text = { Text("${cat.emoji} ${cat.label}") },
                    onClick = { onSelect(cat); expanded = false }
                )
            }
        }
    }
}
