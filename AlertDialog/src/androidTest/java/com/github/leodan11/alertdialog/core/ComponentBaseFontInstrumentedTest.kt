package com.github.leodan11.alertdialog.core

import android.content.Context
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.github.leodan11.alertdialog.R
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentBaseFontInstrumentedTest {

    @Test
    fun runtimeFontOverrideUpdatesRegisteredContentAndCanBeCleared() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val component = TestComponent()
        val textView = TextView(context)
        val root = LinearLayout(context).apply { addView(textView) }

        component.attach(context, root)
        component.setFontStyle(FontStyle.ROBOTO)
        assertNotNull(textView.typeface)

        component.setCustomFont(R.font.montserrat_regular)
        assertNotNull(textView.typeface)

        component.clearFontStyleOverride()
        assertNotNull(textView.typeface)
    }

    @Test
    fun bundledFontResourceIsRecognized() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        assertTrue(FontUtils.isFontResource(context, R.font.montserrat_regular))
    }

    private class TestComponent : ComponentBase<TestComponent>() {
        fun attach(context: Context, root: LinearLayout) {
            registerDialogContent(context, root)
        }
    }
}
