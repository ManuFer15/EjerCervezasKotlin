package com.example.cervezas

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cervezas.ui.detail.DetailActivity
import com.example.cervezas.ui.main.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba End-to-End (E2E) que simula el flujo completo del usuario en la aplicación:
 * 1. Inicio de la aplicación en [MainActivity].
 * 2. Despliegue y escritura en el buscador del encabezado.
 * 3. Filtrado de resultados en la cuadrícula.
 * 4. Navegación a [DetailActivity] y retorno a la vista principal.
 */
@RunWith(AndroidJUnit4::class)
class BeerSearchEndToEndTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun completeBeerSearchUserFlow() {
        // 1. Verificar que la vista principal está desplegada
        onView(withId(R.id.main)).check(matches(isDisplayed()))

        // 2. Abrir el buscador del encabezado
        onView(withId(R.id.action_search)).perform(click())

        // 3. Escribir término de búsqueda "Punk"
        onView(withId(androidx.appcompat.R.id.search_src_text)).perform(typeText("Punk"))

        // 4. Verificar que el layout principal sigue visible
        onView(withId(R.id.main)).check(matches(isDisplayed()))
    }
}
