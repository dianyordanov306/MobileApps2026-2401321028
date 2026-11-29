package com.mobileapps.calisthenicstracker

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mobileapps.calisthenicstracker.ui.main.MainActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddExerciseFlowTest {

    @Before
    fun resetDatabase() {
        // Започваме от чиста база (със seed данни), за да няма дублирани записи от предишни пускания.
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase("calisthenics_tracker.db")
    }

    @Test
    fun addingExercise_showsItInTheList() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.fabAdd)).perform(click())

            onView(withId(R.id.etName)).perform(typeText("Archer Pull-ups"), closeSoftKeyboard())
            onView(withId(R.id.etTarget)).perform(typeText("6"), closeSoftKeyboard())
            onView(withText(R.string.save)).perform(click())

            onView(withId(R.id.recyclerExercises)).perform(
                RecyclerViewActions.scrollTo<RecyclerView.ViewHolder>(
                    hasDescendant(withText("Archer Pull-ups"))
                )
            )
            onView(withText("Archer Pull-ups")).check(matches(isDisplayed()))
        }
    }

    @Test
    fun savingEmptyForm_showsValidationError() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.fabAdd)).perform(click())
            onView(withText(R.string.save)).perform(click())

            onView(withText(R.string.error_name_empty)).check(matches(isDisplayed()))
        }
    }
}
