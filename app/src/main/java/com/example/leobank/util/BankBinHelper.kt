package com.example.leobank.util

import com.example.leobank.R

data class BankCardInfo(
    val bankName: String,
    val borderHexColor: String,
    val cardLogoResId: Int?,
    val amountLogoResId: Int?,
    val cardNetworkLogoResId: Int?
)

object BankBinHelper {

    private val abbBins = setOf(
        "552209", "552200", "552201", "552202", "552203", "552204", "552205", "552206", "552207", "552208", "552210", "552211", "552212",
        "401862", "402116", "410511", "410662", "412720", "412721", "412722", "427745", "427746", "450037", "452052", "461371", "464149", "476019",
        "510222", "516751", "516752", "516753", "521839", "524389", "524810", "524942", "525234", "525710", "527575", "528702", "530093", "530099", "531018", "531046", "531846", "533613", "534032", "535591", "535732", "537540", "538200", "541947", "542559", "545230", "546263", "547569", "547724", "547764", "549026", "549027"
    )

    private val kapitalBins = setOf(
        "415402", "416973", "416974", "416975", "417211", "417212", "417358", "426087", "427276",
        "510307", "510880", "522121", "523915", "535115", "540408", "544459", "545184"
    )

    private val unibankBins = setOf(
        "402865", "409809", "409858", "409859", "409860", "409861", "409989", "433324", "435160", "440553", "459254", "486089",
        "511776", "512093", "512768", "516935", "522953", "524375", "528615", "529254", "537215", "541124", "548290", "557806", "559647", "559852"
    )

    private val pashaBins = setOf(
        "412520", "418249", "444994", "464635", "471321", "484708", "486020", "486021", "486022", "486024",
        "510306", "522897", "530095", "531535", "537556", "540269", "541945", "547224"
    )

    private val bankOfBakuBins = setOf(
        "409862", "420382", "420383", "420384", "420385", "470448", "490717",
        "512816", "520938", "520987", "531599", "535660"
    )

    fun isKnownBin(cardNumber: String): Boolean {
        val cleanNumber = cardNumber.filter { it.isDigit() }
        if (cleanNumber.length < 16) return false
        return CardValidator.isCardNumberValid(cleanNumber)
    }

    fun getBankInfo(cardNumber: String): BankCardInfo {
        val cleanNumber = cardNumber.filter { it.isDigit() }
        val bin = if (cleanNumber.length >= 6) cleanNumber.take(6) else ""
        val prefix4 = if (cleanNumber.length >= 4) cleanNumber.take(4) else ""

        val cardNetworkLogo = when {
            cleanNumber.startsWith("4") -> R.drawable.logo_visa
            cleanNumber.startsWith("5") -> R.drawable.logo_mastercard
            else -> null
        }

        return when {
            kapitalBins.contains(bin) -> BankCardInfo(
                bankName = "Kapital Bank",
                borderHexColor = "#E30613",
                cardLogoResId = R.drawable.logo_kapital,
                amountLogoResId = R.drawable.lg_kapital,
                cardNetworkLogoResId = cardNetworkLogo
            )
            abbBins.contains(bin) || prefix4 == "5522" -> BankCardInfo(
                bankName = "ABB",
                borderHexColor = "#00529C",
                cardLogoResId = R.drawable.logo_abb,
                amountLogoResId = R.drawable.lg_abb,
                cardNetworkLogoResId = cardNetworkLogo
            )
            unibankBins.contains(bin) -> BankCardInfo(
                bankName = "Unibank",
                borderHexColor = "#FF6600",
                cardLogoResId = R.drawable.logo_unibank,
                amountLogoResId = R.drawable.lg_unibank,
                cardNetworkLogoResId = cardNetworkLogo
            )
            pashaBins.contains(bin) -> BankCardInfo(
                bankName = "PAŞA Bank",
                borderHexColor = "#00875A",
                cardLogoResId = R.drawable.logo_pashabank,
                amountLogoResId = R.drawable.lg_pashabank,
                cardNetworkLogoResId = cardNetworkLogo
            )
            bankOfBakuBins.contains(bin) -> BankCardInfo(
                bankName = "Bank of Baku",
                borderHexColor = "#00A3E0",
                cardLogoResId = R.drawable.logo_bankofbaku,
                amountLogoResId = R.drawable.lg_bankofbaku,
                cardNetworkLogoResId = cardNetworkLogo
            )
            else -> BankCardInfo(
                bankName = if (cardNetworkLogo != null) "Bank kartı" else "",
                borderHexColor = "#9D84EC",
                cardLogoResId = null,
                amountLogoResId = R.drawable.lg_abb,
                cardNetworkLogoResId = cardNetworkLogo
            )
        }
    }
}
