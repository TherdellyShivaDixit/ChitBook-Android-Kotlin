package com.chitbook.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chitbook.app.data.ChitCalculator
import com.chitbook.app.data.ChitEntity
import com.chitbook.app.data.MemberEntity
import com.chitbook.app.data.PaymentEntity
import com.chitbook.app.ui.components.ChitTopBar
import com.chitbook.app.ui.components.LargePrimaryButton
import com.chitbook.app.ui.components.SelectableOptionBox
import com.chitbook.app.ui.components.StatusPill
import com.chitbook.app.ui.i18n.AppLanguage
import com.chitbook.app.ui.i18n.LocalAppLanguage
import com.chitbook.app.ui.i18n.LocalAppStrings
import com.chitbook.app.ui.theme.AmberBg
import com.chitbook.app.ui.theme.AmberText
import com.chitbook.app.ui.theme.BorderSubtle
import com.chitbook.app.ui.theme.CardWhite
import com.chitbook.app.ui.theme.CharcoalText
import com.chitbook.app.ui.theme.DangerRed
import com.chitbook.app.ui.theme.MutedText
import com.chitbook.app.ui.theme.SageGreen
import com.chitbook.app.ui.theme.SageGreenBg
import com.chitbook.app.ui.theme.WarmBg
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChitCollectionScreen(
    chit: ChitEntity,
    members: List<MemberEntity>,
    allPayments: List<PaymentEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onChangeMonth: (Int) -> Unit,
    onOpenLedger: () -> Unit,
    onRecordPayment: (memberId: Long, amount: Int, dateMillis: Long, mode: String, customMode: String) -> Unit,
    onRemovePayment: (memberId: Long) -> Unit,
    onDeleteChit: () -> Unit
) {
    val s = LocalAppStrings.current
    val isTelugu = LocalAppLanguage.current == AppLanguage.TE

    var showPendingOnly by remember { mutableStateOf(false) }
    var activePaymentMember by remember { mutableStateOf<MemberEntity?>(null) }
    var activeHistoryMember by remember { mutableStateOf<MemberEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val currentMonth = chit.currentMonth
    val monthPaymentsByMember = remember(allPayments, currentMonth) {
        allPayments
            .filter { it.monthNumber == currentMonth && it.isPaid }
            .associateBy { it.memberId }
    }

    val totalPool = ChitCalculator.totalPoolForMonth(chit, members, currentMonth)
    val collectedAmount = members.sumOf { m ->
        val p = monthPaymentsByMember[m.id]
        if (p != null) p.amount else 0
    }
    val pendingAmount = (totalPool - collectedAmount).coerceAtLeast(0)

    val displayedMembers = remember(members, monthPaymentsByMember, showPendingOnly) {
        if (showPendingOnly) members.filter { monthPaymentsByMember[it.id] == null } else members
    }

    Scaffold(
        containerColor = WarmBg,
        topBar = {
            ChitTopBar(
                title = chit.name,
                showBack = true,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage,
                extraAction = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = s.deleteChit, tint = MutedText)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Summary Card
            item {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Month selector row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { if (currentMonth > 1) onChangeMonth(currentMonth - 1) },
                                enabled = currentMonth > 1
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = s.prevMonth,
                                    tint = if (currentMonth > 1) CharcoalText else BorderSubtle,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = s.monthOf(currentMonth, chit.totalMonths),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )

                            IconButton(
                                onClick = { if (currentMonth < chit.totalMonths) onChangeMonth(currentMonth + 1) },
                                enabled = currentMonth < chit.totalMonths
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = s.nextMonth,
                                    tint = if (currentMonth < chit.totalMonths) CharcoalText else BorderSubtle,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${s.totalPool}: ${ChitCalculator.formatRupees(totalPool)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalText
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                text = "${s.collected}: ${ChitCalculator.formatRupees(collectedAmount)}",
                                bgColor = SageGreenBg,
                                textColor = SageGreen
                            )
                            StatusPill(
                                text = "${s.pending}: ${ChitCalculator.formatRupees(pendingAmount)}",
                                bgColor = AmberBg,
                                textColor = AmberText
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = onOpenLedger,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, CharcoalText),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = CharcoalText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.payoutLedger,
                                color = CharcoalText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section Header + Filter Toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = s.membersCollection,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MutedText,
                        letterSpacing = 0.6.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChipPill(
                            text = s.filterAll,
                            selected = !showPendingOnly,
                            onClick = { showPendingOnly = false }
                        )
                        FilterChipPill(
                            text = s.filterPending,
                            selected = showPendingOnly,
                            onClick = { showPendingOnly = true }
                        )
                    }
                }
                HorizontalDivider(color = BorderSubtle)
            }

            // Members List
            items(displayedMembers, key = { it.id }) { member ->
                val due = ChitCalculator.memberDueForMonth(chit, member, currentMonth)
                val payment = monthPaymentsByMember[member.id]

                MemberCollectionRow(
                    member = member,
                    dueAmount = due,
                    payment = payment,
                    isTelugu = isTelugu,
                    onClickMember = { activeHistoryMember = member },
                    onClickPayButton = { activePaymentMember = member }
                )
                HorizontalDivider(color = BorderSubtle)
            }
        }
    }

    // Record / Edit Payment Bottom Sheet
    activePaymentMember?.let { member ->
        val due = ChitCalculator.memberDueForMonth(chit, member, currentMonth)
        val existingPayment = monthPaymentsByMember[member.id]

        RecordPaymentSheet(
            member = member,
            dueAmount = due,
            existingPayment = existingPayment,
            onDismiss = { activePaymentMember = null },
            onConfirm = { dateMillis, mode, customMode ->
                onRecordPayment(member.id, due, dateMillis, mode, customMode)
                activePaymentMember = null
            },
            onUndo = {
                onRemovePayment(member.id)
                activePaymentMember = null
            }
        )
    }

    // Member Full History Bottom Sheet
    activeHistoryMember?.let { member ->
        MemberHistorySheet(
            chit = chit,
            member = member,
            memberPayments = allPayments.filter { it.memberId == member.id && it.isPaid },
            onDismiss = { activeHistoryMember = null }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = CardWhite,
            title = { Text(s.deleteChit, fontWeight = FontWeight.Bold) },
            text = { Text(s.deleteChitConfirm, fontSize = 17.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteChit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(s.delete, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(s.cancel, color = CharcoalText)
                }
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) CharcoalText else CardWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (selected) CharcoalText else BorderSubtle)
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else CharcoalText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MemberCollectionRow(
    member: MemberEntity,
    dueAmount: Int,
    payment: PaymentEntity?,
    isTelugu: Boolean,
    onClickMember: () -> Unit,
    onClickPayButton: () -> Unit
) {
    val s = LocalAppStrings.current
    val isPaid = payment != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite)
            .clickable { onClickMember() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${member.serialNo}. ${member.name}",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                member.wonMonth?.let { wonM ->
                    val tag = if (wonM == 0) s.takenBeforeApp else s.takenMonth(wonM)
                    Surface(
                        color = Color(0xFFEEECE5),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = tag,
                            fontSize = 13.sp,
                            color = MutedText,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (payment != null) {
                    val modeLabel = ChitCalculator.paymentModeDisplay(
                        payment.paymentMode,
                        payment.customModeText,
                        isTelugu
                    )
                    Text(
                        text = "$modeLabel • ${ChitCalculator.formatShortDate(payment.paymentDateMillis)}",
                        fontSize = 14.sp,
                        color = SageGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = ChitCalculator.formatRupees(dueAmount),
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = CharcoalText
        )

        Spacer(modifier = Modifier.width(12.dp))

        if (isPaid) {
            Surface(
                onClick = onClickPayButton,
                color = SageGreen,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.paid,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Surface(
                onClick = onClickPayButton,
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.8.dp, CharcoalText),
                modifier = Modifier.height(48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = s.markPaid,
                        color = CharcoalText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordPaymentSheet(
    member: MemberEntity,
    dueAmount: Int,
    existingPayment: PaymentEntity?,
    onDismiss: () -> Unit,
    onConfirm: (dateMillis: Long, mode: String, customMode: String) -> Unit,
    onUndo: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedDateMillis by remember {
        mutableLongStateOf(existingPayment?.paymentDateMillis ?: System.currentTimeMillis())
    }
    var selectedMode by remember {
        mutableStateOf(existingPayment?.paymentMode ?: "PHONEPE")
    }
    var customModeText by remember {
        mutableStateOf(existingPayment?.customModeText ?: "")
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showUndoConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                text = if (existingPayment == null) s.recordPayment else s.editPayment,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${member.name} — ${ChitCalculator.formatRupees(dueAmount)}",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalText
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Date of Payment
            Text(
                text = s.dateOfPayment,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                onClick = { showDatePicker = true },
                color = CardWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = ChitCalculator.formatFullDate(selectedDateMillis),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = CharcoalText
                    )
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = CharcoalText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Mode of Payment (2x2 grid: PhonePe, Google Pay, Cash, Other)
            Text(
                text = s.modeOfPayment,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectableOptionBox(
                    label = s.phonePe,
                    selected = selectedMode == "PHONEPE",
                    onClick = { selectedMode = "PHONEPE" },
                    modifier = Modifier.weight(1f)
                )
                SelectableOptionBox(
                    label = s.googlePay,
                    selected = selectedMode == "GPAY",
                    onClick = { selectedMode = "GPAY" },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectableOptionBox(
                    label = s.cash,
                    selected = selectedMode == "CASH",
                    onClick = { selectedMode = "CASH" },
                    modifier = Modifier.weight(1f)
                )
                SelectableOptionBox(
                    label = s.other,
                    selected = selectedMode == "OTHER",
                    onClick = { selectedMode = "OTHER" },
                    modifier = Modifier.weight(1f)
                )
            }

            // Custom input when "Other" is chosen
            if (selectedMode == "OTHER") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = customModeText,
                    onValueChange = { customModeText = it },
                    placeholder = { Text(s.enterOtherMode, fontSize = 16.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CharcoalText,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            LargePrimaryButton(
                text = s.confirmPaid,
                containerColor = SageGreen,
                onClick = { onConfirm(selectedDateMillis, selectedMode, customModeText) }
            )

            if (existingPayment != null) {
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = { showUndoConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(s.undoPayment, color = DangerRed, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) {
                    Text(s.confirm, color = CharcoalText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(s.cancel, color = MutedText)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showUndoConfirm) {
        AlertDialog(
            onDismissRequest = { showUndoConfirm = false },
            containerColor = CardWhite,
            title = { Text(s.undoPayment, fontWeight = FontWeight.Bold) },
            text = { Text(s.undoPaymentConfirm, fontSize = 17.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showUndoConfirm = false
                        onUndo()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text(s.confirm, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUndoConfirm = false }) {
                    Text(s.cancel, color = CharcoalText)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberHistorySheet(
    chit: ChitEntity,
    member: MemberEntity,
    memberPayments: List<PaymentEntity>,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isTelugu = LocalAppLanguage.current == AppLanguage.TE
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val paymentByMonth = remember(memberPayments) { memberPayments.associateBy { it.monthNumber } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "${member.serialNo}. ${member.name}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalText
            )
            Spacer(modifier = Modifier.height(4.dp))
            val statusText = when (val w = member.wonMonth) {
                null -> s.statusNotWon
                0 -> s.statusWonBefore
                else -> s.statusWon(w)
            }
            Text(text = statusText, fontSize = 16.sp, color = MutedText)

            if (member.phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = CharcoalText, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.callMember, color = CharcoalText, fontSize = 16.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            val due = ChitCalculator.memberDueForMonth(chit, member, chit.currentMonth)
                            val msg = s.reminderMessage(chit.name, chit.currentMonth, due)
                            val cleanPhone = member.phone.filter(Char::isDigit).let {
                                if (it.length == 10) "91$it" else it
                            }
                            val url = "https://wa.me/$cleanPhone?text=${URLEncoder.encode(msg, "UTF-8")}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(s.whatsappReminder, color = SageGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = BorderSubtle)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                items(count = chit.totalMonths) { monthIndex ->
                    val m = monthIndex + 1
                    val p = paymentByMonth[m]
                    val isBeforeTrack = m < chit.startingTrackMonth
                    val due = ChitCalculator.memberDueForMonth(chit, member, m)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = s.monthShort(m),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalText
                            )
                            if (p != null) {
                                val mode = ChitCalculator.paymentModeDisplay(p.paymentMode, p.customModeText, isTelugu)
                                Text(
                                    text = "$mode • ${ChitCalculator.formatFullDate(p.paymentDateMillis)}",
                                    fontSize = 14.sp,
                                    color = MutedText
                                )
                            } else if (isBeforeTrack) {
                                Text(
                                    text = s.completedBeforeApp,
                                    fontSize = 14.sp,
                                    color = MutedText
                                )
                            }
                        }

                        if (p != null) {
                            StatusPill(
                                text = "${ChitCalculator.formatRupees(p.amount)} ✓",
                                bgColor = SageGreenBg,
                                textColor = SageGreen
                            )
                        } else if (isBeforeTrack) {
                            Text("—", color = MutedText, fontSize = 16.sp)
                        } else {
                            StatusPill(
                                text = "${ChitCalculator.formatRupees(due)} • ${s.unpaidLabel}",
                                bgColor = AmberBg,
                                textColor = AmberText
                            )
                        }
                    }
                    HorizontalDivider(color = BorderSubtle)
                }
            }
        }
    }
}
