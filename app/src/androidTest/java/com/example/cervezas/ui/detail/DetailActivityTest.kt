package com.example.cervezas.ui.detail

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cervezas.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de Interfaz de Usuario (UI Test) para [DetailActivity].
 * Verifica el lanzamiento de la pantalla de detalle enviándole un ID válido a través del Intent.
 */
@RunWith(AndroidJUnit4::class)
class DetailActivityTest {

    private val intent: Intent = Intent(
        ApplicationProvider.getApplicationContext(),
        DetailActivity::class.java
    ).apply {
        putExtra(DetailViewModel.ITEM_ID, 1)
    }

    @get:Rule
    val activityRule = ActivityScenarioRule<DetailActivity>(intent)

    @Test
    fun detailActivity_launchesAndDisplaysDetailLayout() {
        onView(withId(R.id.main)).check(matches(isDisplayed()))
    }
}
