package com.currencyplus.converter.data.model

object CurrencyCatalog {

    val defaultFavorites: Set<String> = linkedSetOf("USD", "EUR", "ILS", "JOD", "CNY", "GBP")

    private val builtIn: List<Currency> = listOf(
        Currency("USD", "US Dollar", "دولار أمريكي", "$", "🇺🇸", priorityOrder = 1),
        Currency("ILS", "Israeli New Shekel", "شيكل إسرائيلي جديد", "₪", "🇮🇱", priorityOrder = 2),
        Currency("EUR", "Euro", "يورو", "€", "🇪🇺", hasNationalFlag = false, priorityOrder = 3),
        Currency("JOD", "Jordanian Dinar", "دينار أردني", "JD", "🇯🇴", priorityOrder = 4),
        Currency("CNY", "Chinese Yuan", "يوان صيني", "¥", "🇨🇳", priorityOrder = 5),
        Currency("GBP", "British Pound", "جنيه إسترليني", "£", "🇬🇧", priorityOrder = 6),
        Currency("EGP", "Egyptian Pound", "جنيه مصري", "E£", "🇪🇬", priorityOrder = 7),
        Currency("SAR", "Saudi Riyal", "ريال سعودي", "﷼", "🇸🇦", priorityOrder = 8),
        Currency("AED", "UAE Dirham", "درهم إماراتي", "د.إ", "🇦🇪", priorityOrder = 9),
        Currency("TRY", "Turkish Lira", "ليرة تركية", "₺", "🇹🇷", priorityOrder = 10),
        Currency("CHF", "Swiss Franc", "فرنك سويسري", "CHF", "🇨🇭", priorityOrder = 11),
        Currency("CAD", "Canadian Dollar", "دولار كندي", "CA$", "🇨🇦", priorityOrder = 12),
        Currency("AUD", "Australian Dollar", "دولار أسترالي", "A$", "🇦🇺", priorityOrder = 13),
        Currency("JPY", "Japanese Yen", "ين ياباني", "¥", "🇯🇵", priorityOrder = 14),
        Currency("QAR", "Qatari Riyal", "ريال قطري", "ر.ق", "🇶🇦", priorityOrder = 15),
        Currency("KWD", "Kuwaiti Dinar", "دينار كويتي", "د.ك", "🇰🇼", priorityOrder = 16),
        Currency("BHD", "Bahraini Dinar", "دينار بحريني", "ب.د", "🇧🇭", priorityOrder = 17),
        Currency("OMR", "Omani Rial", "ريال عماني", "ر.ع", "🇴🇲", priorityOrder = 18),
        Currency("MAD", "Moroccan Dirham", "درهم مغربي", "د.م", "🇲🇦", priorityOrder = 19),
        Currency("DZD", "Algerian Dinar", "دينار جزائري", "د.ج", "🇩🇿", priorityOrder = 20),
        Currency("TND", "Tunisian Dinar", "دينار تونسي", "د.ت", "🇹🇳", priorityOrder = 21),
        Currency("IQD", "Iraqi Dinar", "دينار عراقي", "ع.د", "🇮🇶", priorityOrder = 22),
        Currency("LBP", "Lebanese Pound", "ليرة لبنانية", "ل.ل", "🇱🇧", priorityOrder = 23),
        Currency("INR", "Indian Rupee", "روبية هندية", "₹", "🇮🇳", priorityOrder = 24),
        Currency("KRW", "South Korean Won", "وون كوري جنوبي", "₩", "🇰🇷", priorityOrder = 25),
        Currency("SGD", "Singapore Dollar", "دولار سنغافوري", "S$", "🇸🇬", priorityOrder = 26),
        Currency("HKD", "Hong Kong Dollar", "دولار هونغ كونغ", "HK$", "🇭🇰", priorityOrder = 27),
        Currency("NZD", "New Zealand Dollar", "دولار نيوزيلندي", "NZ$", "🇳🇿", priorityOrder = 28),
        Currency("SEK", "Swedish Krona", "كرونة سويدية", "kr", "🇸🇪", priorityOrder = 29),
        Currency("NOK", "Norwegian Krone", "كرونة نرويجية", "kr", "🇳🇴", priorityOrder = 30),
        Currency("DKK", "Danish Krone", "كرونة دنماركية", "kr", "🇩🇰", priorityOrder = 31),
        Currency("PLN", "Polish Zloty", "زلوتي بولندي", "zł", "🇵🇱", priorityOrder = 32),
        Currency("BRL", "Brazilian Real", "ريال برازيلي", "R$", "🇧🇷", priorityOrder = 33),
        Currency("MXN", "Mexican Peso", "بيزو مكسيكي", "MX$", "🇲🇽", priorityOrder = 34),
        Currency("ZAR", "South African Rand", "راند جنوب أفريقي", "R", "🇿🇦", priorityOrder = 35),
        Currency("RUB", "Russian Ruble", "روبل روسي", "₽", "🇷🇺", priorityOrder = 36)
    )

    private val byCode: Map<String, Currency> = builtIn.associateBy { it.code }

    fun all(extraCodes: Collection<String> = emptyList()): List<Currency> {
        if (extraCodes.isEmpty()) return builtIn
        val extras = extraCodes
            .map { it.uppercase() }
            .filter { it !in byCode && it.length == 3 }
            .distinct()
            .sorted()
            .map { code ->
                Currency(
                    code = code,
                    nameEn = code,
                    nameAr = code,
                    symbol = code,
                    flagEmoji = "🌐",
                    hasNationalFlag = false
                )
            }
        return builtIn + extras
    }

    fun findByCode(code: String): Currency {
        val normalized = code.uppercase()
        return byCode[normalized] ?: Currency(
            code = normalized,
            nameEn = normalized,
            nameAr = normalized,
            symbol = normalized,
            flagEmoji = "🌐",
            hasNationalFlag = false
        )
    }
}
