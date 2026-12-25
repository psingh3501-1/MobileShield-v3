package com.mobileshield.security

object Scanner {
    private val rules = listOf(
        "otp|ओटीपी" to "OTP किसी को न बताएँ",
        "upi pin|cvv|collect request" to "UPI PIN/CVV या पैसे की रिक्वेस्ट से सावधान",
        "kyc|account.{0,20}block|खाता.{0,20}बंद" to "KYC / खाता बंद होने की धमकी",
        "lottery|won a prize|लॉटरी|इनाम" to "लॉटरी / इनाम का लालच",
        "digital arrest|डिजिटल अरेस्ट|customs|parcel.{0,20}drug" to "पुलिस/कस्टम बनकर डराने वाली ठगी",
        "electricity.{0,30}disconnect|बिजली.{0,20}कट" to "बिजली कटने की धमकी",
        "anydesk|teamviewer|screen share|\\.apk\\b" to "अनजान ऐप या स्क्रीन शेयर से फ़ोन हैक हो सकता है",
        "part.?time job|work from home|double your money" to "नौकरी / पैसे दोगुने का झांसा",
        "bit\\.ly|tinyurl|cutt\\.ly|rb\\.gy|http://" to "संदिग्ध लिंक, न खोलें"
    ).map { Regex(it.first, RegexOption.IGNORE_CASE) to it.second }

    fun scan(text: String) = rules.filter { it.first.containsMatchIn(text) }.map { it.second }

    fun isForeign(number: String) = number.trim().startsWith("+") && !number.trim().startsWith("+91")

    fun last10(number: String) = number.filter { it.isDigit() }.takeLast(10)
}
