package com.numel.nidiabet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GlucoseScreen(viewModel: GlucoseViewModel) {

    val glucoseList by viewModel.glucoseList.collectAsState()
    val morningSuggestion by viewModel.suggestionMorning.collectAsState()
    val nightSuggestion by viewModel.suggestionNight.collectAsState()

    var glucose by remember { mutableStateOf("") }
    var insulin by remember { mutableStateOf("") }

    var editItem by remember { mutableStateOf<GlucoseEntity?>(null) }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {

        /* ===== SUGERENCIAS ===== */

        Text(
            "Sugerencia de dosis",
            style = MaterialTheme.typography.titleLarge,
            color = Color.Blue
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "07:00 am → $morningSuggestion",
            color = Color.DarkGray,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(6.dp))
        HorizontalDivider()
        Spacer(Modifier.height(6.dp))

        Text(
            "10:30 pm → $nightSuggestion",
            color = Color.Gray,
            fontSize = 20.sp
        )

        Spacer(Modifier.height(16.dp))

        /* ===== INPUT ===== */

        OutlinedTextField(
            value = glucose,
            onValueChange = { glucose = it },
            label = { Text("Glucosa (mg/dL)", color = Color.Red) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = insulin,
            onValueChange = { insulin = it },
            label = { Text("Insulina aplicada (UI)", color = Color.Red) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = LocalTextStyle.current.copy(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                val g = glucose.toIntOrNull()
                val i = insulin.toFloatOrNull()
                if (g != null && i != null) {
                    viewModel.addGlucose(g, i)
                    glucose = ""
                    insulin = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        var showDeleteAllDialog by remember { mutableStateOf(false) }

        Button(
            onClick = { showDeleteAllDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Borrar todo",color = Color.White)
        }
        if (showDeleteAllDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteAllDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteAll()
                            showDeleteAllDialog = false
                        }
                    ) {
                        Text("Confirmar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteAllDialog = false }) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Eliminar todos los registros") },
                text = {
                    Text("Esta acción no se puede deshacer.")
                }
            )
        }


        Spacer(Modifier.height(20.dp))

        /* ===== LISTADO ===== */

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(glucoseList, key = { it.id }) { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {

                        Text("Fecha: ${formatDate(item.timestamp)}")
                        Text("Hora: ${formatTime(item.timestamp)}")

                        Text(
                            "Glucosa: ${
                                String.format(
                                    Locale.US,
                                    "%.1f",
                                    item.glucose / 18.0182
                                )
                            } mmol/L | Insulina: ${item.insulinDose} UI"
                        )


                        Spacer(Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            TextButton(
                                onClick = { editItem = item }
                            ) {
                                Text("Editar")
                            }

                            TextButton(
                                onClick = {
                                    viewModel.deleteGlucose(item)
                                }
                            ) {
                                Text("Eliminar", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    /* ===== DIALOGO DE EDICIÓN ===== */

    editItem?.let { entity ->

        var gEdit by remember { mutableStateOf(entity.glucose.toString()) }
        var iEdit by remember { mutableStateOf(entity.insulinDose.toString()) }

        AlertDialog(
            onDismissRequest = { editItem = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val g = gEdit.toIntOrNull()
                        val i = iEdit.toFloatOrNull()
                        if (g != null && i != null) {
                            viewModel.updateGlucose(
                                entity.copy(
                                    glucose = g,
                                    insulinDose = i
                                )
                            )
                            editItem = null
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editItem = null }) {
                    Text("Cancelar")
                }
            },
            title = {
                Text("Editar registro")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = gEdit,
                        onValueChange = { gEdit = it },
                        label = { Text("Glucosa (mg/dL)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = iEdit,
                        onValueChange = { iEdit = it },
                        label = { Text("Insulina (UI)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }
            }
        )
    }
}

/* ===== FORMATEO FECHA / HORA ===== */

fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        .format(Date(timestamp))

fun formatTime(timestamp: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault())
        .format(Date(timestamp))
