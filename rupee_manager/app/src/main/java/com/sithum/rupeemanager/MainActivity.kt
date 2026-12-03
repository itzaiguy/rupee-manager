package com.sithum.rupeemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sithum.rupeemanager.data.FinanceViewModel
import com.sithum.rupeemanager.ui.RupeeApp

/**
 * Entry point only. All UI lives under ui/ (theme, components, dialogs, screens, RupeeApp) and
 * all data access lives under data/ (Room + the view model) — see those packages for everything
 * that used to be in this one file.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val financeViewModel: FinanceViewModel = viewModel()
            RupeeApp(financeViewModel)
        }
    }
}
