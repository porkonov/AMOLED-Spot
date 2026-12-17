package com.example.amoledspot

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.WHITE)
        }

        root.addView(TextView(this).apply {
            text = "AMOLED Spot"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
        })

        status = TextView(this).apply {
            text = "Чёрный круг диаметром около 2,2 см появится в левом нижнем углу."
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, 20, 0, 20)
        }
        root.addView(status)

        root.addView(Button(this).apply {
            text = "Разрешить отображение поверх окон"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        })

        root.addView(Button(this).apply {
            text = "Показать пятно"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, SpotService::class.java)
                        .setAction(SpotService.ACTION_SHOW))
                    status.text = "Пятно включено."
                } else {
                    status.text = "Сначала разреши отображение поверх окон."
                }
            }
        })

        root.addView(Button(this).apply {
            text = "Убрать пятно"
            setOnClickListener {
                stopService(Intent(this@MainActivity, SpotService::class.java))
                status.text = "Пятно выключено."
            }
        })

        setContentView(root)
    }
}
