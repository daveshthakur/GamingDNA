package com.example.data.model

data class Currency(
    val code: String,          // e.g. "INR", "USD", "EUR"
    val symbol: String,        // e.g. "₹", "$", "€"
    val name: String,          // e.g. "Indian Rupee", "US Dollar"
    val rateAgainstUsd: Double,// e.g. 85.50 for INR, 1.0 for USD
    val flag: String,          // e.g. "🇮🇳", "🇺🇸"
    val isDecimal: Boolean = true
)

object Currencies {
    val USD = Currency("USD", "$", "US Dollar", 1.0, "🇺🇸", isDecimal = true)
    val INR = Currency("INR", "₹", "Indian Rupee", 85.50, "🇮🇳", isDecimal = false)
    val EUR = Currency("EUR", "€", "Euro", 0.92, "🇪🇺", isDecimal = true)
    val GBP = Currency("GBP", "£", "British Pound", 0.78, "🇬🇧", isDecimal = true)
    val CAD = Currency("CAD", "C$", "Canadian Dollar", 1.38, "🇨🇦", isDecimal = true)
    val AUD = Currency("AUD", "A$", "Australian Dollar", 1.52, "🇦🇺", isDecimal = true)
    val JPY = Currency("JPY", "¥", "Japanese Yen", 152.0, "🇯🇵", isDecimal = false)
    val BRL = Currency("BRL", "R$", "Brazilian Real", 5.40, "🇧🇷", isDecimal = true)
    val CNY = Currency("CNY", "¥", "Chinese Yuan", 7.20, "🇨🇳", isDecimal = true)
    val KRW = Currency("KRW", "₩", "South Korean Won", 1380.0, "🇰🇷", isDecimal = false)
    val AED = Currency("AED", "AED ", "UAE Dirham", 3.67, "🇦🇪", isDecimal = true)
    val SAR = Currency("SAR", "SAR ", "Saudi Riyal", 3.75, "🇸🇦", isDecimal = true)
    val TRY = Currency("TRY", "₺", "Turkish Lira", 34.20, "🇹🇷", isDecimal = true)
    val MXN = Currency("MXN", "Mex$", "Mexican Peso", 19.50, "🇲🇽", isDecimal = true)

    val ALL = listOf(USD, INR, EUR, GBP, CAD, AUD, JPY, BRL, CNY, KRW, AED, SAR, TRY, MXN)

    fun findByCode(code: String): Currency {
        return ALL.find { it.code.equals(code, ignoreCase = true) } ?: USD
    }

    fun format(amountInUsd: Double, currency: Currency): String {
        val converted = amountInUsd * currency.rateAgainstUsd
        return if (!currency.isDecimal || converted >= 1000) {
            "${currency.symbol}${java.text.NumberFormat.getIntegerInstance().format(Math.round(converted))}"
        } else {
            "${currency.symbol}${"%.2f".format(converted)}"
        }
    }
}
