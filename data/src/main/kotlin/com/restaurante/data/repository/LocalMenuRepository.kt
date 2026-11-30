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
        Dish("6", "Arroz con pollo", "Arroz al cilantro con pollo y verduras.", 1390, Category.MAIN),
        Dish("7", "Ají de gallina", "Pollo deshilachado en salsa cremosa de ají amarillo, con arroz y patatas.", 1490, Category.MAIN),
        Dish("11", "Lomo saltado", "Lomo de res salteado con cebolla y tomate, acompañado de papas fritas y arroz.", 2490, Category.SPECIAL),
        Dish("12", "Seco de res con frejoles", "Guiso de res al cilantro servido con frejoles y arroz.", 2290, Category.SPECIAL),
        Dish("5", "Tarta de queso", "Tarta casera con frutos rojos.", 550, Category.DESSERT),
        Dish("8", "Chicha morada", "Bebida peruana de maíz morado, piña y canela.", 350, Category.DRINK),
        Dish("9", "Limonada casera", "Limón exprimido, servida fría.", 300, Category.DRINK),
        Dish("10", "Agua mineral", "Botella de 500 ml.", 200, Category.DRINK),
        Dish("13", "Coca-Cola", "Gaseosa de cola, servida fría.", 400, Category.DRINK),
        Dish("14", "Inca Kola", "Gaseosa peruana, servida fría.", 400, Category.DRINK),
    )
}
