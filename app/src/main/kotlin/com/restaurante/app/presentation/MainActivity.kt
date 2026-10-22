package com.restaurante.app.presentation

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.*
import com.restaurante.app.R

/** Bienvenida y navegación; las reglas de la carta permanecen en domain. */
class MainActivity : Activity() {
    private val ink = Color.rgb(39, 33, 29)
    private val muted = Color.rgb(126, 112, 106)
    private val orange = Color.rgb(185, 55, 0)
    private val peach = Color.rgb(255, 220, 206)
    private val soft = Color.rgb(247, 244, 241)
    private var table = 8
    private lateinit var tableLabel: TextView
    private lateinit var tableNumber: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        table = savedInstanceState?.getInt("table", 8) ?: 8
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(255, 242, 235), Color.rgb(250, 247, 245), Color.rgb(250, 247, 245)))
            setOnApplyWindowInsetsListener { view, insets ->
                if (Build.VERSION.SDK_INT >= 30) {
                    val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                } else {
                    @Suppress("DEPRECATION")
                    view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                        insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
                }
                insets
            }
        }
        val page = column().apply {
            setPadding(dp(22), dp(18), dp(22), dp(28))
            isFocusableInTouchMode = true
        }
        scroll.addView(page)
        val logo = column().apply {
            gravity = Gravity.CENTER
            background = shape(Color.WHITE, 44)
            elevation = dp(3).toFloat()
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.ic_restaurante)
                contentDescription = "Sabor y Brasa"
            }, LinearLayout.LayoutParams(dp(30), dp(30)))
            addView(text("Sabor & Brasa", 10f, true))
        }
        page.addView(logo, LinearLayout.LayoutParams(dp(88), dp(88)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(16)
        })
        page.addView(pill("EXPERIENCIA GASTRONÓMICA EN MESA", peach, orange, 10f),
            LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL })
        page.addView(text("Sabor & Brasa", 29f, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(8))
        })
        page.addView(text("Fuego de leña, cortes selectos y servicio en\ntiempo real directo a tu plato.", 14f, color = muted).apply {
            gravity = Gravity.CENTER
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        val welcome = row().apply {
            background = shape(soft, 28)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        welcome.addView(icon("♨", peach, orange))
        welcome.addView(column().apply {
            addView(text("¡Bienvenido a tu mesa! •", 17f, true))
            addView(text("Elige cómo deseas iniciar tu servicio…", 13f, color = muted))
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) })
        page.addView(welcome, block(24))
        val client = card()
        val clientHeader = row()
        clientHeader.addView(icon("♨", peach, orange))
        clientHeader.addView(column().apply {
            addView(pill("PARA COMENSALES", peach, orange, 9f))
            addView(text("Soy Cliente", 19f, true))
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(10) })
        clientHeader.addView(pill("Paso Rápido", soft, muted, 10f))
        client.addView(clientHeader)
        client.addView(text("Pide desde tu móvil, agrega adiciones al grill y paga sin esperas. Sin contraseñas ni registro previo.", 14f, color = muted).apply {
            setPadding(0, dp(16), 0, dp(16))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        val scanner = column().apply {
            background = shape(soft, 26)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        val scannerHeader = row()
        scannerHeader.addView(text("⌗", 27f, true, orange), LinearLayout.LayoutParams(dp(30), -2))
        scannerHeader.addView(text("Escáner Activo de\nSalón", 13f, true), LinearLayout.LayoutParams(0, -2, 1f))
        scannerHeader.addView(pill("NFC /\nÓptico", peach, orange, 10f))
        scanner.addView(scannerHeader)
        val tableRow = row().apply {
            background = shape(Color.WHITE, 24)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            isClickable = true
            isFocusable = true
            contentDescription = "Cambiar mesa de demostración"
            setOnClickListener { chooseTable() }
        }
        tableNumber = text("%02d".format(table), 17f, true, orange).apply {
            gravity = Gravity.CENTER
            background = shape(peach, 20)
        }
        tableRow.addView(tableNumber, LinearLayout.LayoutParams(dp(36), dp(36)))
        tableLabel = text(tableTitle(), 13f, true)
        tableRow.addView(column().apply {
            addView(tableLabel)
            addView(text("Terraza Brasa · 4 Pax", 11f, color = muted))
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(10) })
        tableRow.addView(text("✓", 20f, true, orange))
        scanner.addView(tableRow, block(10))
        client.addView(scanner)
        client.addView(action("Ingresar como Comensal", orange, Color.WHITE) {
            startActivity(Intent(this, MenuActivity::class.java).putExtra("table", table))
        }, block(14))
        page.addView(client, block(20))
        val staff = card()
        val staffHeader = row()
        staffHeader.addView(icon("♨", soft, ink))
        staffHeader.addView(column().apply {
            addView(pill("KDS & PISO DE SALÓN", soft, muted, 9f))
            addView(text("Personal / Cocina", 18f, true))
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(10) })
        staffHeader.addView(text("▣", 20f, true, muted))
        staff.addView(staffHeader)
        staff.addView(text("Control de comandas, comanderas móviles y gestión de tickets calientes. Acceso restringido para el equipo.", 14f, color = muted).apply {
            setPadding(0, dp(16), 0, dp(16))
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        staff.addView(action("Acceso de Personal", soft, ink) {
            AlertDialog.Builder(this).setTitle("Personal / Cocina")
                .setMessage("El acceso del equipo estará disponible cuando conectemos la autenticación y las comandas con el servidor.")
                .setPositiveButton("Entendido", null).show()
        })
        page.addView(staff, block(20))
        page.addView(text("VISTA PREVIA · MESA DE DEMOSTRACIÓN\nToca la mesa para cambiarla. NFC y pagos pendientes de conexión.", 11f, color = muted).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(20), dp(8), 0)
            setLineSpacing(dp(3).toFloat(), 1f)
        })
        setContentView(scroll)
        page.requestFocus()
    }

    private fun chooseTable() {
        AlertDialog.Builder(this).setTitle("Mesa de demostración")
            .setItems((1..12).map { "Mesa %02d".format(it) }.toTypedArray()) { _, position ->
                table = position + 1
                tableLabel.text = tableTitle()
                tableNumber.text = "%02d".format(table)
            }.setNegativeButton("Cancelar", null).show()
    }
    private fun tableTitle() = "Mesa %02d · Demo".format(table)
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("table", table)
        super.onSaveInstanceState(outState)
    }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private fun card() = column().apply {
        background = shape(Color.WHITE, 28)
        elevation = dp(2).toFloat()
        setPadding(dp(20), dp(20), dp(20), dp(18))
    }
    private fun text(value: String, size: Float, bold: Boolean = false, color: Int = ink) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    private fun pill(value: String, fill: Int, color: Int, size: Float) = text(value, size, true, color).apply {
        layoutParams = LinearLayout.LayoutParams(-2, -2)
        background = shape(fill, 16)
        setPadding(dp(8), dp(3), dp(8), dp(3))
    }
    private fun icon(value: String, fill: Int, color: Int) = text(value, 24f, true, color).apply {
        gravity = Gravity.CENTER
        background = shape(fill, 24)
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private fun action(value: String, fill: Int, color: Int, click: () -> Unit) = Button(this).apply {
        text = value
        textSize = 14f
        isAllCaps = false
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(color)
        background = shape(fill, 26)
        minimumHeight = dp(48)
        setPadding(dp(12), dp(8), dp(12), dp(8))
        setOnClickListener { click() }
    }
    private fun shape(fill: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
    }
    private fun block(top: Int) = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(top) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
