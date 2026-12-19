# Contributing to Porto

Thank you for helping make Porto a better document reader.

The project prioritizes document safety, offline operation,
accessibility, simplicity and predictable performance.

## Before changing anything

Read:

1. [Engineering instructions](AGENTS.md)
2. [Engineering handoff](HANDOFF.md)
3. [Change history](CHANGELOG.md)
4. [Product specification](docs/SPEC.md)
5. [Current project status](docs/PROJECT_STATUS.md)
6. [Quality requirements](docs/QUALITY.md)

The product specification and repository instructions take
precedence over informal suggestions.

## Development expectations

- Keep changes focused and reviewable.
- Prefer existing modules and established dependencies.
- Preserve cancellation and resource ownership.
- Treat incoming files and metadata as untrusted.
- Keep document processing offline.
- Avoid unbounded memory allocations.
- Test behavior rather than implementation details.
- Preserve user-created documents.
- Do not weaken quality checks to hide failures.

## Interface changes

Use the shared design system for visual constants.

Keep user-facing strings in localized Android resources.

English and Russian behavior must remain consistent.

Review significant visual changes before production integration.

Provide:

- Light and dark examples.
- Multiple screen sizes.
- Accessibility considerations.
- Loading and error states.
- Font-scaling behavior.
- Reduced-motion behavior.

See the [premium reader proposal](docs/design/045-premium-reader.md).

## Testing

Add regression coverage before repairing a defect where practical.

Distinguish between:

- Code written.
- Code compiled.
- Unit tests executed.
- Instrumentation tests executed.
- Physical-device validation.
- Human acceptance.

Do not report an unexecuted test as passing.

## Pull requests

A useful change description contains:

1. The problem.
2. The proposed behavior.
3. The affected modules.
4. Verification performed.
5. Remaining risks.
6. Any required owner decision.

Do not include personal documents, diagnostic secrets, signing
credentials, local patch utilities or generated repository dumps.

## Security and privacy

Avoid publishing private documents or sensitive provider metadata
in issue reports.

Use synthetic fixtures whenever possible.

Security-sensitive changes must preserve existing application
permission and dependency boundaries.

## Related resources

- [Documentation index](docs/INDEX.md)
- [Engineering roadmap](docs/ROADMAP.md)
- [Repository maintenance](docs/MAINTENANCE.md)
