package com.sowel.misfinanzas

import android.app.Application
import com.sowel.misfinanzas.data.local.entity.CategoryEntity
import com.sowel.misfinanzas.data.local.entity.CategoryType
import com.sowel.misfinanzas.data.local.entity.WorkspaceEntity
import com.sowel.misfinanzas.data.local.entity.WorkspaceType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MisFinanzasApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        seedDefaultDataIfNeeded()
    }

    private fun seedDefaultDataIfNeeded() {
        applicationScope.launch {
            var workspaces = container.workspaceRepository.getAllWorkspaces().first()

            if (workspaces.isEmpty()) {
                container.workspaceRepository.insert(
                    WorkspaceEntity(name = "Personal", type = WorkspaceType.PERSONAL, colorHex = "#6C5CE7", icon = "person", createdAt = System.currentTimeMillis())
                )
                container.workspaceRepository.insert(
                    WorkspaceEntity(name = "Mi Negocio", type = WorkspaceType.NEGOCIO, colorHex = "#00D9A3", icon = "business", createdAt = System.currentTimeMillis())
                )
                workspaces = container.workspaceRepository.getAllWorkspaces().first()
            }

            val personal = workspaces.firstOrNull { it.type == WorkspaceType.PERSONAL }
            val negocio = workspaces.firstOrNull { it.type == WorkspaceType.NEGOCIO }

            if (personal != null && negocio != null) {
                val existingCategories = container.categoryRepository.getAllCategories(personal.id).first()
                if (existingCategories.isEmpty()) {
                    seedDefaultCategories(personal.id, negocio.id)
                }
            }
        }
    }

    private suspend fun seedDefaultCategories(personalId: Long, negocioId: Long) {
        val personalGastos = listOf("Comida", "Transporte", "Entretenimiento", "Salud", "Hogar", "Compras en línea", "Otros")
        val personalIngresos = listOf("Salario", "Freelance", "Otros ingresos")
        val negocioGastos = listOf("Insumos", "Nómina", "Publicidad", "Servicios", "Otros gastos")
        val negocioIngresos = listOf("Ventas", "Otros ingresos")

        personalGastos.forEach {
            container.categoryRepository.insert(CategoryEntity(workspaceId = personalId, name = it, icon = "category", colorHex = "#FF6B6B", type = CategoryType.GASTO))
        }
        personalIngresos.forEach {
            container.categoryRepository.insert(CategoryEntity(workspaceId = personalId, name = it, icon = "category", colorHex = "#00D9A3", type = CategoryType.INGRESO))
        }
        negocioGastos.forEach {
            container.categoryRepository.insert(CategoryEntity(workspaceId = negocioId, name = it, icon = "category", colorHex = "#FF6B6B", type = CategoryType.GASTO))
        }
        negocioIngresos.forEach {
            container.categoryRepository.insert(CategoryEntity(workspaceId = negocioId, name = it, icon = "category", colorHex = "#00D9A3", type = CategoryType.INGRESO))
        }
    }
}