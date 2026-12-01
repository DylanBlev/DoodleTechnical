package com.example.doodletechnical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.doodletechnical.ui.theme.DoodleTechnicalTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DoodleScreen()
        }
    }
}

@Preview (showBackground = true, showSystemUi = true)
@Composable
fun DoodleScreen() {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth().border(2.dp, Color.Blue).background(Color.White)) { Text ("Drawing area", Modifier.padding(8.dp))}
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(100.dp).border(2.dp, Color.Gray).background(Color(0xFFEEEEEE)).padding(8.dp)) {Text("Tool bar area")}
    }
}