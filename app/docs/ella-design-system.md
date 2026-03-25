# Zoe Design System v2.1

**English Speaking Companion**
v2.1 — March 2026

Three fonts. Four color families + neutral + semantic. Layered cutout cards with 12px radius. Built for voice-first learning on budget Android devices for 5th–12th graders in Indian government schools.

---

## Design DNA

**Palette origin:** Zoe's existing splash screen — orange, blue, yellow, coral-red — desaturated ~20% to a "chalked" tone. Colors feel present and warm without vibrating. Think chalk pastels on a board, not neon markers.

**Atmosphere:** "Dusk Comic" warmth — tinted surfaces, subtle CSS textures, Caveat handwriting for Zoe's personality voice. The app should feel like a well-loved notebook, not a sterile ed-tech interface.

**Card philosophy:** Layered cutout — cards use colored bottom-edge accents (varying weight by hierarchy) instead of full borders or heavy stamp shadows. Ink (#1A1A2E) reserved exclusively for primary CTA button and mascot avatar ring.

**Tone philosophy:** Muted/chalked colors (~20% less saturation than typical ed-tech) that feel pleasant on extended use. No neon, no vibrating contrasts.

**Platform scope:** These tokens serve both the mobile app (Android-first, React Native) and the web landing page. The system is platform-agnostic. See section 14 for landing-page-specific notes.

---

## 1. Color Tokens

Four functional color families + neutral + three semantic families. Each has five named stops using semantic names for easy token adoption.

**Stop naming convention:**

| Semantic name | Role | Typical usage |
|---|---|---|
| **lightest** | Very light fill | Screen backgrounds, hover states |
| **light** | Light fill | Chip backgrounds, subtle accents, bubble fills |
| **main** | Primary | Card fills, buttons, badges, icons |
| **dark** | Deep | Bottom accents, pressed states, borders |
| **deepest** | Darkest | Text on light fills, dark mode fills |
| **on-main** | Text on main | Legible text color when placed on the main stop |

### Blaze (Orange) — CTAs, speaking, mic, user chat bubbles

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `blaze-lightest` | `#FEF0E8` | Light fills, hover states |
| light | `blaze-light` | `#F5D0B8` | Chip backgrounds, subtle accents |
| main | `blaze-main` | `#D9753E` | Primary CTA, mic button, user bubbles |
| dark | `blaze-dark` | `#A85A20` | Bottom accents, pressed states |
| deepest | `blaze-deepest` | `#6E3A14` | Text on blaze-lightest/light backgrounds |
| on-main | `blaze-on-main` | `#FFFFFF` | Text on blaze-main |

### Royal (Blue) — Academics path, conversation context, trust

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `royal-lightest` | `#EAECF8` | Conversation background tint |
| light | `royal-light` | `#D8DCF0` | Zoe chat bubble fills, chapter list bg |
| main | `royal-main` | `#4A58A0` | Academics path card, badges, links |
| dark | `royal-dark` | `#2E3870` | Bottom accents on royal cards |
| deepest | `royal-deepest` | `#1A2048` | Dark mode base, text on royal-lightest |
| on-main | `royal-on-main` | `#FFFFFF` | Text on royal-main |

Note: Royal has an extra "light" variant (`#D8DCF0`) used for chat bubble fills and the academics chapter-list background. In code, reference this as `royal-light`. The `#B8BEE0` value is available as `royal-mid` for borders and dividers within royal contexts.

### Sun (Yellow) — Rewards, progress, streaks, free flow path

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `sun-lightest` | `#FDF6E0` | Highlight backgrounds, summary screen |
| light | `sun-light` | `#F5E098` | Mascot avatar bg, secondary badges |
| main | `sun-main` | `#E8B830` | Free flow card, progress fills, reward CTAs |
| dark | `sun-dark` | `#B89020` | Bottom accents on sun cards |
| deepest | `sun-deepest` | `#705818` | Text on sun-lightest/light backgrounds |
| on-main | `sun-on-main` | `#2A2520` | Text on sun-main (dark text, not white) |

### Coral (Red) — Interests path, energy, celebration

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `coral-lightest` | `#F8E8E5` | Light fills |
| light | `coral-light` | `#E8B8B0` | Chip backgrounds |
| main | `coral-main` | `#C85858` | Interests path card, "Band Karo" |
| dark | `coral-dark` | `#983838` | Bottom accents on coral cards |
| deepest | `coral-deepest` | `#602020` | Text on coral-lightest, dark mode fills |
| on-main | `coral-on-main` | `#FFFFFF` | Text on coral-main |

### Neutral — Backgrounds, borders, body text

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| bg | `neutral-bg` | `#FBF7F2` | Home screen background (warm cream) |
| surface | `neutral-surface` | `#F2EDE6` | Card surfaces when needed, dividers |
| border | `neutral-border` | `#E0DAD0` | Phone frame, subtle dividers |
| muted | `neutral-muted` | `#B0A090` | Placeholder text, disabled states |
| secondary | `neutral-secondary` | `#706050` | Secondary body text, captions |
| primary | `neutral-primary` | `#2A2520` | Primary body text (NOT pure black) |

### Semantic: Success

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `success-lightest` | `#E8F5E8` | Success backgrounds, toast fills |
| light | `success-light` | `#A0D8A0` | Success borders, progress indicators |
| main | `success-main` | `#3A8A4A` | Checkmarks, level-up icons, completion |
| deep | `success-deep` | `#1A5028` | Success text on light backgrounds |

### Semantic: Error

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `error-lightest` | `#F8E0E0` | Error backgrounds, inline error fills |
| light | `error-light` | `#E0A0A0` | Error borders |
| main | `error-main` | `#B83838` | Error icons, destructive actions |
| deep | `error-deep` | `#702020` | Error text on light backgrounds |

**Error vs Coral:** Error-main (#B83838) is intentionally darker and redder than Coral-main (#C85858). Coral is a brand/content color (interests path). Error is a system state. Never swap them.

### Semantic: Warning

| Stop | Name | Hex | Usage |
|------|------|-----|-------|
| lightest | `warning-lightest` | `#FDF2D8` | Warning backgrounds, moderation alerts |
| light | `warning-light` | `#F0D080` | Warning borders, caution indicators |
| main | `warning-main` | `#C89020` | Warning icons, attention markers |
| deep | `warning-deep` | `#7A5810` | Warning text on light backgrounds |

**Warning vs Sun:** Warning-main (#C89020) is darker and less golden than Sun-main (#E8B830). Sun is a brand color (rewards, free flow). Warning is for content moderation, time limits, and similar.

### Special Tokens

| Name | Hex | Usage |
|------|-----|-------|
| `ink` | `#1A1A2E` | Primary CTA border/shadow + mascot avatar ring ONLY |
| `bg-home` | `#FBF7F2` | Home screen |
| `bg-conversation` | `#EAECF8` | Chat screen |
| `bg-academics` | `#D8DCF0` | Chapter list |
| `bg-summary` | `#FDF6E0` | Session summary |
| `bg-interests` | `#FEF0E8` | Topic selection |

---

## 2. Typography

Three fonts only.

**Yatra One** — Display/celebration (hero titles, path names, level-up).
**Baloo 2** — Bilingual workhorse (headings, body, buttons, Hindi). Native Devanagari.
**Caveat** — Zoe's handwritten voice (annotations, hints, Hindi whisper-text).

### Type Scale

Base: 16px. Ratio: ~1.33. Minimum: 12px.

| Size / Role | Font / Weight | rem |
|---|---|---|
| 36px Display hero | Yatra One Regular | 2.25 |
| 28px Screen titles | Yatra One Regular | 1.75 |
| 20px Section heads | Baloo 2 ExtraBold 800 | 1.25 |
| 16px Body / buttons | Baloo 2 Bold 700 | 1.00 |
| 14px Captions / meta | Baloo 2 Medium 500 | 0.88 |
| 12px Badges / system | Baloo 2 Bold 700 | 0.75 |
| 20px Zoe annotations | Caveat SemiBold 600 | 1.25 |
| 16px Zoe inline hints | Caveat SemiBold 600 | 1.00 |

### Hindi Text

All Hindi uses Baloo 2. Headings: SemiBold 600, same size or one step smaller. Body: Medium 500 at 16px.

---

## 3. Card Styles — Layered Cutout

Cards use colored fills with a darker bottom-edge accent. No full borders. No drop shadows except on the primary CTA.

### Hierarchy through accent weight

| Card type | Bottom accent | Radius | Notes |
|---|---|---|---|
| **Hero CTA** | 4px solid color-dark | 12px | Only card with Ink CTA button inside |
| **Path cards** | 3px solid color-dark | 12px | One per path |
| **Content cards** | 2px solid color-dark | 12px | Lists and grids |
| **Chat bubbles** | 0px / left-accent on user | 12px | User: 2.5px left blaze-dark |
| **Info cards** | 0px | 8px | Flat fills, no accent |

### Ink Reservation Rule

Ink (#1A1A2E) appears in exactly two places:
1. Primary CTA button — 2.5px border + 2px hard shadow
2. Mascot avatar ring — 2.5px border

Everything else uses color-family values or no stroke.

### Rhythm Fix

1. Vary accent weight by hierarchy (4 > 3 > 2 > 0).
2. Path number circles (top-left) as visual counterweights.
3. Chat: Zoe = no accent, user = left-edge accent.

---

## 4. Backgrounds & Textures

All CSS-generated. Zero image assets. 3–4% opacity.

### Home Screen

```css
background-color: var(--bg-home); /* #FBF7F2 */
background-image:
  radial-gradient(circle, rgba(217,117,62,0.03) 1.5px, transparent 1.5px),
  radial-gradient(circle, rgba(74,88,160,0.025) 1px, transparent 1px),
  radial-gradient(circle, rgba(232,184,48,0.03) 1.5px, transparent 1.5px),
  radial-gradient(circle, rgba(200,88,88,0.02) 1px, transparent 1px);
background-size: 47px 43px, 31px 37px, 53px 41px, 39px 47px;
background-position: 0 0, 14px 18px, 7px 29px, 23px 11px;
```

### Conversation Screen

```css
background-color: var(--bg-conversation); /* #EAECF8 */
background-image: linear-gradient(rgba(74,88,160,0.035) 1px, transparent 1px);
background-size: 100% 30px;
```

### Academics / Chapter List

```css
background-color: var(--bg-academics); /* #D8DCF0 */
background-image: radial-gradient(circle, rgba(74,88,160,0.04) 1px, transparent 1px);
background-size: 20px 20px;
```

### Session Summary

```css
background-color: var(--bg-summary); /* #FDF6E0 */
background-image:
  radial-gradient(circle, rgba(217,117,62,0.04) 1.5px, transparent 1.5px),
  radial-gradient(circle, rgba(200,88,88,0.03) 1px, transparent 1px);
background-size: 29px 31px, 41px 37px;
```

### Interests / Topic Selection

```css
background-color: var(--bg-interests); /* #FEF0E8 */
background-image: repeating-linear-gradient(
  45deg, transparent, transparent 18px,
  rgba(217,117,62,0.03) 18px, rgba(217,117,62,0.03) 19px
);
```

---

## 5. Spacing & Radius

### Spacing

| Size | Usage |
|------|-------|
| 4px  | Icon-to-text, badge internal |
| 8px  | Chip padding, small component internal |
| 12px | Between inline elements |
| 14px | Card internal padding |
| 16px | Page margins on mobile |
| 20px | Screen edge margins |
| 24px | Between major content blocks |
| 32px | Between screen sections |
| 48px | Below status bar |

### Radius — Unified

| Name | Size | Usage |
|------|------|-------|
| `radius-chip` | 6px | Chips on dark card backgrounds |
| `radius-badge` | 8px | Badges, small tags, info cards |
| `radius-button` | 10px | CTA button, text inputs |
| `radius-card` | 12px | **All cards** (hero, path, content, chat bubbles) |
| `radius-full` | 9999px | Avatars, toggles, progress bars, pills |

### Border Widths

| Size | Usage |
|------|-------|
| 0px  | Most cards (fill only) |
| 1.5px | Dashed dividers (Hindi sub-text separator in bubbles) |
| 2px  | Content card bottom accents |
| 2.5px | Ink border on CTA + mascot, user bubble left-accent |
| 3px  | Path card bottom accents |
| 4px  | Hero CTA bottom accent |

---

## 6. Button Styles

### Primary CTA — Stamp button

The one element with ink border and hard shadow.

| Property | Value |
|---|---|
| Height | 48px (padding 10px 24px) |
| Font | Baloo 2 Bold 700, 14px |
| Background | `sun-main` default, `blaze-main` for speaking |
| Text | `ink` on sun, `#FFFFFF` on blaze |
| Border | 2.5px solid `ink` |
| Radius | `radius-button` (10px) |
| Shadow | 2px 2px 0 `ink` |
| Hover | Shadow 3px, translate(-1px, -1px) |
| Active | Shadow 1px, translate(1px, 1px) |

### Secondary button — Soft pill

| Property | Value |
|---|---|
| Height | 40px |
| Background | color-lightest |
| Text | color-deepest |
| Border | none |
| Radius | `radius-button` (10px) |
| Hover | Background → color-light |

### Mic button

| Property | Value |
|---|---|
| Size | 52px circle |
| Background | `blaze-main` |
| Border | 2.5px solid `ink` |
| Shadow | 2px 2px 0 `ink` |
| Icon | 22px mic, white |
| Recording | Pulse between `blaze-main` and `coral-main` |

---

## 7. Component Specs

### Chat Bubbles

**Zoe (left):** bg `royal-light`, no accent, 12px radius. Hindi sub-text below 1.5px dashed divider.

**User (right):** bg `blaze-main`, 2.5px left-accent `blaze-dark`, 12px radius, white text.

### Progress Bar

Track: 5px, full-round, rgba(255,255,255,0.10) on dark / neutral-border on light. Fill: `sun-main`.

### CEFR Badges

| Level | Background | Text |
|---|---|---|
| A1 | `royal-lightest` | `royal-deepest` |
| A2 | `blaze-lightest` | `blaze-deepest` |
| B1 | `sun-lightest` | `sun-deepest` |
| B2 | `coral-lightest` | `coral-deepest` |

### Chips (on dark cards)

Padding 2px 10px, radius-chip (6px), bg rgba(255,255,255,0.12), no border.

### Path Number Circles

34px, bg rgba(255,255,255,0.12) on dark / rgba(0,0,0,0.06) on light, Yatra One 14px.

### Text Input

44px height, bg context-surface, no border, radius-button (10px). Focus: subtle shadow ring.

---

## 8. Semantic Usage Guide

| Scenario | Use | NOT |
|---|---|---|
| Stage completed | `success-main` checkmark | `sun-main` |
| Wrong answer | `error-lightest` background | `coral-lightest` |
| Time limit warning | `warning-main` icon | `sun-main` |
| "Band Karo" button | `coral-main` text | `error-main` |
| Interests path card | `coral-main` fill | `error-main` |
| Level-up celebration | `sun-main` + `success-main` | — |
| Content moderation | `warning-lightest` bg + `warning-deep` text | — |
| Network error | `error-lightest` bg + `error-deep` text | `coral` |

Rule: brand colors for **content/navigation**, semantic colors for **system states/feedback**.

---

## 9. Topic Card States

### Far future (locked)
Background transparent, 1.5px dashed `neutral-border`, no accent, 12px radius.

### Available (unlocked)
Background `neutral-bg`, no border, 2px bottom `neutral-border`, 12px radius.

### Suggested next
Background `sun-lightest`, 2px bottom `sun-dark`, Caveat "try this!" badge in `sun-light`.

### Completed
Background color-main (royal/coral/sun per path), 3px bottom color-dark. `success-main` check circle top-right. Spring animation 400ms.

---

## 10. CSS Custom Properties

```css
/* === BLAZE === */
--blaze-lightest: #FEF0E8;
--blaze-light: #F5D0B8;
--blaze-main: #D9753E;
--blaze-dark: #A85A20;
--blaze-deepest: #6E3A14;
--blaze-on-main: #FFFFFF;

/* === ROYAL === */
--royal-lightest: #EAECF8;
--royal-light: #D8DCF0;
--royal-mid: #B8BEE0;
--royal-main: #4A58A0;
--royal-dark: #2E3870;
--royal-deepest: #1A2048;
--royal-on-main: #FFFFFF;

/* === SUN === */
--sun-lightest: #FDF6E0;
--sun-light: #F5E098;
--sun-main: #E8B830;
--sun-dark: #B89020;
--sun-deepest: #705818;
--sun-on-main: #2A2520;

/* === CORAL === */
--coral-lightest: #F8E8E5;
--coral-light: #E8B8B0;
--coral-main: #C85858;
--coral-dark: #983838;
--coral-deepest: #602020;
--coral-on-main: #FFFFFF;

/* === NEUTRAL === */
--neutral-bg: #FBF7F2;
--neutral-surface: #F2EDE6;
--neutral-border: #E0DAD0;
--neutral-muted: #B0A090;
--neutral-secondary: #706050;
--neutral-primary: #2A2520;

/* === SUCCESS === */
--success-lightest: #E8F5E8;
--success-light: #A0D8A0;
--success-main: #3A8A4A;
--success-deep: #1A5028;

/* === ERROR === */
--error-lightest: #F8E0E0;
--error-light: #E0A0A0;
--error-main: #B83838;
--error-deep: #702020;

/* === WARNING === */
--warning-lightest: #FDF2D8;
--warning-light: #F0D080;
--warning-main: #C89020;
--warning-deep: #7A5810;

/* === SPECIAL === */
--ink: #1A1A2E;
--bg-home: #FBF7F2;
--bg-conversation: #EAECF8;
--bg-academics: #D8DCF0;
--bg-summary: #FDF6E0;
--bg-interests: #FEF0E8;

/* === LAYOUT === */
--radius-chip: 6px;
--radius-badge: 8px;
--radius-button: 10px;
--radius-card: 12px;
--radius-full: 9999px;

--accent-hero: 4px solid;
--accent-path: 3px solid;
--accent-content: 2px solid;

--shadow-stamp: 2px 2px 0 var(--ink);
--shadow-stamp-hover: 3px 3px 0 var(--ink);
--shadow-stamp-active: 1px 1px 0 var(--ink);
```

---

## 11. Changelog

### v2.1 from v2.0

| Aspect | v2.0 | v2.1 |
|---|---|---|
| Saturation | Vivid (splash values) | Muted/chalked (~20% less) |
| Token names | Numeric (100, 200, 500…) | Semantic (lightest, light, main, dark, deepest) |
| Card radius | 12–18px varied | 12px unified |
| Semantic tokens | Not included | Success, Error, Warning added |
| Semantic usage guide | None | Brand vs system color rules documented |
| Neutral naming | Numeric | Descriptive (bg, surface, border, muted, secondary, primary) |

### v2.0 from v1.0

| Aspect | v1.0 | v2.0+ |
|---|---|---|
| Primary color | Grape purple (#9333EA) | Blaze (#D9753E) |
| Card borders | 2.5–3px #1A1A2E everywhere | Bottom accent only |
| Shadows | Hard stamp on all cards | CTA + mic only |
| Ink usage | Every element | CTA + mascot ring only |
| Backgrounds | Plain cream/white | Tinted with CSS textures |
| Card fills | White with colored borders | Colored fills, zero white |
| Hierarchy | Flat | Graded accents (4 > 3 > 2 > 0) |

---

## 12. Design Principles

1. **Voice-first, mobile-first.** Budget Android, primarily talking.
2. **Bilingual always.** English + Hindi on all key surfaces.
3. **Color carries meaning.** Blue = academics. Orange = action. Yellow = reward. Red = interests. Green = success.
4. **Zoe is the guide.** Mascot + Caveat = intimate, encouraging, playful.
5. **Less is more on borders.** Color and spacing define structure. Ink reserved for the single most important action.
6. **Pleasant over punchy.** Muted tones for extended use. No eye fatigue.
7. **Brand ≠ system.** Coral ≠ Error. Sun ≠ Warning. Keep them separate.

---

## 13. Implementation Notes

### React Native (App)

Map CSS custom properties to a theme object:

```javascript
export const ZoeTheme = {
  blaze: {
    lightest: '#FEF0E8',
    light: '#F5D0B8',
    main: '#D9753E',
    dark: '#A85A20',
    deepest: '#6E3A14',
    onMain: '#FFFFFF',
  },
  royal: { /* ... */ },
  // etc.
};
```

Access as `ZoeTheme.blaze.main`, `ZoeTheme.success.main`, etc.

### Tailwind (Landing Page)

Extend the Tailwind config:

```javascript
colors: {
  blaze: {
    lightest: '#FEF0E8',
    light: '#F5D0B8',
    DEFAULT: '#D9753E',
    dark: '#A85A20',
    deepest: '#6E3A14',
  },
  // etc.
}
```

Use as `bg-blaze`, `text-blaze-dark`, `border-blaze-light`, etc.

---

## 14. Landing Page Considerations

The core token system works unchanged for the landing page. A few additions:

**Vivid overrides for hero sections:** The muted/chalked palette is optimized for in-app extended use. For the landing page hero and key marketing sections, consider using the original vivid splash colors at full saturation for maximum first-impression impact:

| Token | App (muted) | Landing hero (vivid) |
|---|---|---|
| blaze-main | #D9753E | #F47830 |
| royal-main | #4A58A0 | #3050C8 |
| sun-main | #E8B830 | #FFCC2E |
| coral-main | #C85858 | #F05050 |

This is a common and effective pattern: vivid marketing, muted product.

**Wider breakpoints:** App is designed for 360px. Landing page needs:

| Breakpoint | Width | Layout |
|---|---|---|
| Mobile | < 640px | Single column, app-like |
| Tablet | 640–1024px | Two column where useful |
| Desktop | 1024–1280px | Full layout, max-width container |
| Wide | > 1280px | Centered, 1280px max |

**Background textures scale up:** The confetti-dot and ruled-line textures work at any viewport width. Increase dot sizes by ~1.5x on desktop for visibility.

**Font loading:** Yatra One, Baloo 2, and Caveat are all Google Fonts. Use `font-display: swap` for performance. Baloo 2 is the heaviest (Devanagari glyphs) — consider subsetting for landing page if Hindi isn't shown there.
