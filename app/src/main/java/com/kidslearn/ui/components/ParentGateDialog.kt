package com.kidslearn.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kidslearn.ui.theme.KidsLearnTheme
import kotlin.random.Random

/** Grown-ups only: solve a multiplication to continue. */
@Composable
fun ParentGateDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val a = rememberSaveable { Random.nextInt(3, 10) }
    val b = rememberSaveable { Random.nextInt(3, 10) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    fun check() {
        if (input.toIntOrNull() == a * b) onSuccess() else {
            error = true
            input = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🔒 Parents only") },
        text = {
            Column {
                Text("What is $a × $b ?", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it.filter(Char::isDigit).take(3)
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    label = { Text("Answer") },
                    supportingText = if (error) {
                        { Text("Not quite, try again") }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            }
        },
        confirmButton = { Button(onClick = { check() }) { Text("Continue") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Preview
@Composable
private fun ParentGateDialogPreview() {
    KidsLearnTheme { ParentGateDialog(onDismiss = {}, onSuccess = {}) }
}
