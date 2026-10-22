package com.restaurante.domain.usecase

import com.restaurante.domain.model.Category
import com.restaurante.domain.model.Dish
import com.restaurante.domain.repository.MenuRepository

class GetMenuUseCase(private val repository: MenuRepository) {
    operator fun invoke(category: Category? = null): List<Dish> =
        repository.getMenu().filter { category == null || it.category == category }
}
