package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CompanyEntity
import com.example.data.local.OfficeEntity
import com.example.data.local.PassengerReviewEntity
import com.example.data.local.TrafficFineEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.VehicleEntity
import com.example.data.repository.GameRepository
import com.example.model.BankLoanOffer
import com.example.model.GameCatalog
import com.example.model.formatAzn
import com.example.model.formatKm
import com.example.ui.FinanceSubTab
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldProfit
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyRoute
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class LeaderboardRow(
    val name: String,
    val netWorth: Long,
    val fleetCount: Int,
    val rides: Int,
    val isPlayer: Boolean
)

@Composable
fun FinanceScreen(
    company: CompanyEntity,
    vehicles: List<VehicleEntity>,
    offices: List<OfficeEntity>,
    transactions: List<TransactionEntity>,
    trafficFines: List<TrafficFineEntity>,
    reviews: List<PassengerReviewEntity>,
    subTab: FinanceSubTab,
    onSelectSubTab: (FinanceSubTab) -> Unit,
    onTakeLoanOffer: (BankLoanOffer) -> Unit,
    onRepayLoan: (Long) -> Unit,
    onPayFine: (TrafficFineEntity) -> Unit,
    onPayAllFines: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalIncome = remember(transactions) { transactions.filter { it.isIncome }.sumOf { it.amountAzn } }
    val totalExpense = remember(transactions) { transactions.filter { !it.isIncome }.sumOf { it.amountAzn } }
    val unpaidFines = remember(trafficFines) { trafficFines.filter { !it.isPaid } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Surface(
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = when (subTab) {
                            FinanceSubTab.FINANCE -> Icons.Filled.AccountBalance
                            FinanceSubTab.FINES -> Icons.Filled.WarningAmber
                            FinanceSubTab.LEADERBOARD -> Icons.Filled.EmojiEvents
                            FinanceSubTab.REVIEWS -> Icons.Filled.RateReview
                        },
                        contentDescription = null,
                        tint = if (subTab == FinanceSubTab.FINES && unpaidFines.isNotEmpty()) CrimsonAlert else AmberBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when (subTab) {
                            FinanceSubTab.FINANCE -> "BANK VƏ MALİYYƏ"
                            FinanceSubTab.FINES -> "DYP CƏRİMƏLƏRİ (${unpaidFines.size})"
                            FinanceSubTab.LEADERBOARD -> "TAKSİ PARKI SIRALAMASI"
                            FinanceSubTab.REVIEWS -> "MÜŞTƏRİ RƏYLƏRİ (${reviews.size})"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FinanceTabPill(
                            label = "Bank & Maliyyə",
                            selected = subTab == FinanceSubTab.FINANCE,
                            testTag = "finance_tab_bank",
                            onClick = { onSelectSubTab(FinanceSubTab.FINANCE) }
                        )
                    }
                    item {
                        FinanceTabPill(
                            label = "Cərimələr (${unpaidFines.size})",
                            selected = subTab == FinanceSubTab.FINES,
                            alertCount = unpaidFines.size,
                            testTag = "finance_tab_fines",
                            onClick = { onSelectSubTab(FinanceSubTab.FINES) }
                        )
                    }
                    item {
                        FinanceTabPill(
                            label = "Sıralama",
                            selected = subTab == FinanceSubTab.LEADERBOARD,
                            testTag = "finance_tab_leaderboard",
                            onClick = { onSelectSubTab(FinanceSubTab.LEADERBOARD) }
                        )
                    }
                    item {
                        FinanceTabPill(
                            label = "Rəylər (${reviews.size})",
                            selected = subTab == FinanceSubTab.REVIEWS,
                            testTag = "finance_tab_reviews",
                            onClick = { onSelectSubTab(FinanceSubTab.REVIEWS) }
                        )
                    }
                }
            }
        }

        when (subTab) {
            FinanceSubTab.FINANCE -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FinanceMetricCard("SON GƏLİRLƏR", "+${formatAzn(totalIncome)}", EmeraldProfit, Modifier.weight(1f))
                            FinanceMetricCard("SON XƏRCLƏR", "-${formatAzn(totalExpense)}", CrimsonAlert, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FinanceMetricCard("TAMAMLANMIŞ GEDİŞ", "${company.totalRides} reys", AmberBright, Modifier.weight(1f))
                            FinanceMetricCard("ÜMUMİ YÜRÜŞ", formatKm(company.totalKmDriven.toInt()), SkyRoute, Modifier.weight(1f))
                        }
                    }
                    item { CashflowCanvasCard(transactions = transactions) }
                    item {
                        BankCreditSection(
                            company = company,
                            onTakeLoanOffer = onTakeLoanOffer,
                            onRepayLoan = onRepayLoan
                        )
                    }
                    item {
                        Text("SON ƏMƏLİYYATLAR (${transactions.size})", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                    items(transactions, key = { it.id }) { tx ->
                        Surface(
                            color = SlateCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(if (tx.isIncome) EmeraldContainer else CrimsonContainer, RoundedCornerShape(9.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (tx.isIncome) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                                            contentDescription = null,
                                            tint = if (tx.isIncome) EmeraldProfit else CrimsonAlert,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(tx.title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                        Text("${tx.dayNumber}-ci Gün • ${tx.category}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                    }
                                }
                                Text(
                                    text = (if (tx.isIncome) "+" else "-") + formatAzn(tx.amountAzn),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (tx.isIncome) EmeraldProfit else CrimsonAlert
                                )
                            }
                        }
                    }
                }
            }
            FinanceSubTab.FINES -> {
                FinesSubView(
                    trafficFines = trafficFines,
                    balanceAzn = company.balanceAzn,
                    onPayFine = onPayFine,
                    onPayAllFines = onPayAllFines
                )
            }
            FinanceSubTab.LEADERBOARD -> {
                LeaderboardSubView(company = company, vehicles = vehicles, offices = offices)
            }
            FinanceSubTab.REVIEWS -> {
                ReviewsSubView(reviews = reviews, reputation = company.reputation)
            }
        }
    }
}

