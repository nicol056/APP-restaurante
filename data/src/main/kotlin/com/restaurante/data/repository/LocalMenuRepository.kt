package com.restaurante.data.repository

import com.restaurante.domain.model.Category
import com.restaurante.domain.model.Dish
import com.restaurante.domain.repository.MenuRepository

/** Datos de demostración. Sustituir esta implementación al conectar el backend. */
class LocalMenuRepository : MenuRepository {
    override fun getMenu(): List<Dish> = listOf(
        Dish("1", "Ensalada de la casa", "Verduras frescas, tomate y aceite de oliva.", 750, Category.STARTER),
        Dish("2", "Croquetas caseras", "Seis croquetas de jamón con bechamel cremosa.", 900, Category.STARTER),
        Dish("3", "Arroz del chef", "Arroz con verduras de temporada.", 1450, Category.MAIN),
        Dish("4", "Pollo a la plancha", "Con patatas asadas y ensalada.", 1300, Category.MAIN),
        Dish("5", "Tarta de queso", "Tarta casera con frutos rojos.", 550, Category.DESSERT),
    )
}
