package com.example.testeableapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.testeableapp.model.MenuData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RestaurantUITest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()


    // PRUEBA 1: Mensaje de pedido vacío visible al inicio

    @Test
    fun mensajePedidoVacioVisibleAlInicio() {
        composeTestRule
            .onNodeWithTag("emptyOrderMessage")
            .assertExists()
            .assertTextEquals("El pedido está vacío. Añade productos del menú.")
    }


    // PRUEBA 2: Todos los items del menú son visibles

    @Test
    fun todosLosItemsDelMenuSonVisibles() {
        MenuData.items.forEach { item ->
            composeTestRule
                .onNodeWithTag("menuItemName_${item.id}")
                .assertIsDisplayed()
        }
    }


    // PRUEBA 3: El total general se actualiza al agregar un item

    @Test
    fun elTotalSeActualizaAlAgregarItem() {
        val item = MenuData.items.first()

        // Añadimos el item desde el menú
        composeTestRule
            .onNodeWithTag("addButton_${item.id}")
            .performClick()

        // Hacemos scroll hasta el total y verificamos
        val expectedTotal = "%.2f €".format(item.price)
        composeTestRule
            .onNodeWithTag("totalValue")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals(expectedTotal)
    }


// PRUEBA UI ADICIONAL 1:
// El título de la app es visible al iniciar

    @Test
    fun tituloDeLaAppEsVisibleAlInicio() {
        composeTestRule
            .onNodeWithTag("appTitle")
            .assertExists()
            .assertTextEquals("Restaurante El Sabor")
    }


// PRUEBA UI ADICIONAL 2:
// El botón Realizar Pedido aparece al agregar un item

    @Test
    fun botonRealizarPedidoApareceAlAgregarItem() {
        // Al inicio no debe existir
        composeTestRule
            .onNodeWithTag("placeOrderButton")
            .assertDoesNotExist()

        // Agregamos un item
        val item = MenuData.items.first()
        composeTestRule
            .onNodeWithTag("addButton_${item.id}")
            .performClick()

        // Ahora el botón debe aparecer
        composeTestRule
            .onNodeWithTag("placeOrderButton")
            .performScrollTo()
            .assertIsDisplayed()
    }
}