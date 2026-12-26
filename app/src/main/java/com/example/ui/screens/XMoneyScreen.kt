package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.CreatorObjectiveUi
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.XBrandLogo
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.formatUsd
import com.example.ui.theme.XTheme

@Composable
fun XMoneyScreen(
    currentUser: AccountEntity?,
    accounts: List<AccountEntity>,
    objectives: List<CreatorObjectiveUi>,
    transactions: List<WalletTransactionEntity>,
    onBack: () -> Unit,
    onClaimObjective: (CreatorObjectiveUi) -> Unit,
    onClaimPayout: () -> Unit,
    onSendMoney: (toHandle: String, amountCents: Long, memo: String, isTip: Boolean, onDone: (Boolean) -> Unit) -> Unit,
    onPostOfficialTrendUpdate: () -> Unit,
    onProfileClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val colors = XTheme.colors
    var showSendDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("xmoney_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "X Money",
                color = colors.textPrimary,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = colors.accentContainer,
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "Simulated Credits",
                    color = colors.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.divider)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clear simulation disclaimer
            item(key = "disclaimer") {
                Surface(
                    color = colors.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "All balances, creator payouts, and transfers here are fictional test credits only — no real money or banking.",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Sleek metallic dark X Money card
            item(key = "wallet_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1D2430),
                                    Color(0xFF0B0E14),
                                    Color(0xFF141A24)
                                )
                            )
                        )
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(22.dp))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                XBrandLogo(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    accentColor = Color(0xFF00BA7C)
                                )
                                Text(
                                    text = "Money",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(
                                color = if (currentUser?.isMonetized == true) {
                                    Color(0xFF00BA7C).copy(alpha = 0.2f)
                                } else {
                                    Color.White.copy(alpha = 0.1f)
                                },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (currentUser?.isMonetized == true) {
                                        Icon(
                                            Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = Color(0xFF00BA7C),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = if (currentUser?.isMonetized == true) "Monetized" else "Growing",
                                        color = if (currentUser?.isMonetized == true) Color(0xFF00BA7C) else Color(0xFFCBD5E1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Available Balance (Credits)",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                            Text(
                                text = formatUsd(currentUser?.walletBalanceCents ?: 0L),
                                color = Color.White,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.testTag("xmoney_balance_text")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "@${currentUser?.handle ?: "you"}",
                                color = Color(0xFFCBD5E1),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Total earned: ${formatUsd(currentUser?.totalEarnedCents ?: 0L)}",
                                color = Color(0xFF00BA7C),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quick Actions row
            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showSendDialog = true },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("xmoney_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onClaimPayout,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (currentUser?.isMonetized == true) colors.repostGreen else colors.divider),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("xmoney_payout_btn")
                    ) {
                        Icon(
                            Icons.Outlined.Payments,
                            contentDescription = null,
                            tint = if (currentUser?.isMonetized == true) colors.repostGreen else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Payout",
                            color = if (currentUser?.isMonetized == true) colors.repostGreen else colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onPostOfficialTrendUpdate,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, colors.verifiedGold),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("xmoney_trend_btn")
                    ) {
                        Icon(
                            Icons.Outlined.Campaign,
                            contentDescription = null,
                            tint = colors.verifiedGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Trend", color = colors.verifiedGold, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }

            // Monetization Objectives section
            item(key = "objectives_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monetization Objectives",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${objectives.count { it.isClaimed }}/${objectives.size} claimed",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            items(items = objectives, key = { it.id }) { obj ->
                ObjectiveCard(
                    objective = obj,
                    onClaim = { onClaimObjective(obj) }
                )
            }

            // Recent Activity ledger
            item(key = "ledger_header") {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Recent Activity",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (transactions.isEmpty()) {
                item(key = "ledger_empty") {
                    Text(
                        text = "No transactions yet. Claim an objective or send simulated credits to any @handle!",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(items = transactions, key = { it.id }) { tx ->
                    val isIncoming = tx.amountCents >= 0L
                    Surface(
                        color = colors.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.65.dp, colors.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProfileClick(tx.counterpartyHandle) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isIncoming) colors.repostGreen.copy(alpha = 0.16f)
                                        else colors.elevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isIncoming) Icons.AutoMirrored.Rounded.CallReceived else Icons.AutoMirrored.Rounded.CallMade,
                                    contentDescription = null,
                                    tint = if (isIncoming) colors.repostGreen else colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.memo,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${tx.counterpartyHandle} · ${formatRelativeTime(tx.timestamp)}",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = formatUsd(tx.amountCents, includePlus = true),
                                color = if (isIncoming) colors.repostGreen else colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }

    if (showSendDialog) {
        SendMoneyDialog(
            currentHandle = currentUser?.handle ?: "you",
            currentBalanceCents = currentUser?.walletBalanceCents ?: 0L,
            recipients = accounts.filter { it.handle != currentUser?.handle },
            onDismiss = { showSendDialog = false },
            onSend = { toHandle, amountCents, memo ->
                onSendMoney(toHandle, amountCents, memo, false) { ok ->
                    if (ok) showSendDialog = false
                }
            }
        )
    }
}

@Composable
private fun ObjectiveCard(
    objective: CreatorObjectiveUi,
    onClaim: () -> Unit
) {
    val colors = XTheme.colors
    Surface(
        color = colors.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (objective.isMet && !objective.isClaimed) 1.25.dp else 0.7.dp,
            color = if (objective.isMet && !objective.isClaimed) colors.repostGreen else colors.divider
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (objective.isClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = when {
                            objective.isClaimed -> colors.repostGreen
                            objective.unlocksMonetization -> colors.verifiedGold
                            else -> colors.accent
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = objective.title,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = objective.subtitle,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = colors.repostGreen.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "+${formatUsd(objective.rewardCents)}",
                        color = colors.repostGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { objective.progress },
                    color = if (objective.isMet) colors.repostGreen else colors.accent,
                    trackColor = colors.divider,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "${objective.current.coerceAtMost(objective.target)}/${objective.target}",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (objective.isMet && !objective.isClaimed) {
                Button(
                    onClick = onClaim,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.repostGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_obj_${objective.id}")
                ) {
                    Text(
                        text = if (objective.unlocksMonetization) "Unlock Monetization & Claim" else "Claim Reward",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (objective.isClaimed) {
                Text(
                    text = "Claimed & deposited to X Money",
                    color = colors.repostGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SendMoneyDialog(
    currentHandle: String,
    currentBalanceCents: Long,
    recipients: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSend: (toHandle: String, amountCents: Long, memo: String) -> Unit
) {
    val colors = XTheme.colors
    var selectedHandle by remember {
        mutableStateOf(recipients.firstOrNull { !it.isUserAccount }?.handle ?: recipients.firstOrNull()?.handle.orEmpty())
    }
    var amountText by remember { mutableStateOf("5.00") }
    var memo by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = colors.surfaceVariant,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Send X Money (Credits)",
                    color = colors.textPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "From @$currentHandle · Balance ${formatUsd(currentBalanceCents)}",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )

                Text(
                    text = "Choose recipient (@handle)",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(items = recipients, key = { it.handle }) { acct ->
                        val isSelected = acct.handle == selectedHandle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) colors.accent else colors.divider,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(if (isSelected) colors.accentContainer else colors.background)
                                .clickable {
                                    selectedHandle = acct.handle
                                    errorMsg = null
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("recipient_pick_${acct.handle}")
                        ) {
                            UserAvatar(account = acct, size = 36.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "@${acct.handle.take(9)}",
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                VerifiedBadge(acct.verifiedType, size = 11.dp)
                            }
                            if (acct.isUserAccount) {
                                Text("Your acct", color = colors.repostGreen, fontSize = 9.sp)
                            }
                        }
                    }
                }

                // Preset amounts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1.00", "5.00", "10.00", "25.00").forEach { preset ->
                        FilterChip(
                            selected = amountText == preset,
                            onClick = {
                                amountText = preset
                                errorMsg = null
                            },
                            label = { Text("$$preset", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentContainer,
                                selectedLabelColor = colors.accent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8)
                        errorMsg = null
                    },
                    label = { Text("Amount (USD credits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.divider,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_money_amount_input")
                )

                OutlinedTextField(
                    value = memo,
                    onValueChange = { memo = it.take(60) },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.divider,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg!!, color = Color(0xFFF4212E), fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                        Text("Cancel", color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = amountText.toDoubleOrNull()
                            val cents = if (parsed != null) kotlin.math.round(parsed * 100.0).toLong() else 0L
                            when {
                                selectedHandle.isBlank() -> errorMsg = "Pick a recipient."
                                cents <= 0L -> errorMsg = "Enter a valid amount."
                                cents > currentBalanceCents -> errorMsg = "Not enough credits in balance."
                                else -> onSend(selectedHandle, cents, memo)
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("send_money_confirm_btn")
                    ) {
                        Text("Send", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
