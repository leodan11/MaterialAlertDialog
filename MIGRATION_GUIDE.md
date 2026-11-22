# MaterialAlertDialog Library - Migration Guide v2.0.0

## Overview
This document describes the breaking changes in version 2.0.0 and provides guidance on migrating from v1.x.x.

## Version 2.0.0 Breaking Changes

### 1. Centralized BaseDialog Architecture
All `dist/ ComponentBase` classes now inherit from `core.ComponentBase` instead of directly implementing dialog interfaces. This provides:
- Centralized lifecycle management (show/dismiss/cancel)
- Unified font application via `FontUtils`
- Automatic light/dark theme adaptation
- Consistent button management

**Before (v1.x.x):**
```kotlin
class MyComponentBase(
    context: Context,
    // ... many parameters
) : DialogInterface.OnClickListener { ... }
```

**After (v2.0.0):**
```kotlin
class MyComponentBase(
    context: Context,
    // ... parameters
) : core.ComponentBase<MyComponentBase>(...) { ... }
```

### 2. Triple Font System
Dialogs now support 6 font styles:
- `SYSTEM` - System default font
- `MONTSERRATT` - Montserrat (bundled with library)
- `HELVETICA` - Helvetica (iOS style)
- `ROBOTO` - Roboto (Material Design)
- `SECULAR_ONE` - Secular One (Material 3)
- `CUSTOM_RESOURCE` - Custom Typeface resource

**Usage:**
```kotlin
// Apply font to a button
FontUtils.applyFontTo(button, context, FontStyle.MONTSERRATT)

// Or set font style globally
dialog.setFontStyle(FontStyle.ROBOTO)
```

### 3. Auto Light/Dark Theme Adaptation
Theming now uses Material3 DayNight auto-detection with optional customization via attrs:
- `materialDialogPrimaryColor` - Primary color customization
- `materialDialogBackgroundColor` - Background color customization  
- `materialDialogFontStyle` - Font style customization

**Theme auto-detection:**
- Dialogs automatically adapt between light and dark mode
- `isNightModeActive()` extension property available for checks

### 4. BaseDialog/ComponentBase Consolidation
All dialog components now use the centralized architecture:

**Updated classes (all inherit from `core.ComponentBase`):**
- `AboutComponentBase`
- `CenteredComponentBase`
- `EventsComponentBase`
- `InputComponentBase`
- `IOSComponentBase`
- `LottieComponentBase`
- `ProgressComponentBase`
- `ProgressIOSComponentBase`
- `ProgressVectorComponentBase`
- `SettingsComponentBase`
- `SignInComponentBase`
- `VectorComponentBase`
- `VerificationCodeComponentBase`

### 5. Import Path Changes
Some import paths have been updated. Verify your imports:

**Old imports (v1.x.x):**
```kotlin
import com.github.leodan11.alertdialog.dist.base.*
import com.github.leodan11.alertdialog.core.*
```

**New imports (v2.0.0):**
```kotlin
import com.github.leodan11.alertdialog.core.FontUtils
import com.github.leodan11.alertdialog.core.FontStyle
import com.github.leodan11.alertdialog.core.ComponentBase
import com.github.leodan11.alertdialog.core.BaseDialog
```

### 6. Builder Pattern Changes
Builder classes now inherit from `core.ComponentBase.Builder<D>()` instead of `AlertBuilder()`:

**Before:**
```kotlin
abstract class Builder<D> : AlertBuilder() { ... }
```

**After:**
```kotlin
abstract class Builder<D : MyComponentBase> : core.ComponentBase.Builder<D>() { ... }
```

### 7. Deprecated Methods
Some deprecated methods from v1.x.x have been removed or replaced:

| v1.x.x Method | v2.0.0 Replacement |
|--------------|-------------------|
| `setOnCancelListener` | Use `setOnCancelListener` from BaseDialog (centralized) |
| `setOnDismissListener` | Use `setOnDismissListener` from BaseDialog (centralized) |
| `setOnShowListener` | Use `setOnShowListener` from BaseDialog (centralized) |
| `setTimeout` | Use `setTimeout` from BaseDialog (centralized) |
| Custom font application | Use `FontUtils.applyFontTo()` |

