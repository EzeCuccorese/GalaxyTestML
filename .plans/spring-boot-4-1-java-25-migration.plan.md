# Migration Plan: Spring Boot 4.1 & Java 25 Modernization

## Objectives
1. Update `build.gradle` and `java/build.gradle` plugin `org.springframework.boot` version to `4.1.0` (or latest 4.x) and Java languageVersion to `25`.
2. Update Spring dependency management plugin if needed (or verify compatibility).
3. Resolve deprecated API usages (e.g., `@MockBean` -> `@MockitoBean` from `org.springframework.test.context.bean.override.mockito.MockitoBean`, and any other deprecations in root and sub-project).
4. Verify tests pass and test coverage remains >= 90% via `./gradlew check`.
5. Commit changes using Conventional Commits without AI mentions.
6. Push to remote repository `origin`.

## Step-by-Step Execution Plan
- Step 1: Analyze current codebase deprecations and Spring Boot 4.x compatibility.
- Step 2: Update `build.gradle` and `java/build.gradle` to set `org.springframework.boot` version to 4.1.0 (or latest 4.x available) and `java.toolchain.languageVersion` to `JavaLanguageVersion.of(25)`.
- Step 3: Replace deprecated annotations and methods (e.g. replace `@MockBean` with `@MockitoBean`).
- Step 4: Run `./gradlew check` in root and in `java/` to verify build success, zero deprecation warnings, and test coverage >= 90%.
- Step 5: Create git commit with proper Conventional Commit message.
- Step 6: Push changes to remote `origin`.
