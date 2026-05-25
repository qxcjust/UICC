# FAQ & Troubleshooting

Frequently asked questions and solutions to common problems.

## Table of Contents
- [General Questions](#general-questions)
- [Installation Issues](#installation-issues)
- [Usage Problems](#usage-problems)
- [Performance Issues](#performance-issues)
- [Customization Questions](#customization-questions)
- [Publishing Problems](#publishing-problems)
- [Known Limitations](#known-limitations)

---

## General Questions

### Q: What is UICC Library?

**A:** UICC (Universal In-Vehicle Custom Controls) is an Android library that provides reusable HMI (Human-Machine Interface) list components, primarily designed for automotive infotainment systems but usable in any Android application.

---

### Q: What Android versions are supported?

**A:** 
- **Minimum SDK**: 21 (Android 5.0 Lollipop)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

The library works on ~95% of active Android devices.

---

### Q: Is this library only for automotive apps?

**A:** No! Despite being designed with automotive HMI in mind, UICC Library can be used in any Android application. The components are generic list views that work well for:
- Settings menus
- Navigation drawers
- Contact lists
- File browsers
- E-commerce catalogs
- Any list-based UI

---

### Q: Is the library free to use?

**A:** Yes! UICC Library is open-source and licensed under Apache License 2.0. You can use it in:
- ✅ Personal projects
- ✅ Commercial applications
- ✅ Open-source projects
- ✅ Enterprise software

No attribution required (though appreciated).

---

### Q: Can I use this in Java projects?

**A:** Yes! The library is written in Kotlin but fully compatible with Java.

**Java Example:**
```java
UICCListView listView = findViewById(R.id.listView);

List<UICCListItem> items = new ArrayList<>();
items.add(new UICCListItem(
    "1",
    "Item Title",
    "Subtitle",
    null,
    R.drawable.ic_icon,
    true,
    null
));

listView.setItems(items);

listView.setOnItemClickListener((item, position) -> {
    Toast.makeText(this, item.getTitle(), Toast.LENGTH_SHORT).show();
    return Unit.INSTANCE;
});
```

---

### Q: Does it support Jetpack Compose?

**A:** Not yet. The current version is View-based. A Jetpack Compose version is planned for v2.0.0.

**Workaround:** You can use `AndroidView` to embed UICCListView in Compose:

```kotlin
@Composable
fun UICCListWrapper(items: List<UICCListItem>) {
    AndroidView(
        factory = { context ->
            UICCListView(context).apply {
                setItems(items)
                setOnItemClickListener { item, _ ->
                    // Handle click
                }
            }
        },
        update = { view ->
            view.setItems(items)
        }
    )
}
```

---

### Q: How large is the library?

**A:** 
- **AAR size**: ~14 KB (release build)
- **Methods**: ~500 methods
- **Dependencies**: Standard AndroidX libraries

The library is lightweight and won't significantly impact your app size.

---

### Q: What's the difference between this and RecyclerView?

**A:** UICC Library is built ON TOP of RecyclerView. It provides:
- Pre-built list item layout
- Selection state management
- Simplified API
- Consistent styling
- Less boilerplate code

You still get all RecyclerView benefits (view recycling, performance) with less setup.

---

## Installation Issues

### Issue: Cannot resolve symbol 'UICCListView'

**Error:**
```
Unresolved reference: UICCListView
```

**Solutions:**

1. **Verify dependency is added**
   ```gradle
   dependencies {
       implementation 'com.uicc:uicc-library:1.0.0'
   }
   ```

2. **Sync Gradle files**
   - Click "Sync Now" in Android Studio
   - Or: File → Sync Project with Gradle Files

3. **Check repository configuration**
   ```gradle
   // settings.gradle
   dependencyResolutionManagement {
       repositories {
           maven {
               url = uri("https://maven.pkg.github.com/qxcjust/UICC")
               credentials { /* ... */ }
           }
       }
   }
   ```

4. **Clean and rebuild**
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

5. **Invalidate caches**
   - File → Invalidate Caches / Restart
   - Check "Clear file system cache and Local History"

---

### Issue: Authentication failed when downloading package

**Error:**
```
Could not GET 'https://maven.pkg.github.com/...'
Received status code 401 from server: Unauthorized
```

**Solutions:**

1. **Check credentials**
   ```properties
   # gradle.properties
   gpr.user=your_github_username
   gpr.key=ghp_your_token
   ```

2. **Verify token has correct scope**
   - Token needs `read:packages` scope
   - Generate new token if needed

3. **Test token**
   ```bash
   curl -H "Authorization: token ghp_YOUR_TOKEN" \
        https://api.github.com/user
   ```

4. **Check username**
   - Must match GitHub account exactly
   - Case-sensitive

---

### Issue: Package not found

**Error:**
```
Could not resolve com.uicc:uicc-library:1.0.0
```

**Solutions:**

1. **Verify package exists**
   - Visit: `https://github.com/qxcjust/UICC/packages`
   - Check version is published

2. **Check version number**
   ```gradle
   // Make sure version matches
   implementation 'com.uicc:uicc-library:1.0.0'  // Not 1.0.1
   ```

3. **Refresh dependencies**
   ```bash
   ./gradlew --refresh-dependencies
   ```

4. **Check network/firewall**
   - Ensure GitHub Packages is accessible
   - Try different network

---

### Issue: Conflicting dependencies

**Error:**
```
Duplicate class androidx.recyclerview.widget.RecyclerView
```

**Solutions:**

1. **Exclude transitive dependencies**
   ```gradle
   implementation('com.uicc:uicc-library:1.0.0') {
       exclude group: 'androidx.recyclerview', module: 'recyclerview'
   }
   ```

2. **Use consistent versions**
   ```gradle
   ext {
       recyclerview_version = '1.3.2'
   }
   
   implementation "androidx.recyclerview:recyclerview:$recyclerview_version"
   ```

3. **Enable dependency resolution strategy**
   ```gradle
   configurations.all {
       resolutionStrategy {
           force 'androidx.recyclerview:recyclerview:1.3.2'
       }
   }
   ```

---

## Usage Problems

### Issue: List items not displaying

**Problem:** ListView appears empty even after calling `setItems()`

**Solutions:**

1. **Check if items list is empty**
   ```kotlin
   Log.d("DEBUG", "Item count: ${items.size}")
   listView.setItems(items)
   Log.d("DEBUG", "ListView count: ${listView.getItems().size}")
   ```

2. **Verify layout params**
   ```xml
   <com.uicc.library.UICCListView
       android:layout_width="match_parent"
       android:layout_height="match_parent" />
   ```

3. **Check visibility**
   ```kotlin
   listView.visibility = View.VISIBLE
   ```

4. **Ensure called on UI thread**
   ```kotlin
   runOnUiThread {
       listView.setItems(items)
   }
   ```

---

### Issue: Click listener not firing

**Problem:** `setOnItemClickListener` callback never executes

**Solutions:**

1. **Set listener AFTER setting items**
   ```kotlin
   listView.setItems(items)
   listView.setOnItemClickListener { item, position ->
       // This works
   }
   ```

2. **Check if view is clickable**
   ```xml
   <!-- Don't set these -->
   android:clickable="false"
   android:focusable="false"
   ```

3. **Verify no parent intercepting touches**
   ```xml
   <!-- Parent shouldn't have -->
   android:descendantFocusability="blocksDescendants"
   ```

4. **Debug touch events**
   ```kotlin
   listView.setOnTouchListener { v, event ->
       Log.d("TOUCH", "Event: ${event.action}")
       false  // Return false to allow normal processing
   }
   ```

---

### Issue: Icons not showing

**Problem:** Icon images don't appear in list items

**Solutions:**

1. **Verify resource exists**
   ```kotlin
   // Check drawable exists
   val drawable = ContextCompat.getDrawable(context, R.drawable.ic_icon)
   Log.d("DEBUG", "Drawable: $drawable")  // Should not be null
   ```

2. **Use correct resource type**
   ```kotlin
   // Vector drawable (recommended)
   iconResId = R.drawable.ic_vector_icon
   
   // PNG/JPG (ensure correct density folder)
   iconResId = R.drawable.ic_bitmap
   ```

3. **Check icon size**
   - Recommended: 24x24 dp
   - Too large icons may be clipped

4. **Try using Drawable directly**
   ```kotlin
   val icon = AppCompatResources.getDrawable(context, R.drawable.ic_icon)
   UICCListItem(
       title = "Item",
       icon = icon  // Instead of iconResId
   )
   ```

---

### Issue: Subtitle not visible

**Problem:** Subtitle text doesn't appear

**Solutions:**

1. **Check if subtitle is null or empty**
   ```kotlin
   UICCListItem(
       title = "Title",
       subtitle = ""  // Empty string - won't show
   )
   
   // Use null instead
   UICCListItem(
       title = "Title",
       subtitle = null  // Correctly hidden
   )
   ```

2. **Verify text color**
   ```xml
   <!-- res/values/colors.xml -->
   <color name="uicc_subtitle_text">#757575</color>  <!-- Not white on white -->
   ```

3. **Check layout constraints**
   - Subtitle might be cut off if title is too long
   - Increase item height if needed

---

### Issue: Selection not working

**Problem:** Items don't show selected state

**Solutions:**

1. **Verify selection color is different**
   ```xml
   <color name="uicc_item_background">#FFFFFF</color>
   <color name="uicc_item_background_selected">#E3F2FD</color>  <!-- Different! -->
   ```

2. **Check if selection is cleared immediately**
   ```kotlin
   listView.setOnItemClickListener { item, position ->
       // Don't call clearSelection() here
       // listView.clearSelection()  // ❌ Wrong
       
       // Do something else
       navigateToDetail(item)
   }
   ```

3. **Verify adapter is working**
   ```kotlin
   val selected = listView.getSelectedItem()
   Log.d("DEBUG", "Selected: $selected")
   ```

---

## Performance Issues

### Issue: Scrolling is laggy

**Problem:** List scrolls slowly or stutters

**Solutions:**

1. **Reduce item complexity**
   - Avoid complex layouts
   - Minimize nested views
   - Use ConstraintLayout instead of nested LinearLayouts

2. **Optimize icons**
   ```kotlin
   // Use vector drawables
   iconResId = R.drawable.ic_vector  // Good
   
   // Avoid large bitmaps
   iconResId = R.drawable.huge_image  // Bad
   ```

3. **Limit visible items**
   - Keep item height reasonable (48-72 dp)
   - Don't show 100+ items at once
   - Implement pagination if needed

4. **Profile with Android Profiler**
   - Android Studio → Profile → CPU/Memory
   - Identify bottlenecks

5. **Enable hardware acceleration**
   ```xml
   <application
       android:hardwareAccelerated="true">
   ```

---

### Issue: High memory usage

**Problem:** App uses too much memory with large lists

**Solutions:**

1. **Recycle bitmaps**
   ```kotlin
   // Don't store large bitmaps in tag
   item.tag = smallDataObject  // Good
   item.tag = largeBitmap      // Bad
   ```

2. **Use pagination**
   ```kotlin
   // Load 50 items at a time
   val page1 = items.subList(0, 50)
   listView.setItems(page1)
   
   // Load more on scroll
   recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
       override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
           if (!recyclerView.canScrollVertically(1)) {
               // Load next page
           }
       }
   })
   ```

3. **Monitor memory**
   ```kotlin
   val runtime = Runtime.getRuntime()
   val usedMemory = runtime.totalMemory() - runtime.freeMemory()
   Log.d("MEMORY", "Used: ${usedMemory / 1024 / 1024} MB")
   ```

---

### Issue: Slow initial load

**Problem:** Takes long time to display first items

**Solutions:**

1. **Load data asynchronously**
   ```kotlin
   lifecycleScope.launch(Dispatchers.IO) {
       val items = loadDataFromDatabase()
       
       withContext(Dispatchers.Main) {
           listView.setItems(items)
       }
   }
   ```

2. **Show loading indicator**
   ```kotlin
   progressBar.visibility = View.VISIBLE
   listView.visibility = View.GONE
   
   // After loading
   progressBar.visibility = View.GONE
   listView.visibility = View.VISIBLE
   listView.setItems(items)
   ```

3. **Preload data**
   - Load data in previous screen
   - Cache frequently used data

---

## Customization Questions

### Q: How do I change colors?

**A:** Override color resources in your app:

```xml
<!-- res/values/colors.xml -->
<resources>
    <color name="uicc_item_background">#YOUR_COLOR</color>
    <color name="uicc_item_background_selected">#YOUR_COLOR</color>
    <color name="uicc_title_text">#YOUR_COLOR</color>
    <color name="uicc_subtitle_text">#YOUR_COLOR</color>
</resources>
```

See [Customization Guide](./Customization-Guide.md) for details.

---

### Q: How do I change font sizes?

**A:** Override dimension resources:

```xml
<!-- res/values/dimens.xml -->
<resources>
    <dimen name="uicc_title_text_size">18sp</dimen>
    <dimen name="uicc_subtitle_text_size">15sp</dimen>
</resources>
```

---

### Q: Can I add custom views to list items?

**A:** Yes, by customizing the layout:

1. Copy `uicc_list_item.xml` to your project
2. Add your custom views
3. Modify adapter to bind custom data

See [Layout Customization](./Customization-Guide.md#layout-customization) section.

---

### Q: How do I support dark mode?

**A:** Create night-mode resources:

```xml
<!-- res/values-night/colors.xml -->
<resources>
    <color name="uicc_item_background">#1E1E1E</color>
    <color name="uicc_item_background_selected">#2C3E50</color>
    <color name="uicc_title_text">#FFFFFF</color>
    <color name="uicc_subtitle_text">#B0B0B0</color>
</resources>
```

Android automatically switches based on system theme.

---

### Q: Can I use custom fonts?

**A:** Yes, but requires layout customization:

1. Add font to `res/font/`
2. Copy and modify `uicc_list_item.xml`
3. Set fontFamily on TextViews

```xml
<TextView
    android:id="@+id/tvTitle"
    android:fontFamily="@font/your_custom_font"
    ... />
```

---

## Publishing Problems

### Issue: Publish fails with 403

**Error:**
```
Could not PUT 'https://maven.pkg.github.com/...'
Received status code 403 from server: Forbidden
```

**Solutions:**

1. **Check token permissions**
   - Needs `write:packages` scope
   - Regenerate token with correct scopes

2. **Verify repository access**
   - Token must have access to `qxcjust/UICC`
   - Check repository is not private (or token has access)

3. **Check username**
   ```properties
   gpr.user=qxcjust  # Must match repository owner
   ```

---

### Issue: Version already exists

**Error:**
```
Package already exists with version 1.0.0
```

**Solutions:**

1. **Increment version**
   ```gradle
   versionName "1.0.1"  // or 1.1.0
   ```

2. **Delete existing package**
   - Go to GitHub Packages
   - Delete the conflicting version
   - Republish

3. **Use SNAPSHOT for testing**
   ```gradle
   versionName "1.0.0-SNAPSHOT"
   ```

---

### Issue: Build fails during publish

**Error:**
```
Execution failed for task ':uicc-library:publish'
```

**Solutions:**

1. **Build first**
   ```bash
   ./gradlew :uicc-library:assembleRelease
   ./gradlew :uicc-library:publish
   ```

2. **Check build.gradle configuration**
   - Verify publishing block is correct
   - Ensure Maven coordinates are set

3. **Run with debug logging**
   ```bash
   ./gradlew :uicc-library:publish --debug
   ```

---

## Known Limitations

### Current Limitations

1. **Single Selection Only**
   - Cannot select multiple items simultaneously
   - Workaround: Track selections manually with tags

2. **No Built-in Animations**
   - Item add/remove has no animations
   - Workaround: Use custom adapter with animations

3. **No Drag-and-Drop**
   - Cannot reorder items by dragging
   - Planned for future version

4. **No Swipe Actions**
   - No swipe-to-delete or swipe actions
   - Workaround: Extend with ItemTouchHelper

5. **Limited Header/Footer Support**
   - No built-in sticky headers
   - Workaround: Use special item types with tags

6. **No Search/Filter**
   - Must implement filtering manually
   - See Examples documentation for pattern

7. **addItem/removeItem Partial Implementation**
   - These methods exist but may not work as expected
   - Workaround: Use `setItems()` with modified list

---

### Future Enhancements

Planned for upcoming releases:

- ✅ Multi-select support
- ✅ Drag-and-drop reordering
- ✅ Swipe actions
- ✅ Built-in animations
- ✅ Header/footer views
- ✅ Search/filter functionality
- ✅ Pagination support
- ✅ Jetpack Compose version

---

## Getting More Help

### Resources

1. **Documentation**
   - [Getting Started](./Getting-Started.md)
   - [API Reference](./API-Reference.md)
   - [Examples](./Examples.md)

2. **Sample App**
   - Check `sample-app/` directory
   - Complete working examples

3. **GitHub Issues**
   - Search existing issues
   - Create new issue if needed

4. **Community**
   - GitHub Discussions
   - Stack Overflow (tag: uicc-library)

---

### Reporting Bugs

When reporting bugs, include:

1. **Clear description** of the problem
2. **Steps to reproduce**
3. **Expected vs actual behavior**
4. **Code sample** that demonstrates issue
5. **Environment details**:
   - Library version
   - Android version
   - Device model
   - Kotlin version
6. **Logs/stack traces**

**Example:**
```markdown
## Bug: Icons not displaying on Android 12

**Steps to Reproduce:**
1. Create UICCListItem with iconResId
2. Set items to listView
3. Run on Android 12 device

**Expected:** Icon should display
**Actual:** Icon is missing

**Environment:**
- Library: 1.0.0
- Android: 12 (API 31)
- Device: Pixel 6
- Kotlin: 1.9.0

**Code:**
```kotlin
UICCListItem(
    title = "Test",
    iconResId = R.drawable.ic_test
)
```

**Logs:**
[Attach relevant logs]
```

---

### Feature Requests

Have an idea? Open an issue with:

1. **Feature description**
2. **Use case** (why is it needed?)
3. **Proposed API** (how should it work?)
4. **Examples** from other libraries (if applicable)

---

Still stuck? Don't hesitate to open an issue on GitHub! We're here to help. 😊
