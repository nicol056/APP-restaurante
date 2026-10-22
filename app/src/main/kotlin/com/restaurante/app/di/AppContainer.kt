package com.restaurante.app.di

import com.restaurante.data.repository.LocalMenuRepository
import com.restaurante.domain.usecase.GetMenuUseCase

/** Punto de composición: la interfaz recibe sus dependencias desde aquí. */
class AppContainer {
    val getMenu = GetMenuUseCase(LocalMenuRepository())
}
