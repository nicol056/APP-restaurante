package com.restaurante.app.presentation

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.*
import com.restaurante.app.R
import com.restaurante.app.di.AppContainer
import com.restaurante.domain.model.Category
import java.text.NumberFormat
import java.util.Currency

class MenuActivity : Activity() {
    private val presenter = MenuPresenter(AppContainer().getMenu)
    private lateinit var dishes: LinearLayout
    private var category: Category? = null
    private val money = NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("es-ES")).apply {
        currency = Currency.getInstance("EUR")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = savedInstanceState?.getString("category")?.let { value ->
            Category.entries.firstOrNull { it.name == value }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(16))
            setBackgroundColor(Color.rgb(250, 247, 240))
            setOnApplyWindowInsetsListener { view, insets ->
                view.setPadding(dp(24), insets.systemWindowInsetTop + dp(16), dp(24), insets.systemWindowInsetBottom + dp(16))
                insets
            }
        }
        root.addView(Button(this).apply {
            text = "‹ Volver a Sabor & Brasa"
            isAllCaps = false
            setOnClickListener { finish() }
        })
        root.addView(label("Mesa %02d · Demostración".format(intent.getIntExtra("table", 8)), 16f))
        root.addView(label(getString(R.string.menu_title), 30f))
        root.addView(label(getString(R.string.menu_subtitle), 15f))
        val categories = listOf(null, Category.STARTER, Category.MAIN, Category.DESSERT)
        val filter = Spinner(this).apply {
            adapter = ArrayAdapter(this@MenuActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf(getString(R.string.all_categories), getString(R.string.starters), getString(R.string.mains), getString(R.string.desserts)))
            setSelection(categories.indexOf(category))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    category = categories[position]
                    render()
                }
                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        }
        root.addView(filter)
        dishes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(dishes) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        render()
    }

    private fun render() {
        dishes.removeAllViews()
        when (val state = presenter.load(category)) {
            is MenuUiState.Content -> {
                if (state.dishes.isEmpty()) dishes.addView(label(getString(R.string.empty_menu), 16f))
                state.dishes.forEach { dish ->
                    dishes.addView(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(0, dp(18), 0, dp(18))
                        addView(label(dish.name, 21f))
                        addView(label(dish.description, 16f))
                        addView(label(money.format(dish.priceInCents / 100.0), 18f))
                    })
                }
            }
            MenuUiState.Error -> {
                dishes.addView(label(getString(R.string.menu_error), 16f))
                dishes.addView(Button(this).apply {
                    setText(R.string.retry)
                    setOnClickListener { render() }
                })
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("category", category?.name)
        super.onSaveInstanceState(outState)
    }

    private fun label(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.rgb(35, 65, 49))
        setPadding(0, dp(4), 0, dp(4))
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
