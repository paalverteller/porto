# Porto - Premium reader direction

**Design proposal 045**

| Property | Status |
|:---|:---|
| Visual direction | Quiet Editorial |
| Human visual review | Pending |
| Implementation | Isolated concept only |
| Production integration | Not authorized |

[Explore the interactive offline preview](045-premium-reader.html)

## 1. Creative direction

### Quiet Editorial

Porto should feel like opening a carefully produced publication,
not operating a file-management dashboard.

The interface should have a clear visual hierarchy, restrained
color, generous spacing and confident typography.

The document is always the most important object on the screen.

### Brand attributes

| Attribute | Expression |
|:---|:---|
| Calm | Tonal surfaces and deliberate spacing |
| Precise | Consistent alignment and predictable controls |
| Personal | Locally relevant documents and reading context |
| Premium | Excellent typography and restrained transitions |
| Trustworthy | Honest states, visible ownership and clear actions |
| Lightweight | Native components and minimal decoration |

## 2. Visual system

Production values must be implemented exclusively in the existing
shared design-system module after approval.

The interactive HTML preview is a design artifact, not an Android
implementation or a new source of production tokens.

### Typography

| Role | Size / line height | Weight |
|:---|:---:|:---|
| Greeting | 36 / 44 sp | Medium |
| Section heading | 22 / 28 sp | Medium |
| Reader heading | 28 / 36 sp | Medium |
| Body | 16 / 24 sp | Regular |
| Supporting text | 12 / 16 sp | Regular |
| Code | 14 / 20 sp | Regular monospace |

Use the established Inter family for the application interface.

Preserve font scaling. Avoid fixed-height text containers.

### Geometry

| Element | Proposed value |
|:---|---:|
| Spacing grid | 4 dp |
| Compact margins | 16 dp |
| Medium margins | 24 dp |
| Expanded margins | 32 dp |
| Primary card radius | 28 dp |
| Minimum interactive target | 48 dp |
| Minimum recent-document cell | 168 dp |
| Maximum reading column | 680 dp |
| Bottom capsule height | 64 dp |
| Maximum bottom capsule width | 560 dp |

### Color

Continue the established Porto theme families:

- White Sail.
- Quiet Harbor.
- Dockside Sunset.
- Porto Rooftops.
- Midnight Indigo.

Use a single purposeful accent.

Avoid gradients behind ordinary content. A subtle gradient may be
used for the greeting or transitional loading treatment.

Light and dark themes must be designed independently rather than
created through automatic color inversion.

## 3. Home experience

### First impression

A restrained wordmark, a meaningful greeting and immediate access
to the current reading task.

The primary hierarchy is:

1. Current reading context.
2. Recent documents.
3. Search and open action.
4. Secondary settings and file-management actions.

Do not introduce fake recent documents into production.

The preview uses synthetic examples for design evaluation.

### Continue reading

Show a prominent reading card only when valid state exists.

It should contain:

- Document type.
- Human-readable filename.
- Reading context.
- Genuine progress when supported.
- One clear resume action.

Never invent progress when the active reader cannot supply it.

### Recent documents

Use a responsive arrangement appropriate to available width.

Prefer a strong filename hierarchy and quiet metadata.

Avoid repetitive labels, excessive borders, decorative shadows and
persistent oversized action panels.

### Empty state

Explain what Porto does in one short sentence.

Provide a single obvious open-document action.

Describe only formats supported by the active reader.

### Search and open

Use a bottom action capsule with clear separation between searching
recent documents and opening the system document picker.

Account for keyboard and system navigation insets.

## 4. Reader experience

### Reading mode

The first visible document content takes precedence over
nonessential metadata and controls.

Use a narrow, centered reading column for reflowable documents.

Support stable scrolling without unnecessary recomposition.

### Chrome

- Compact top navigation.
- Document name with safe truncation.
- Capability-driven actions.
- Stable bottom navigation and reading progress.
- Reveal controls on deliberate interaction.
- Keep actions visible during selection and search.
- Remove invisible hit targets when controls are hidden.

### Appearance

Offer supported reading options only.

Potential approved options include:

- Reading theme.
- Text size.
- Line spacing.
- Reading width.

Settings must remain compatible with accessibility font scaling.

### PDF

A PDF reader requires page-based navigation rather than simulated
text progress.

Do not display controls for search, zoom, outlines or selection
until the relevant capabilities are implemented and verified.

## 5. Error and loading states

| State | Experience |
|:---|:---|
| Opening | Calm, immediate feedback |
| Slow provider | Honest progress and cancellation |
| Unsupported format | Explain limitations and alternatives |
| Protected PDF | Accurate explanation of available capabilities |
| Revoked access | Offer safe reselection |
| Storage full | Explain requirements without deleting user files |
| Corrupt document | Preserve the source and provide recovery guidance |
| Empty history | Helpful, uncluttered first-use experience |

## 6. Motion

Use short transitions only when they communicate a state change.

Avoid ornamental animation loops, parallax and decorative loading.

Respect system animation settings and reduced-motion preferences.

## 7. Adaptive layouts

Design and verify:

- Compact portrait phones.
- Landscape phones.
- Medium and expanded windows.
- Tablets.
- Foldable posture changes.
- Large font scales.
- Keyboard-visible states.

Do not introduce unapproved multi-pane product behavior.

## 8. Accessibility

Accessibility is a design requirement, not a final polish task.

Verify semantic order, meaningful descriptions, focus movement,
text scaling, color contrast and non-color state indicators.

The browser preview is not a substitute for Android accessibility
testing.

## 9. Interactive concept

The accompanying HTML file:

- Runs without a network connection.
- Uses local CSS, JavaScript and inline vector artwork.
- Contains synthetic document titles and sample text.
- Demonstrates home, reading and appearance surfaces.
- Provides light, warm and dark visual studies.
- Supports simulated reading-size adjustment.
- Includes reduced-motion behavior.
- Does not open or upload real documents.

Open the downloaded HTML file in a local browser.

No web framework or package installation is required.

## 10. Production acceptance

1. Review the design with the owner.
2. Resolve the applicable document-retention hold.
3. Review the current Compose implementation.
4. Map approved visual tokens to the shared design system.
5. Prepare localized resources.
6. Confirm navigation and session ownership.
7. Add screenshot and accessibility coverage.
8. Measure startup and scrolling regressions.
9. Review representative physical-device screenshots.
10. Record explicit human acceptance.

The concept does not authorize changes to the normative specification,
application permissions, dependencies or document-storage policy.

## References

- [Interactive offline preview](045-premium-reader.html)
- [Product specification](../SPEC.md)
- [Reader capabilities](../reader/capabilities.md)
- [Acceptance criteria](../QUALITY.md)
- [Documentation index](../INDEX.md)
