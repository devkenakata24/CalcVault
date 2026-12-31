package com.example.apphider

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.apphider.databinding.ActivityHiddenAppsBinding

class HiddenAppsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHiddenAppsBinding
    private lateinit var prefs: PrefsHelper
    private lateinit var adapter: AppAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHiddenAppsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsHelper(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = AppAdapter(emptyList()) { app ->
            // হাইডেন অ্যাপ থেকে লঞ্চ করা
            launchApp(app.packageName)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        loadHiddenApps()
    }

    private fun loadHiddenApps() {
        val hiddenPackages = prefs.getHiddenPackages()
        val pm = packageManager

        val list = hiddenPackages.mapNotNull { pkg ->
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                AppInfo(
                    packageName = pkg,
                    appName = appInfo.loadLabel(pm).toString(),
                    icon = appInfo.loadIcon(pm),
                    isHidden = true
                )
            } catch (e: Exception) {
                null
            }
        }.sortedBy { it.appName.lowercase() }

        if (list.isEmpty()) {
            binding.emptyText.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        } else {
            binding.emptyText.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
            adapter.updateList(list)
        }
    }

    private fun launchApp(packageName: String) {
        try {
            // Component enable করে লঞ্চ করা
            val pm = packageManager
            val intent = pm.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                val component = intent.component
                if (component != null) {
                    pm.setComponentEnabledSetting(
                        component,
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)

                // আবার disable করে দিলাম যাতে লঞ্চারে না দেখায়
                // (কিছু ডিভাইসে কাজ নাও করতে পারে)
                component?.let {
                    pm.setComponentEnabledSetting(
                        it,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } else {
                Toast.makeText(this, "Cannot launch this app", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
