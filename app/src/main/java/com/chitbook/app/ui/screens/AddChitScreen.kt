package com.chitbook.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chitbook.app.ui.components.ChitTopBar
import com.chitbook.app.ui.components.LargePrimaryButton
import com.chitbook.app.ui.i18n.LocalAppStrings
import com.chitbook.app.ui.theme.BorderSubtle
import com.chitbook.app.ui.theme.CardWhite
import com.chitbook.app.ui.theme.CharcoalText
import com.chitbook.app.ui.theme.MutedText
import com.chitbook.app.ui.theme.SageGreen
import com.chitbook.app.ui.theme.WarmBg
import com.chitbook.app.viewmodel.MemberDraft

@Composable
fun AddChitScreen(
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCreateChit: (
        name: String,
        totalMembers: Int,
        totalMonths: Int,
        baseAmount: Int,
        postWinAmount: Int,
        isOngoing: Boolean,
        startingMonth: Int,
        agentAlreadyTook: Boolean,
        members: List<MemberDraft>
    ) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current

    var isOngoing by remember { mutableStateOf(false) }
    var chitName by remember { mutableStateOf("") }
    var totalMonthsText by remember { mutableStateOf("21") }
    var baseAmountText by remember { mutableStateOf("5000") }
    var postWinAmountText by remember { mutableStateOf("6000") }
    var currentMonth by remember { mutableIntStateOf(2) }
    var agentAlreadyTook by remember { mutableStateOf(false) }

    val memberDrafts = remember {
        mutableStateListOf<MemberDraft>().apply {
            repeat(20) { add(MemberDraft(name = "", phone = "", alreadyWonBeforeApp = false)) }
        }
    }

    val parsedTotalMonths = totalMonthsText.toIntOrNull()
    val totalMonths = parsedTotalMonths ?: 21

    Scaffold(
        containerColor = WarmBg,
        topBar = {
            ChitTopBar(
                title = s.addNewChit.replace("+ ", ""),
                showBack = true,
                onBack = onBack,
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
                    text = if (isOngoing) s.startFromMonth(currentMonth) else s.startChit,
                    onClick = {
                        if (chitName.isBlank()) {
                            Toast.makeText(context, s.enterValidName, Toast.LENGTH_SHORT).show()
                            return@LargePrimaryButton
                        }
                        val validMembers = memberDrafts.filter { it.name.isNotBlank() }
                        if (validMembers.isEmpty()) {
                            Toast.makeText(context, s.addAtLeastOneMember, Toast.LENGTH_SHORT).show()
                            return@LargePrimaryButton
                        }
                        val baseAmt = baseAmountText.toIntOrNull()
                        val postAmt = postWinAmountText.toIntOrNull()
                        val maxMemberPool = Int.MAX_VALUE.toLong() / validMembers.size
                        if (parsedTotalMonths == null ||
                            parsedTotalMonths < 2 ||
                            baseAmt == null || postAmt == null ||
                            baseAmt <= 0 || postAmt <= 0 ||
                            baseAmt.toLong() > maxMemberPool || postAmt.toLong() > maxMemberPool
                        ) {
                            Toast.makeText(context, s.invalidChitDetails, Toast.LENGTH_LONG).show()
                            return@LargePrimaryButton
                        }
                        onCreateChit(
                            chitName,
                            validMembers.size,
                            parsedTotalMonths,
                            baseAmt,
                            postAmt,
                            isOngoing,
                            if (isOngoing) currentMonth else 1,
                            agentAlreadyTook,
                            validMembers
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Fresh vs Ongoing segmented toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEBE8E0), RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    SegmentTab(
                        text = s.freshChit,
                        selected = !isOngoing,
                        onClick = { isOngoing = false },
                        modifier = Modifier.weight(1f)
                    )
                    SegmentTab(
                        text = s.ongoingChit,
                        selected = isOngoing,
                        onClick = {
                            isOngoing = true
                            if (currentMonth < 2) currentMonth = 2
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Chit Name
            item {
                FieldLabel(s.chitName)
                Spacer(modifier = Modifier.height(6.dp))
                CleanInputField(
                    value = chitName,
                    onValueChange = { chitName = it },
                    placeholder = s.chitNameHint
                )
            }

            // Ongoing Current Month Stepper
            if (isOngoing) {
                item {
                    FieldLabel(s.currentMonth)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { if (currentMonth > 2) currentMonth-- },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.5.dp, BorderSubtle),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus", tint = CharcoalText)
                            }

                            Text(
                                text = s.monthOf(currentMonth, totalMonths),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalText
                            )

                            OutlinedButton(
                                onClick = { if (currentMonth < totalMonths) currentMonth++ },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.5.dp, BorderSubtle),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Plus", tint = CharcoalText)
                            }
                        }
                    }
                }
            }

            // Amounts & Months
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel(s.baseAmount)
                        Spacer(modifier = Modifier.height(6.dp))
                        CleanInputField(
                            value = baseAmountText,
                            onValueChange = { baseAmountText = it.filter(Char::isDigit) },
                            placeholder = "5000",
                            keyboardType = KeyboardType.Number
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        FieldLabel(s.postWinAmount)
                        Spacer(modifier = Modifier.height(6.dp))
                        CleanInputField(
                            value = postWinAmountText,
                            onValueChange = { postWinAmountText = it.filter(Char::isDigit) },
                            placeholder = "6000",
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
            }

            item {
                FieldLabel(s.totalMonths)
                Spacer(modifier = Modifier.height(6.dp))
                CleanInputField(
                    value = totalMonthsText,
                    onValueChange = {
                        totalMonthsText = it.filter(Char::isDigit)
                        val updatedMonths = totalMonthsText.toIntOrNull()
                        if (updatedMonths != null && updatedMonths >= 2 && currentMonth > updatedMonths) {
                            currentMonth = updatedMonths
                        }
                    },
                    placeholder = "21",
                    keyboardType = KeyboardType.Number
                )
            }

            // Members Header
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = s.membersList,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CharcoalText
                )
                if (isOngoing) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = s.whoAlreadyTook(currentMonth - 1),
                        fontSize = 15.sp,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Agent Chit checkbox
                    Surface(
                        color = CardWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { agentAlreadyTook = !agentAlreadyTook }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Checkbox(
                                checked = agentAlreadyTook,
                                onCheckedChange = { agentAlreadyTook = it },
                                colors = CheckboxDefaults.colors(checkedColor = SageGreen)
                            )
                            Text(
                                text = s.agentChitMine,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CharcoalText
                            )
                        }
                    }
                }
            }

            // Member input rows
            itemsIndexed(memberDrafts) { index, draft ->
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isOngoing) {
                                Checkbox(
                                    checked = draft.alreadyWonBeforeApp,
                                    onCheckedChange = { checked ->
                                        memberDrafts[index] = draft.copy(alreadyWonBeforeApp = checked)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = SageGreen)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}.",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MutedText,
                                    modifier = Modifier.width(32.dp)
                                )
                            }

                            OutlinedTextField(
                                value = draft.name,
                                onValueChange = { memberDrafts[index] = draft.copy(name = it) },
                                placeholder = { Text(s.memberNameHint(index + 1), fontSize = 16.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CharcoalText,
                                    unfocusedBorderColor = BorderSubtle,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )

                            if (memberDrafts.size > 1) {
                                IconButton(onClick = { memberDrafts.removeAt(index) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = MutedText)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = draft.phone,
                            onValueChange = { memberDrafts[index] = draft.copy(phone = it) },
                            placeholder = { Text(s.phoneOptional, fontSize = 15.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = if (isOngoing) 48.dp else 32.dp, end = 40.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CharcoalText,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { memberDrafts.add(MemberDraft("")) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(s.addMember, color = CharcoalText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SegmentTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .background(
                color = if (selected) CharcoalText else Color.Transparent,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else CharcoalText,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MutedText,
        letterSpacing = 0.6.sp
    )
}

@Composable
private fun CleanInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 17.sp, color = MutedText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CharcoalText,
            unfocusedBorderColor = BorderSubtle,
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite
        )
    )
}
