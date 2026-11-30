package com.restaurante.domain.model

enum class Category { STARTER, MAIN, DESSERT, DRINK, SPECIAL }

data class Dish(
    val id: String,
    val name: String,
    val description: String,
    val priceInCents: Int,
    val category: Category,
) {
    init {
        require(id.isNotBlank()) { "El identificador es obligatorio" }
        require(name.isNotBlank()) { "El nombre es obligatorio" }
        require(priceInCents >= 0) { "El precio no puede ser negativo" }
    }
}
