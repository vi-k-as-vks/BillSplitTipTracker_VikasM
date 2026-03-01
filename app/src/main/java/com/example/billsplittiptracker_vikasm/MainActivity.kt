package com.example.billsplittiptracker_vikasm

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BillSplitTipTracker()
        }
    }
}

@SuppressLint("UnrememberedMutableState")
@Composable
fun BillSplitTipTracker() {

    // ---------------- STATE MODEL ----------------
    var billAmount by remember { mutableStateOf("") }
    var numPeople by remember { mutableStateOf("1") }
    var tipPercentage by remember { mutableStateOf("15") }
    var roundUp by remember { mutableStateOf(false) }
    var historyList by remember { mutableStateOf(listOf<String>()) }

    // ----------- DERIVED STATE (Result) ----------
    val result by derivedStateOf {
        calculatePerPerson(
            billAmount,
            numPeople,
            tipPercentage,
            roundUp
        )
    }

    val isInputValid = billAmount.toDoubleOrNull()?.let { it > 0 } == true &&
            numPeople.toIntOrNull()?.let { it >= 1 } == true &&
            tipPercentage.toDoubleOrNull()?.let { it >= 0 } == true

    // ---------------- UI LAYOUT ----------------
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text("Bill Split & Tip Tracker", style = MaterialTheme.typography.titleLarge)

        // Bill Amount
        OutlinedTextField(
            value = billAmount,
            onValueChange = { billAmount = it },
            label = { Text("Bill Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = billAmount.isNotEmpty() && billAmount.toDoubleOrNull()?.let { it <= 0 } == true,
            modifier = Modifier.fillMaxWidth()
        )

        // Number of People
        OutlinedTextField(
            value = numPeople,
            onValueChange = { numPeople = it },
            label = { Text("Number of People") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = numPeople.isNotEmpty() && numPeople.toIntOrNull()?.let { it < 1 } == true,
            modifier = Modifier.fillMaxWidth()
        )

        // Tip Percentage
        OutlinedTextField(
            value = tipPercentage,
            onValueChange = { tipPercentage = it },
            label = { Text("Tip Percentage (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = tipPercentage.isNotEmpty() && tipPercentage.toDoubleOrNull()?.let { it < 0 } == true,
            modifier = Modifier.fillMaxWidth()
        )

        // Round Up Switch
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Round Up Tip")
            Switch(
                checked = roundUp,
                onCheckedChange = { roundUp = it }
            )
        }

        // Calculate Button
        Button(
            onClick = { /* result auto-updates via derivedStateOf */ },
            enabled = isInputValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        // Save Button
        Button(
            onClick = {
                historyList = historyList + "Per Person: ₹ %.2f".format(result)
            },
            enabled = isInputValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }

        // Clear Button
        Button(
            onClick = {
                billAmount = ""
                numPeople = "1"
                tipPercentage = "15"
                roundUp = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear")
        }

        // Result Display
        Text(
            text = "Per Person: ₹ %.2f".format(result),
            style = MaterialTheme.typography.titleMedium
        )

        // History List
        Text("History:")
        LazyColumn {
            items(historyList) { item ->
                Text(text = item)
            }
        }
    }
}

// ---------------- CALCULATION FUNCTION ----------------
fun calculatePerPerson(
    billAmount: String,
    numPeople: String,
    tipPercentage: String,
    roundUp: Boolean
): Double {

    val bill = billAmount.toDoubleOrNull() ?: return 0.0
    val people = numPeople.toIntOrNull() ?: return 0.0
    val tipPercent = tipPercentage.toDoubleOrNull() ?: return 0.0

    if (bill <= 0 || people < 1 || tipPercent < 0) return 0.0

    val tipAmount = bill * (tipPercent / 100)
    val totalAmount = bill + tipAmount
    val perPerson = totalAmount / people

    return if (roundUp) ceil(perPerson) else perPerson
}