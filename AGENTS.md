# Snap Shop Rules

## Project

- App Name: Snap Shop
- Package: com.snapshop.app

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- Hilt
- Retrofit
- Coroutines
- StateFlow
- MVVM
- Clean Architecture

## Architecture

feature/
screen/
ui/
viewmodel/
state/

data/
remote/
repository/
mapper/
mock/

core/
network/
navigation/
common/
ui/

## UI Rules

- Use Material 3
- No hardcoded colors
- No hardcoded dimensions
- Use theme values
- Support dark mode
- Add previews
- Add test tags

## State Management

Every screen must have:

UiState
UiAction
UiEvent
ViewModel

## Navigation

Navigation Compose only.

## Mock APIs

Repositories must support:

BuildConfig.USE_MOCK_API

if true:
use mock repository

if false:
use real api

Mock responses should simulate latency.

## Figma

When Figma MCP is available:

- Read exact design tokens
- Do not approximate spacing
- Do not approximate typography
- Do not approximate colors
- Reuse components

## Code Quality

- Production ready
- Modular
- Reusable composables
- No duplicated code