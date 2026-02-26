package com.example.tiptracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                BillSplitScreen()
            }
        }
    }
}

@Composable
fun BillSplitScreen() {

    // 🔹 Mutable States
    var billAmount by remember { mutableStateOf("") }
    var numPeople by remember { mutableStateOf("") }
    var tipPercentage by remember { mutableStateOf("") }
    var roundUp by remember { mutableStateOf(false) }

    var result by remember { mutableDoubleStateOf(0.0) }
    var errorMessage by remember { mutableStateOf("") }

    val historyList = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Bill Split & Tip Tracker", fontSize = 22.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Bill Input
        OutlinedTextField(
            value = billAmount,
            onValueChange = { billAmount = it },
            label = { Text("Bill Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = errorMessage.contains("Bill"),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 People Input
        OutlinedTextField(
            value = numPeople,
            onValueChange = { numPeople = it },
            label = { Text("Number of People") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = errorMessage.contains("People"),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Tip Input
        OutlinedTextField(
            value = tipPercentage,
            onValueChange = { tipPercentage = it },
            label = { Text("Tip %") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Round Up Toggle
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Round Up")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = roundUp,
                onCheckedChange = { roundUp = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Error Message
        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🔹 Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(onClick = {

                errorMessage = ""

                val bill = billAmount.toDoubleOrNull()
                val people = numPeople.toIntOrNull()
                val tip = tipPercentage.toDoubleOrNull()

                if (bill == null || bill <= 0) {
                    errorMessage = "Bill must be greater than 0"
                    return@Button
                }

                if (people == null || people < 1) {
                    errorMessage = "People must be at least 1"
                    return@Button
                }

                val tipAmount = bill * ((tip ?: 0.0) / 100)
                var totalPerPerson = (bill + tipAmount) / people

                if (roundUp) {
                    totalPerPerson = ceil(totalPerPerson)
                }

                result = totalPerPerson

            }) {
                Text("Calculate")
            }

            Button(onClick = {
                val entry = "Bill: $billAmount | People: $numPeople | Tip: $tipPercentage% | ₹${"%.2f".format(result)}"
                historyList.add(entry)
            }) {
                Text("Save")
            }

            Button(onClick = {
                billAmount = ""
                numPeople = ""
                tipPercentage = ""
                roundUp = false
                result = 0.0
                errorMessage = ""
            }) {
                Text("Clear")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 Result Display
        Text("Result: ₹${"%.2f".format(result)} per person", fontSize = 18.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 History Section
        Text("History", fontSize = 18.sp)

        LazyColumn {
            items(historyList) { item ->
                Text(item)
            }
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BillSplitScreenPreview() {
    MaterialTheme {
        BillSplitScreen()
    }
}