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
        layout.addView(TextView(this).apply {
            text = "NETSHIELD AI • OFFLINE SIM V3"
            textSize = 23f
        })
        layout.addView(TextView(this).apply {
            text = "تشخيص الشريحة التي لا يظهر عليها إنترنت. فحص قراءة فقط؛ لا يغيّر إعدادات الهاتف ولا يختبر أو يتجاوز أنظمة شركة الاتصالات."
            textSize = 15f
            setPadding(0, 16, 0, 20)
        })
        scan = Button(this).apply { text = "افحص اتصال الشريحة" }
        output = TextView(this).apply {
            text = "جاهز. اجعل الشريحة المطلوبة هي شريحة بيانات الهاتف قبل الفحص."
            textSize = 15f
            setPadding(0, 22, 0, 0)
        }
        layout.addView(scan)
        layout.addView(output)
        setContentView(ScrollView(this).apply { addView(layout) })
        scan.setOnClickListener { runScan() }
    }

    private fun runScan() {
        scan.isEnabled = false
        output.text = "جارٍ فحص حالة الشبكة وDNS والإنترنت..."
        thread {
            val lines = mutableListOf<String>()
            var dnsOk = false
            var httpsOk = false
            var hasCellular = false
            var validated = false
            var hasInternetCapability = false

            try {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork
                val caps = network?.let { cm.getNetworkCapabilities(it) }
                val lp = network?.let { cm.getLinkProperties(it) }

                lines += "حالة الشبكة: " + if (caps != null) "متصلة" else "غير متصلة"
                hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
                lines += "نوع الاتصال: " + when {
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "خلوي"
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                    else -> "غير معروف"
                }
                hasInternetCapability = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
                lines += "الشبكة تعلن دعم الإنترنت: " + if (hasInternetCapability) "نعم" else "لا"
                lines += "أندرويد تحقق من الوصول للإنترنت: " + if (validated) "نعم" else "لا"
                lines += "اتصال غير مقاس: " + (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == true)
                lines += "DNS المعلن: " + (lp?.dnsServers?.joinToString { it.hostAddress ?: "?" } ?: "غير متاح")
                lines += "عدد المسارات: " + (lp?.routes?.size ?: 0)
            } catch (e: Exception) {
                lines += "تعذر قراءة حالة الشبكة: " + e.javaClass.simpleName
            }

            try {
                val started = System.currentTimeMillis()
                val addresses = InetAddress.getAllByName("example.com")
                dnsOk = addresses.isNotEmpty()
                lines += "اختبار DNS: ناجح (" + addresses.size + " عنوان)"
                lines += "زمن DNS: " + (System.currentTimeMillis() - started) + " ms"
            } catch (e: Exception) {
                lines += "اختبار DNS: فشل (" + e.javaClass.simpleName + ")"
            }

            if (dnsOk) {
                var conn: HttpsURLConnection? = null
                try {
                    val started = System.currentTimeMillis()
                    conn = (URL("https://example.com/").openConnection() as HttpsURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 6000
                        readTimeout = 6000
                        instanceFollowRedirects = false
                    }
                    val code = conn.responseCode
                    httpsOk = code in 200..399
                    lines += "اختبار HTTPS: HTTP " + code
                    lines += "زمن HTTPS: " + (System.currentTimeMillis() - started) + " ms"
                    lines += "تحقق TLS: نجح اتصال HTTPS عبر تحقق أندرويد الافتراضي"
                } catch (e: Exception) {
                    lines += "اختبار HTTPS: فشل (" + e.javaClass.simpleName + ")"
                } finally {
                    conn?.disconnect()
                }
            } else {
                lines += "اختبار HTTPS: لم يُنفذ لأن DNS فشل"
            }

            lines += ""
            lines += "التقييم:"
            lines += when {
                !hasCellular -> "الاتصال الافتراضي الذي فُحص ليس اتصالاً خلوياً. تأكد من اختيار الشريحة الصحيحة لبيانات الهاتف."
                dnsOk && httpsOk -> "الإنترنت يعمل عبر الاتصال الخلوي وقت الفحص."
                !dnsOk -> "الشبكة الخلوية متصلة لكن حل أسماء المواقع عبر DNS فشل. قد لا توجد خدمة بيانات أو قد يكون DNS غير متاح."
                else -> "DNS يعمل لكن اتصال HTTPS لم ينجح. قد تكون هناك مشكلة في الوصول للإنترنت أو في الخدمة."
            }
            if (hasCellular && !validated) {
                lines += "ملاحظة أندرويد: الاتصال الخلوي لم يُصنّف كاتصال إنترنت متحقق."
            }
            lines += ""
            lines += "مهم: التطبيق يفحص اتصال الهاتف الافتراضي فقط، ولا يستطيع ضمان تحديد اسم eSIM النشطة على كل الأجهزة. النتائج تشخيصية ولا تثبت وجود ثغرة أو إنترنت مجاني."
            runOnUiThread {
                output.text = lines.joinToString("\n")
                scan.isEnabled = true
            }
        }
    }
}
