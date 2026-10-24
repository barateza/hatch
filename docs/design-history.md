# Design history

Hatch started as a one-question prototype: *what should a one-button tunnel client look like, and
does a real SSH-over-Cloudflare-Access transport hold up behind it?*

Three Compose directions were rendered from the same state machine:

| Direction | Idea |
|---|---|
| Aurora | Ambient glass; deep ink, slow aurora light, one glass dial, quiet telemetry |
| Grid | Instrument panel; paper white, hairlines, mono numerals, a rotary dial with a live RTT sparkline |
| Tactile | Warm analog hardware; cream paper, editorial serif headline, moulded button, printed receipt |

**Tactile** was selected. The hard requirement was that the main screen fits without scrolling at
411×914 dp, including a shorter 411×853 dp device.

## What changed for Tactile

- Removed `verticalScroll` from the portrait poster; it still fits both 411×914 and 411×853 dp.
- Trimmed the receipt to four lines: Session, Round trip, Data, Quality.
- Removed the separate retries row and the duplicated local URL under the action.
- Resized the control from 252 dp to 226 dp (204 dp on short screens) while keeping the physical
  object feel.
- Tightened the endpoint block to three lines and constrained the headline to two lines.
- Auth and error states replace the receipt rather than stacking below it.
- Reserved bottom clearance so the control is never covered.

Post-0.3.0, the poster was extended rather than replaced: landscape and 600 dp+ windows use a
two-pane layout, and font scales above 140% switch to a scrollable column. The portrait composition
and its fit are unchanged.

## What stayed, what was archived

The cream paper and grain, Instrument Serif headline, moulded control, printed receipt, and palette
stayed. Aurora and Grid remain in the source tree as archived exploration; release builds always
render Tactile and do not expose a variant switcher. The debug-only state extras are also ignored
in release.

## Follow-up

The transport was later exercised end-to-end from a phone, and the prototype was hardened with
Keystore-encrypted credentials, SSH host-key pinning, a foreground service, retry/backoff,
Tailscale preflight, and a debug-only demo engine for screenshots. The remaining work is tracked
in the README's known limitations and the GitHub issue tracker.

## The identity round (post-0.3.0)

Tactile was rejected in review: it read as a decorative skin — cream paper, serif nostalgia, a
moulded control floating in the middle of the page, a printed receipt — and its language (letters,
hatching) described the metaphor instead of the state. The brief that replaced it: three brand-new
identities, quiet, reductive, near-monochrome, typographic, instrument-grade, with no continuity to
the old world.

| Identity | World | Control |
|---|---|---|
| BALANCE | A laboratory instrument face: white enamel, tabular numerals, the local port set as the reading | A recessed key |
| SIGNAL | A carrier board: matte black, one paper-white conductor line whose integrity encodes the state | A paper-filled band |
| PLATE | A technical drawing sheet: margin frame, dimensioned forward, title block | A dimension bar |

**SIGNAL was selected**, then retypeset in Archivo — BALANCE's face — so the board speaks in one
grotesque with no monospace at all. Settings, the host-key and Tailscale dialogs, and the Access
sign-in chrome were retokenised to the same world (`SignalKit`), and landscape and wide windows
split into a two-column board (destination and state left, carrier and switch right).

Archived in the source tree, with their screenshot previews: Tactile, Aurora and Grid
(`ui/variant/`), BALANCE and PLATE (`ui/identity/`).