@Composable
private fun BankCreditSection(
    company: CompanyEntity,
    onTakeLoanOffer: (BankLoanOffer) -> Unit,
    onRepayLoan: (Long) -> Unit
) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (company.loanMissedDays > 0) CrimsonAlert else SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SAHİBKAR BANKI • KREDİT XƏTTİ", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = if (company.loanBalanceAzn > 0L)
                            "Limit: ₼ 45.000 • Günlük ödəniş: ${formatAzn(company.loanDailyPaymentAzn)}"
                        else
                            "Maksimum limit: ₼ 45.000 (2 gün ödənməsə maşın müsadirə olunur)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Surface(
                    color = if (company.loanBalanceAzn > 0) CrimsonContainer else EmeraldContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Borc: ${formatAzn(company.loanBalanceAzn)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (company.loanBalanceAzn > 0) CrimsonAlert else EmeraldProfit,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            if (company.loanMissedDays > 0 && company.loanBalanceAzn > 0L) {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CrimsonAlert),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        Text(
                            text = "GECİKMƏ (${company.loanMissedDays} gün): Sabaha qədər ödəniş edilməsə ən dəyərli maşınınız bank tərəfindən müsadirə olunacaq!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAlert,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            GameCatalog.bankLoanOffers.forEach { offer ->
                val canTake = company.loanBalanceAzn + offer.amountAzn <= 45_000L
                Surface(
                    color = SlateElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(offer.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(offer.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                text = "Günlük ödəniş: +${formatAzn(offer.dailyInstallmentAzn)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberBright
                            )
                        }
                        Button(
                            onClick = { onTakeLoanOffer(offer) },
                            enabled = canTake,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("loan_offer_${offer.id}_btn")
                        ) {
                            Text("+${formatAzn(offer.amountAzn)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (company.loanBalanceAzn > 0L) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onRepayLoan(500L) },
                        enabled = company.balanceAzn >= minOf(500L, company.loanBalanceAzn),
                        border = BorderStroke(1.dp, EmeraldProfit.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).testTag("loan_repay_500_btn")
                    ) { Text("₼ 500 Ödə", color = EmeraldProfit, fontWeight = FontWeight.Bold) }

                    OutlinedButton(
                        onClick = { onRepayLoan(2_500L) },
                        enabled = company.balanceAzn >= minOf(2_500L, company.loanBalanceAzn),
                        border = BorderStroke(1.dp, EmeraldProfit.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).testTag("loan_repay_2500_btn")
                    ) { Text("₼ 2.500 Ödə", color = EmeraldProfit, fontWeight = FontWeight.Bold) }

                    Button(
                        onClick = { onRepayLoan(company.loanBalanceAzn) },
                        enabled = company.balanceAzn >= company.loanBalanceAzn,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit),
                        modifier = Modifier.weight(1f).testTag("loan_repay_all_btn")
                    ) { Text("Tam Bağla", color = ObsidianBg, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun FinesSubView(
    trafficFines: List<TrafficFineEntity>,
    balanceAzn: Long,
    onPayFine: (TrafficFineEntity) -> Unit,
    onPayAllFines: () -> Unit
) {
    val unpaid = remember(trafficFines) { trafficFines.filter { !it.isPaid } }
    val totalUnpaidAzn = remember(unpaid) { unpaid.sumOf { it.amountAzn } }
    val sortedFines = remember(trafficFines) {
        trafficFines.sortedWith(compareBy<TrafficFineEntity> { it.isPaid }.thenByDescending { it.id })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FinanceMetricCard(
                    label = "ÖDƏNİLMƏMİŞ BORC",
                    value = formatAzn(totalUnpaidAzn),
                    accent = if (totalUnpaidAzn > 0L) CrimsonAlert else EmeraldProfit,
                    modifier = Modifier.weight(1f)
                )
                FinanceMetricCard(
                    label = "AKTİV PROTOKOL",
                    value = "${unpaid.size} / ${trafficFines.size}",
                    accent = if (unpaid.isNotEmpty()) AmberBright else EmeraldProfit,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (unpaid.isNotEmpty()) {
            item {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Bir maşında 3 və daha çox ödənilməmiş DYP cəriməsi yığılarsa, o maşın xəttə çıxa bilmir.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = onPayAllFines,
                            enabled = balanceAzn >= totalUnpaidAzn,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                            modifier = Modifier.fillMaxWidth().testTag("pay_all_fines_btn")
                        ) {
                            Text("Bütün Cərimələri Ödə (${formatAzn(totalUnpaidAzn)})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (sortedFines.isEmpty()) {
            item {
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldProfit, modifier = Modifier.size(36.dp))
                        Text("Təmiz Tarixçə!", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "Parkınızdakı sürücülər hələlik qayda pozuntusuna yol verməyib.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(sortedFines, key = { it.id }) { fine ->
                Surface(
                    color = SlateCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (!fine.isPaid) CrimsonAlert.copy(alpha = 0.6f) else SlateBorder),
                    modifier = Modifier.fillMaxWidth().testTag("fine_card_${fine.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (fine.isPaid) EmeraldContainer else CrimsonContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = fine.vehiclePlate,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (fine.isPaid) EmeraldProfit else CrimsonAlert,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(fine.vehicleModel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                            Text(fine.violationTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "Sürücü: ${fine.driverName} • ${fine.zoneName} • ${fine.dayNumber}-ci Gün",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        if (fine.isPaid) {
                            Surface(color = EmeraldContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "Ödənilib ✓",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldProfit,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = { onPayFine(fine) },
                                enabled = balanceAzn >= fine.amountAzn,
                                colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("pay_fine_btn_${fine.id}")
                            ) {
                                Text("Ödə ${formatAzn(fine.amountAzn)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceTabPill(
    label: String,
    selected: Boolean,
    alertCount: Int = 0,
    testTag: String = "",
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = when {
            selected -> AmberPrimary
            alertCount > 0 -> CrimsonContainer
            else -> SlateElevated
        },
        contentColor = when {
            selected -> MaterialTheme.colorScheme.onPrimary
            alertCount > 0 -> CrimsonAlert
            else -> TextSecondary
        },
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(
            1.dp,
            when {
                selected -> AmberBright
                alertCount > 0 -> CrimsonAlert.copy(alpha = 0.7f)
                else -> SlateBorder
            }
        ),
        modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ReviewsSubView(
    reviews: List<PassengerReviewEntity>,
    reputation: Int
) {
    val avgRating = remember(reviews) {
        if (reviews.isEmpty()) 4.5 else reviews.map { it.rating }.average()
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FinanceMetricCard("ORTALAMA REYTİNQ", String.format("%.1f ★", avgRating), AmberBright, Modifier.weight(1f))
                FinanceMetricCard("PARK ETİBARI", "%$reputation", EmeraldProfit, Modifier.weight(1f))
            }
        }
        items(reviews, key = { it.id }) { rev ->
            val ratingColor = when {
                rev.rating >= 4 -> EmeraldProfit
                rev.rating == 3 -> AmberBright
                else -> CrimsonAlert
            }
            Surface(
                color = SlateCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (rev.rating <= 2) CrimsonAlert.copy(alpha = 0.55f) else SlateBorder),
                modifier = Modifier.fillMaxWidth().testTag("review_card_${rev.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(rev.passengerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${rev.carModel} • Gün ${rev.dayNumber}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                        Surface(color = ratingColor.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = ratingColor, modifier = Modifier.size(14.dp))
                                Text("${rev.rating}", style = MaterialTheme.typography.labelLarge, color = ratingColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(rev.comment, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun FinanceMetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}

@Composable
private fun CashflowCanvasCard(transactions: List<TransactionEntity>) {
    val buckets = remember(transactions) {
        val grouped = transactions.groupBy { it.dayNumber }
        val days = grouped.keys.sorted().takeLast(6)
        days.map { d ->
            val txs = grouped[d].orEmpty()
            Triple("G$d", txs.filter { it.isIncome }.sumOf { it.amountAzn }, txs.filter { !it.isIncome }.sumOf { it.amountAzn })
        }
    }
    Surface(
        color = SlateCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                    Text("GÜNLÜK PUL AXINI", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("● Gəlir", style = MaterialTheme.typography.labelSmall, color = EmeraldProfit)
                    Text("● Xərc", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                }
            }
            if (buckets.isNotEmpty()) {
                val maxVal = buckets.maxOf { maxOf(it.second, it.third) }.coerceAtLeast(500L).toFloat()
                Canvas(modifier = Modifier.fillMaxWidth().height(105.dp)) {
                    val slotW = size.width / buckets.size.coerceAtLeast(1)
                    val barW = (slotW * 0.28f).coerceAtMost(26f)
                    buckets.forEachIndexed { idx, (_, inc, exp) ->
                        val cx = slotW * idx + slotW / 2f
                        val incH = (inc / maxVal) * (size.height - 10f)
                        val expH = (exp / maxVal) * (size.height - 10f)
                        drawRoundRect(EmeraldProfit, Offset(cx - barW - 3f, size.height - incH), Size(barW, incH.coerceAtLeast(4f)), CornerRadius(6f, 6f))
                        drawRoundRect(CrimsonAlert, Offset(cx + 3f, size.height - expH), Size(barW, expH.coerceAtLeast(4f)), CornerRadius(6f, 6f))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    buckets.forEach { (label, _, _) -> Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary) }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardSubView(
    company: CompanyEntity,
    vehicles: List<VehicleEntity>,
    offices: List<OfficeEntity>
) {
    val playerNetWorth = remember(company, vehicles, offices) {
        val fleetValue = vehicles.sumOf { GameRepository.calculateResaleValue(it) }
        val officeValue = offices.count { it.isUnlocked } * 4_500L
        (company.balanceAzn + fleetValue + officeValue - company.loanBalanceAzn).coerceAtLeast(0L)
    }

    val rows = remember(company, vehicles, playerNetWorth) {
        val all = GameCatalog.rivalCompanies.map {
            LeaderboardRow(it.name, it.netWorthAzn, it.fleetSize, it.completedRides, false)
        } + LeaderboardRow(company.companyName, playerNetWorth, vehicles.size, company.totalRides, true)
        all.sortedByDescending { it.netWorth }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                color = AmberContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("PARK DƏYƏRİNİZ", style = MaterialTheme.typography.labelSmall, color = AmberBright)
                        Text(formatAzn(playerNetWorth), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    }
                    val rank = rows.indexOfFirst { it.isPlayer } + 1
                    Surface(color = AmberPrimary, shape = RoundedCornerShape(10.dp)) {
                        Text("#$rank Yer", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        }

        items(rows.size) { index ->
            val row = rows[index]
            Surface(
                color = if (row.isPlayer) SlateElevated else SlateCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(if (row.isPlayer) 1.5.dp else 1.dp, if (row.isPlayer) AmberPrimary else SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        Surface(
                            color = when (index) {
                                0 -> AmberPrimary
                                1 -> Color(0xFFCBD5E1)
                                2 -> Color(0xFFD97706)
                                else -> SlateElevated
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = if (index <= 2) ObsidianBg else TextPrimary)
                            }
                        }
                        Column {
                            Text(if (row.isPlayer) "${row.name} (Siz)" else row.name, style = MaterialTheme.typography.titleMedium, color = if (row.isPlayer) AmberBright else TextPrimary)
                            Text("${row.fleetCount} taksi • ${row.rides} gediş", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    Text(formatAzn(row.netWorth), style = MaterialTheme.typography.titleMedium, color = EmeraldProfit)
                }
            }
        }
    }
}
