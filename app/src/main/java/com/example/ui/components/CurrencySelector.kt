package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.ui.theme.CyberBorderSubtle
import com.example.ui.theme.CyberCardSurface
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberNeonCyan
import com.example.ui.theme.CyberNeonLime
import com.example.ui.theme.CyberVoidBlack
import com.example.ui.theme.TextDisabled
import com.example.ui.theme.TextHighEmphasis
import com.example.ui.theme.TextMediumEmphasis

/**
 * Compact HUD Chip showing current currency with quick tap to change
 */
@Composable
fun CurrencySelectorChip(
    selectedCurrency: Currency,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CutCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
        color = CyberDarkSurface,
        border = BorderStroke(1.dp, CyberNeonCyan.copy(alpha = 0.8f)),
        modifier = modifier
            .testTag("currency_selector_chip")
            .height(34.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = selectedCurrency.flag,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${selectedCurrency.code} (${selectedCurrency.symbol.trim()})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                ),
                color = CyberNeonCyan
            )
        }
    }
}

/**
 * Global Multi-Currency Selection Dialog supporting India (INR ₹), USD ($), EUR (€),
 * GBP (£), JPY (¥), and all global gaming markets with live converted rates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySelectorDialog(
    selectedCurrency: Currency,
    onSelectCurrency: (Currency) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("currency_selector_dialog")
    ) {
        Surface(
            shape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp),
            color = CyberVoidBlack,
            border = BorderStroke(1.5.dp, CyberNeonCyan),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CurrencyExchange,
                            contentDescription = null,
                            tint = CyberNeonLime,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlitchText(
                            text = "STORE CURRENCY",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    CyberBadge(
                        text = "GLOBAL FX",
                        color = CyberNeonLime
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Select your country currency. All game prices, discounts, and historical trends convert dynamically:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMediumEmphasis
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Currency List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Currencies.ALL, key = { it.code }) { currency ->
                        val isSelected = currency.code == selectedCurrency.code
                        Surface(
                            onClick = {
                                onSelectCurrency(currency)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) CyberNeonCyan.copy(alpha = 0.15f) else CyberCardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) CyberNeonCyan else CyberBorderSubtle
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("currency_item_${currency.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currency.flag,
                                        fontSize = 20.sp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${currency.code} (${currency.symbol.trim()})",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                ),
                                                color = if (isSelected) CyberNeonCyan else TextHighEmphasis
                                            )
                                            if (currency.code == "INR") {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = CyberNeonLime.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "INDIA",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Black
                                                        ),
                                                        color = CyberNeonLime,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = currency.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMediumEmphasis
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (currency.code == "USD") "1.00 USD" else "1 USD ≈ ${currency.symbol}${if (currency.isDecimal) currency.rateAgainstUsd else Math.round(currency.rateAgainstUsd)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp
                                        ),
                                        color = TextDisabled
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = CyberNeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CyberButton(
                    text = "CLOSE",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
