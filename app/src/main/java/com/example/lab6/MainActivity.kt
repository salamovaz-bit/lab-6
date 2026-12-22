package com.example.lab6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HabitTheme {
                Surface {
                    val vm: HabitViewModel = viewModel()
                    val state by vm.state.collectAsState()
                    HabitScreen(
                        state = state,
                        onAction = vm::onAction
                    )
                }
            }
        }
    }
}