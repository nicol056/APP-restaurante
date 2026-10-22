package com.restaurante.app.presentation

import com.restaurante.domain.model.Category
import com.restaurante.domain.model.Dish
import com.restaurante.domain.usecase.GetMenuUseCase

sealed interface MenuUiState {
    data class Content(val dishes: List<Dish>) : MenuUiState
    data object Error : MenuUiState
}

class MenuPresenter(private val getMenu: GetMenuUseCase) {
    fun load(category: Category?): MenuUiState = try {
        MenuUiState.Content(getMenu(category))
    } catch (_: Exception) {
        MenuUiState.Error
    }
}