### 8. DialogFragment Classes Intact
The following `DialogFragment` classes remain unchanged (public API):
- `AlertDialogFragment`
- `BottomSheetDialogFragment`
- `FullScreenDialogFrame`

These can still be used directly without migrating to the new ComponentBase architecture.

## Migration Steps

### Step 1: Update ComponentBase Classes
Change all `dist/ ComponentBase` classes to inherit from `core.ComponentBase`:

```kotlin
// Before
abstract class MyComponentBase(
    protected open var mContext: Context,
    // ... params
) : DialogInterface.OnClickListener { ... }

// After
abstract class MyComponentBase(
    protected open var mContext: Context,
    // ... params
) : core.ComponentBase<MyComponentBase>(
    mContext = mContext,
    // ... base parameters
) : DialogAlertInterface { ... }
```

### Step 2: Update Builder Classes
Change Builder to use `core.ComponentBase.Builder<D>()`:

```kotlin
// Before
abstract class Builder<D> : AlertBuilder() { ... }

// After
abstract class Builder<D : MyComponentBase> : core.ComponentBase.Builder<D>() { ... }
```

### Step 3: Apply Fonts Using FontUtils
Replace custom font loading with `FontUtils`:

```kotlin
// Before
val typeface = ResourcesCompat.getFont(context, R.font.montserrat)
button.typeface = typeface

// After
FontUtils.applyFontTo(button, context, FontStyle.MONTSERRATT)
```

### Step 4: Theme Customization
Update theme attrs if customizing:

```xml
<!-- In your theme -->
<style ...>
    <item name="materialDialogPrimaryColor">@color/my_primary</item>
    <item name="materialDialogBackgroundColor">@color/my_background</item>
    <item name="materialDialogFontStyle">montserrat</item>
</style>
```

### Step 5: Test and Verify
Build the project and test all dialogs:
```bash
./gradlew :AlertDialog:compileDebugKotlin
```

## Example Migration

### Before (v1.x.x - Progress Component)

```kotlin
class ProgressComponentBase(
    protected open var mContext: Context,
    protected open var icon: IconAlert?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : DialogAlertInterface {
    // ... manual lifecycle, manual font loading
    
    fun setupView() {
        // Manual font loading
        val tf = ResourcesCompat.getFont(context, R.font.montserrat)
        negativeButton.typeface = tf
    }
}
```

### After (v2.0.0 - Progress Component)

```kotlin
abstract class ProgressComponentBase(
    protected open var mContext: Context,
    protected open var icon: IconAlert?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : core.ComponentBase<ProgressComponentBase>(
    mContext = mContext,
    icon = icon,
    backgroundIconTintColor = null,
    countDownTimer = null,
    title = null,
    message = null,
    span = null,
    details = null,
    maxLength = 0,
    maxLengthDetails = 0,
    mCancelable = mCancelable,
    mIconStore = false,
    mPositiveButton = null,
    mNeutralButton = null,
    mNegativeButton = mNegativeButton
) : DialogAlertInterface {

    // Font is applied automatically via createViewDialogContent
    // Or manually: FontUtils.applyFontTo(button, context, FontStyle.MONTSERRATT)
    
    // Lifecycle is centralized - no manual management needed
}
```

## Backward Compatibility

### What's Still Compatible
- `DialogFragment` classes (AlertDialogFragment, BottomSheetDialogFragment, FullScreenDialogFrame)
- Core utility classes: `FontUtils`, `ValidatorUtils`, `AnimatorUtils`
- Basic dialog creation via `Builder` pattern
- Custom view inflation

### What Changed
- Architecture: Now uses centralized `ComponentBase`/`BaseDialog`
- Font management: Uses `FontUtils` with triple system
- Theming: Auto light/dark with Material3 DayNight
- Lifecycle: Centralized show/dismiss/cancel management

## Need Help?

If you encounter issues during migration:
1. Check the import paths - ensure all `core.*` references are correct
2. Verify `FontStyle` enum values are used correctly
3. Ensure `ComponentBase.Builder()` is used in Builder classes
4. Review the migration guide above for common patterns

For further assistance, please open an issue in the GitHub repository.