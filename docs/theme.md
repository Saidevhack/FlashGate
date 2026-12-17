# FlashGate — UI Design System & Theme Tokens

> **Source of Truth:** All frontend components must strictly use only the approved color tokens, typography, and flat hairline-border rules defined below.

## 1. Color Palette (Light-First High-Contrast System)

### Backgrounds & Surfaces
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `--bg-canvas` | `#F8FAFC` | Main page background |
| `--bg-surface` | `#FFFFFF` | Flat cards, seat-map container, checkout summary panel |
| `--bg-subtle` | `#F1F5F9` | Table headers, disabled inputs, stage banner, hover rows |
| `--bg-inverse` | `#0F172A` | Top navigation bar & primary dark CTA buttons |

### Borders & Dividers
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `--border-default` | `#E2E8F0` | Standard `1px solid` card, input, and section borders |
| `--border-strong` | `#CBD5E1` | Hover state borders and active dividers |
| `--border-focus` | `#0284C7` | Keyboard focus rings (`2px` outline) and selected card outlines |

### Text Hierarchy
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `--text-primary` | `#0F172A` | Headings, event titles, prices, active queue numbers |
| `--text-secondary` | `#475569` | Venue details, timestamps, seat tier labels |
| `--text-muted` | `#64748B` | Helper hints, row labels, secondary metadata |
| `--text-inverse` | `#FFFFFF` | Text on `#0F172A` navbar, primary buttons, and active seats |

### Brand & Urgency
| Token | Hex | Usage |
| :--- | :--- | :--- |
| `--brand-primary` | `#0284C7` | Links, active step indicators, primary interactive highlights |
| `--brand-primary-hover` | `#0369A1` | Hover state for primary interactive elements |
| `--brand-flash` | `#D97706` | Flash-sale badges, active hold countdown timer, urgency cues |
| `--brand-flash-bg` | `#FEF3C7` | Subtle pill background for active hold timer banner |

### Seat-Map & Booking Semantic States
| State | Fill | Border | Text | Meaning |
| :--- | :--- | :--- | :--- | :--- |
| **Available** | `#ECFDF5` | `#10B981` | `#065F46` | Open seat (`AVAILABLE` in Redis) |
| **Selected (By You)** | `#0284C7` | `#0369A1` | `#FFFFFF` | Currently clicked or held by active user |
| **Held (Other Shopper)** | `#FEF3C7` | `#F59E0B` | `#92400E` | Temporarily locked (`HELD:*` in Redis) |
| **Booked / Sold** | `#E2E8F0` | `#CBD5E1` | `#94A3B8` | Permanently sold (`BOOKED`), non-clickable |
| **Error / Expired** | `#FEF2F2` | `#EF4444` | `#B91C1C` | `409 Conflict`, `410 Gone`, payment failed |

## 2. Typography & Flat Layout Rules
- **Primary UI Font:** `'Plus Jakarta Sans', 'Inter', -apple-system, BlinkMacSystemFont, sans-serif`
- **Monospace Font:** `'JetBrains Mono', ui-monospace, monospace` (with `font-variant-numeric: tabular-nums` on timers, queue ranks, and prices)
- **Card Styling:** `#FFFFFF` background, `1px solid #E2E8F0` border, `8px` (`--radius-md`) radius, `box-shadow: none`.
