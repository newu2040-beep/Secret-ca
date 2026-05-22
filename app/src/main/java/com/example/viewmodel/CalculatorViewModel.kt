package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class CalculatorViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _displayValue = MutableStateFlow("0")
    val displayValue: StateFlow<String> = _displayValue.asStateFlow()

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _unlockVaultTrigger = MutableStateFlow(false)
    val unlockVaultTrigger: StateFlow<Boolean> = _unlockVaultTrigger.asStateFlow()
    
    private val _setupVaultTrigger = MutableStateFlow(false)
    val setupVaultTrigger: StateFlow<Boolean> = _setupVaultTrigger.asStateFlow()

    private var currentOperation = ""
    private var previousValue = ""
    private var isNewValue = true

    fun onEvent(event: CalculatorEvent) {
        when (event) {
            is CalculatorEvent.Number -> appendNumber(event.number)
            is CalculatorEvent.Operation -> setOperation(event.operation)
            is CalculatorEvent.Calculate -> calculateResult()
            is CalculatorEvent.Clear -> clear()
            is CalculatorEvent.ToggleSign -> toggleSign()
            is CalculatorEvent.Percent -> calculatePercent()
        }
    }

    private fun appendNumber(number: String) {
        if (isNewValue) {
            _displayValue.value = number
            isNewValue = false
        } else {
            if (_displayValue.value == "0" && number != ".") {
                _displayValue.value = number
            } else if (number == "." && _displayValue.value.contains(".")) {
                 return // prevent multiple dots
            } else {
                _displayValue.value += number
            }
        }
        updateExpression()
    }

    private fun setOperation(operation: String) {
        if (!isNewValue) {
            calculateResult(internal = true)
        }
        previousValue = _displayValue.value
        currentOperation = operation
        isNewValue = true
        updateExpression()
    }

    private fun calculateResult(internal: Boolean = false) {
        if (currentOperation.isEmpty() || previousValue.isEmpty()) return

        val val1 = previousValue.toDoubleOrNull() ?: 0.0
        val val2 = _displayValue.value.toDoubleOrNull() ?: 0.0

        val result = when (currentOperation) {
            "+" -> val1 + val2
            "-" -> val1 - val2
            "×" -> val1 * val2
            "÷" -> if (val2 != 0.0) val1 / val2 else Double.NaN
            else -> val2
        }

        val resultStr = if (result.isNaN()) "Error" else formatResult(result)
        
        // --- VAULT LOGIC ---
        // Let's use the sequence of the full expression for unlocking.
        if (!internal && _expression.value.isNotEmpty()) {
            checkSecretCode(_expression.value.replace(" ", "") + "=" + resultStr)
        }

        _displayValue.value = resultStr
        if (!internal) {
             _expression.value += " = $resultStr"
             currentOperation = ""
             previousValue = ""
        }
        isNewValue = true
    }
    
    private fun checkSecretCode(fullEq: String) {
        viewModelScope.launch {
            val isSetup = settingsRepository.isVaultSetupComplete.firstOrNull() ?: false
            val password = settingsRepository.vaultPassword.firstOrNull() ?: "1111=" // default initial
            
            // For setup, if no password is set, any sequence equal to 1111= triggers setup
            if (!isSetup) {
                 if (fullEq.endsWith("1111=") || _displayValue.value == "1111") {
                      _setupVaultTrigger.value = true
                 }
            } else {
                 if (fullEq.endsWith(password) || _displayValue.value == password.replace("=","")) {
                      _unlockVaultTrigger.value = true
                 }
            }
        }
    }

    private fun formatResult(result: Double): String {
        return if (result == result.toLong().toDouble()) {
            result.toLong().toString()
        } else {
            val round = String.format("%.8f", result).trimEnd('0').trimEnd('.')
            round
        }
    }

    private fun clear() {
        _displayValue.value = "0"
        _expression.value = ""
        currentOperation = ""
        previousValue = ""
        isNewValue = true
    }

    private fun toggleSign() {
        val curr = _displayValue.value.toDoubleOrNull() ?: return
        _displayValue.value = formatResult(curr * -1)
        updateExpression()
    }

    private fun calculatePercent() {
        val curr = _displayValue.value.toDoubleOrNull() ?: return
        _displayValue.value = formatResult(curr / 100.0)
        isNewValue = true
        updateExpression()
    }

    private fun updateExpression() {
        _expression.value = buildString {
            if (previousValue.isNotEmpty()) append(previousValue)
            if (currentOperation.isNotEmpty()) append(" $currentOperation ")
            if (!isNewValue) append(_displayValue.value)
        }
    }
    
    fun resetTriggers() {
        _unlockVaultTrigger.value = false
        _setupVaultTrigger.value = false
    }
}

sealed class CalculatorEvent {
    data class Number(val number: String) : CalculatorEvent()
    data class Operation(val operation: String) : CalculatorEvent()
    object Calculate : CalculatorEvent()
    object Clear : CalculatorEvent()
    object ToggleSign : CalculatorEvent()
    object Percent : CalculatorEvent()
}
