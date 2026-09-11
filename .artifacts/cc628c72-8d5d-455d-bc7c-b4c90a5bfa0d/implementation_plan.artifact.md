# Fix Kapt Metadata Compatibility Issue by Migrating to KSP

The build is failing with `java.lang.IllegalArgumentException: Provided Metadata instance has version 2.1.0, while maximum supported version is 2.0.0`. This is a known compatibility issue between Kotlin 2.1.x and older versions of Room when using `kapt`. The solution is to migrate from `kapt` to `ksp` (Kotlin Symbol Processing) and update Room to a version that supports Kotlin 2.1.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///D:/AndroidProjects/Awady%20Lectures/gradle/libs.versions.toml)
- Update `room` version to `2.8.4`.
- Add `ksp` version `2.1.20-1.0.32`.
- Add `ksp` plugin definition.

#### [MODIFY] [root build.gradle.kts](file:///D:/AndroidProjects/Awady%20Lectures/build.gradle.kts)
- Add the KSP plugin to the `plugins` block.

#### [MODIFY] [app build.gradle.kts](file:///D:/AndroidProjects/Awady%20Lectures/app/build.gradle.kts)
- Replace `kotlin-kapt` plugin with `com.google.devtools.ksp`.
- Replace `kapt(libs.room.compiler)` with `ksp(libs.room.compiler)`.

## Verification Plan

### Automated Tests
- Run `./gradlew assembleDebug` to verify the build succeeds.
- Run Room-related tests if available.

### Manual Verification
- Verify the app builds and runs successfully.
