package com.rcode.player.lesson11

import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.appbar.MaterialToolbar
import com.rcode.player.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
        findViewById<TextView>(R.id.tvVersion).text = getString(R.string.settings_version, version)

        val group = findViewById<RadioGroup>(R.id.themeGroup)
        when (PlayerPrefs.getTheme(this)) {
            AppCompatDelegate.MODE_NIGHT_NO -> group.check(R.id.rbLight)
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> group.check(R.id.rbSystem)
            else -> group.check(R.id.rbDark)
        }
        group.setOnCheckedChangeListener { _, checkedId ->
            val theme = when (checkedId) {
                R.id.rbLight -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.rbSystem -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                else -> AppCompatDelegate.MODE_NIGHT_YES
            }
            PlayerPrefs.setTheme(this, theme)
        }
    }
}
