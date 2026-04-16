package com.cst3115.enterprise.fieldforce360.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.cst3115.enterprise.fieldforce360.ui.FieldForceApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldForceApp()
        }
    }
}
