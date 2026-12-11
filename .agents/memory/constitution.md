# Logged app constitution

Non-negotiable principles for the Logged journaling app. Every plan and review checks each article by its `C-<n>` identifier. Changes to this constitution require an ADR and human approval.

## C-1 App architecture
- Keep UI, domain, and data responsibilities separate; dependencies point inward. Domain logic is pure Kotlin and has no Android dependencies.
- A feature owns its screens and ViewModels. Shared models and data access belong in core modules; features do not depend on one another.
- ViewModels expose immutable `StateFlow<UiState>` and accept explicit events or functions. Deliver one-time effects through `Channel` or `SharedFlow`, not state flags.
- Use constructor injection; do not call a service locator from business logic.

## C-2 App UI
- Build screens with Jetpack Compose and the app's `:design-system` components and theme tokens; do not use Material components directly in feature screens.
- Add reusable UI components to `:design-system` rather than implementing a competing feature-local version.
- Composables are stateless by default, hoist state, and accept `modifier: Modifier = Modifier` as the first optional parameter.
- Preview each screen state (loading, empty, error, content, as applicable) through `PreviewParameterProvider`.
- User-facing strings support French and English; do not hardcode interface copy in composables.

## C-3 Data and privacy
- V1 journal data stays on device. Do not send journal content to a network service or add cloud backup in V1.
- Keep health and journal data private. Optional app lock uses biometrics or device credentials; do not create or store a separate app password.
- Invalid backup imports must not change stored data. Apply valid imports per date and `updatedAt` as specified in `docs/functionnal_specs.md`.
- Do not log journal contents or include them in analytics or crash diagnostics.

## C-4 Product scope
- Implement only behavior in the approved product spec. V1 excludes custom sections, statistics, tags, voice input, cloud backup, and widgets.
- Any change to V1 scope, including remote storage or new product features, requires an updated spec before implementation.
- Preserve date-keyed entry uniqueness, optional entry fields, and `updatedAt` updates for entry or bullet changes.

## C-5 Error handling and clarity
- Use names that express intent; avoid abbreviations except established terms such as `id`, `url`, and `ui`.
- Model errors explicitly at layer boundaries; never silently swallow failures or substitute success-shaped fallback data.
- Add KDoc to public declarations in shared core and design-system modules.
- Do not leave dead or commented-out code.

## C-6 Tests and quality
- Unit-test each use case and ViewModel; use fakes over mocks. Test flows with the project's established tools.
- Bug fixes begin with a failing test that reproduces the reported behavior.
- Name tests `given_when_then` or as backtick sentences; each test covers one behavior.
- Run the repository's verification checks for changes. Do not add lint or detekt baseline findings or suppress a finding without a clear justification.
- Never hand-edit generated files.

## C-7 Dependencies and decisions
- Do not add a dependency, module, or architectural pattern without recording an ADR.
- Keep persistence, navigation, and dependency-injection choices undecided until a product requirement needs them; then record the choice before implementation.
- Keep public API changes explicit in the implementation plan.
