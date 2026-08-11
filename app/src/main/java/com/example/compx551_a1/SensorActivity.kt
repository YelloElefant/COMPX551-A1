package com.example.compx551_a1

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class SensorActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    // lateinit (i promis i will init this)
    private var sensors: List<Sensor> = emptyList()
    // list of each sensor, to hash against in the value map

    // Sensor -> latest formatted reading.
    // mutableStateMapOf is a Compose "snapshot" map: writing to it
    // automatically triggers recomposition of anything that read it.
    private val readings = mutableStateMapOf<Sensor, String>()
    // hashmap for each sesnors value each value sepperated by "   "
    // using mutableStateMapOf, gives me the redraw on value change that i need

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // The only line that changes between Parts B, C and D
        // Part B (one sensor):
        //   sensors = listOfNotNull(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER))
        // Part C (five sensors):
        //   sensors = listOf(
        //       Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE, Sensor.TYPE_LIGHT,
        //       Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_PRESSURE
        //   ).mapNotNull { sensorManager.getDefaultSensor(it) }
        // Part D (all sensors):
        sensors = sensorManager.getSensorList(Sensor.TYPE_ALL)
            // One-shot sensors (e.g. Significant Motion) use a different
            // TriggerEventListener API and never deliver via onSensorChanged,
            // so we skip them rather than show a card that stays blank forever.
            .filter { it.reportingMode != Sensor.REPORTING_MODE_ONE_SHOT }

        setContent {
            MaterialTheme {
                SensorScreen(sensors = sensors, readings = readings)
            }
        }
    }

    // Lifecycle: register when visible, unregister when not.
    // Sensors keep the hardware powered and flood you with callbacks,
    // so leaving them registered while backgrounded burns battery for nothing.
    // onResume/onPause
    override fun onResume() {
        super.onResume()
        sensors.forEach { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // Called by the system every time any registered sensor produces a value.
    // event.values is a FloatArray whose length depends on the sensor, so I just
    // join them with "   " and round each to 2 sigfig
    override fun onSensorChanged(event: SensorEvent) {
        readings[event.sensor] =
            event.values.joinToString("   ") { "%.2f".format(it) }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Required by the interface; we don't need it for display.
        // if I use the readings this would help say whether a sensor is acurate
        // to a level i would accept only usefull for app that need that functionality
    }
}

@Composable
fun SensorScreen(sensors: List<Sensor>, readings: Map<Sensor, String>) {
    // same as previouse screen, just describes how to layout the screen.
    // but most of the value displayed are based on a mutableStateOf
    // so change that variables value forces a redraw of just that card
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(12.dp)
    ) {
        Text(
            text = "Sensor Explorer — Alexander Trotter",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${sensors.size} sensor${if (sensors.size == 1) "" else "s"} detected",
            // plural check because why not theres no ternary like in JS :(
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Part E (Responsive)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 170.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
            // ligit just flex box in css, with gap set and min-width on each child
        ) {
            items(
                items = sensors,
                // name alone can collide between wakeup/non-wakeup variants,
                // so include the wakeup flag to keep keys unique
                key = { "${it.name}|${it.isWakeUpSensor}" }
            ) { sensor ->
                SensorCard(
                    sensor = sensor,
                    value = readings[sensor] ?: "waiting for data..."
                )
            }
        }
    }
}

@Composable
fun SensorCard(sensor: Sensor, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = sensor.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2
            )
            Text(
                text = sensor.vendor,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        // sensor name, vendor, then the value string
    }
}