package com.example.testeableapp

import com.example.testeableapp.model.MenuData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantViewModelTest {

    private lateinit var viewModel: RestaurantViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = RestaurantViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    // PRUEBA 1: Agregar item al pedido

    @Test
    fun `agregar item incrementa su cantidad a 1`() = runTest {
        val itemId = MenuData.items.first().id

        viewModel.addItem(itemId)
        testDispatcher.scheduler.advanceUntilIdle()

        val quantity = viewModel.quantities.value[itemId]
        assertEquals(1, quantity)
    }


    // PRUEBA 2: Incrementar y decrementar cantidad

    @Test
    fun `incrementar y decrementar cantidad del item`() = runTest {
        val itemId = MenuData.items.first().id

        viewModel.addItem(itemId)          // cantidad = 1
        viewModel.incrementItem(itemId)    // cantidad = 2
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.quantities.value[itemId])

        viewModel.decrementItem(itemId)    // cantidad = 1
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.quantities.value[itemId])
    }


    // PRUEBA 3: Eliminar item al decrementar desde 1

    @Test
    fun `decrementar desde 1 elimina el item del mapa`() = runTest {
        val itemId = MenuData.items.first().id

        viewModel.addItem(itemId)          // cantidad = 1
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.quantities.value.containsKey(itemId))

        viewModel.decrementItem(itemId)    // debe eliminarse
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.quantities.value.containsKey(itemId))
    }


    // PRUEBA 4: Cálculo del total a pagar

    @Test
    fun `el total calculado coincide con precio x cantidad`() = runTest {
        val item = MenuData.items.first()

        viewModel.addItem(item.id)         // 1 unidad
        viewModel.addItem(item.id)         // 2 unidades
        testDispatcher.scheduler.advanceUntilIdle()

        // Calculamos el total esperado manualmente
        val expectedTotal = item.price * 2

        // Leemos el total directamente del flow de quantities
        val quantities = viewModel.quantities.value
        val computedTotal = quantities.entries.sumOf { (id, qty) ->
            (MenuData.items.find { it.id == id }?.price ?: 0.0) * qty
        }

        assertEquals(expectedTotal, computedTotal, 0.001)
    }


// PRUEBA UNITARIA ADICIONAL 1:
// placeOrder no genera confirmación si el pedido está vacío

    @Test
    fun `placeOrder con pedido vacio no genera confirmacion`() = runTest {
        // No agregamos ningún item

        viewModel.placeOrder()
        testDispatcher.scheduler.advanceUntilIdle()

        // La confirmación debe seguir siendo null
        assertNull(viewModel.confirmation.value)
    }


// PRUEBA UNITARIA ADICIONAL 2:
// dismissConfirmation limpia el pedido completamente

    @Test
    fun `dismissConfirmation limpia las cantidades del pedido`() = runTest {
        val itemId = MenuData.items.first().id

        // Agregamos un item y confirmamos el pedido
        viewModel.addItem(itemId)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.placeOrder()
        testDispatcher.scheduler.advanceUntilIdle()

        // Hacemos dismiss
        viewModel.dismissConfirmation()
        testDispatcher.scheduler.advanceUntilIdle()

        // Las cantidades deben estar vacías
        assertTrue(viewModel.quantities.value.isEmpty())
        // La confirmación debe ser null
        assertNull(viewModel.confirmation.value)
    }
}

