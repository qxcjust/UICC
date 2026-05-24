# UICC Library

A custom HMI list view library for Android that provides beautiful and functional list components.

## Features

- Customizable list items with icons, titles, and subtitles
- Selection support with visual feedback
- Material Design compliant
- Easy to integrate and use

## Installation

### Gradle

Add the following dependency to your `build.gradle` file:

```groovy
dependencies {
    implementation 'com.uicc:uicc-library:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.uicc</groupId>
    <artifactId>uicc-library</artifactId>
    <version>1.0.0</version>
    <type>aar</type>
</dependency>
```

## Usage

### Basic Usage

```xml
<com.uicc.library.UICCListView
    android:id="@+id/uiccListView"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

```kotlin
val listView = findViewById<UICCListView>(R.id.uiccListView)

// Create list items
val items = listOf(
    UICCListItem(
        id = "1",
        title = "Item 1",
        subtitle = "Subtitle 1",
        iconResId = R.drawable.ic_example,
        showArrow = true
    ),
    UICCListItem(
        id = "2",
        title = "Item 2",
        subtitle = "Subtitle 2"
    )
)

// Set items
listView.setItems(items)

// Set click listener
listView.setOnItemClickListener { item, position ->
    // Handle item click
}
```

## Building from Source

To build the library from source:

```bash
./gradlew :uicc-library:assembleRelease
```

The AAR file will be generated in `uicc-library/build/outputs/aar/`.

## Publishing

To publish to GitHub Packages:

### 1. Configure credentials

Copy `gradle.properties.example` to `gradle.properties`:

```bash
cp gradle.properties.example gradle.properties
```

Edit `gradle.properties` and add your GitHub credentials:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_GITHUB_TOKEN
```

**Note:** Never commit `gradle.properties` to version control as it contains sensitive information.

### 2. Publish

```bash
./gradlew :uicc-library:publish
```

## License

Copyright 2026 UICC Library Contributors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
