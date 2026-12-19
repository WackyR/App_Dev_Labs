package com.example.lab12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val vm: LabViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()
                var first by rememberSaveable { mutableStateOf("0.2") }
                var second by rememberSaveable { mutableStateOf("0.2") }
                Scaffold { inset ->
                    Column(Modifier.padding(inset).padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Synthetic pattern classifier")
                        OutlinedTextField(first, { first = it },
                            label = { Text("Feature 1 (raw)") },
                            enabled = !state.busy)
                        OutlinedTextField(second, { second = it },
                            label = { Text("Feature 2 (raw)") },
                            enabled = !state.busy)
                        Button(onClick = { vm.predict(first, second) },
                            enabled = state.ready && !state.busy) {
                            Text("Predict")
                        }
                        Button(onClick = { vm.benchmark() },
                            enabled = state.ready && !state.busy) {
                            Text("Measure warm inference")
                        }
                        if (state.busy) CircularProgressIndicator()
                        Text(state.message)
                        Text("Teaching data only; logits are not confidence.")
                    }
                }
            }
        }
    }
}
