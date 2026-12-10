package com.netshield.ai

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.*
import java.net.InetAddress
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var output: TextView
    private lateinit var scan: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 24)
        }
        val heading = TextView(this).apply { text = "NETSHIELD AI  •  V2"; textSize = 25f }
        val subtitle = TextView(this).apply {
            text = "فاحص تشخيصي دفاعي للشبكة. لا يختبر أنظمة شركات الاتصالات ولا يغيّر إعدادات الاتصال."
            textSize = 15f
            setPadding(0, 16, 0, 20)
        }
        scan = Button(this).apply { text = "ابدأ الفحص الآمن" }
        output = TextView(this).apply {
            text = "جاهز للفحص. النتائج محلية على جهازك."
            textSize = 15f
            setPadding(0, 22, 0, 0)
        }
        layout.addView(heading); layout.addView(subtitle); layout.addView(scan); layout.addView(output)
        setContentView(ScrollView(this).apply { addView(layout) })
        scan.setOnClickListener { runScan() }
    }

    private fun runScan() {
        scan.isEnabled = false
        output.text = "جارٍ جمع معلومات الاتصال وفحص HTTPS..."
        thread {
            val lines = mutableListOf<String>()
            try {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork
                val caps = network?.let { cm.getNetworkCapabilities(it) }
                val lp = network?.let { cm.getLinkProperties(it) }
                lines += "حالة الشبكة: " + if (caps != null) "متصلة" else "غير متصلة"
                lines += "نوع الاتصال: " + when {
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "خلوي"
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                    else -> "غير معروف"
                }
                lines += "اتصال غير مقاس: " + (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true)
                lines += "DNS المعلن: " + (lp?.dnsServers?.joinToString { it.hostAddress ?: "?" } ?: "غير متاح")
                lines += "عدد المسارات: " + (lp?.routes?.size ?: 0)
            } catch (e: Exception) { lines += "تعذر قراءة تفاصيل الشبكة: " + e.javaClass.simpleName }

            try {
                val started = System.currentTimeMillis()
                val addresses = InetAddress.getAllByName("example.com")
                lines += "DNS example.com: ناجح (" + addresses.size + " عنوان)"
                lines += "زمن DNS: " + (System.currentTimeMillis() - started) + " ms"
            } catch (e: Exception) { lines += "DNS example.com: فشل (" + e.javaClass.simpleName + ")" }

            try {
                val started = System.currentTimeMillis()
                val conn = (URL("https://example.com/").openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"; connectTimeout = 7000; readTimeout = 7000
                }
                val code = conn.responseCode
                lines += "HTTPS example.com: HTTP " + code
                lines += "زمن الاستجابة: " + (System.currentTimeMillis() - started) + " ms"
                lines += "شهادات TLS المقدمة: " + conn.serverCertificates.size
                conn.disconnect()
            } catch (e: Exception) { lines += "HTTPS: فشل (" + e.javaClass.simpleName + ")" }

            lines += ""
            lines += "تنبيه: هذه مؤشرات تشخيصية فقط، ولا تثبت وجود ثغرة أو خلل فوترة."
            runOnUiThread {
                output.text = lines.joinToString("\n")
                scan.isEnabled = true
            }
        }
    }
}
