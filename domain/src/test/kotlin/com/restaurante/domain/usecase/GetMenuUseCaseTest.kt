package com.restaurante.domain.usecase

import com.restaurante.domain.model.Category
import com.restaurante.domain.model.Dish
import com.restaurante.domain.repository.MenuRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class GetMenuUseCaseTest {
    private val menu = listOf(
        Dish("1", "Ensalada", "", 700, Category.STARTER),
        Dish("2", "Tarta", "", 500, Category.DESSERT),
    )
    private val useCase = GetMenuUseCase(object : MenuRepository {
        override fun getMenu() = menu
    })

    @Test fun `sin filtro devuelve toda la carta`() {
        assertEquals(menu, useCase())
    }
    @Test fun `devuelve solo la categoria solicitada`() {
        assertEquals(listOf(menu[1]), useCase(Category.DESSERT))
    }
    @Test fun `una categoria sin platos devuelve lista vacia`() {
        assertEquals(emptyList<Dish>(), useCase(Category.MAIN))
    }
    @Test(expected = IllegalArgumentException::class)
    fun `rechaza precios negativos`() {
        Dish("3", "Plato", "", -1, Category.MAIN)
    }
}
