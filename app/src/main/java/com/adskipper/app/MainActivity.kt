package com.adskipper.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.adskipper.app.service.AdSkipperService
import com.adskipper.app.util.AccessibilityUtil
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var serviceStatusCard: MaterialCardView
    private lateinit var serviceStatusText: TextView
    private lateinit var serviceStatusIndicator: TextView
    private lateinit var enableServiceButton: Button
    private lateinit var serviceSwitch: SwitchCompat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById(R.id.toolbar))

        initViews()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun initViews() {
        serviceStatusCard = findViewById(R.id.serviceStatusCard)
        serviceStatusText = findViewById(R.id.serviceStatusText)
        serviceStatusIndicator = findViewById(R.id.serviceStatusIndicator)
        enableServiceButton = findViewById(R.id.enableServiceButton)
        serviceSwitch = findViewById(R.id.serviceSwitch)

        // 设置Switch监听器
        serviceSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !AccessibilityUtil.isAccessibilityServiceEnabled(this)) {
                // 如果开关打开但服务未启用,引导用户开启
                serviceSwitch.isChecked = false
                openAccessibilitySettings()
            }
        }
    }

    private fun setupClickListeners() {
        enableServiceButton.setOnClickListener {
            openAccessibilitySettings()
        }

        findViewById<MaterialCardView>(R.id.howToUseCard).setOnClickListener {
            showHowToUseDialog()
        }

        findViewById<MaterialCardView>(R.id.aboutCard).setOnClickListener {
            showAboutDialog()
        }
    }

    private fun updateServiceStatus() {
        val isServiceEnabled = AccessibilityUtil.isAccessibilityServiceEnabled(this)
        
        serviceSwitch.isChecked = isServiceEnabled

        if (isServiceEnabled) {
            serviceStatusText.text = getString(R.string.service_status_running)
            serviceStatusIndicator.text = "●"
            serviceStatusIndicator.setTextColor(getColor(R.color.status_running))
            serviceStatusCard.setCardBackgroundColor(getColor(R.color.card_running))
            enableServiceButton.text = getString(R.string.service_settings)
        } else {
            serviceStatusText.text = getString(R.string.service_status_stopped)
            serviceStatusIndicator.text = "●"
            serviceStatusIndicator.setTextColor(getColor(R.color.status_stopped))
            serviceStatusCard.setCardBackgroundColor(getColor(R.color.card_stopped))
            enableServiceButton.text = getString(R.string.enable_service)
        }
    }

    private fun openAccessibilitySettings() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            Toast.makeText(
                this,
                getString(R.string.enable_service_instruction),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.cannot_open_settings),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showHowToUseDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.how_to_use_title)
            .setMessage(R.string.how_to_use_message)
            .setPositiveButton(R.string.got_it) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.about_title)
            .setMessage(getString(R.string.about_message, BuildConfig.VERSION_NAME))
            .setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                openAccessibilitySettings()
                true
            }
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
