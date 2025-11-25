package com.example.compassapp

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), SensorEventListener {

    var ok: ImageView? = null
    var yazi1: TextView? = null
    var yazi2: TextView? = null
    var buton: Button? = null

    var sm: SensorManager? = null
    var s1: Sensor? = null
    var s2: Sensor? = null

    var f1 = FloatArray(3)
    var f2 = FloatArray(3)
    var b1 = false
    var b2 = false

    var suankiDerece = 0f

    var vib: Vibrator? = null
    var titrediMi = false

    var secilen = "Europe/Istanbul"

    var h = Handler(Looper.getMainLooper())
    var r = object : Runnable {
        override fun run() {
            try {
                var format = SimpleDateFormat("HH:mm:ss")
                format.timeZone = TimeZone.getTimeZone(secilen)
                var tarih = Date()
                yazi2?.text = format.format(tarih)
            } catch (e: Exception) {
            }
            h.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ok = findViewById(R.id.okResmi)
        yazi1 = findViewById(R.id.yazi1)
        yazi2 = findViewById(R.id.yazi2)
        buton = findViewById(R.id.buton1)

        vib = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        sm = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        s1 = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        s2 = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        buton?.setOnClickListener {
            val liste = arrayOf("İstanbul", "Londra", "New York", "Tokyo", "Berlin", "Moskova")
            val kodlar = arrayOf("Europe/Istanbul", "Europe/London", "America/New_York", "Asia/Tokyo", "Europe/Berlin", "Europe/Moscow")

            val b = AlertDialog.Builder(this)
            b.setTitle("Seç Bakalım")
            b.setItems(liste) { d, i ->
                secilen = kodlar[i]
                buton?.text = liste[i]
            }
            b.show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (s1 != null) sm?.registerListener(this, s1, 1)
        if (s2 != null) sm?.registerListener(this, s2, 1)
        h.post(r)
    }

    override fun onPause() {
        super.onPause()
        sm?.unregisterListener(this)
        h.removeCallbacks(r)
    }

    override fun onSensorChanged(e: SensorEvent?) {
        if (e == null) return

        if (e.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            for (i in 0..2) {
                f1[i] = f1[i] + 0.08f * (e.values[i] - f1[i])
            }
            b1 = true
        }

        if (e.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            for (i in 0..2) {
                f2[i] = f2[i] + 0.08f * (e.values[i] - f2[i])
            }
            b2 = true
        }

        if (b1 && b2) {
            var R = FloatArray(9)
            var I = FloatArray(9)

            if (SensorManager.getRotationMatrix(R, I, f1, f2)) {
                var o = FloatArray(3)
                SensorManager.getOrientation(R, o)

                var d = Math.toDegrees(o[0].toDouble()).toFloat()
                if (d < 0) d += 360f

                var s = ""
                if (d >= 337.5 || d < 22.5) {
                    s = "Kuzey"
                    if (d > 355 || d < 5) {
                        if (titrediMi == false) {
                            if (Build.VERSION.SDK_INT >= 26) {
                                vib?.vibrate(VibrationEffect.createOneShot(50, -1))
                            } else {
                                vib?.vibrate(50)
                            }
                            titrediMi = true
                        }
                    } else {
                        titrediMi = false
                    }
                }
                else if (d >= 22.5 && d < 67.5) s = "Kuzey Doğu"
                else if (d >= 67.5 && d < 112.5) s = "Doğu"
                else if (d >= 112.5 && d < 157.5) s = "Güney Doğu"
                else if (d >= 157.5 && d < 202.5) s = "Güney"
                else if (d >= 202.5 && d < 247.5) s = "Güney Batı"
                else if (d >= 247.5 && d < 292.5) s = "Batı"
                else if (d >= 292.5 && d < 337.5) s = "Kuzey Batı"

                yazi1?.text = "" + d.toInt() + "° " + s

                var rot = RotateAnimation(
                    suankiDerece,
                    -d,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f)

                rot.duration = 250
                rot.fillAfter = true
                ok?.startAnimation(rot)

                suankiDerece = -d
            }
        }
    }

    override fun onAccuracyChanged(s: Sensor?, i: Int) {
    }
}