package com.numel.nidiabet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GlucoseScreen(viewModel: GlucoseViewModel) {

    val glucoseList by viewModel.glucoseList.collectAsState()
    val morningSuggestion by viewModel.suggestionMorning.collectAsState()
    val nightSuggestion by viewModel.suggestionNight.collectAsState()

    var glucose by remember { mutableStateOf("") }
    var insulin by remember { mutableStateOf("") }



    Column(Modifier.padding(16.dp)) {

        Text("Sugerencia de dosis.", style = MaterialTheme.typography.titleLarge, color = Color.Blue)
        Spacer(Modifier.height(6.dp))

        Text("07:00 am → $morningSuggestion",color = Color.DarkGray, fontSize = 20.sp)
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        Spacer(Modifier.height(6.dp))
        Text("10:30 pm → $nightSuggestion",color = Color.Gray, fontSize = 20.sp)


        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = glucose,
            onValueChange = { glucose = it },
            label = { Text("Glucosa (mg/dL)",color = Color.Red) }
            ,
            textStyle = LocalTextStyle.current.copy(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black,
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = insulin,
            onValueChange = { insulin = it },
            label = { Text("Insulina aplicada (UI)", color = Color.Red) },
            textStyle = LocalTextStyle.current.copy(color = Color.Black),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black,
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )



        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            val g = glucose.toIntOrNull()
            val i = insulin.toFloatOrNull()
            if (g != null && i != null) {
                viewModel.addGlucose(g, i)
                glucose = ""
                insulin = ""
            }
        }) {
            Text("Guardar")
        }

        Spacer(Modifier.height(24.dp))

        LazyColumn {
            items(glucoseList) { item ->
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("Fecha: ${formatDate(item.timestamp)}")
                    Text("Hora: ${formatTime(item.timestamp)}")
                    Text(
                        "Glucosa: ${String.format("%.1f", item.glucose / 18.0182)} mmol/L | Insulina: ${item.insulinDose} UI"
                    )

                }
                HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            }
        }
    }
}

fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        .format(Date(timestamp))

fun formatTime(timestamp: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault())
        .format(Date(timestamp))
