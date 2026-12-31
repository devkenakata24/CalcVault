package com.example.apphider

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.apphider.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PrefsHelper
    private lateinit var adapter: AppAdapter
    private var allApps: List<AppInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsHelper(this)

        // Force set PIN if not set
        if (!prefs.hasPin()) {
            startActivity(Intent(this, PinActivity::class.java).apply {
                putExtra("mode", "set")
            })
        }

        setupRecyclerView()
        loadApps()

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnHiddenApps.setOnClickListener {
            startActivity(Intent(this, PinActivity::class.java).apply {
                putExtra("mode", "hidden")
            })
        }

        binding.btnSetPin.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Prompt for Accessibility once
        if (!prefs.isAccessibilityPromptShown()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Stronger Hiding")
                .setMessage("For better hiding (especially Recent Apps), enable the Accessibility Service.")
                .setPositiveButton("Open Settings") { _, _ ->
                    try {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    } catch (_: Exception) {}
                    prefs.setAccessibilityPromptShown(true)
                }
                .setNegativeButton("Later") { _, _ ->
                    prefs.setAccessibilityPromptShown(true)
                }
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadApps()
    }

    private fun setupRecyclerView() {
        adapter = AppAdapter(emptyList()) { app ->
            toggleHide(app)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun loadApps() {
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val hidden = prefs.getHiddenPackages()

        allApps = packages
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .filter { it.packageName != packageName }
            .map {
                AppInfo(
                    packageName = it.packageName,
                    appName = it.loadLabel(pm).toString(),
                    icon = it.loadIcon(pm),
                    isHidden = hidden.contains(it.packageName)
                )
            }
            .sortedBy { it.appName.lowercase() }

        adapter.updateList(allApps)
    }

    private fun filterApps(query: String) {
        val filtered = if (query.isBlank()) {
            allApps
        } else {
            allApps.filter {
                it.appName.contains(query, ignoreCase = true) ||
                        it.packageName.contains(query, ignoreCase = true)
            }
        }
        adapter.updateList(filtered)
    }

    private fun toggleHide(app: AppInfo) {
        val pm = packageManager
        try {
            if (app.isHidden) {
                val intent = pm.getLaunchIntentForPackage(app.packageName)
                if (intent != null) {
                    val component = intent.component
                    if (component != null) {
                        pm.setComponentEnabledSetting(
                            component,
                            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                            PackageManager.DONT_KILL_APP
                        )
                    }
                }
                prefs.removeHiddenPackage(app.packageName)
                Toast.makeText(this, "${app.appName} unhidden", Toast.LENGTH_SHORT).show()
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Hide ${app.appName}?")
                    .setMessage("The app icon will be removed from the launcher. You can still open it from Hidden Apps with PIN/Biometric.")
                    .setPositiveButton("Hide") { _, _ ->
                        val intent = pm.getLaunchIntentForPackage(app.packageName)
                        if (intent != null) {
                            val component = intent.component
                            if (component != null) {
                                pm.setComponentEnabledSetting(
                                    component,
                                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                    PackageManager.DONT_KILL_APP
                                )
                            }
                        }
                        prefs.addHiddenPackage(app.packageName)
                        Toast.makeText(this, "${app.appName} hidden", Toast.LENGTH_SHORT).show()
                        loadApps()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                return
            }
            loadApps()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
