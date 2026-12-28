package com.github.leodan11.alertdialog.dist

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.HorizontalScrollView

/** Keep the active cell visible even when the IME requests a stale caret rectangle. */
internal class CodeScrollView(context: Context, attrs: AttributeSet) : HorizontalScrollView(context, attrs) {
    override fun requestChildRectangleOnScreen(child: View, rectangle: Rect, immediate: Boolean): Boolean {
        val field = child.findFocus() ?: return super.requestChildRectangleOnScreen(child, rectangle, immediate)
        val bounds = Rect()
        field.getDrawingRect(bounds)
        offsetDescendantRectToMyCoords(field, bounds)
        val dx = computeScrollDeltaToGetChildRectOnScreen(bounds)
        if (dx != 0) scrollBy(dx, 0)
        return dx != 0
    }
}
