package com.maskcraft.mcv2exa

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("mcv2exa", MODE_PRIVATE) }
    private lateinit var page: LinearLayout
    private lateinit var list: LinearLayout
    private var selectedExe: Uri? = null
    private val bg = 0xFF0B1119.toInt()
    private val panel = 0xFF172433.toInt()
    private val panel2 = 0xFF203247.toInt()
    private val accent = 0xFF55B5FF.toInt()
    private val white = 0xFFF4F7FA.toInt()
    private val muted = 0xFFAAB9C8.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedExe = prefs.getString("last_exe", null)?.let { runCatching { Uri.parse(it) }.getOrNull() }
        buildHome()
    }

    private fun buildHome() {
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(18))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = TextView(this).apply {
            text = "MCv2\nEXA"
            textSize = 25f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
            setLineSpacing(0f, 0.9f)
        }
        header.addView(logo, LinearLayout.LayoutParams(0, -2, 1f))
        val version = TextView(this).apply {
            text = "VERSION 0.2.0\nARM-FOCUSED PROJECT"
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.END
        }
        header.addView(version)
        content.addView(header)
        content.addView(label("WINDOWS COMPATIBILITY ENVIRONMENT", 10f, muted).also { it.setPadding(0, dp(8), 0, dp(18)) })

        val status = TextView(this).apply {
            text = "DEVELOPMENT BUILD  •  CONTAINER PROFILES AVAILABLE"
            textSize = 11f
            setTextColor(0xFF9BD7FF.toInt())
            setPadding(dp(13), dp(12), dp(13), dp(12))
            setBackgroundColor(panel)
        }
        content.addView(status, marginParams(bottom = 16))

        content.addView(sectionTitle("CONTAINERS"))
        val create = actionButton("＋  CREATE CONTAINER") { showCreateDialog() }
        content.addView(create, marginParams(top = 8, bottom = 10))
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)
        refreshContainers()

        content.addView(sectionTitle("WINDOWS PROGRAM"), marginParams(top = 22))
        val exeCard = card()
        exeCard.addView(label("Select a Windows .exe file", 15f, white, true))
        exeCard.addView(label(selectedExe?.lastPathSegment ?: "No EXE selected", 12f, muted).also { it.setPadding(0, dp(6), 0, dp(10)) })
        exeCard.addView(actionButton("CHOOSE EXE FILE") { chooseExe() })
        exeCard.addView(label("Selection only: this build cannot run EXE files yet.", 11f, muted).also { it.setPadding(0, dp(9), 0, 0) })
        content.addView(exeCard, marginParams(top = 8))

        content.addView(sectionTitle("PROJECT STATUS"), marginParams(top = 22))
        val info = card()
        info.addView(label("Container profiles and settings are stored on this device.", 13f, white))
        info.addView(label("Wine, the x86 translation layer, graphics and audio integration are not included yet.", 12f, muted).also { it.setPadding(0, dp(8), 0, 0) })
        content.addView(info, marginParams(top = 8))

        content.addView(label("MASKCRAFTv2  •  MCv2 GAMES", 10f, muted).also { it.gravity = Gravity.CENTER; it.setPadding(0, dp(24), 0, dp(8)) })
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(page)
    }

    private fun refreshContainers() {
        list.removeAllViews()
        val data = readContainers()
        if (data.length() == 0) {
            val empty = card()
            empty.addView(label("No containers yet", 15f, white, true))
            empty.addView(label("Create a profile to save your preferred display settings.", 12f, muted).also { it.setPadding(0, dp(6), 0, 0) })
            list.addView(empty)
            return
        }
        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val name = item.optString("name", "Container ${i + 1}")
            val resolution = item.optString("resolution", "800x600")
            val depth = item.optString("depth", "16-bit")
            val box = card()
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val title = label(name, 16f, white, true)
            top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
            val active = prefs.getInt("active_container", 0) == i
            top.addView(label(if (active) "ACTIVE" else "PROFILE", 10f, if (active) accent else muted))
            box.addView(top)
            box.addView(label("Display: $resolution  •  Color: $depth", 12f, muted).also { it.setPadding(0, dp(7), 0, dp(10)) })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val select = smallButton(if (active) "SELECTED" else "SELECT") { prefs.edit().putInt("active_container", i).apply(); refreshContainers() }
            val settings = smallButton("EDIT") { showEditDialog(i, item) }
            val delete = smallButton("DELETE") { confirmDelete(i, name) }
            actions.addView(select, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
            actions.addView(settings, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
            actions.addView(delete, LinearLayout.LayoutParams(0, dp(42), 1f))
            box.addView(actions)
            list.addView(box, marginParams(bottom = 9))
        }
    }

    private fun showCreateDialog() {
        val name = EditText(this).apply { hint = "Example: My Windows 7"; setSingleLine(true) }
        val resolution = Spinner(this).apply { adapter = spinnerAdapter(listOf("640x480", "800x600", "1024x768", "1280x720")) }
        val depth = Spinner(this).apply { adapter = spinnerAdapter(listOf("16-bit", "32-bit")) }
        val form = dialogForm().apply {
            addView(label("Container name", 13f, white)); addView(name)
            addView(label("Screen resolution", 13f, white).also { it.setPadding(0, dp(12), 0, 0) }); addView(resolution)
            addView(label("Color depth", 13f, white).also { it.setPadding(0, dp(12), 0, 0) }); addView(depth)
        }
        AlertDialog.Builder(this).setTitle("Create container profile").setView(form)
            .setNegativeButton("CANCEL", null).setPositiveButton("CREATE") { _, _ ->
                val cleanName = name.text.toString().trim().ifBlank { "Container ${readContainers().length() + 1}" }
                val arr = readContainers()
                arr.put(JSONObject().put("name", cleanName).put("resolution", resolution.selectedItem.toString()).put("depth", depth.selectedItem.toString()))
                saveContainers(arr)
                prefs.edit().putInt("active_container", arr.length() - 1).apply()
                refreshContainers()
            }.show()
    }

    private fun showEditDialog(index: Int, item: JSONObject) {
        val resolution = Spinner(this).apply {
            adapter = spinnerAdapter(listOf("640x480", "800x600", "1024x768", "1280x720"))
            setSelection(listOf("640x480", "800x600", "1024x768", "1280x720").indexOf(item.optString("resolution")).coerceAtLeast(0))
        }
        val depth = Spinner(this).apply { adapter = spinnerAdapter(listOf("16-bit", "32-bit")); setSelection(if (item.optString("depth") == "32-bit") 1 else 0) }
        val form = dialogForm().apply {
            addView(label("Screen resolution", 13f, white)); addView(resolution)
            addView(label("Color depth", 13f, white).also { it.setPadding(0, dp(12), 0, 0) }); addView(depth)
        }
        AlertDialog.Builder(this).setTitle("Edit ${item.optString("name")}").setView(form)
            .setNegativeButton("CANCEL", null).setPositiveButton("SAVE") { _, _ ->
                item.put("resolution", resolution.selectedItem.toString()).put("depth", depth.selectedItem.toString())
                val arr = readContainers(); arr.put(index, item); saveContainers(arr); refreshContainers()
            }.show()
    }

    private fun confirmDelete(index: Int, name: String) {
        AlertDialog.Builder(this).setTitle("Delete container?").setMessage("Remove the profile '$name' from this device?")
            .setNegativeButton("CANCEL", null).setPositiveButton("DELETE") { _, _ ->
                val arr = readContainers(); val rebuilt = JSONArray()
                for (i in 0 until arr.length()) if (i != index) rebuilt.put(arr.getJSONObject(i))
                saveContainers(rebuilt); prefs.edit().putInt("active_container", 0).apply(); refreshContainers()
            }.show()
    }

    private fun chooseExe() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "application/x-msdownload" }
        try { startActivityForResult(intent, 100) } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }
            startActivityForResult(fallback, 100)
        }
    }

    @Deprecated("Uses document picker callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedExe = data?.data
            selectedExe?.let { uri ->
                runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                prefs.edit().putString("last_exe", uri.toString()).apply()
            }
            buildHome()
        }
    }

    private fun readContainers(): JSONArray = runCatching { JSONArray(prefs.getString("containers", "[]")) }.getOrElse { JSONArray() }
    private fun saveContainers(arr: JSONArray) { prefs.edit().putString("containers", arr.toString()).apply() }
    private fun card() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(14), dp(14), dp(14)); setBackgroundColor(panel) }
    private fun dialogForm() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(4)) }
    private fun sectionTitle(text: String) = label(text, 12f, accent, true).apply { setPadding(0, dp(4), 0, dp(2)) }
    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply { this.text = text; setOnClickListener { action() } }
    private fun smallButton(text: String, action: () -> Unit) = Button(this).apply { this.text = text; textSize = 10f; minHeight = dp(40); setOnClickListener { action() } }
    private fun spinnerAdapter(items: List<String>) = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
    private fun marginParams(top: Int = 0, bottom: Int = 0) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top); bottomMargin = dp(bottom) }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
