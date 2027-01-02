package com.example.apphider

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

/**
 * Vault Launcher catalog. It launches the app installed in Android's normal
 * user profile; it does not clone, hide, or isolate that app.
 */
class AppAdapter(
    private var apps: List<AppInfo>,
    private val onOpenApp: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.appIcon)
        val name: TextView = view.findViewById(R.id.appName)
        val btn: MaterialButton = view.findViewById(R.id.btnAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = apps[position]
        holder.icon.setImageDrawable(app.icon)
        holder.name.text = app.appName
        holder.btn.text = holder.itemView.context.getString(R.string.open_app)
        holder.btn.isEnabled = true
        holder.btn.contentDescription =
            holder.itemView.context.getString(R.string.open_app_description, app.appName)
        holder.btn.setOnClickListener { onOpenApp(app) }
        holder.itemView.setOnClickListener { onOpenApp(app) }
    }

    override fun getItemCount(): Int = apps.size

    fun updateList(newList: List<AppInfo>) {
        apps = newList
        notifyDataSetChanged()
    }
}
