package com.chitbook.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chitbook.app.data.ChitCalculator
import com.chitbook.app.data.ChitEntity
import com.chitbook.app.data.MemberEntity
import com.chitbook.app.data.PayoutEntity
import com.chitbook.app.ui.components.ChitTopBar
import com.chitbook.app.ui.components.StatusPill
import com.chitbook.app.ui.i18n.LocalAppStrings
import com.chitbook.app.ui.theme.AgentBlue
import com.chitbook.app.ui.theme.AgentBlueBg
import com.chitbook.app.ui.theme.BorderSubtle
import com.chitbook.app.ui.theme.CardWhite
import com.chitbook.app.ui.theme.CharcoalText
import com.chitbook.app.ui.theme.MutedText
import com.chitbook.app.ui.theme.SageGreen
import com.chitbook.app.ui.theme.SageGreenBg
import com.chitbook.app.ui.theme.WarmBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayoutLedgerScreen(
    chit: ChitEntity,
    members: List<MemberEntity>,
    payouts: List<PayoutEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectWinner: (monthNumber: Int, isAgentChit: Boolean, member: MemberEntity?, poolAmount: Int) -> Unit
) {
    val s = LocalAppStrings.current
    var pickingForMonth by remember { mutableStateOf<Int?>(null) }

    val payoutsByMonth = remember(payouts) { payouts.associateBy { it.monthNumber } }
    val membersById = remember(members) { members.associateBy { it.id } }

    Scaffold(
        containerColor = WarmBg,
        topBar = {
            ChitTopBar(
                title = s.payoutLedger,
                showBack = true,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = s.agentChitPoolNote,
                    fontSize = 15.sp,
                    color = MutedText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(count = chit.totalMonths) { monthIndex ->
                val month = monthIndex + 1
                val payout = payoutsByMonth[month]
                val pool = ChitCalculator.totalPoolForMonth(chit, members, month)
                val isBeforeApp = month < chit.startingTrackMonth && payout == null
                val isCurrent = month == chit.currentMonth

                val winnerLabel = when {
                    payout?.isAgentChit == true -> s.agentChitMine
                    payout?.winnerMemberId != null -> membersById[payout.winnerMemberId]?.name ?: "—"
                    isBeforeApp -> s.completedBeforeApp
                    else -> s.notSelectedYet
                }

                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (isCurrent) CharcoalText else BorderSubtle
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pickingForMonth = month }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.monthShort(month),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (payout?.isAgentChit == true) {
                                StatusPill(
                                    text = s.agentChitMine,
                                    bgColor = AgentBlueBg,
                                    textColor = AgentBlue
                                )
                            } else {
                                Text(
                                    text = winnerLabel,
                                    fontSize = 17.sp,
                                    color = if (payout != null) CharcoalText else MutedText,
                                    fontWeight = if (payout != null) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = ChitCalculator.formatRupees(pool),
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )
                            if (payout != null && !payout.isAgentChit) {
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusPill(
                                    text = s.paid,
                                    bgColor = SageGreenBg,
                                    textColor = SageGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pickingForMonth?.let { month ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val pool = ChitCalculator.totalPoolForMonth(chit, members, month)
        val eligibleMembers = members.filter { it.wonMonth == null || it.wonMonth == month }
        val agentEligible = chit.agentChitMonth == null || chit.agentChitMonth == month

        ModalBottomSheet(
            onDismissRequest = { pickingForMonth = null },
            sheetState = sheetState,
            containerColor = WarmBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = s.winnerForMonth(month),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${s.totalPool}: ${ChitCalculator.formatRupees(pool)}",
                    fontSize = 18.sp,
                    color = MutedText
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (agentEligible) {
                    Surface(
                        onClick = {
                            onSelectWinner(month, true, null, pool)
                            pickingForMonth = null
                        },
                        color = AgentBlueBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, AgentBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "★  ${s.agentChitMine}",
                            color = AgentBlue,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    items(eligibleMembers, key = { it.id }) { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectWinner(month, false, member, pool)
                                    pickingForMonth = null
                                }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${member.serialNo}. ${member.name}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalText
                            )
                        }
                        HorizontalDivider(color = BorderSubtle)
                    }
                }
            }
        }
    }
}
