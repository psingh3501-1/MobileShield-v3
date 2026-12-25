package com.mobileshield.security

import android.annotation.TargetApi
import android.content.Context
import android.telecom.Call
import android.telecom.CallScreeningService

@TargetApi(29)
class CallGuard : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        val number = details.handle?.schemeSpecificPart.orEmpty()
        val response = CallResponse.Builder()
        if (details.callDirection == Call.Details.DIRECTION_INCOMING) {
            val blocked = getSharedPreferences("shield", Context.MODE_PRIVATE)
                .getStringSet("blocked", emptySet()).orEmpty()
            if (number.isNotEmpty() && Scanner.last10(number) in blocked)
                Alerts.show(this, "🚨 फर्जी कॉल हो सकती है", "आपकी संदिग्ध सूची का नंबर: $number")
            else if (number.isEmpty() || Scanner.isForeign(number))
                Alerts.show(this, "🚨 संदिग्ध कॉल", "विदेशी या छिपा हुआ नंबर: $number")
        }
        respondToCall(details, response.build())
    }
}
