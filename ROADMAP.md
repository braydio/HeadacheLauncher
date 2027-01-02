# Headache Launcher — Current product roadmap

Owner-approved direction, 2026-12-29. The following release specifications govern current development; historical roadmap below is retained for context.

| Release | Purpose | State |
|---|---|---|
| [2.3.6 Immersion](docs/releases/2.3.6-immersion.md) | Minimalism and communications | Candidate qualification |
| [2.3.7 Instinct](docs/releases/2.3.7-instinct.md) | Adaptive intelligence | Source candidate; qualification pending |
| [2.3.8 Identity](docs/releases/2.3.8-identity.md) | Portability and personalization | Source candidate; qualification pending |
| [2.3.9 Horizon](docs/releases/2.3.9-horizon.md) | Independent landscape console | Planned |
| [2.4.0 Nexus](docs/releases/2.4.0-nexus.md) | Workstation companion | Planned |

See [design principles](docs/DESIGN_PRINCIPLES.md), [development workflow](docs/DEVELOPMENT_WORKFLOW.md), [changelog](CHANGELOG.md).
P0 = release-critical; P1 = planned refinement; P2 = optional. Source implementation is not device acceptance. Record explicit deferrals and owner acceptance before merging.

---

## Historical roadmap (superseded where inconsistent)

# Headache Launcher — outcome-based product roadmap

**North star:** An expressive, responsive home screen that becomes more intuitive as you use it, without clutter, invasive tracking or loss of control.

The version ranges below are directional, not deadlines or mandatory feature checklists. A milestone is earned by observable product behavior. Features are experiments: keep the ones that serve the outcome and simplify or remove those that do not. Work can overlap across milestones.

## Milestones and exit questions

| Milestone | Desired product state | Evidence of readiness |
|---|---|---|
| 2.2 — Foundation | A recognizable, usable personal daily-driver with a coherent core of search, navigation, widgets and customization. | Owner can use it day to day; core workflows and preferences survive a normal update. |
| 2.3 — Cohesion | Typography, spacing, cards, icons, transitions and illumination speak the same visual language. | Screens and settings feel deliberate across accents, font sizes, widget states, motion preferences and media/silence; animations never obstruct input. |
| 2.4 — Intuition | Frequent jobs become easier to reach; relevant context quietly surfaces the right action and gets out of the way. | Compare representative tasks with a conventional launcher; record taps/time and user preference. Suggestions are opt-in, understandable, dismissible, and never execute unexpectedly. |
| 2.5 — Transferability | A fresh install is useful and personal for someone other than the creator. | Unassisted users can choose a default launcher, find apps, personalize and discover useful controls; optional integrations have useful fallbacks; no personal identifiers or assets are bundled. |
| 2.6 — Dependability | Users trust the launcher as their permanent home screen. | Sustained daily-use testing across representative Android devices, OS versions and navigation modes; no known critical launcher failures; measured responsiveness, battery impact, permission degradation and data-preserving upgrade/rollback. |
| 2.7–2.9 — Public readiness | External users choose to keep it; it has a clear product story and sustainable distribution. | Real tester onboarding, voluntary retention, actionable feedback and evidence of willingness to pay; store policy, current target SDK, privacy disclosures, licensing, app signing and support checked. |
| 3.0 — Public release | A trustworthy, discoverable standalone product. | Prior outcome gates supported by evidence; release package and store listing validated; clear support and maintenance plan; any paid offering complements an excellent free experience. |

## Working principles

- Context over clutter: one quiet contextual slot, no permanent dock of speculative actions.
- Expressiveness over decoration: coherent accent-aware motion, meaningful depth and soft transitions.
- Speed over spectacle: launch latency, clear hit targets, keyboard flow and reduced-motion support take precedence.
- Intelligence over automation: suggestions assist; explicit choices execute. Local learning is inspectable, reversible and never silently activates accessibility services or navigation.
- Privacy by design: prefer on-device processing and opt-in permissions. Do not bundle user destinations, SSH targets, chat links, avatars or app inventories in public source.
- Personalization over complexity: strong defaults; optional controls remain discoverable without UI noise.
- Commercial integrity: no ads, data sale or compulsory account. Consider a one-time Unlocked upgrade for advanced customization/automation only after external demand is validated. Pricing and entitlements remain hypotheses.

## Development tracks and current experiments

**Experience** — Harmonics' frequency-driven light and command ring, consistent card depth, accent-aware iconography, Plate-Boy treatment, spacing and motion. Evaluate at rest and during use; avoid making audio effects a mandatory part of the interface.

**Intelligence** — Utility Actions (intent search, assignable Aperture actions, Android Voice Access), Homeward (explicitly configured destination, optional car-audio trigger, persistent availability, route resumption), future local usage learning, context-aware shortcuts and resumption. Explore time/location cues only if they measurably help and the user opts in; do not promise geofencing or global accessibility automation without a validated mechanism.

**Engineering** — data-preserving installs, graceful missing integrations, release reproducibility, performance and battery profiling, accessibility, device matrix, Android platform compliance and automated regression.

## Release review

Every release records scope, observed validation, limitations and unresolved issues. Source validation is not equivalent to native compilation or device acceptance. Do not claim a milestone is complete merely because the version number changed. For public readiness, maintain a baseline of representative search, navigation, screen capture, media, setup and upgrade workflows; compare measured performance and tester feedback over time.

## Current state: 2.3.5 Resonance: Motion / Cohesion candidate

2.2.2 Harmonics source is the baseline. This iteration explores a refined spectral command control and first Utility Actions / Homeward implementation without adding location tracking, new accessibility services or commercial gates. The source release advances the roadmap; its on-device visual, compatibility and daily-use acceptance remains open.

Destinations extends the Intuition experiment: app launches, publisher-pinned destinations and utility actions share a coherent surface without conflating identity or permissions. Validate whether people can reach a recurring in-app task faster, discover native shortcuts and recover from unavailable publishers. Release readiness is still based on the outcome gates above, not a required feature list.

Atmosphere adds another daily-driver test: glanceable weather without creating a permanent card or distracting status text. Evaluate clock/battery/companion fit across sizes, whether weather replaces repeated app launches, forecast freshness and idle impact, network-denial behavior, and permission discoverability. Commercial readiness includes provider terms, attribution and weather endpoint sustainability. Weather remains optional; these are outcome checks, not milestones gated on a specific feature.

Homeward continuity addresses a daily-driver interruption: returning to the launcher during active navigation must leave the car-context action available. Verify repeated launch/resume, route-ended restart, and stereo disconnect/reconnect without exposing unrelated notifications or requiring an additional permission.

Ephemera explores eliminating recurring disposable-media cleanup and workstation update friction. Measure reduction in gallery clutter and update steps while preserving user control, recoverable trash, opted-in permissions and verified delivery. Evaluate the dialog theme across all accents and Android font sizes. Public readiness includes scoped media permission policy and a production update/distribution mechanism independent of a personal workstation.

Resonance: Motion separates kinetic displacement from ambient illumination and tests once-per-car-connection context selection. Evaluate literal beat readability, contrast at high motion/low glow, smooth silence, and manual widget autonomy. Future explorations: contextual Aperture groups, a transient recent-action/transfer shelf, and an optional companion ring based on explicit measurable app usage rather than inferred quota.
