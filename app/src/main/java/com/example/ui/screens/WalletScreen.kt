package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crypto.ChainAuditResult
import com.example.crypto.CryptoTransactionEngine
import com.example.data.LedgerEntryEntity
import com.example.data.PaymentRail
import com.example.data.WalletEntity
import com.example.i18n.LocalStrings
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.components.formatEtb
import com.example.ui.components.formatTimestamp
import com.example.ui.components.txStatusColors
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WalletScreen(
    wallet: WalletEntity?,
    withdrawMode: Boolean,
    ledgerEntries: List<LedgerEntryEntity>,
    auditResult: ChainAuditResult?,
    onToggleMode: (Boolean) -> Unit,
    onSubmitDeposit: (PaymentRail, Double, String, Boolean) -> Unit,
    onSubmitWithdrawal: (PaymentRail, String, String, Double) -> Unit,
    onVerifyChain: () -> Unit,
    onSelectReceipt: (LedgerEntryEntity) -> Unit,
    onOpenFullLedger: () -> Unit,
    onCopied: (String) -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var selectedRail by remember { mutableStateOf(PaymentRail.CBE_BIRR) }
    var depositAmountText by remember { mutableStateOf("500") }
    var referenceText by remember { mutableStateOf("") }
    var instantDemoCredit by remember { mutableStateOf(true) }

    var withdrawHolderText by remember { mutableStateOf(wallet?.memberName ?: "TEMESGEN TEREFE") }
    var withdrawAccountText by remember { mutableStateOf("") }
    var withdrawAmountText by remember { mutableStateOf("200") }

    val bankingEntries = remember(ledgerEntries) {
        ledgerEntries.filter { it.txType == "DEPOSIT" || it.txType == "WITHDRAWAL" || it.txType == "BONUS" }
            .take(8)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Segmented Toggle: Deposit / Withdraw
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(4.dp)
            ) {
                listOf(false to s.depositTab, true to s.withdrawTab).forEach { (isWd, label) ->
                    val active = withdrawMode == isWd
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) EmeraldPrimary else Color.Transparent)
                            .clickable { onToggleMode(isWd) }
                            .testTag(if (isWd) "wallet_tab_withdraw" else "wallet_tab_deposit")
                    ) {
                        Text(
                            text = label,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (active) TextOnEmerald else TextSecondary
                        )
                    }
                }
            }
        }

        // Balance snapshot card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(s.totalWalletBalance, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, color = TextMuted)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatEtb(wallet?.balanceEtb ?: 0.0)} ETB",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = GoldBright
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(s.wagerLeft, fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
                    Text(
                        text = "${formatEtb(wallet?.wagerRemainingEtb ?: 0.0)} Br",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = EmeraldBright
                    )
                }
            }
        }

        // Payment Rail Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(s.selectPaymentRail, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaymentRail.entries.chunked(2).forEach { rowRails ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowRails.forEach { rail ->
                                val active = selectedRail == rail
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (active) rail.badgeColor.copy(alpha = 0.16f) else CardSurface)
                                        .border(
                                            if (active) 1.5.dp else 1.dp,
                                            if (active) rail.badgeColor else BorderSubtle,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { selectedRail = rail }
                                        .padding(vertical = 12.dp, horizontal = 10.dp)
                                        .testTag("rail_${rail.id.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(rail.badgeColor.copy(alpha = 0.25f))
                                    ) {
                                        Icon(
                                            imageVector = if (rail == PaymentRail.CBE_BANK) Icons.Filled.AccountBalance else Icons.Filled.PhoneAndroid,
                                            contentDescription = rail.displayName,
                                            tint = rail.badgeColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(9.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rail.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = rail.amharicLabel,
                                            fontSize = 9.5.sp,
                                            color = TextMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (rowRails.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        if (!withdrawMode) {
            // Official Account Details with One-Tap Copy
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, selectedRail.badgeColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${s.officialLabel} ${selectedRail.displayName.uppercase()} ${s.accountSuffix}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp, color = selectedRail.badgeColor)
                            Spacer(Modifier.height(2.dp))
                            Text(selectedRail.accountHolder, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        StatusPill(s.verifiedPill, EmeraldBright, EmeraldDark)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianDeep)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .clickable {
                                copyToClipboard(context, selectedRail.displayName, selectedRail.accountNumber)
                                onCopied("Copied ${selectedRail.displayName}: ${selectedRail.accountNumber}")
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("copy_account_number_button"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedRail.accountNumber,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = GoldBright,
                            letterSpacing = 1.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldDark)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = s.copyBtn, tint = EmeraldBright, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.copyBtn, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = EmeraldBright)
                        }
                    }

                    selectedRail.instructions.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Deposit Form + Mode Toggle
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.signSubmitDeposit, style = MaterialTheme.typography.titleLarge, color = TextPrimary)

                    // Disclosure & instant demo credit toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldSoft)
                            .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (instantDemoCredit) s.instantDemoTitle else s.pendingReviewTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldBright
                                )
                            }
                            Text(
                                text = s.demoDisclosure,
                                fontSize = 10.5.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = instantDemoCredit,
                            onCheckedChange = { instantDemoCredit = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianDeep,
                                checkedTrackColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("deposit_demo_toggle")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("100", "250", "500", "1000", "2500").forEach { preset ->
                            val selected = depositAmountText == preset
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) EmeraldDark else CardSurfaceAlt)
                                    .border(1.dp, if (selected) EmeraldBright else BorderSubtle, RoundedCornerShape(9.dp))
                                    .clickable { depositAmountText = preset }
                            ) {
                                Text(preset, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) EmeraldBright else TextSecondary)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = depositAmountText,
                        onValueChange = { depositAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(s.amountEtbLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                    )

                    OutlinedTextField(
                        value = referenceText,
                        onValueChange = { referenceText = it.uppercase() },
                        label = { Text(s.refCodeLabel) },
                        placeholder = { Text("e.g. FT25092ABCD") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("deposit_ref_input")
                    )

                    Button(
                        onClick = {
                            val amt = depositAmountText.toDoubleOrNull() ?: 0.0
                            onSubmitDeposit(selectedRail, amt, referenceText, instantDemoCredit)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = TextOnEmerald),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_deposit_button")
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (instantDemoCredit) s.signCreditDemoBtn else s.signPendingBtn,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Withdraw Form
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("${selectedRail.displayName} · ${s.requestWithdrawTitle}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = s.withdrawSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = withdrawHolderText,
                        onValueChange = { withdrawHolderText = it },
                        label = { Text(s.accountHolderLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_holder_input")
                    )
                    OutlinedTextField(
                        value = withdrawAccountText,
                        onValueChange = { withdrawAccountText = it },
                        label = { Text("${selectedRail.displayName} ${s.accountInputSuffix}") },
                        placeholder = { Text(selectedRail.accountNumber) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input")
                    )
                    OutlinedTextField(
                        value = withdrawAmountText,
                        onValueChange = { withdrawAmountText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(s.withdrawAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                    )
                    Button(
                        onClick = {
                            val amt = withdrawAmountText.toDoubleOrNull() ?: 0.0
                            onSubmitWithdrawal(selectedRail, withdrawHolderText, withdrawAccountText, amt)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_withdraw_button")
                    ) {
                        Text(s.signWithdrawBtn, fontFamily = SpaceGroteskFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Chain Integrity Auditor summary
        item {
            val valid = auditResult?.isValid != false
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (valid) EmeraldDark.copy(alpha = 0.7f) else CrimsonSoft)
                    .border(1.dp, if (valid) EmeraldPrimary.copy(alpha = 0.55f) else CrimsonAlert, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenFullLedger)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (valid) Icons.Filled.VerifiedUser else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (valid) EmeraldBright else CrimsonAlert,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (valid) s.chainIntact else s.chainTampered,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (valid) EmeraldBright else CrimsonAlert
                        )
                        Text(
                            text = "${auditResult?.verifiedBlocks ?: 0}/${auditResult?.totalBlocks ?: 0} blocks · HMAC-SHA256",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianDeep)
                        .clickable(onClick = onVerifyChain)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("wallet_verify_chain_button")
                ) {
                    Text(s.auditBtn, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = GoldBright)
                }
            }
        }

        // Recent Signed Receipts
        item {
            SectionHeader(
                title = s.recentReceiptsTitle,
                subtitle = s.recentReceiptsSubtitle,
                actionText = s.fullLedgerLink,
                onActionClick = onOpenFullLedger
            )
        }

        items(bankingEntries) { entry ->
            LedgerCompactRow(entry = entry, onClick = { onSelectReceipt(entry) })
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
fun LedgerCompactRow(entry: LedgerEntryEntity, onClick: () -> Unit) {
    val (fg, bg) = txStatusColors(entry.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardSurface)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CardSurfaceAlt)
            ) {
                Icon(
                    imageVector = if (entry.txType == "WAGER" || entry.txType == "WIN_PAYOUT") Icons.Filled.Security else Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("#${entry.sequenceIndex} ${entry.txType}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.width(6.dp))
                    StatusPill(entry.status.replace("_", " "), fg, bg)
                }
                Text(
                    text = "${entry.railName} · ${CryptoTransactionEngine.shortHash(entry.blockHash, 6, 4)} · ${formatTimestamp(entry.timestamp)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    color = TextMuted
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            val isCredit = entry.txType == "DEPOSIT" || entry.txType == "BONUS" || entry.txType == "WIN_PAYOUT" || entry.txType == "CASHBACK"
            Text(
                text = "${if (isCredit) "+" else "-"}${formatEtb(entry.amount)}",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isCredit) EmeraldBright else GoldBright
            )
            Text("ETB", fontFamily = JetBrainsMonoFontFamily, fontSize = 8.5.sp, color = TextMuted)
        }
    }
}
