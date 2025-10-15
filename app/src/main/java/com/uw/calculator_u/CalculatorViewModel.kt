package com.uw.calculator_u

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorState())
    val uiState: StateFlow<CalculatorState> = _uiState.asStateFlow()

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> enterNumber(action.number)
            is CalculatorAction.Decimal -> enterDecimal()
            is CalculatorAction.Clear -> _uiState.value = CalculatorState()
            is CalculatorAction.Delete -> performDeletion()
            is CalculatorAction.Operation -> setOperation(action.operation)
            is CalculatorAction.Calculate -> performCalculation()
        }
    }

    private fun enterNumber(number: Int) {
        _uiState.update { currentState ->
            if (currentState.operation == null) {
                if (currentState.number1.length >= 8) {
                    currentState
                } else if (currentState.number1.contains(".") && currentState.number2.isBlank()) {
                     currentState.copy(number1 = number.toString())
                }
                else {
                    currentState.copy(number1 = currentState.number1 + number)
                }
            } else {
                if (currentState.number2.length >= 8) {
                    currentState
                } else {
                    currentState.copy(number2 = currentState.number2 + number)
                }
            }
        }
    }

    private fun enterDecimal() {
        _uiState.update { currentState ->
            if (currentState.operation == null) {
                if (!currentState.number1.contains(".") && currentState.number1.isNotBlank()) {
                    currentState.copy(number1 = currentState.number1 + ".")
                } else if (currentState.number1.isBlank()){
                    currentState.copy(number1 = "0.")
                } else {
                    currentState
                }
            } else {
                if (!currentState.number2.contains(".") && currentState.number2.isNotBlank()) {
                    currentState.copy(number2 = currentState.number2 + ".")
                } else if (currentState.number2.isBlank()){
                    currentState.copy(number2 = "0.")
                } else {
                    currentState
                }
            }
        }
    }

    private fun performDeletion() {
        _uiState.update { currentState ->
            when {
                currentState.number2.isNotBlank() -> currentState.copy(number2 = currentState.number2.dropLast(1))
                currentState.operation != null -> currentState.copy(operation = null)
                currentState.number1.isNotBlank() -> currentState.copy(number1 = currentState.number1.dropLast(1))
                else -> currentState
            }
        }
    }

    private fun setOperation(operation: CalculatorOperation) {
        _uiState.update { currentState ->
            if (currentState.number1.isNotBlank() && currentState.number2.isNotBlank()) {
                val newState = performCalculationInternal(currentState)
                newState.copy(operation = operation)
            } else if (currentState.number1.isNotBlank()) {
                currentState.copy(operation = operation)
            } else {
                currentState
            }
        }
    }

    private fun performCalculation() {
        _uiState.update(::performCalculationInternal)
    }

    private fun performCalculationInternal(currentState: CalculatorState): CalculatorState {
        val number1 = currentState.number1.toDoubleOrNull()
        val number2 = currentState.number2.toDoubleOrNull()
        if (number1 != null && number2 != null) {
            val result = when (currentState.operation) {
                is CalculatorOperation.Add -> number1 + number2
                is CalculatorOperation.Subtract -> number1 - number2
                is CalculatorOperation.Multiply -> number1 * number2
                is CalculatorOperation.Divide -> {
                    if (number2 == 0.0) {
                        return currentState.copy(
                            number1 = "Error",
                            number2 = "",
                            operation = null
                        )
                    }
                    number1 / number2
                }
                null -> return currentState // No operation selected
            }
            return CalculatorState(number1 = result.toString().take(12)) // Reset the state after calculation
        }
        return currentState
    }
}
