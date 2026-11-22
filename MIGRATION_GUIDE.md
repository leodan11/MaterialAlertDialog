# MaterialAlertDialog Library - Migration Guide v2.0.0

## Overview

Version 2.0.0 introduces new **optional** utilities for font management, animations,
validation and theme-aware helpers. The public dialog API from v1.x.x is **unchanged**:
existing builders, dialogs and `DialogFragment` classes keep working exactly as before.

This means the upgrade is low-risk: you can adopt the new utilities gradually.

---

## What is new in v2.0.0

### 1. Core utilities (`com.github.leodan11.alertdialog.core`)

| Utility | Purpose |
|---------|---------|
| `FontUtils` / `FontStyle` | Native typeface loading with a triple font system |
| `AnimatorUtils` / `ViewGroupAnimator` | Native slide, fade, scale and shake animations |
| `ValidatorUtils` | Email, password, phone, URL and alphanumeric validation |
| `BaseDialog` | Optional base class with lifecycle, theme and font helpers |
| `ComponentBase` | Optional base class extending `BaseDialog` with animation helpers |

None of these utilities are required to use the library.

### 2. Triple font system

`FontStyle` offers six values:

- `SYSTEM` - Android default typeface
- `MONTSERRATT` - bundled library default
- `HELVETICA` - bundled iOS-style typeface
- `ROBOTO` - Material Design system typeface
- `SECULAR_ONE` - Material 3 alternative (falls back to system if not bundled)
- `CUSTOM_RESOURCE` - a font resource provided by the caller

Usage:

```kotlin
// Apply a font to any TextView
FontUtils.applyFontTo(textView, context, FontStyle.MONTSERRATT)

// Or use a custom font resource
FontUtils.applyFontTo(textView, context, FontStyle.CUSTOM_RESOURCE, R.font.my_font)

// Resolve a Typeface without applying it
val typeface = FontUtils.getTypeface(context, FontStyle.HELVETICA)
```

### 2.1 Runtime font overrides

All built-in dialogs now inherit the shared `ComponentBase` typography API.
After `create()`, callers can update a visible dialog without recreating it:

```kotlin
dialog.setFontStyle(FontStyle.ROBOTO)
dialog.setCustomFont(R.font.my_font)
dialog.clearFontStyleOverride()
```

`setCustomFont` accepts a `font` resource and safely restores the theme font
when the supplied resource is invalid. `clearFontStyleOverride` also restores
the value from `materialDialogFontStyle`. iOS dialogs retain Helvetica until a
runtime override is explicitly selected.

### 3. Auto light/dark theming

New style attributes are available:

| Attribute | Purpose |
|-----------|---------|
| `materialDialogPrimaryColor` | Primary color used by `BaseDialog`/`ComponentBase` helpers |
| `materialDialogBackgroundColor` | Background color used by `BaseDialog`/`ComponentBase` helpers |
| `materialDialogFontStyle` | Default font style (`SYSTEM`, `MONTSERRATT`, `HELVETICA`, `ROBOTO`, `SECULAR_ONE`, `CUSTOM_RESOURCE`) |

The existing v1.x.x components keep their current resource-based typography and
layouts. The accent attribute is honored by all built-in dialogs for buttons,
input outlines and progress indicators, while background and font attributes
are consumed by the optional `BaseDialog`/`ComponentBase` helpers. New dialogs
can share the same theme configuration.

### 3.1 SettingsAlertDialog refresh

`SettingsAlertDialog` now uses its own library-native layout
(`m_settings_dialog.xml`) and adopts the v2.0.0 core helpers:

- Circular icon badge tinted from `materialDialogPrimaryColor`.
- Title and message use the official `materialDialogFontStyle`.
- The Material dialog surface keeps its native rounded corners and shadows.
- Entrance animation provided by `AnimatorUtils`.
- Default icon changed to the settings shield and the default title is centered.
- The positive button keeps opening the app settings screen; custom button
  listeners are invoked as well.
