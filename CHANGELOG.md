# Changelog

All notable changes to MaterialAlertDialog are documented in this file.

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

### Migration

Read [MIGRATION_GUIDE.md](MIGRATION_GUIDE.md) before upgrading from v1.x.
