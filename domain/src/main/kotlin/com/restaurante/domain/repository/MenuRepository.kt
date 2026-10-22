package com.restaurante.domain.repository

import com.restaurante.domain.model.Dish

interface MenuRepository {
    fun getMenu(): List<Dish>
}
