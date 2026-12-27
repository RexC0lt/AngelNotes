package com.rexc0lt.angelnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rexc0lt.angelnotes.ui.AngelNotesApp
import com.rexc0lt.angelnotes.ui.theme.AngelNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AngelNotesTheme {
                AngelNotesApp()
            }
        }
    }
}
