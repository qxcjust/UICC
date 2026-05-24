# Quick Start Guide

## Prerequisites

- Android Studio Arctic Fox or later
- JDK 11 or later
- Android SDK with API level 34

## Building the Library

```bash
# Build release AAR
./gradlew :uicc-library:assembleRelease

# The AAR will be in: uicc-library/build/outputs/aar/uicc-library-release.aar
```

## Using the Library

### Step 1: Add dependency

In your app's `build.gradle`:

```groovy
dependencies {
    implementation 'com.uicc:uicc-library:1.0.0'
}
```

### Step 2: Use in layout

```xml
<com.uicc.library.UICCListView
    android:id="@+id/listView"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

### Step 3: Populate with data

```kotlin
val listView = findViewById<UICCListView>(R.id.listView)

val items = listOf(
    UICCListItem(
        id = "1",
        title = "Settings",
        subtitle = "Configure your preferences",
        iconResId = R.drawable.ic_settings,
        showArrow = true
    ),
    UICCListItem(
        id = "2",
        title = "Profile",
        subtitle = "View and edit your profile",
        iconResId = R.drawable.ic_profile
    )
)

listView.setItems(items)

listView.setOnItemClickListener { item, position ->
    Toast.makeText(this, "Clicked: ${item.title}", Toast.LENGTH_SHORT).show()
}
```

## Publishing to GitHub Packages

### Setup

1. Create a GitHub token with `write:packages` scope
2. Add to `gradle.properties`:
   ```properties
   gpr.user=YOUR_GITHUB_USERNAME
   gpr.key=YOUR_GITHUB_TOKEN
   ```

### Publish

```bash
./gradlew :uicc-library:publish
```

## Releasing a New Version

### Using the release script (Linux/Mac):

```bash
./release.sh 1.0.1
git push origin master
git push origin v1.0.1
```

### Using the release script (Windows):

```cmd
release.bat 1.0.1
git push origin master
git push origin v1.0.1
```

This will:
- Update the version in build.gradle
- Commit the change
- Create a git tag
- Trigger GitHub Actions to build and publish

## Troubleshooting

### Build fails with SDK not found

Create `local.properties` with:
```properties
sdk.dir=/path/to/your/android/sdk
```

### Publishing fails with authentication error

Check that your GitHub token has the correct permissions and is properly configured in `gradle.properties`.
