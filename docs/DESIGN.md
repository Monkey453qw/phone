# Design — Tactile Dial

The interface comes from a *Tactile Dial* Stitch concept: a porcelain dialer
with soft, inflated surfaces, monospaced numbers and a single bottom dock. This
document is the source of truth for tokens and layout; the HTML export itself is
not redistributed.

## Principles

1. **One hand, one thumb.** The keypad occupies the lower two-thirds; every
   primary target is at least 48 dp and reachable without shifting grip.
2. **Depth without cost.** Real inset blur is expensive on mid-range panels. We
   fake it with a light highlight border, a shade border and a short shadow —
   ~6 dp of blur, one border gradient, no `RenderEffect`.
3. **Numbers are typography.** Dialled digits are Red Hat Mono at 26 sp /
   1.2 sp tracking so commas and `+` stay unambiguous.
4. **Quiet chrome.** No app bar. A 40 sp wordmark, one status pill and the dock.

## Colour

Material 3 roles, mapped from the concept. Both schemes are hand-tuned; the
values live in `ui/theme/Color.kt`.

| Role | Light | Dark |
| --- | --- | --- |
| background / surface | `#E7E7F3` | `#11131B` |
| onSurface | `#191B23` | `#E1E2ED` |
| primary | `#11131B` | `#F0F0FB` |
| onPrimary | `#FFFFFF` | `#11131B` |
| primaryContainer | `#2E3039` | `#2E3039` |
| secondary | `#434655` | `#C3C6D7` |
| secondaryContainer | `#C3C6D7` | `#32343D` |
| tertiary (accent) | `#943700` | `#FFB596` |
| error | `#BA1A1A` | `#FFB4AB` |
| outline | `#737686` | `#8D90A0` |
| success (extra role) | `#166534` | `#4ADE80` |

`#15803D` from the concept fails 4.5:1 on the porcelain surface, so the
success role is darkened in light mode and lightened in dark mode. The accent
`#BC4800` is used for fills, never for body text.

Depth colours are derived at runtime from surface luminance rather than
hard-coded: light mode uses white at 90 % for highlights and a blue-grey
`#A6ABC2` at 55 % for shade; dark mode uses white at 5.5 % and black at 62 %.

## Type

| Family | Source | Use |
| --- | --- | --- |
| Alata 400 | OFL | wordmark `phone`, screen titles, keypad digits |
| Instrument Sans 400/500/600/700 | OFL | body, labels, buttons |
| Red Hat Mono 400/500 | OFL | dialled number, durations, diagnostics |

Scale: 40/48 display, 32/38 display-medium, 28/34 headline, 22/28 title,
16/22 body, 14/20 label, 12/16 caption, 24/32 mono digits.

Fonts are variable fonts shipped once under `res/font/`, with
`FontVariation.weight` mapping for 400/500/600/700. Total footprint ~600 KB.

## Shape and spacing

- Radii: 8 / 12 / 20 / 28 / 36 dp; circles for keys and pills.
- Screen gutter 20 dp; card padding 16 dp; vertical rhythm 20 dp between
  sections, 8–10 dp inside.
- Keypad: max width 306 dp, three columns, 14 dp gaps, square keys.
- Dock: floating pill, 8 dp side padding, 6 dp gaps, 48 dp targets, 12 dp above
  the navigation bar.

## Layouts

### Keypad (default)

```
phone                                  [Offline]
Keypad · offline dialer

              +91 98765 43210
                 Contact name
        [suggestion][suggestion]

            1        2        3
           ·        ABC      DEF
            4        5        6
           GHI      JKL      MNO
            7        9        9
           PQRS     TUV     WXYZ
            *        0        #
           ·        +         ·

  Jio 5G · Airtel          (call) 64 dp
```

The dock sits below the call row, so the keypad reserves 92 dp of bottom space.

### Settings

Card sections in order: Appearance, Keypad, Permissions, Device, Readiness for
in-call, Diagnostics, About. Every row shows live state; nothing is a toggle
that only pretends to work.

## Motion

- Key press: scale to 0.95 over 100 ms, surface switches from raised to pressed.
- Screen change: 180 ms crossfade; no shared-element transitions.
- Switch thumb: 180 ms ease.
- All motion respects the system animation scale; there are no infinite
  animations.

## Accessibility

- Contrast: body text ≥ 4.5:1, large digits ≥ 3:1, verified for both schemes.
- Touch targets ≥ 48 dp, key semantics include the letter group (`Key 2, ABC`).
- The dialled number is a single line with ellipsis; TalkBack reads the
  formatted number.
- Haptics and tones are user settings, not assumptions.
