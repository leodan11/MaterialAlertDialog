# MaterialAlertDialog Library - Migration Guide v2.0.0

## Overview

Version 2.0.0 is a breaking release. It consolidates the dialog creation flow,
removes the legacy `material_dialog_*` style attributes and does not provide
compatibility adapters for v1.x.x.

Update the dependency, migrate the removed theme attributes and rebuild the
application before publishing an upgrade.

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

In 2.0.0, `BaseDialog` and `ComponentBase` share theme and typography
helpers. The primary color is used for buttons, input outlines and progress
indicators. Use `setFontStyle` or `setCustomFont` to override the theme font
for a single dialog, and `clearFontStyleOverride()` to restore it.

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

## Migration steps

1. Update the dependency to `2.0.0`.
2. Remove every `material_dialog_*` item from application themes. Those attributes
   no longer exist in the library.
3. Configure supported theme attributes instead:

   ```xml
   <style name="Theme.MyApp" parent="Theme.Material3.DayNight">
       <item name="materialDialogPrimaryColor">@color/my_primary</item>
       <item name="materialDialogBackgroundColor">@color/my_surface</item>
       <item name="materialDialogFontStyle">MONTSERRATT</item>
   </style>
   ```

4. Rebuild and resolve compilation errors caused by removed v1.x APIs. There are
   intentionally no adapters or deprecated aliases.
5. Validate each dialog on the target device configurations. The builder API is
   centralized internally in `DialogBuilder`; existing supported dialog builders
   continue to use `create()`.

### Removed theme attributes

| Removed in 2.0.0 | Closest replacement |
|------------------|---------------------|
| `material_dialog_background` | `materialDialogBackgroundColor` |
| `material_dialog_positive_button_color` | `materialDialogPrimaryColor` |
| `material_dialog_progress_circular` | `materialDialogPrimaryColor` |
| `material_dialog_color_primary_dark` | None, remove it |
| `material_dialog_title_text_color` | None, remove it |
| `material_dialog_message_text_color` | None, remove it |
| `material_dialog_details_text_color` | None, remove it |
| `material_dialog_positive_button_text_color` | None, remove it |
| `material_dialog_negative_button_text_color` | None, remove it |

### Custom builders

`AlertBuilder` was removed. If your app extended it, extend `DialogBuilder` and
implement the capability interfaces your dialog supports: `IconBuilder`,
`TitleBuilder`, `MessageBuilder`, `PositiveButtonBuilder`, `NegativeButtonBuilder`
and `NeutralButtonBuilder`.

### Behavior changes to check

- Verification code fields measure at least 48 x 56 dp. When the code does not fit,
  the row scrolls horizontally and follows the focused field.
- Long content scrolls inside the dialog while the action buttons stay visible.
- A visible dialog is dismissed when its host activity is destroyed.

## Fluent builder API

Version 2 centralizes the common builder API. Each built-in dialog exposes only
the configuration that its UI supports, while preserving fluent chaining and
the concrete builder return type:

```kotlin
val dialog = MaterialAlertDialogEvents.Builder(context)
    .setTitle("Delete item")
    .setMessage("This action cannot be undone.")
    .setNegativeButton { dialog, _ -> dialog.dismiss() }
    .setPositiveButton { dialog, _ -> dialog.dismiss() }
    .setCancelable(false)
    .create()
```

`setCancelable`, `setGravity`, `setFontStyle`, and `setCustomFont` are
available on every built-in builder. Icon, title, message, and button methods
are available only when the selected dialog renders that element. Dialogs with
specialized actions, such as Input, SignIn, and VerificationCode, retain their
typed positive-button listeners.

## Fonts before and after `create()`

Every built-in builder accepts a font before creating the dialog:

```kotlin
val dialog = MaterialAlertDialogInput.Builder(context)
    .setFontStyle(FontStyle.ROBOTO)
    .create()
```

The created dialog can also change font while visible:

```kotlin
dialog.setCustomFont(R.font.my_font)
dialog.clearFontStyleOverride()
```

## Upgrading from 2.0.0 to 2.1.0

No migration is required. Version 2.1.0 only adds `ServerErrorAlertDialog`,
`ServerErrorPayload` and `AboutAlertDialog.Builder.addLink`. Dependencies are
unchanged.

## Documentation and examples

The repository README intentionally remains concise. Refer to the
[project wiki](https://github.com/leodan11/MaterialAlertDialog/wiki) for
per-dialog examples and integration recipes.

---

## Notes

- All utilities use only Android SDK / AndroidX APIs. No new external dependencies.
- `FontUtils` resolves bundled fonts with `ResourcesCompat`, so it works on all
  supported API levels (minSdk 23).
- `SECULAR_ONE` falls back to the system typeface when no `secular_one` font
  resource is available in the app.
