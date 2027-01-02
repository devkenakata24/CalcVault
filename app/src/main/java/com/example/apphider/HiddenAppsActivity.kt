package com.example.apphider

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.apphider.databinding.ActivityHiddenAppsBinding

/**
 * This screen is an honest capability notice, not a list of original-app shortcuts.
 * A package-name entry is not a cloned or hidden application.
 */
class HiddenAppsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHiddenAppsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHiddenAppsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.statusText.text = getString(R.string.hidden_apps_unavailable_message)
    }
}
