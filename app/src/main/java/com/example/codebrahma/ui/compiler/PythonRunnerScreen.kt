package com.example.codebrahma.ui.compiler

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codebrahma.data.repository.PythonCompilerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PythonRunnerUiState(
    val output: String = "",
    val isRunning: Boolean = false,
    val isError: Boolean = false
)

class PythonRunnerViewModel(
    private val repository: PythonCompilerRepository = PythonCompilerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PythonRunnerUiState())
    val uiState: StateFlow<PythonRunnerUiState> = _uiState.asStateFlow()

    fun runCode(code: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            _uiState.value = PythonRunnerUiState(isRunning = true)
            repository.runCode(code)
                .onSuccess { result ->
                    _uiState.value = PythonRunnerUiState(output = result, isRunning = false)
                }
                .onFailure { e ->
                    _uiState.value = PythonRunnerUiState(
                        output = "Execution failed: ${e.localizedMessage ?: "Network error"}",
                        isRunning = false,
                        isError = true
                    )
                }
        }
    }

    fun clearOutput() {
        _uiState.value = PythonRunnerUiState()
    }
}

@Composable
fun PythonRunnerScreen(viewModel: PythonRunnerViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var code by remember {
        mutableStateOf("def greet(name):\n    return f\"Hello, {name}!\"\n\nprint(greet(\"CodeBrahma\"))")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Python Sandbox",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("Python Code") },
            textStyle = TextStyle(fontFamily = FontFamily.Monospace),
            minLines = 8,
            maxLines = 14,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.runCode(code) },
                enabled = !uiState.isRunning && code.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                if (uiState.isRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Text(" Run")
                }
            }
            OutlinedButton(
                onClick = {
                    code = ""
                    viewModel.clearOutput()
                }
            ) {
                Icon(Icons.Default.Clear, contentDescription = null)
                Text(" Clear")
            }
        }

        if (uiState.output.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (uiState.isError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Output",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SelectionContainer {
                        Text(
                            text = uiState.output,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
