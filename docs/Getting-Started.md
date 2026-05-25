# Getting Started with UICC Library

## Prerequisites
- Android Studio Arctic Fox or later
- Kotlin 1.9.0+
- Minimum SDK: 21 (Android 5.0)
- Target SDK: 34 (Android 14)

## Installation

### Option 1: GitHub Packages (Recommended)

#### Step 1: Add Repository Configuration

Add the following to your project's `settings.gradle` or `settings.gradle.kts`:

**Groovy (settings.gradle):**
```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/qxcjust/UICC")
            credentials {
                username = project.findProperty("gpr.user") ?: System.getenv("GITHUB_USERNAME")
                password = project.findProperty("gpr.key") ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

**Kotlin (settings.gradle.kts):**
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/qxcjust/UICC")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_USERNAME")
                password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

#### Step 2: Configure Credentials

Create or edit `gradle.properties` in your project root:

```properties
# GitHub Packages credentials
gpr.user=your_github_username
gpr.key=ghp_your_personal_access_token
```

⚠️ **Security Note**: Never commit `gradle.properties` to version control. It's already in `.gitignore`.

#### Step 3: Generate GitHub Personal Access Token

1. Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Click "Generate new token (classic)"
3. Select scopes:
   - ✅ `read:packages`
   - ✅ `write:packages` (if you plan to publish)
4. Generate and copy the token (starts with `ghp_`)

#### Step 4: Add Dependency

In your app module's `build.gradle`:

```gradle
dependencies {
    implementation 'com.uicc:uicc-library:1.0.0'
}
```

Sync your project and you're ready to use UICC!

---

### Option 2: Local AAR File

If you prefer not to use GitHub Packages, you can use a local AAR file.

#### Step 1: Build the Library

```bash
cd UICC
./gradlew :uicc-library:assembleRelease
```

The AAR file will be generated at:
```
uicc-library/build/outputs/aar/uicc-library-release.aar
```

#### Step 2: Copy AAR to Your Project

Copy the AAR file to your project's `libs/` directory:

```
YourProject/
├── app/
│   ├── libs/
│   │   └── uicc-library-release.aar
│   └── build.gradle
```

#### Step 3: Add Dependency

In your app module's `build.gradle`:

```gradle
repositories {
    flatDir {
        dirs 'libs'
    }
}

dependencies {
    implementation files('libs/uicc-library-release.aar')
}
```

---

## Basic Usage

### Step 1: Add UICCListView to Layout

**XML Layout (activity_main.xml):**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <com.uicc.library.UICCListView
        android:id="@+id/uiccListView"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

</LinearLayout>
```

### Step 2: Initialize in Activity/Fragment

**Kotlin Example:**
```kotlin
import com.uicc.library.UICCListView
import com.uicc.library.model.UICCListItem

class MainActivity : AppCompatActivity() {
    
    private lateinit var uiccListView: UICCListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        uiccListView = findViewById(R.id.uiccListView)
        
        // Create list items
        val items = listOf(
            UICCListItem(
                id = "1",
                title = "Vehicle Info",
                subtitle = "View vehicle details",
                iconResId = R.drawable.ic_vehicle,
                showArrow = true
            ),
            UICCListItem(
                id = "2",
                title = "Settings",
                subtitle = "Configure preferences",
                iconResId = R.drawable.ic_settings,
                showArrow = true
            )
        )
        
        // Set data
        uiccListView.setItems(items)
        
        // Handle clicks
        uiccListView.setOnItemClickListener { item, position ->
            Toast.makeText(this, "Clicked: ${item.title}", Toast.LENGTH_SHORT).show()
        }
    }
}
```

**Java Example:**
```java
import com.uicc.library.UICCListView;
import com.uicc.library.model.UICCListItem;

public class MainActivity extends AppCompatActivity {
    
    private UICCListView uiccListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        uiccListView = findViewById(R.id.uiccListView);
        
        // Create list items
        List<UICCListItem> items = new ArrayList<>();
        items.add(new UICCListItem(
            "1",
            "Vehicle Info",
            "View vehicle details",
            null,
            R.drawable.ic_vehicle,
            true,
            null
        ));
        
        // Set data
        uiccListView.setItems(items);
        
        // Handle clicks
        uiccListView.setOnItemClickListener((item, position) -> {
            Toast.makeText(this, "Clicked: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            return Unit.INSTANCE;
        });
    }
}
```

---

## Next Steps

Now that you have UICC Library set up, explore these resources:

- 📖 [API Reference](./API-Reference.md) - Learn about all available methods and properties
- 🎨 [Customization Guide](./Customization-Guide.md) - Customize colors, dimensions, and styles
- 💡 [Examples](./Examples.md) - See more code examples and use cases
- 🏗️ [Architecture](./Architecture.md) - Understand how the library works internally

## Complete Sample App

Check out the complete sample application in the repository:
[sample-app/src/main/java/com/uicc/sample/MainActivity.kt](../sample-app/src/main/java/com/uicc/sample/MainActivity.kt)

This demonstrates all features of the UICC Library in a working application.
