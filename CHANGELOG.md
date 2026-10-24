# Changelog

All notable changes to Hatch are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses semantic versioning.

## [0.4.0] — 2026-10-24

Accessibility, adaptive layout, typography and runtime polish after 0.3.0 — plus a new identity.

### Changed

- **Identity replaced.** The shipped UI is now **SIGNAL**, a carrier board: matte black field, one
  paper-white conductor line whose integrity encodes the state, one grotesque (Archivo) for all
  type, amber for degraded/retrying and a dry red for faults, and a single paper-filled switch.
  Tactile is retired from the app; Tactile, Aurora, Grid, BALANCE and PLATE stay in the source tree
  as archived explorations with their screenshot previews.
- Settings, the host-key and Tailscale dialogs, and the Access WebView chrome share the SIGNAL
  tokens (`SignalKit`) instead of the old shell palette; the Access sign-in chrome is no longer
  mint-on-ink.
- Landscape and wide windows use a two-column board (destination and state left, carrier and switch
  right) instead of the Tactile two-pane.
- Archivo is bundled as the interface face; the unused Barlow Condensed files were dropped before
  release. `docs/screenshots/signal-*.png` replaces the Tactile screenshots in the README; the
  Tactile images remain in the tree as history.
- Muted text now clears 4.5:1 (measured 4.9–6.8:1) on cream, slip, notice and paper surfaces.
- Tactile, dialog, Settings and auth colours now come from one token source; the dialogs no longer
  carry a second paper/ink palette.
- The session clock runs only while live or retrying, and only while the screen is subscribed.
- Startup decrypts only the active SSH credential and the harness URL; the inactive credential loads
  off the main thread when Settings opens.

### Added

- Landscape and 600 dp+ two-pane layout; the portrait poster becomes a scrollable column above
  140% font scale.
- 48 dp touch targets, TalkBack labels/roles/live regions, hardware-keyboard focus, and Reduce
  Motion support.
- Named Tactile type scale with a 10.5 sp metadata floor.

### Fixed

- Back closes Settings instead of leaving the app; focus moves into the sheet.
- Toggle, stepper, auth-chip and keep-alive controls expose a single labelled target at 48 dp.

## [0.3.0] — 2026-10-22

Security baseline (P0) and Tailscale preflight.

### Added

- Android Keystore AES-GCM storage for the SSH key, passphrase, password, Cloudflare Access JWT,
  and optional harness token URL; migration from the 0.2 plaintext preferences.
- SSH host-key trust-on-first-use pinning with a fingerprint dialog, explicit forget, and fatal
  mismatch handling.
- Tailscale preflight for `.ts.net` and `100.64.0.0/10` hosts: package, VPN, and MagicDNS checks
  with Open Tailscale / Connect anyway / Cancel.
- Threat model, release process, third-party notices, and a signed/minified release build.
- 0.3.0 UI copy for the host-key and Tailscale states.

### Changed

- The auth WebView is HTTPS-only, cancels TLS errors, has no file/content access or JavaScript
  bridge, and clears cookies/storage after capturing the session.
- `FLAG_SECURE` covers Settings and the auth screen.
- Diagnostics copied off-device are redacted.
- Prototype deep-link extras are debug-only; release builds always use the real engine.

### Fixed

- Malformed private keys are treated as fatal configuration errors instead of retrying.
- JSch host-key lookup handles a null host/type without crashing.

## [0.2.2] — 2026-10-17

- Optional authenticated harness token URL, encrypted in 0.3.0.
- Foreground-service notification and keep-alive improvements in 0.2.x.

## [0.2.0] — 2026-10-17

- Persistent foreground-service tunnel, wake lock, battery-optimization prompt, and sticky restart.
- Tactile becomes the only reachable UI direction.

## [0.1.0] — 2026-10-17

- Initial prototype: three Compose directions, SSH-over-WebSocket transport, Cloudflare Access
  login capture, local port forward, retry/backoff, and telemetry.
