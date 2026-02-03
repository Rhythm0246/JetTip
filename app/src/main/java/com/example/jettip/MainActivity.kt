package com.example.jettip


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.jettip.ui.theme.JetTipTheme
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Slider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import com.example.jettip.components.InputField
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.input.ImeAction
import com.example.jettip.widgets.RoundIconButton


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApp {
                    MainContent()
                }
            }
        }

    }


@Composable
fun MyApp(content : @Composable () -> Unit){
    JetTipTheme {
        Surface(color = MaterialTheme.colorScheme.background){
            content()
        }

    }

}



@Composable
fun TotalPerPersonUi(totalperperson : Double = 32.00){
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(height=130.dp)
            .clip(shape = RoundedCornerShape(corner = CornerSize(12.dp)))
    )
    {
        Column(modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            val total = "%.2f".format(totalperperson)
            Text(text = "Total Per Person",
                style = MaterialTheme.typography.bodyMedium)
            Text(text = "$$total",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold)
        }
    }
}


@Composable
fun MainContent() {
    val totalBillState = remember { mutableStateOf("") }
    val numberOfPeopleState = remember {
        mutableIntStateOf(1)
    }
    val sliderPositionState = remember {
        mutableFloatStateOf(0f)
    }

    BillForm(
        totalBillState = totalBillState,
        numberOfPeopleState = numberOfPeopleState,
        sliderPositionState = sliderPositionState
    )

}
@Composable
fun BillForm(
             totalBillState : MutableState<String>,
             numberOfPeopleState : MutableState<Int>,
             sliderPositionState:  MutableState<Float>,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val validState = remember {
        derivedStateOf {
            totalBillState.value.trim().isNotEmpty()
        }
    }

    val percent by remember{
        derivedStateOf{
            sliderPositionState.value.toInt()
        }
    }
    val totaltip by remember{
        derivedStateOf{
            val bill = totalBillState.value.toDoubleOrNull() ?: 0.0
            (bill * (percent/100f)).toInt()
        }
    }
    val  totalperPerson by remember{
        derivedStateOf{
            val bill = totalBillState.value.toDoubleOrNull() ?: 0.0
            (totaltip+bill)/numberOfPeopleState.value
        }
    }


    Surface(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(CornerSize(8.dp)),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            TotalPerPersonUi(totalperPerson)
            InputField(
                valueState = totalBillState,
                labelId = "Enter Bill",
                isSingleLine = true,
                imeAction = ImeAction.Done,
                onAction = KeyboardActions(
                    onDone = {
                        if (!validState.value) return@KeyboardActions
                        totalBillState.value = totalBillState.value.trim()
                        keyboardController?.hide()
                    }
                )
            )
            if (validState.value) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Split")
                    Row {
                        RoundIconButton(
                            imageVector = Icons.Default.Add,
                            onClick = { if (numberOfPeopleState.value != 1) numberOfPeopleState.value -= 1 }
                        )
                        Text(
                            text = "${numberOfPeopleState.value}",
                            modifier = Modifier.align(Alignment.CenterVertically)
                                .padding(start = 9.dp, end = 9.dp)
                        )
                        RoundIconButton(
                            imageVector = Icons.Default.Add,
                            onClick = { numberOfPeopleState.value += 1 }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                )
                {
                    Text(
                        text = "Tip",
                        modifier = Modifier.align(alignment = Alignment.CenterVertically)
                    )
                    Spacer(modifier = Modifier.width(170.dp))
                    Text(
                        text = "$$totaltip",
                        modifier = Modifier.align(alignment = Alignment.CenterVertically)
                    )
                }
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "$percent")
                    Spacer(modifier = Modifier.height(14.dp))
                    Slider(
                        value = sliderPositionState.value,
                        onValueChange = { newVal ->
                            sliderPositionState.value = newVal
                        },
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp
                        ),
                        steps = 0,
                        valueRange = 0f..100f
                    )

                }

            }

        }
    }
}



