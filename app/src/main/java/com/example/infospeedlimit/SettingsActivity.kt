package com.example.infospeedlimit

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val etLimit: EditText = findViewById(R.id.etSpeedLimit)
        val btnSave: Button = findViewById(R.id.btnSaveLimit)

        etLimit.setText(prefs.getInt("speed_limit_kmh", 80).toString())

        btnSave.setOnClickListener {
            val v = etLimit.text.toString().toIntOrNull()
            if (v == null || v <= 0) {
                Toast.makeText(this, "Введите корректный лимит", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putInt("speed_limit_kmh", v).apply()
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
