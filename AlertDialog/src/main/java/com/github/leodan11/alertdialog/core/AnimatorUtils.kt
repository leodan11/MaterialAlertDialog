package com.github.leodan11.alertdialog.core

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup

/**
 * Provides basic slide, fade, scale and shake animations for dialog views.
 *
 * Hand-drawn animations without third-party libraries like Lottie.
 * Uses only the native Android animation framework.
 *
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
object AnimatorUtils {

    /**
     * Slides a view in from the bottom of its parent.
     *
     * @param view     View to animate.
     * @param duration Animation duration in milliseconds.
     * @param listener Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun slideInFromBottom(
        view: View,
        duration: Long = 200,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        view.visibility = View.VISIBLE
        view.translationY = view.height.toFloat()

        val animator = ObjectAnimator.ofFloat(
            view,
            View.TRANSLATION_Y,
            view.height.toFloat(),
            0f
        )
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.translationY = 0f
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }

    /**
     * Slides a view out towards the bottom of its parent.
     *
     * @param view     View to animate.
     * @param duration Animation duration in milliseconds.
     * @param listener Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun slideOutToBottom(
        view: View,
        duration: Long = 200,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        val animator = ObjectAnimator.ofFloat(
            view,
            View.TRANSLATION_Y,
            0f,
            view.height.toFloat()
        )
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.visibility = View.GONE
                view.translationY = 0f
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }

    /**
     * Fades a view in.
     *
     * @param view     View to animate.
     * @param duration Animation duration in milliseconds.
     * @param listener Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun fadeIn(
        view: View,
        duration: Long = 200,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        view.visibility = View.VISIBLE
        view.alpha = 0f

        val animator = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f)
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.alpha = 1f
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }

    /**
     * Fades a view out.
     *
     * @param view     View to animate.
     * @param duration Animation duration in milliseconds.
     * @param listener Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun fadeOut(
        view: View,
        duration: Long = 200,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        val animator = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f)
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.visibility = View.GONE
                view.alpha = 1f
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }

    /**
     * Scales a view (grow/shrink effect).
     *
     * @param view      View to animate.
     * @param duration  Animation duration in milliseconds.
     * @param fromScale Starting scale (default 0.8f).
     * @param toScale   Ending scale (default 1.0f).
     * @param listener  Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun scale(
        view: View,
        duration: Long = 200,
        fromScale: Float = 0.8f,
        toScale: Float = 1.0f,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        view.visibility = View.VISIBLE
        view.scaleX = fromScale
        view.scaleY = fromScale

        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, fromScale, toScale)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, fromScale, toScale)
        val animator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY)
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.scaleX = toScale
                view.scaleY = toScale
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }

    /**
     * Shakes a view horizontally.
     *
     * @param view       View to animate.
     * @param duration   Total animation duration in milliseconds.
     * @param shakeCount Number of shake iterations (kept for API compatibility).
     * @param listener   Optional listener invoked when the animation ends.
     * @return The started animator.
     */
    fun shake(
        view: View,
        duration: Long = 500,
        @Suppress("UNUSED_PARAMETER") shakeCount: Int = 4,
        listener: ((Animator) -> Unit)? = null
    ): Animator {
        val amount = if (view.width > 0) view.width / 12f else 20f

        val animator = ObjectAnimator.ofFloat(
            view,
            View.TRANSLATION_X,
            0f, -amount, amount, -amount, amount, 0f
        )
        animator.duration = duration
        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                view.translationX = 0f
                listener?.invoke(animation)
            }
        })
        animator.start()
        return animator
    }
}

/**
 * Utility methods for animating all direct children of a [ViewGroup].
 */
object ViewGroupAnimator {

    /**
     * Applies a staggered slide-in animation to every direct child of the parent.
     *
     * @param parent       Parent whose children will be animated.
     * @param duration     Animation duration in milliseconds.
     * @param staggerDelay Delay between each child animation in milliseconds.
     * @param listener     Optional listener invoked when all animations complete.
     */
    fun slideInChildren(
        parent: ViewGroup,
        duration: Long = 200,
        staggerDelay: Long = 50,
        listener: (() -> Unit)? = null
    ) {
        val childCount = parent.childCount
        if (childCount == 0) {
            listener?.invoke()
            return
        }

        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            delayExecute(staggerDelay * i) {
                AnimatorUtils.slideInFromBottom(child, duration) {
                    if (i == childCount - 1) listener?.invoke()
                }
            }
        }
    }

    /**
     * Applies a staggered fade-in animation to every direct child of the parent.
     *
     * @param parent       Parent whose children will be animated.
     * @param duration     Animation duration in milliseconds.
     * @param staggerDelay Delay between each child animation in milliseconds.
     * @param listener     Optional listener invoked when all animations complete.
     */
    fun fadeInChildren(
        parent: ViewGroup,
        duration: Long = 200,
        staggerDelay: Long = 50,
        listener: (() -> Unit)? = null
    ) {
        val childCount = parent.childCount
        if (childCount == 0) {
            listener?.invoke()
            return
        }

        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            delayExecute(staggerDelay * i) {
                AnimatorUtils.fadeIn(child, duration) {
                    if (i == childCount - 1) listener?.invoke()
                }
            }
        }
    }

    /**
     * Executes a task on the main thread after the given delay.
     */
    private fun delayExecute(delayMillis: Long, task: () -> Unit) {
        Handler(Looper.getMainLooper()).postDelayed({ task.invoke() }, delayMillis)
    }
}