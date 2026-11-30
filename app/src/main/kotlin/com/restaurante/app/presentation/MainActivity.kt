package com.restaurante.app.presentation

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.*

class MainActivity : Activity() {
    private val green = Color.rgb(24, 49, 39)
    private val gold = Color.rgb(236, 191, 106)
    private val cream = Color.rgb(249, 245, 235)
    private val muted = Color.rgb(87, 99, 88)
    private var table = 8
    private lateinit var tableButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        table = savedInstanceState?.getInt("table", 8) ?: 8
        val page = column().apply { setBackgroundColor(cream) }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(cream)
            isFillViewport = true
            addView(page)
            setOnApplyWindowInsetsListener { view, insets ->
                if (Build.VERSION.SDK_INT >= 30) {
                    val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                } else {
                    @Suppress("DEPRECATION")
                    view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                        insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
                }
                insets
            }
        }
        page.addView(column().apply {
            setBackgroundColor(green)
            setPadding(dp(26), dp(30), dp(26), dp(32))
            addView(ImageView(this@MainActivity).apply {
                setImageResource(com.restaurante.app.R.drawable.ic_restaurante)
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(46), dp(46)))
            addView(label(getString(com.restaurante.app.R.string.app_name), 42f, Color.WHITE, true))
            addView(label("Carta digital y pedidos en mesa", 16f, gold))
        })
        page.addView(column().apply {
            setPadding(dp(22), dp(22), dp(22), dp(26))
            addView(label("Tu mesa", 26f, green, true))
            addView(label("Elige tu mesa para consultar la carta y hacer tu pedido.", 15f, muted))
            tableButton = action(tableLabel(), Color.WHITE, green) { chooseTable() }
            addView(tableButton, block(10))
            addView(action("Ver la carta", gold, green) { openOrders("cliente") }, block(8))
            addView(label("Acceso del equipo", 24f, green, true), block(24))
            addView(action("Mesero · Servicio de mesas", Color.WHITE, green) { openOrders("mesero") }, block(6))
            addView(action("Cocinero · Comandas", Color.WHITE, green) { openOrders("cocinero") }, block(8))
        })
        setContentView(scroll)
    }

    private fun chooseTable() {
        AlertDialog.Builder(this).setTitle("Elige tu mesa")
            .setSingleChoiceItems((1..12).map { "Mesa %02d".format(it) }.toTypedArray(), table - 1) { dialog, index ->
                table = index + 1
                tableButton.text = tableLabel()
                dialog.dismiss()
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun tableLabel() = "Mesa %02d · Cambiar mesa".format(table)

    private fun openOrders(role: String) {
        startActivity(Intent(this, OrdersActivity::class.java).putExtra("role", role).putExtra("table", table))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("table", table)
        super.onSaveInstanceState(outState)
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun label(value: String, size: Float, color: Int, headline: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        setPadding(0, dp(4), 0, dp(4))
        if (headline) typeface = Typeface.create("serif", Typeface.BOLD)
    }

    private fun action(value: String, fill: Int, color: Int, click: () -> Unit) = Button(this).apply {
        text = value
        textSize = 16f
        isAllCaps = false
        setTextColor(color)
        minHeight = dp(54)
        background = android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x24203129),
            GradientDrawable().apply {
                setColor(fill)
                cornerRadius = dp(12).toFloat()
            }, null
        )
        setOnClickListener { click() }
    }

    private fun block(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
