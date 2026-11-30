package com.restaurante.app.presentation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*
import com.restaurante.app.R
import com.restaurante.app.di.AppContainer
import com.restaurante.domain.model.Category
import java.text.NumberFormat
import java.util.Currency

class MenuActivity : Activity() {
    private val green = Color.rgb(24, 49, 39)
    private val gold = Color.rgb(236, 191, 106)
    private val cream = Color.rgb(249, 245, 235)
    private val presenter = MenuPresenter(AppContainer().getMenu)
    private lateinit var dishes: LinearLayout
    private var section = MenuSection.MENU
    private lateinit var tabs: LinearLayout
    private lateinit var menuScroll: ScrollView
    private val money = NumberFormat.getCurrencyInstance(java.util.Locale.forLanguageTag("es-PE")).apply {
        currency = Currency.getInstance("PEN")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        section = MenuSection.restore(savedInstanceState?.getString("section"))
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(16), dp(24), dp(16))
            setBackgroundColor(cream)
            setOnApplyWindowInsetsListener { view, insets ->
                view.setPadding(dp(24), insets.systemWindowInsetTop + dp(16), dp(24), insets.systemWindowInsetBottom + dp(16))
                insets
            }
        }
        if (intent.hasExtra("table")) {
            root.addView(Button(this).apply {
                text = "‹ Sazón Dorada"
                isAllCaps = false
                setOnClickListener { finish() }
            })
            root.addView(label("Mesa %02d · Demostración".format(intent.getIntExtra("table", 8)), 16f))
        }
        root.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(green)
            setPadding(dp(20), dp(16), dp(20), dp(20))
            addView(label(getString(R.string.app_name), 36f).apply {
                typeface = Typeface.create("serif", Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            addView(label(getString(R.string.menu_title), 17f).apply { setTextColor(gold) })
        })
        if (!intent.hasExtra("table")) {
            root.addView(Button(this).apply {
                setText(R.string.restaurant_services)
                isAllCaps = false
                setTextColor(green)
                backgroundTintList = android.content.res.ColorStateList.valueOf(gold)
                setOnClickListener { startActivity(Intent(this@MenuActivity, MainActivity::class.java)) }
            })
        }
        tabs = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(tabs)
        dishes = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        menuScroll = ScrollView(this).apply { addView(dishes) }
        root.addView(menuScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        render()
    }

    private fun render() {
        tabs.removeAllViews()
        tabs.addView(menuTabs(this, section) {
            section = it
            menuScroll.scrollTo(0, 0)
            render()
        })
        dishes.removeAllViews()
        when (val state = presenter.load(null)) {
            is MenuUiState.Content -> {
                val categories = when (section) {
                    MenuSection.MENU -> listOf(Category.MAIN, Category.SPECIAL, Category.DESSERT)
                    MenuSection.STARTERS -> listOf(Category.STARTER)
                    MenuSection.DRINKS -> listOf(Category.DRINK)
                }
                val visible = state.dishes.filter { it.category in categories }
                if (visible.isEmpty()) dishes.addView(label(getString(R.string.empty_menu), 16f))
                var previous: Category? = null
                visible.forEach { dish ->
                    if (dish.category != previous && section == MenuSection.MENU) {
                        val title = when (dish.category) {
                            Category.SPECIAL -> "Platos especiales"
                            Category.DESSERT -> "Postres"
                            else -> "Principales"
                        }
                        dishes.addView(label(title, 20f).apply {
                            typeface = Typeface.create("serif", Typeface.BOLD)
                        })
                    }
                    previous = dish.category
                    dishes.addView(LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        background = rounded(Color.WHITE)
                        setPadding(dp(16), dp(12), dp(16), dp(12))
                        addView(label(dish.name, 22f).apply {
                            typeface = Typeface.create("serif", Typeface.BOLD)
                        })
                        addView(label(dish.description, 16f))
                        addView(label(money.format(dish.priceInCents / 100.0), 18f).apply {
                            setTypeface(typeface, Typeface.BOLD)
                        })
                    }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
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
        outState.putString("section", section.name)
        super.onSaveInstanceState(outState)
    }

    private fun label(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(green)
        setPadding(0, dp(4), 0, dp(4))
    }
    private fun rounded(fill: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(16).toFloat()
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
