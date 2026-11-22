/**
 * Utility class for basic animations.
 * Hand-drawn animations without third-party libraries like Lottie.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
package com.github.leodan11.alertdialog.core

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.view.View
import android.view.ViewGroup

/**
 * Provides basic slide-in/slide-out animations for dialog views.
 * Uses Android's native animation framework - no external dependencies.
 */
object AnimatorUtils {

    /**
     * Slide a view in from the bottom.
     * 
     * @param view       View to animate
     * @param duration   Animation duration in milliseconds (default: 200ms)
     * @param listener   Optional animator listener
     * @return The started Animator
     */
    fun slideInFromBottom(view: View, duration: Long = 200, listener: ((Animator) -> Unit)? = null): Animator {
        view.visibility = View.VISIBLE
        view.translationY = view.height

        val animator = view.animate()
            .translationY(0f)
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    view.translationY = 0f
                    listener?.invoke(animation)
                }
            })

        animator.start()
        return animator
    }

    /**
     * Slide a view out to the bottom.
     * 
     * @param view       View to animate
     * @param duration   Animation duration in milliseconds (default: 200ms)
     * @param listener   Optional runnable to execute after animation
     * @return The started Animator
     */
    fun slideOutToBottom(view: View, duration: Long = 200, listener: (() -> Unit)? = null): Animator {
        val animator = view.animate()
            .translationY(-view.height)
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.GONE
                listener?.invoke()
            }

        animator.start()
        return animator
    }

    /**
     * Fade in a view.
     * 
     * @param view       View to animate
     * @param duration   Animation duration in milliseconds (default: 200ms)
     * @param listener   Optional animator listener
     * @return The started Animator
     */
    fun fadeIn(view: View, duration: Long = 200, listener: ((Animator) -> Unit)? = null): Animator {
        view.visibility = View.VISIBLE
        view.alpha = 0f

        val animator = view.animate()
            .alpha(1f)
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    view.alpha = 1f
                    listener?.invoke(animation)
                }
            })

        animator.start()
        return animator
    }

    /**
     * Fade out a view.
     * 
     * @param view       View to animate
     * @param duration   Animation duration in milliseconds (default: 200ms)
     * @param listener   Optional runnable to execute after animation
     * @return The started Animator
     */
    fun fadeOut(view: View, duration: Long = 200, listener: (() -> Unit)? = null): Animator {
        val animator = view.animate()
            .alpha(0f)
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.GONE
                listener?.invoke()
            }

        animator.start()
        return animator
    }

    /**
     * Scale a view (grow/shrink effect).
     * 
     * @param view       View to animate
     * @param duration   Animation duration in milliseconds (default: 200ms)
     * @param fromScale  Starting scale (default: 0.8f)
     * @param toScale    Ending scale (default: 1.0f)
     * @param listener   Optional animator listener
     * @return The started Animator
     */
    fun scale(view: View, duration: Long = 200, fromScale: Float = 0.8f, toScale: Float = 1.0f, listener: ((Animator) -> Unit)? = null): Animator {
        view.visibility = View.VISIBLE
        view.scaleX = fromScale
        view.scaleY = fromScale

        val animator = view.animate()
            .scaleX(toScale)
            .scaleY(toScale)
            .setDuration(duration)
            .setListener(object : AnimatorListenerAdapter() {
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
     * Shake animation effect on a view.
     * 
     * @param view       View to animate
     * @param duration   Total duration in milliseconds (default: 500ms)
     * @param shakeCount Number of shake iterations (default: 4)
     * @param listener   Optional animator listener
     * @return The started Animator
     */
    fun shake(view: View, duration: Long = 500, shakeCount: Int = 4, listener: ((Animator) -> Unit)? = null): Animator {
        val shakeAmount = view.width / 5

        val animator = view.animate()
            .translationX(shakeAmount)
            .setDuration(duration / shakeCount)
            .setListener(object : AnimatorListenerAdapter() {
                var count = 0

                override fun onAnimationEnd(animation: Animator) {
                    count++
                    if (count < shakeCount) {
                        // Reverse direction
                        view.animate()
                            .translationX(-shakeAmount)
                            .setDuration(duration / shakeCount)
                            .setListener(object : AnimatorListenerAdapter() {
                                override fun onAnimationEnd(animation: Animator) {
                                    onAnimationEnd(animation)
                                }
                            })
                            .start()
                    } else {
                        // Reset position
                        view.animate()
                            .translationX(0f)
                            .setDuration(duration / shakeCount)
                            .withEndAction {
                                view.translationX = 0f
                                listener?.invoke(animation)
                            }
                            .start()
                    }
                }
            })

        animator.start()
        return animator
    }
}

/**
 * Utility methods for ViewGroup animations (parent containers).
 */
object ViewGroupAnimator {

    /**
     * Apply slide-in animation to all direct children of a ViewGroup.
     * 
     * @param parent       ViewGroup containing children
     * @param duration     Animation duration in milliseconds
     * @param staggerDelay Delay between each child animation in milliseconds
     * @param listener     Optional listener called when all animations complete
     */
    fun slideInChildren(parent: ViewGroup, duration: Long = 200, staggerDelay: Long = 50, listener: (() -> Unit)? = null) {
        val childCount = parent.childCount

        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            delayExecute(staggerDelay * i) {
                AnimatorUtils.slideInFromBottom(child, duration) {
                    if (i == childCount - 1) {
                        listener?.invoke()
                    }
                }
            }
        }
    }

    /**
     * Apply fade-in animation to all direct children of a ViewGroup with stagger.
     * 
     * @param parent       ViewGroup containing children
     * @param duration     Animation duration in milliseconds
     * @param staggerDelay Delay between each child animation in milliseconds
     * @param listener     Optional listener called when all animations complete
     */
    fun fadeInChildren(parent: ViewGroup, duration: Long = 200, staggerDelay: Long = 50, listener: (() -> Unit)? = null) {
        val childCount = parent.childCount

        for (i in 0 until childCount) {
            val child = parent.getChildAt(i)
            delayExecute(staggerDelay * i) {
                AnimatorUtils.fadeIn(child, duration) {
                    if (i == childCount - 1) {
                        listener?.invoke()
                    }
                }
            }
        }
    }

    /**
     * Execute a task after a delay using a simple Handler approach.
     * 
     * @param delayMillis Delay in milliseconds
     * @param task        Task to execute
     */
    private fun delayExecute(delayMillis: Long, task: () -> Unit) {
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            task.invoke()
        }, delayMillis)
    }
}