- New public string `label_text_open_settings` for the positive action.

```kotlin
SettingsAlertDialog.Builder(context)
    .setLaunch(launchSettings)
    .setPositiveButton(R.string.label_text_open_settings) { dialog, _ -> dialog.dismiss() }
    .setNegativeButton(R.string.label_text_cancel) { dialog, _ -> dialog.dismiss() }
    .create()
    .show()
```

Apply the recommended DayNight theme in your app:

```xml
<style name="Theme.MyApp" parent="Theme.Material3.DayNight">
    <item name="materialDialogPrimaryColor">@color/my_primary</item>
    <item name="materialDialogBackgroundColor">@color/my_surface</item>
    <item name="materialDialogFontStyle">MONTSERRATT</item>
</style>
```

The following ready-to-use themes are also provided:

- `Theme.MaterialAlertDialog.DayNight` (recommended)
- `Theme.MaterialAlertDialog.Light`
- `Theme.MaterialAlertDialog.Dark`

They are intentionally namespaced so they do not collide with application
themes that are also called `Theme.MaterialAlertDialog`.

### 4. Theme-aware color helpers

When extending `BaseDialog` / `ComponentBase` you can use:

```kotlin
isNightModeActive()          // true when the device is in dark mode
getColorPrimary()            // materialDialogPrimaryColor, then ?attr/colorPrimary
getColorOnPrimary()          // resolves ?attr/colorOnPrimary
getDialogBackgroundColor()   // materialDialogBackgroundColor, then ?attr/colorSurface
getDialogFontStyle()         // resolves materialDialogFontStyle
applyFontTo(textView)        // applies the theme font style by default
```

### 5. Native animations

```kotlin
AnimatorUtils.fadeIn(view)
AnimatorUtils.slideInFromBottom(view)
AnimatorUtils.scale(view, fromScale = 0.9f)
AnimatorUtils.shake(view)
```

### 6. Validation helpers

```kotlin
ValidatorUtils.isValidEmail("user@example.com")   // true
ValidatorUtils.isValidPassword("secret1")         // true
ValidatorUtils.isValidPhone("+123456789")         // true
ValidatorUtils.isValidUrl("https://example.com")  // true
```

---

## Backward compatibility

### Unchanged public API

- All dialog classes and their `Builder` classes
- `DialogFragment` classes (`AlertDialogFragment`, `BottomSheetDialogFragment`, `FullScreenDialogFrame`)
- Layouts, drawables, styles and legacy attributes

### Legacy style attributes

The v1.x.x attributes remain available for compatibility:

```xml
<attr name="material_dialog_background" />
<attr name="material_dialog_title_text_color" />
<attr name="material_dialog_message_text_color" />
<attr name="material_dialog_details_text_color" />
<attr name="material_dialog_positive_button_text_color" />
<attr name="material_dialog_positive_button_color" />
<attr name="material_dialog_negative_button_text_color" />
<attr name="material_dialog_progress_circular" />
<attr name="material_dialog_color_primary_dark" />
```

New code should prefer the official v2.0.0 attribute names
(`materialDialogPrimaryColor`, `materialDialogBackgroundColor`, `materialDialogFontStyle`).

---

## Migration steps

1. **No mandatory changes.** Update the dependency version and rebuild.
2. **Optional:** adopt `FontUtils`, `AnimatorUtils` and `ValidatorUtils` where helpful.
3. **Optional:** set the new style attributes or use the provided DayNight themes.
4. **Optional:** extend `BaseDialog`/`ComponentBase` for new dialogs that benefit from
   the shared lifecycle, theme and font helpers.

---

## Notes

- All utilities use only Android SDK / AndroidX APIs. No new external dependencies.
- `FontUtils` resolves bundled fonts with `ResourcesCompat`, so it works on all
  supported API levels (minSdk 23).
- `SECULAR_ONE` falls back to the system typeface when no `secular_one` font
  resource is available in the app.
