package com.numel.nidiabet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.numel.nidiabet.ui.theme.NiDiabetTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DatabaseProvider.provide(this)

        val viewModel = ViewModelProvider(
            this,
            GlucoseViewModelFactory(database)
        )[GlucoseViewModel::class.java]

        setContent {
            NiDiabetTheme {
                GlucoseScreen(viewModel)
            }
        }
    }
}
