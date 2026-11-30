package com.restaurante.app.presentation

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.WindowInsets
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

class OrdersActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private val ink = Color.rgb(24, 49, 39)
    private val gold = Color.rgb(236, 191, 106)
    private val cream = Color.rgb(249, 245, 235)
    private lateinit var checkout: Button
    private val money = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-PE")).apply {
        currency = Currency.getInstance("PEN")
    }
    private val role by lazy { intent.getStringExtra("role") ?: "cliente" }
    private val table by lazy { intent.getIntExtra("table", 8) }
    private val guest by lazy {
        val preferences = getSharedPreferences("restaurante", MODE_PRIVATE)
        preferences.getString("guest", null) ?: UUID.randomUUID().toString().also {
            preferences.edit().putString("guest", it).apply()
        }
    }
    private lateinit var content: LinearLayout
    private lateinit var feedback: TextView
    private lateinit var scroll: ScrollView
    private var token: String? = null
    private var menu = JSONArray()
    private var orders = JSONArray()
    private val cart = linkedMapOf<String, Int>()
    private var requestId: String? = null
    private var busy = false
    private var history = false
    private var section = MenuSection.MENU

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        history = savedInstanceState?.getBoolean("history") ?: false
        section = MenuSection.restore(savedInstanceState?.getString("section"))
        token = savedInstanceState?.getString("token")
        requestId = savedInstanceState?.getString("request")
        savedInstanceState?.getBundle("cart")?.let { saved ->
            saved.keySet().forEach { cart[it] = saved.getInt(it) }
        }
        val root = column().apply { setBackgroundColor(cream) }
        root.setOnApplyWindowInsetsListener { view, insets ->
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
        val header = column().apply {
            setBackgroundColor(ink)
            setPadding(dp(20), dp(8), dp(20), dp(16))
            addView(button("‹ Sazón Dorada") { finish() }.apply {
                setTextColor(gold)
                gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
                backgroundTintList = android.content.res.ColorStateList.valueOf(ink)
            })
            val heading = when (role) {
                "mesero" -> "Servicio de mesas"
                "cocinero" -> "Cocina"
                else -> "Mesa %02d".format(table)
            }
            addView(label(heading, 34f, true).apply {
                setTextColor(Color.WHITE)
                typeface = Typeface.create("serif", Typeface.BOLD)
            })
        }
        root.addView(header)
        feedback = label("", 14f).apply {
            accessibilityLiveRegion = TextView.ACCESSIBILITY_LIVE_REGION_POLITE
            setPadding(dp(20), 0, dp(20), 0)
        }
        root.addView(feedback)
        content = column().apply { setPadding(dp(20), 0, dp(20), dp(24)) }
        scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        checkout = button("Enviar pedido") { submitOrder() }.apply {
            setTextColor(ink)
            backgroundTintList = android.content.res.ColorStateList.valueOf(gold)
        }
        root.addView(checkout, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(20), 0, dp(20), dp(12))
        })
        setContentView(root)
        render()
        if (role == "cliente" || token != null) refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("history", history)
        outState.putString("section", section.name)
        outState.putString("token", token)
        outState.putString("request", requestId)
        outState.putBundle("cart", Bundle().apply { cart.forEach { (id, count) -> putInt(id, count) } })
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun refresh() {
        if (role == "cliente" && !history) {
            runRequest({ request("GET", "/menu").getJSONArray("menu") }) { menu = it }
        } else {
            runRequest({ request("GET", "/pedidos").getJSONArray("orders") }) { orders = it }
        }
    }

    private fun render() {
        val position = scroll.scrollY
        content.removeAllViews()
        checkout.visibility = android.view.View.GONE
        if (role == "cliente") {
            val navigation = LinearLayout(this)
            navigation.addView(button(if (history) "Ver carta" else "Mis pedidos") {
                if (!busy) {
                    history = !history
                    scroll.scrollTo(0, 0)
                    render()
                    refresh()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = dp(8) })
            navigation.addView(button("Actualizar") { refresh() }, LinearLayout.LayoutParams(0, -2, 1f))
            content.addView(navigation)
        } else if (token == null) {
            renderLogin()
            return
        }
        if (role != "cliente") content.addView(button("Actualizar") { refresh() })
        if (role == "cliente" && !history) renderMenu() else renderOrders()
        if (position > 0) scroll.post { scroll.scrollTo(0, position) }
    }

    private fun renderLogin() {
        val key = EditText(this).apply {
            hint = "Clave del personal"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSingleLine = true
        }
        content.addView(key)
        content.addView(button("Iniciar sesión") {
            val credentials = JSONObject().put("role", role).put("key", key.text.toString())
            runRequest({
                val session = request("POST", "/sesion", credentials).getString("token")
                session to request("GET", "/pedidos", authorization = session).getJSONArray("orders")
            }) { (session, initialOrders) ->
                token = session
                orders = initialOrders
            }
        })
    }

    private fun renderMenu() {
        content.addView(menuTabs(this, section) {
            if (!busy) {
                section = it
                scroll.scrollTo(0, 0)
                render()
            }
        })
        var category = ""
        var total = 0
        for (index in 0 until menu.length()) {
            val dish = menu.getJSONObject(index)
            val id = dish.getString("id")
            val name = dish.getString("name")
            val quantity = cart[id] ?: 0
            val cents = dish.getInt("cents")
            total += quantity * cents
            val dishCategory = dish.getString("category")
            val dishSection = when (dishCategory) {
                "Entrantes" -> MenuSection.STARTERS
                "Bebidas" -> MenuSection.DRINKS
                else -> MenuSection.MENU
            }
            if (dishSection != section) continue
            if (category != dishCategory && section == MenuSection.MENU) {
                category = dishCategory
                content.addView(label(category, 21f, true).apply {
                    typeface = Typeface.create("serif", Typeface.BOLD)
                    setPadding(0, dp(10), 0, dp(6))
                })
            }
            content.addView(card().apply {
                addView(label(name, 19f, true))
                addView(label(dish.getString("description"), 15f))
                addView(label(price(cents), 16f, true))
                addView(LinearLayout(this@OrdersActivity).apply {
                    addView(button("−") { changeQuantity(id, quantity - 1) }.apply {
                        contentDescription = "Quitar $name"
                        isEnabled = quantity > 0
                    })
                    addView(label("  $quantity  ", 18f))
                    addView(button("+") { changeQuantity(id, quantity + 1) }.apply {
                        contentDescription = "Añadir $name"
                        isEnabled = quantity < 20
                    })
                })
            })
        }
        if (cart.isNotEmpty() && menu.length() > 0) {
            checkout.text = "Enviar pedido · ${price(total)}"
            checkout.visibility = android.view.View.VISIBLE
        }
    }

    private fun changeQuantity(id: String, quantity: Int) {
        if (busy) return
        if (quantity == 0) cart.remove(id) else cart[id] = quantity
        requestId = null
        render()
    }

    private fun submitOrder() {
        if (busy || cart.isEmpty()) return
        val id = requestId ?: UUID.randomUUID().toString().also { requestId = it }
        val lines = JSONArray()
        cart.forEach { (dish, quantity) -> lines.put(JSONObject().put("id", dish).put("quantity", quantity)) }
        val payload = JSONObject().put("table", table).put("items", lines).put("requestId", id)
        runRequest({ request("POST", "/pedidos", payload).getJSONObject("order") }) { order ->
            cart.clear()
            requestId = null
            history = true
            orders = JSONArray().put(order)
            scroll.scrollTo(0, 0)
            feedback.text = "Pedido #${order.getInt("id")} enviado."
        }
    }

    private fun renderOrders() {
        content.addView(label(if (role == "cliente") "Mis pedidos" else "Comandas", 24f, true))
        if (orders.length() == 0) content.addView(label("Todavía no hay pedidos en esta vista.", 16f))
        for (index in 0 until orders.length()) {
            val order = orders.getJSONObject(index)
            val id = order.getInt("id")
            val status = order.getString("status")
            val items = order.getJSONArray("items")
            content.addView(card().apply {
                addView(label("Mesa %02d  ·  Pedido #%d".format(order.getInt("table"), id), 19f, true))
                addView(label(statusLabel(status), 15f, true))
                for (position in 0 until items.length()) {
                    val line = items.getJSONObject(position)
                    addView(label("${line.getInt("quantity")} × ${line.getString("name")}", 16f))
                }
                addView(label(price(order.getInt("total")), 16f, true))
                val action = when (role to status) {
                    "mesero" to "pendiente" -> "confirmado" to "Confirmar pedido"
                    "mesero" to "listo" -> "servido" to "Marcar como servido"
                    "cocinero" to "confirmado" -> "preparando" to "Empezar preparación"
                    "cocinero" to "preparando" -> "listo" to "Marcar como listo"
                    else -> null
                }
                if (action != null) addView(button(action.second) {
                    runRequest({
                        request("PUT", "/pedidos/$id", JSONObject().put("status", action.first))
                        request("GET", "/pedidos").getJSONArray("orders")
                    }) { orders = it }
                })
            })
        }
    }

    private fun statusLabel(status: String) = when (status) {
        "pendiente" -> "Pendiente de confirmación"
        "confirmado" -> "Confirmado · enviado a cocina"
        "preparando" -> "En preparación"
        "listo" -> "Listo para servir"
        "servido" -> "Servido"
        else -> status
    }

    private fun <T> runRequest(work: () -> T, success: (T) -> Unit) {
        if (busy) return
        busy = true
        feedback.text = "Conectando…"
        executor.execute {
            val result = runCatching(work)
            runOnUiThread {
                if (isDestroyed || isFinishing) return@runOnUiThread
                busy = false
                feedback.text = ""
                result.onSuccess { success(it) }.onFailure { error ->
                    if (error is ApiError && error.status == 401) token = null
                    if (error is ApiError) feedback.text = error.message
                    else feedback.text = "Servidor inaccesible. Comprueba la conexión y vuelve a intentarlo."
                }
                if (result.isSuccess || token == null && role != "cliente" && result.exceptionOrNull() is ApiError) render()
            }
        }
    }

    private class ApiError(val status: Int, message: String) : IOException(message)

    private fun request(
        method: String, path: String, body: JSONObject? = null, authorization: String? = token
    ): JSONObject {
        val host = if (Build.FINGERPRINT.startsWith("generic") || Build.HARDWARE.contains("ranchu")) "10.0.2.2" else "127.0.0.1"
        val connection = URL("http://$host:3000/api$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 5000
            connection.readTimeout = 7000
            if (role == "cliente") connection.setRequestProperty("X-Cliente", guest)
            authorization?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val json = stream?.bufferedReader(Charsets.UTF_8)?.use { JSONObject(it.readText()) } ?: JSONObject()
            if (status !in 200..299) throw ApiError(status, json.optString("error", "Error del servidor."))
            return json
        } finally {
            connection.disconnect()
        }
    }

    private fun price(cents: Int) = money.format(cents / 100.0)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun card() = column().apply {
        background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = dp(20).toFloat() }
        setPadding(dp(16), dp(12), dp(16), dp(12))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
    }
    private fun label(value: String, size: Float, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(ink)
        setPadding(0, dp(4), 0, dp(4))
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun button(value: String, click: () -> Unit) = Button(this).apply {
        text = value
        isAllCaps = false
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(ink)
        setOnClickListener { click() }
    }
}
