# Changelog

## 1.1.0 — 2026-12-30

Android test release.

### Added
- Seven selectable Exotify themes: Porcelain, Sleeve, Obsidian, Cover Flow, Cassette, Lyric Orbit and Prism.
- Theme-specific track transitions and persistent theme selection.
- Optional compact lock-screen card with controls and available synced lyrics, with native media-session controls as fallback.
- Transparent logo assets, revised launch branding and developer credit.

### Changed
- Updated prominent app branding and removed donation/contribution prompts from the main UI.
- Reduced unnecessary progress-triggered player recomposition; visual motion is isolated from the transport state.
- Upstream license and third-party attribution retained in the About/license area.
- Optional bundled audio effects use silence rather than redistributing upstream sound clips.

### Verification and known limitations
- ARM64 debug APK built successfully; checksum verified. Android Studio emulator install, onboarding, silent local-file import/playback and all seven player layouts confirmed.
- Track transitions across a real music queue, lock-screen behavior across Motorola/Samsung devices, and all optional providers are not yet fully verified.
- No custom music server or proprietary integration credentials are included.
