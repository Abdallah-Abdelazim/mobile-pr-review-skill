# wallet-android

Kotlin, coroutines, no RxJava. Run `./gradlew test` before pushing.

## Conventions
- Money is always `Long` cents, never `Double`.
- Repositories are interfaces; implementations live in `data/`.
