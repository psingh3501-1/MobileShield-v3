package com.mobileshield.security

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.*

class MainActivity : Activity() {
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
        }
        label("🛡 MOBILE SHIELD", 24f)
        button("1. मैसेज और WhatsApp सुरक्षा चालू करें") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        button("2. कॉल सुरक्षा चालू करें") { askCallRole() }

        val input = field("संदिग्ध मैसेज या लिंक पेस्ट करें")
        val result = TextView(this)
        fun check() {
            val flags = Scanner.scan(input.text.toString())
            result.text = if (flags.isEmpty()) "कोई साफ़ खतरा नहीं मिला, फिर भी सावधान रहें"
                else flags.joinToString("\n• ", "• ")
        }
        button("मैसेज जाँचें") { check() }
        root.addView(result)

        val number = field("संदिग्ध नंबर (अलार्म के लिए)")
        button("सूची में जोड़ें / हटाएँ") {
            val n = Scanner.last10(number.text.toString())
            if (n.length < 10) toast("पूरा नंबर लिखें") else {
                val p = getSharedPreferences("shield", Context.MODE_PRIVATE)
                val set = p.getStringSet("blocked", emptySet()).orEmpty().toMutableSet()
                val added = set.add(n)
                if (!added) set.remove(n)
                p.edit().putStringSet("blocked", set).apply()
                toast(if (added) "जोड़ा गया" else "हटाया गया")
            }
        }
        button("हैकिंग जाँच") {
            val am = getSystemService(AccessibilityManager::class.java)
            val apps = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .map { it.resolveInfo.loadLabel(packageManager).toString() }
            AlertDialog.Builder(this).setTitle("स्क्रीन पर कंट्रोल वाले ऐप")
                .setMessage(if (apps.isEmpty()) "कोई ऐप नहीं मिला। यह पूरी हैकिंग जाँच नहीं है।"
                    else apps.joinToString("\n") + "\n\nजिसे नहीं पहचानते, उसे बंद करें।")
                .setPositiveButton("सेटिंग खोलें") { _, _ -> startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                .setNegativeButton("ठीक है", null).show()
        }
        intent?.getStringExtra("alert")?.let { showSteps(it) }
        label("हैकिंग से बचाव:\n• WhatsApp में Two-step verification चालू करें\n• Linked devices जाँचें\n• OTP/PIN किसी को न दें\n• अनजान APK इंस्टॉल न करें\n• फ़ोन अपडेट रखें\n• ठगी होने पर 1930 पर कॉल करें", 15f)

        setContentView(ScrollView(this).apply { addView(root) })
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        if (intent?.action == Intent.ACTION_SEND) {
            input.setText(intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty())
            check()
        }
    }

    private fun showSteps(alert: String) {
        val steps = arrayOf("1930 पर कॉल करें (पैसे कटे हों तो तुरंत)", "Sanchar Saathi पर रिपोर्ट करें",
            "अनजान ऐप हटाएँ (ऐप सेटिंग)", "इंटरनेट बंद करें (सेटिंग)")
        AlertDialog.Builder(this).setCustomTitle(TextView(this).apply {
            text = "$alert\n\nलिंक न खोलें, OTP न दें, कॉल काट दें।"
            setPadding(36, 36, 36, 16)
        }).setItems(steps) { _, i ->
            startActivity(when (i) {
                0 -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930"))
                1 -> Intent(Intent.ACTION_VIEW, Uri.parse("https://sancharsaathi.gov.in"))
                2 -> Intent(Settings.ACTION_APPLICATION_SETTINGS)
                else -> Intent(Settings.ACTION_WIRELESS_SETTINGS)
            })
        }.setNegativeButton("बंद करें", null).show()
    }

    private fun askCallRole() {
        if (Build.VERSION.SDK_INT < 29) return toast("इसके लिए Android 10 या नया चाहिए")
        val rm = getSystemService(RoleManager::class.java)
        if (rm.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) toast("कॉल सुरक्षा चालू है")
        else startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 2)
    }

    private fun label(t: String, size: Float) = root.addView(TextView(this).apply {
        text = t
        textSize = size
        setPadding(0, 16, 0, 16)
    })

    private fun field(h: String) = EditText(this).apply { hint = h }.also { root.addView(it) }

    private fun button(t: String, action: () -> Unit) = root.addView(Button(this).apply {
        text = t
        setOnClickListener { action() }
    })

    private fun toast(t: String) = Toast.makeText(this, t, Toast.LENGTH_LONG).show()
}
