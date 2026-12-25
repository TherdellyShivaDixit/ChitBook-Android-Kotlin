package com.chitbook.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chitbook.app.data.ChitCalculator
import com.chitbook.app.ui.components.ChitTopBar
import com.chitbook.app.ui.components.LargePrimaryButton
import com.chitbook.app.ui.components.StatusPill
import com.chitbook.app.ui.i18n.LocalAppStrings
import com.chitbook.app.ui.theme.AmberBg
import com.chitbook.app.ui.theme.AmberText
import com.chitbook.app.ui.theme.BorderSubtle
import com.chitbook.app.ui.theme.CardWhite
import com.chitbook.app.ui.theme.CharcoalText
import com.chitbook.app.ui.theme.MutedText
import com.chitbook.app.ui.theme.SageGreen
import com.chitbook.app.ui.theme.SageGreenBg
import com.chitbook.app.ui.theme.WarmBg
import com.chitbook.app.viewmodel.ChitSummaryUi

@Composable
fun HomeScreen(
    summaries: List<ChitSummaryUi>,
    onToggleLanguage: () -> Unit,
    onOpenChit: (Long) -> Unit,
    onAddChit: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit
) {
    val s = LocalAppStrings.current

    Scaffold(
        containerColor = WarmBg,
        topBar = {
            ChitTopBar(
                title = s.myChits,
                showBack = false,
                onToggleLanguage = onToggleLanguage
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmBg)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                LargePrimaryButton(
                    text = s.addNewChit,
                    onClick = onAddChit
                )
            }
        }
    ) { innerPadding ->
        if (summaries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = s.noChitsYet,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = s.noChitsHint,
                        fontSize = 17.sp,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = onRestore,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, BorderSubtle)
                    ) {
                        Text(s.restoreData, color = CharcoalText, fontSize = 16.sp)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(summaries, key = { it.chit.id }) { item ->
                    ChitCard(item = item, onClick = { onOpenChit(item.chit.id) })
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackup,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(s.backupData, color = CharcoalText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onRestore,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(s.restoreData, color = CharcoalText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ChitCard(
    item: ChitSummaryUi,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = item.chit.name,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.monthOf(item.chit.currentMonth, item.chit.totalMonths),
                fontSize = 16.sp,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${s.pool}: ${ChitCalculator.formatRupees(item.currentPool)}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = s.paidCount(item.paidCount, item.memberCount),
                    bgColor = SageGreenBg,
                    textColor = SageGreen
                )
                if (item.pendingCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = s.pendingCount(item.pendingCount),
                        bgColor = AmberBg,
                        textColor = AmberText
                    )
                }
            }
        }
    }
}
