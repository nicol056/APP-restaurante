package com.restaurante.app.presentation

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout

internal enum class MenuSection(val title: String) {
    MENU("Menú"), STARTERS("Entradas"), DRINKS("Bebidas");

    companion object {
        fun restore(name: String?) = entries.firstOrNull { it.name == name } ?: MENU
    }
}

internal fun menuTabs(context: Context, selected: MenuSection, onSelect: (MenuSection) -> Unit) =
    LinearLayout(context).apply {
        MenuSection.entries.forEach { section ->
            addView(Button(context).apply {
                val active = section == selected
                text = section.title
                isAllCaps = false
                isSelected = active
                setTextColor(if (active) Color.rgb(24, 49, 39) else Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(
                    if (active) Color.rgb(236, 191, 106) else Color.rgb(24, 49, 39)
                )
                setOnClickListener { onSelect(section) }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
    }
