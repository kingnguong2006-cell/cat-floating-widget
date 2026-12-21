package com.cat.floating

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 120, 60, 60)
        }

        val title = TextView(this).apply {
            text = "🐾 桌面小貓懸浮窗"
            textSize = 24f
            setPadding(0, 0, 0, 40)
        }

        val startBtn = Button(this).apply {
            text = "開啟懸浮互動小視窗"
            setOnClickListener {
                if (checkOverlayPermission()) {
                    startFloatingService()
                }
            }
        }

        val stopBtn = Button(this).apply {
            text = "關閉懸浮小視窗"
            setOnClickListener {
                stopService(Intent(this@MainActivity, FloatingService::class.java))
                Toast.makeText(this@MainActivity, "已關閉懸浮窗", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(startBtn)
        layout.addView(stopBtn)
        setContentView(layout)
    }

    private fun checkOverlayPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "請開啟「顯示在其他應用程式上層」權限", Toast.LENGTH_LONG).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return false
        }
        return true
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "小貓已浮在螢幕最上面！", Toast.LENGTH_SHORT).show()
        moveTaskToBack(true) // 自動縮回背景
    }
}
