package com.example.sakuojol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sakuojol.model.AppScreen
import com.example.sakuojol.model.FinanceCalculator
import com.example.sakuojol.model.PaymentMethod
import com.example.sakuojol.model.PeriodFilter
import com.example.sakuojol.model.SakuOjolUiState
import com.example.sakuojol.model.TransactionType
import com.example.sakuojol.model.formatRupiah

private val TealPrimary = Color(0xFF0F766E)
private val TealSoft = Color(0xFFF0FDFA)
private val IncomeGreen = Color(0xFF047857)
private val ExpenseRed = Color(0xFFB91C1C)

@Composable
fun BerandaScreen(
    state: SakuOjolUiState,
    onNavigate: (AppScreen) -> Unit
) {
    val todayTx = FinanceCalculator.filterByPeriod(
        state.transactions,
        PeriodFilter.DAILY,
        System.currentTimeMillis()
    )
    val income = FinanceCalculator.totalIncome(todayTx)
    val expense = FinanceCalculator.totalExpense(todayTx)
    val profit = income - expense
    val saved = FinanceCalculator.totalServiceSaved(state.serviceDeposits)
    val progress = FinanceCalculator.serviceProgress(saved, state.serviceTarget)
    val remaining = (state.serviceTarget - saved).coerceAtLeast(0L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "SakuOjol — Ringkasan Hari Ini",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TealPrimary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TealSoft)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Laba Bersih Hari Ini", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = formatRupiah(profit),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TealPrimary
                )
                Text(
                    "Sudah mencakup tips tunai & potong bensin/parkir",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pemasukan", style = MaterialTheme.typography.labelMedium)
                    Text(
                        formatRupiah(income),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pengeluaran", style = MaterialTheme.typography.labelMedium)
                    Text(
                        formatRupiah(expense),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ExpenseRed
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Pos Tabungan Servis Rutin", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("${formatRupiah(saved)} / ${formatRupiah(state.serviceTarget)}", fontWeight = FontWeight.SemiBold)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    color = TealPrimary
                )
                Text(
                    text = if (remaining > 0L) "Sisa ${formatRupiah(remaining)} menuju target servis" else "Target servis sudah tercapai!",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Button(
            onClick = { onNavigate(AppScreen.CATAT) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            Text("+ Catat Transaksi Cepat")
        }

        OutlinedButton(
            onClick = { onNavigate(AppScreen.SERVIS) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sisihkan ke Pos Servis")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatatScreen(
    feedbackMessage: String?,
    onSave: (TransactionType, String, PaymentMethod, String, String) -> Boolean
) {
    var selectedType by remember { mutableStateOf(TransactionType.INCOME) }
    var amountText by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var selectedCategory by remember { mutableStateOf("Orderan") }
    var noteText by remember { mutableStateOf("") }
    val categories = listOf("Orderan", "Tips", "Parkir", "Bensin", "Makan", "Lainnya")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Catat Transaksi",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TealPrimary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TransactionType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(type.label) }
                )
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Nominal (Rp)") },
            placeholder = { Text("Contoh: 25000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text("Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaymentMethod.entries.forEach { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = { selectedMethod = method },
                    label = { Text(method.label) }
                )
            }
        }

        Text("Kategori Cepat", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Catatan Singkat (Opsional)") },
            placeholder = { Text("Misal: Parkir mall / tips tunai") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val ok = onSave(selectedType, amountText, selectedMethod, selectedCategory, noteText)
                if (ok) {
                    amountText = ""
                    noteText = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
        ) {
            Text("Simpan Transaksi")
        }

        if (!feedbackMessage.isNullOrBlank()) {
            Text(feedbackMessage, color = TealPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ServisScreen(
    state: SakuOjolUiState,
    onAddDeposit: (String) -> Boolean,
    onUpdateTarget: (String) -> Boolean,
    onToggleAuto: (Boolean) -> Unit
) {
    val saved = FinanceCalculator.totalServiceSaved(state.serviceDeposits)
    val progress = FinanceCalculator.serviceProgress(saved, state.serviceTarget)
    val pct = (progress * 100).toInt()
    var depositText by remember { mutableStateOf(state.dailyAutoAllocation.toString()) }
    var targetText by remember { mutableStateOf(state.serviceTarget.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Pos Tabungan Servis Rutin",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TealPrimary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = TealSoft)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Terkumpul ($pct%)", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${formatRupiah(saved)} / ${formatRupiah(state.serviceTarget)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TealPrimary
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = TealPrimary
                    )
                    Text("Untuk ganti oli, kampas rem, dan tune-up rutin", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Alokasi Otomatis Harian", fontWeight = FontWeight.SemiBold)
                    Text("${formatRupiah(state.dailyAutoAllocation)} / hari", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = state.autoAllocationEnabled,
                    onCheckedChange = onToggleAuto
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = depositText,
                    onValueChange = { depositText = it },
                    label = { Text("Nominal Setoran") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = { onAddDeposit(depositText) },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Setor")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Ubah Target Servis") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedButton(onClick = { onUpdateTarget(targetText) }) {
                    Text("Simpan")
                }
            }
        }

        if (!state.feedbackMessage.isNullOrBlank()) {
            item {
                Text(state.feedbackMessage, color = TealPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Riwayat Setoran Servis", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(state.serviceDeposits, key = { it.id }) { dep ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(dep.dateLabel)
                Text("+${formatRupiah(dep.amount)}", color = IncomeGreen, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider()
        }
    }
}

@Composable
fun RiwayatScreen(
    state: SakuOjolUiState,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onDelete: (String) -> Unit
) {
    val filtered = FinanceCalculator.filterByPeriod(
        state.transactions,
        state.selectedPeriod,
        System.currentTimeMillis()
    )
    val income = FinanceCalculator.totalIncome(filtered)
    val expense = FinanceCalculator.totalExpense(filtered)
    val profit = income - expense

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Riwayat & Rekap",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TealPrimary
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PeriodFilter.entries.forEach { period ->
                    FilterChip(
                        selected = state.selectedPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(period.label) }
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Pemasukan")
                        Text(formatRupiah(income), color = IncomeGreen, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Pengeluaran")
                        Text(formatRupiah(expense), color = ExpenseRed, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Laba Bersih", fontWeight = FontWeight.Bold)
                        Text(formatRupiah(profit), fontWeight = FontWeight.ExtraBold, color = TealPrimary)
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text("Belum ada transaksi pada periode ini.")
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${tx.category} (${tx.method.label})", fontWeight = FontWeight.SemiBold)
                            if (tx.note.isNotBlank()) {
                                Text(tx.note, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val sign = if (tx.type == TransactionType.INCOME) "+" else "-"
                            val color = if (tx.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
                            Text("$sign${formatRupiah(tx.amount)}", color = color, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { onDelete(tx.id) }) {
                                Text("Hapus", color = ExpenseRed)
                            }
                        }
                    }
                }
            }
        }
    }
}
