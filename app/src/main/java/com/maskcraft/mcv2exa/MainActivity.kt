package com.maskcraft.mcv2exa

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var selectedFile: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val background = 0xFF101923.toInt()
        val panel = 0xFF1B2A3A.toInt()
        val accent = 0xFF55A8FF.toInt()
        val white = 0xFFFFFFFF.toInt()
        val muted = 0xFFB7C5D3.toInt()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 42, 24, 24)
            setBackgroundColor(background)
        }

        val brand = TextView(this).apply {
            text = "MCv2 EXA"
            textSize = 30f
            setTextColor(accent)
            gravity = Gravity.CENTER
        }
        page.addView(brand, matchWrap())

        val subtitle = TextView(this).apply {
            text = "WINDOWS COMPATIBILITY PROJECT"
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
        }
        page.addView(subtitle, matchWrap())

        val status = TextView(this).apply {
            text = "BUILD 0.1.0  •  ANDROID"
            textSize = 12f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 24)
        }
        page.addView(status, matchWrap())

        val note = TextView(this).apply {
            text = "Development launcher\nThe Windows compatibility engine is not integrated yet."
            textSize = 15f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(18, 22, 18, 22)
            setBackgroundColor(panel)
        }
        page.addView(note, matchWrap())

        val choose = Button(this).apply {
            text = "SELECT WINDOWS EXE"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, 100)
            }
        }
        val chooseParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 24 }
        page.addView(choose, chooseParams)

        selectedFile = TextView(this).apply {
            text = "No file selected"
            textSize = 13f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 12)
        }
        page.addView(selectedFile, matchWrap())

        val containers = Button(this).apply {
            text = "CONTAINERS"
            isEnabled = false
        }
        page.addView(containers, matchWidthTop())

        val footer = TextView(this).apply {
            text = "MASKCRAFTv2  •  Experimental build"
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }
        page.addView(footer, matchWrap())

        setContentView(page)
    }

    @Deprecated("Uses the classic document picker callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            selectedFile.text = uri?.lastPathSegment ?: "File selected"
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun matchWidthTop() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 8 }
}
