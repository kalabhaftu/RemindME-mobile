# Material 3 Expressive Design System — RemindME Mobile

## 1. Architecture & Package Layout

```text
com.remindme.app.ui/
  designsystem/
    theme/        # RemindMeTheme, ColorSchemes (Light, Dark, AMOLED, Dynamic, Curated, Custom Accent), Type
    tokens/       # SpacingTokens, SizeTokens (touch targets, icons, borders, swatches), ShapeTokens, AppIcons, LocalizedLabels
    motion/       # MotionTokens, InstantMotionScheme, ANIMATOR_DURATION_SCALE observer, M3 Expressive MotionScheme helpers
    components/   # Expressive buttons, cards, inputs, dialogs, sheets, pull-to-refresh, loaders, status banners
  adaptive/       # WindowAdaptiveInfo helpers, pane/grid column rules, content max widths, foldable posture & hingeGapDp
  navigation/     # Navigation 3 keys, NavEntryOwner ViewModelStore decorator, NavigationSuiteScaffold shell, ListDetailSceneStrategy
  preferences/    # AppearancePreferences model & DataStore repository
  screens/        # Rewritten feature screens + ViewModels
  previews/       # Multi-device, theme, font-scale, and state Compose Previews
```

---

## 2. Color System

### Semantic Roles (Material 3 `ColorScheme`)
All UI surfaces read exclusively from `MaterialTheme.colorScheme` + `LocalRemindMeExtendedColors.current`:
- **Primary / Accent:** `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`
- **Secondary / Tertiary:** `secondary`, `secondaryContainer`, `tertiary`, `tertiaryContainer`
- **Tonal Surfaces:** `background`, `surface`, `surfaceContainerLowest`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`, `surfaceContainerHighest`, `surfaceVariant`
- **Text & Outlines:** `onSurface`, `onSurfaceVariant`, `outline`, `outlineVariant`
- **Semantic Status (Extended Colors):**
  - `success` / `onSuccess` / `successContainer` / `onSuccessContainer` (Task completed, connected, saved)
  - `warning` / `onWarning` / `warningContainer` / `onWarningContainer` (Snoozed, missed reminder, approaching renewal)
  - `error` / `onError` / `errorContainer` / `onErrorContainer` (Standard M3 error roles for destructive & failed states)
  - Category accents mapped to M3 roles (`primary` for People, `tertiary` for Subscriptions, `secondary` for Tasks, `primaryContainer` for Holidays) while ensuring contrast >= 4.5:1 (text) / 3:1 (UI icons & controls).

### Supported Modes & Themes
1. **Theme Mode:** `SYSTEM`, `LIGHT`, `DARK`, `AMOLED` (pure `#000000` background/surfaceContainerLowest with elevated dark charcoal tonal containers `#0E1015`–`#1D212B` for crisp visual hierarchy without flat black-on-black collapse).
2. **Material You Dynamic Color:** `dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+ (`Build.VERSION.SDK_INT >= S`), overlaid with pure black canvas when `AMOLED` is active, and graceful curated fallback on API 24–30.
3. **Curated Color Themes:**
   - *RemindME Cobalt* (Signature vivid cobalt blue + slate indigo + coral tertiary)
   - *Sage Meadow* (Calming botanical green + warm stone + amber tertiary)
   - *Sunset Terracotta* (Warm terracotta + sand + deep teal tertiary)
   - *Violet Dusk* (Expressive iris violet + cool plum + mint tertiary)
   - *Oceanic Teal* (Crisp teal + seafoam + warm coral tertiary)
4. **Custom Accent Color:** 8+ curated seed swatches + custom hue slider/selector generating harmonious M3 Light/Dark/AMOLED tonal palettes cleanly while guaranteeing accessible `onPrimary` / `onPrimaryContainer` contrast via luminance calculation.

---

## 3. Typography System

Using Material 3 Expressive typography scale with `TypographyTokens` and optional emphasized weights on headings/metrics:
- **Display / Hero (`displaySmall`, `headlineLarge`):** Auth brand wordmark, hero birthday countdowns (`headlineLarge` semi-bold/bold, tight tracking).
- **Page & Section Headers (`headlineSmall`, `titleLarge`, `titleMedium`):** Top app bar titles, card section headers, dialog/sheet titles.
- **Body & Lists (`bodyLarge`, `bodyMedium`, `bodySmall`):** Form inputs, list subtitles, notes, instructional text with comfortable line height (`>= 1.4x`).
- **Labels & Tabular Numbers (`labelLarge`, `labelMedium`, `labelSmall`):** Filter chips, badges, navigation labels, tabular numeric counters (`fontFeatureSettings = "tnum"` for countdowns, dates, billing amounts, and clock times).
- Supports dynamic system font scaling (up to 200%+) without fixed-height clipping.

---

## 4. Shape System

Material 3 Expressive rounded hierarchy (`Shapes`):
- `extraSmall = 6.dp` — subtle inline indicators & chips
- `small = 12.dp` — icon containers, compact chips, dropdown menus
- `medium = 16.dp` — form controls (`OutlinedTextField`, date/picker tiles, list cards)
- `large = 24.dp` — section containers, calendar card, upcoming panel
- `extraLarge = 28.dp` — modal bottom sheets, confirmation dialogs
- `full = RoundedCornerShape(50)` — pill buttons, toggle capsules, circular avatars, FABs (when collapsed)

---

## 5. Spacing, Density & Size Tokens

Base 4dp grid (`SpacingTokens`):
- `xxs = 2.dp`, `xs = 4.dp`, `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 20.dp`, `xxl = 24.dp`, `xxxl = 32.dp`
- **Content Density (`STANDARD` vs `COMPACT`):**
  - `STANDARD`: `16.dp` card padding, `12.dp` list spacing, `56.dp` control min-height.
  - `COMPACT`: `12.dp` card padding, `8.dp` list spacing, `48.dp` control min-height (preserving 48dp minimum accessible touch target!).
- **Component Sizes (`SizeTokens`):**
  - `minTouchTarget = 48.dp`
  - `iconSmall = 18.dp`, `iconMedium = 22.dp`, `iconLarge = 24.dp`, `avatarSmall = 40.dp`, `avatarLarge = 80.dp`
  - `maxFormWidth = 600.dp`, `maxContentWidth = 1040.dp`

---

## 6. Motion & Haptics System

Driven by `MotionScheme.expressive()` from `androidx.compose.material3` (`MaterialExpressiveTheme`) and user/system motion preferences:
- **Animation Preference Modes:**
  - `FOLLOW_SYSTEM`: Respects Android `Settings.Global.ANIMATOR_DURATION_SCALE` (automatically disables/reduces when system animator scale == 0f).
  - `EXPRESSIVE`: Full spring physics (`MotionScheme.expressive()`) for spatial morphing, list item placement, sheet expansion, and tab switches.
  - `REDUCED`: Uses fast subtle crossfades (`tween(150ms)`) with zero spatial bounce/overshoot.
  - `OFF` (Nonessential animations disabled): Instant state transitions (`snap()`) for decorative motion while keeping essential functional progress indicators visible.
- **Haptics:** Uses `LocalHapticFeedback` cleanly on primary saves, swipe-to-delete thresholds, task completions, and toggle confirmations, gated by a motion/haptic-safe wrapper.
