# Changelog

All notable changes to MaterialAlertDialog are documented in this file.

## 2.1.0

### Added

- `Context.showError` and `Fragment.showError` select a dialog for HTTP errors,
  text, JSON or exceptions. Response details are hidden unless explicitly
  enabled. Exceptions use localized messages without exposing traces;
  cancellation is rethrown. An optional retry runs once after dismissal.
- `ServerErrorAlertDialog` and `serverErrorAlertDialog` extensions for `Context`
  and `Fragment`. The app supplies the failed response and handles retries.
- `ServerErrorPayload.from` identifies HTML, JSON, plain text and empty bodies.
  HTML up to 524,288 characters opens in a large, zoomable WebView with a
  compact header and fixed actions. Larger pages or unavailable WebView
  providers fall back to text. Text previews are limited to 16,384 characters.
- HTML renders offline by default. An optional HTTPS `baseUrl` allows same-origin
  CSS and images when the host app has `INTERNET` permission. JavaScript,
  navigation, form submission and local file access are disabled.
  Never show sensitive server data or `YII_DEBUG` traces to end users.
- `AboutAlertDialog.Builder.addLink` accepts HTTPS links with string or resource
  labels. Links open externally or invoke an optional custom action.

## 2.0.0 — Breaking release

### Breaking changes

- Removed the legacy `material_dialog_*` theme attributes and their compatibility paths.
- Removed `AlertBuilder`; shared builder behavior now belongs to `DialogBuilder`.
- No v1.x compatibility adapters or deprecated aliases are provided.

### Changed

- Centralized common builder configuration across every built-in dialog.
- Extracted shared icon, title, message, and standard button setters into
  capability-based fluent APIs; dialogs expose only the setters their UI supports.
- Added builder-level `setFontStyle` and `setCustomFont` support before `create()`.
- Retained runtime font changes through `ComponentBase` after dialog creation.
- Refined responsive Material and iOS dialog layouts across the built-in families.
- `SettingsAlertDialog` uses its own layout, with a tinted icon badge and an entrance animation.

### Added

- Theme attributes `materialDialogPrimaryColor`, `materialDialogBackgroundColor`
  and `materialDialogFontStyle`.
- `AlertDialogFragment.createBuilder` and `setConfiguration` hooks to customize the
  dialog builder globally or per dialog.

### Fixed

- Verification code fields measure at least 48 x 56 dp. Long codes scroll
  horizontally and follow the focused field while typing and deleting.
- Action buttons stay visible with long content, large fonts, compact screens
  or the keyboard open.
- Improved `MaterialAlertDialogEvents` contrast in dark mode.
- `MaterialChromaDialog` no longer exceeds the available screen width.
- Visible dialogs are dismissed when their host activity is destroyed.

### Dependencies

- `androidx.appcompat:appcompat` 1.7.1 -> 1.8.0.
- `androidx.constraintlayout:constraintlayout` 2.2.1 -> 2.2.2 (demo app only).
- Removed `com.github.leodan11.KExtensions:number`.

### Migration

Read [MIGRATION_GUIDE.md](MIGRATION_GUIDE.md) before upgrading from v1.x.
