package com.example.apphider

import android.content.Intent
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
            val intent = packageManager.getLaunchIntentForPackage(packageName)
            if (intent == null) {
                Toast.makeText(
                    this,
                    "This app has no available launch activity.",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open app: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
