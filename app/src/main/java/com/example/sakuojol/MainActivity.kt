package com.example.sakuojol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.sakuojol.data.LocalRepository
import com.example.sakuojol.model.AppScreen
import com.example.sakuojol.model.SakuOjolUiState
import com.example.sakuojol.ui.SakuOjolViewModel
import com.example.sakuojol.ui.screens.BerandaScreen
import com.example.sakuojol.ui.screens.CatatScreen
import com.example.sakuojol.ui.screens.RiwayatScreen
import com.example.sakuojol.ui.screens.ServisScreen

private val SakuOjolColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    secondary = Color(0xFF14B8A6)
)

class MainActivity : ComponentActivity() {
    private val viewModel: SakuOjolViewModel by viewModels {
        SakuOjolViewModel.Factory(LocalRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = SakuOjolColors) {
                val state by viewModel.uiState.collectAsState()
                SakuOjolApp(
                    state = state,
                    onNavigate = viewModel::navigateTo,
                    onSaveTransaction = viewModel::addTransaction,
                    onDeleteTransaction = viewModel::deleteTransaction,
                    onAddDeposit = viewModel::addServiceDeposit,
                    onUpdateTarget = viewModel::updateServiceTarget,
                    onToggleAuto = viewModel::toggleAutoAllocation,
                    onSelectPeriod = viewModel::selectPeriod
                )
            }
        }
    }
}

@Composable
fun SakuOjolApp(
    state: SakuOjolUiState,
    onNavigate: (AppScreen) -> Unit,
    onSaveTransaction: (com.example.sakuojol.model.TransactionType, String, com.example.sakuojol.model.PaymentMethod, String, String) -> Boolean,
    onDeleteTransaction: (String) -> Unit,
    onAddDeposit: (String) -> Boolean,
    onUpdateTarget: (String) -> Boolean,
    onToggleAuto: (Boolean) -> Unit,
    onSelectPeriod: (com.example.sakuojol.model.PeriodFilter) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                AppScreen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = state.currentScreen == screen,
                        onClick = { onNavigate(screen) },
                        icon = { Text(screen.symbol, fontWeight = FontWeight.Bold) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (state.currentScreen) {
                AppScreen.BERANDA -> BerandaScreen(state = state, onNavigate = onNavigate)
                AppScreen.CATAT -> CatatScreen(
                    feedbackMessage = state.feedbackMessage,
                    onSave = onSaveTransaction
                )
                AppScreen.SERVIS -> ServisScreen(
                    state = state,
                    onAddDeposit = onAddDeposit,
                    onUpdateTarget = onUpdateTarget,
                    onToggleAuto = onToggleAuto
                )
                AppScreen.RIWAYAT -> RiwayatScreen(
                    state = state,
                    onSelectPeriod = onSelectPeriod,
                    onDelete = onDeleteTransaction
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SakuOjolPreview() {
    MaterialTheme(colorScheme = SakuOjolColors) {
        BerandaScreen(state = SakuOjolUiState(), onNavigate = {})
    }
}
