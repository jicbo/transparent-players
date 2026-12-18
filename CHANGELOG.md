# Changelog

## 1.0.3
- Replaced the single opacity setting with per-feature transparency toggles and opacity sliders for player models, armor & wearables, and held items.
- Held items are now rendered translucently using the held-items opacity, and hidden entirely when set to 0.

## 1.0.2
- Worn heads (player/mob heads, carved pumpkins) are now hidden while transparency is enabled, revealing the player's own transparent head underneath.

## 1.0.1
- Added a **Force OIT** config toggle (default on) with a descriptive tooltip; toggling it applies Improved Transparency immediately.
- Fixed nether portals, glass and water rendering incorrectly around transparent players by enabling order-independent transparency (OIT).

## 1.0.0
- Initial release.
- Toggle player transparency with **H**: body, armor and elytra become translucent; capes are hidden.
- Configurable opacity via `config/transparent-players.json`.
- Optional Mod Menu config screen (enable toggle + opacity slider).