package com.github.leodan11.alertdialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import com.github.leodan11.alertdialog.core.applyDialogResponsiveWidth
import com.github.leodan11.alertdialog.dist.ProgressVectorComponentBase
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.IconTintAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProgressVectorAlertDialog private constructor(
    mContext: Context,
    icon: IconAlert?,
    tintColor: IconTintAlert?,
    iconVectorDrawable: IconAlert,
    mAnimatedVectorDrawable: Boolean,
    mAnimatedVectorDrawableLoop: Boolean,
    title: TitleAlert?,
    message: MessageAlert<*>?,
    mCancelable: Boolean,
    mGravity: Int?,
    mTimeout: Long?,
    mNegativeButton: ButtonAlertDialog?,
) : ProgressVectorComponentBase(
    mContext = mContext,
    icon = icon,
    tintColor = tintColor,
    iconVectorDrawable = iconVectorDrawable,
    mAnimatedVectorDrawable = mAnimatedVectorDrawable,
    mAnimatedVectorDrawableLoop = mAnimatedVectorDrawableLoop,
    title = title,
    message = message,
    mCancelable = mCancelable,
    mTimeout = mTimeout,
    mNegativeButton = mNegativeButton
) {

    // Init Dialog
    init {
        val builder = MaterialAlertDialogBuilder(mContext)
        val inflater: LayoutInflater = LayoutInflater.from(mContext)
        val dialogView: View = createView(inflater)
        builder.setView(dialogView)
        // Set Cancelable property
        builder.setCancelable(mCancelable)
        // Create and show dialog
        mDialog = builder.create()
        mDialog?.applyDialogResponsiveWidth()
        mDialog?.window?.apply {
            mGravity?.let { setGravity(it) }
        }
    }

    /**
     * Creates a builder for a progress alert dialog that uses the default alert dialog theme.
     * The default alert dialog theme is defined by [android.R.attr.alertDialogTheme] within the parent context's theme.
     * @param context the parent context
     */
    class Builder(context: Context) :
        ProgressVectorComponentBase.Builder<ProgressVectorAlertDialog>(context = context) {

        override fun createDialog(): ProgressVectorAlertDialog {
            return ProgressVectorAlertDialog(
                mContext = context,
                icon = configuration.icon,
                tintColor = tintColor,
                iconVectorDrawable = iconVectorDrawable,
                mAnimatedVectorDrawable = isAnimatedVectorDrawable,
                mAnimatedVectorDrawableLoop = isAnimatedVectorDrawableLoop,
                title = configuration.title,
                message = configuration.message,
                mCancelable = configuration.cancelable,
                mGravity = configuration.gravity,
                mTimeout = onTimeout,
                mNegativeButton = configuration.negativeButton
            )
        }

    }

}