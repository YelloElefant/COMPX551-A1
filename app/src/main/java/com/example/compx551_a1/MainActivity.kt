package com.example.compx551_a1

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WelcomeScreen(
                    onOpenSensors = {
                        // callback to open the sensor activity
                        startActivity(Intent(this, SensorActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(onOpenSensors: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        // this ligit just sets the layout, each function makes thath thing and pouts it
        // on the screen with a list of params
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null, // decorative, so skip accessibility label
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, // center everything hieght and width
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sensor Explorer",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Alexander Trotter",
                fontSize = 20.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp)) // generic gap
            Button(onClick = onOpenSensors) { // calls the callback to open intent
                Text("View Sensors")
            }
        }
    }
}