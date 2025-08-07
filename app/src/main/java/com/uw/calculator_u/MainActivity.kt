package com.uw.calculator_u

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uw.calculator_u.ui.theme.CalculatorUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorUTheme {
                CalculatorScreen()
            }
        }
    }
}

//The main screen of the calculator
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    //Main layout container
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.DarkGray)
        .padding(16.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            //Display for the calculation
            Text(
                text= formatDisplay(state),
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                fontWeight = FontWeight.Light,
                fontSize = 80.sp,
                color = Color.White,
                maxLines = 2
            )

            //Calculator buttons layout
            CalculatorButtonsGrid(
                onAction = viewModel::onAction
            )
        }
    }
}


//Formats the text to be shown on the display
private fun formatDisplay(state : CalculatorState):String{
    val number1 = state.number1
    val op = state.operation?.symbol ?: ""
    val number2 = state.number2
    return (number1 + op + number2).ifEmpty{"0"}
}

//Grid layout for all the Calculator buttons
@Composable
fun CalculatorButtonsGrid(onAction:(CalculatorAction) -> Unit){
    val buttonSpacing = 8.dp

    Column(verticalArrangement = Arrangement.spacedBy(buttonSpacing)){
        //Row 1: AC, Del, /
        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)){
            CalculatorButton(symbol = "AC", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Clear)})
            CalculatorButton(symbol = "Del", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Delete)})
            CalculatorButton(symbol = "÷", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Divide)) })
        }

        //Row 2: 7, 8, 9, *
        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)){
            CalculatorButton(symbol = "7", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(7)) })
            CalculatorButton(symbol = "8", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(8)) })
            CalculatorButton(symbol = "9", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(9)) })
            CalculatorButton(symbol = "×", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Multiply)) })
        }

        //Row 3: 4, 5, 6, -
        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)){
            CalculatorButton(symbol = "4", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(4)) })
            CalculatorButton(symbol = "5", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(5)) })
            CalculatorButton(symbol = "6", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(6)) })
            CalculatorButton(symbol = "-", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Subtract)) })
        }

        //Row 4: 1, 2, 3, +
        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)){
            CalculatorButton(symbol = "1", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(1)) })
            CalculatorButton(symbol = "2", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(2)) })
            CalculatorButton(symbol = "3", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(3)) })
            CalculatorButton(symbol = "+", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, onClick = { onAction(CalculatorAction.Operation(CalculatorOperation.Add)) })
        }

        //Row 5: 0, ., =
        Row(horizontalArrangement = Arrangement.spacedBy(buttonSpacing)){
            CalculatorButton(symbol = "0", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Number(0)) })
            CalculatorButton(symbol = ".", modifier = Modifier.weight(1f), onClick = { onAction(CalculatorAction.Decimal) })
            CalculatorButton(symbol = "=", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, onClick = { onAction(CalculatorAction.Calculate) })
        }
    }
}

//A single calculator button
@Composable
fun RowScope.CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    color : Color = MaterialTheme.colorScheme.secondary,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .weight(1f),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ){
        Text(text = symbol,fontSize = 36.sp,color = Color.White)
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    CalculatorUTheme {
        CalculatorScreen()
    }
}
