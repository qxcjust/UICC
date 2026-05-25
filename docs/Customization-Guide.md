# Customization Guide

Learn how to customize the appearance and behavior of UICC Library components.

## Table of Contents
- [Color Customization](#color-customization)
- [Dimension Customization](#dimension-customization)
- [Text Styling](#text-styling)
- [Layout Customization](#layout-customization)
- [Advanced Customization](#advanced-customization)

---

## Color Customization

Override these color resources in your app's `res/values/colors.xml` to customize the appearance.

### Item Background Colors

```xml
<!-- res/values/colors.xml -->
<resources>
    <!-- Default item background -->
    <color name="uicc_item_background">#FFFFFF</color>
    
    <!-- Selected item background -->
    <color name="uicc_item_background_selected">#E3F2FD</color>
</resources>
```

**Examples:**

Light theme:
```xml
<color name="uicc_item_background">#FFFFFF</color>
<color name="uicc_item_background_selected">#BBDEFB</color>
```

Dark theme:
```xml
<color name="uicc_item_background">#1E1E1E</color>
<color name="uicc_item_background_selected">#2C3E50</color>
```

Custom brand colors:
```xml
<color name="uicc_item_background">#FAFAFA</color>
<color name="uicc_item_background_selected">#FFF3E0</color>
```

### Text Colors

```xml
<resources>
    <!-- Title text color -->
    <color name="uicc_title_text">#212121</color>
    
    <!-- Subtitle text color -->
    <color name="uicc_subtitle_text">#757575</color>
</resources>
```

**Examples:**

High contrast:
```xml
<color name="uicc_title_text">#000000</color>
<color name="uicc_subtitle_text">#424242</color>
```

Soft colors:
```xml
<color name="uicc_title_text">#424242</color>
<color name="uicc_subtitle_text">#9E9E9E</color>
```

Brand-themed:
```xml
<color name="uicc_title_text">#1A237E</color>
<color name="uicc_subtitle_text">#5C6BC0</color>
```

### Icon and Arrow Colors

Currently, icons use their original colors. To tint them:

**Option 1: Use tinted drawables**
```kotlin
val icon = AppCompatResources.getDrawable(context, R.drawable.ic_icon)?.apply {
    setTint(ContextCompat.getColor(context, R.color.your_color))
}

UICCListItem(
    title = "Item",
    icon = icon
)
```

**Option 2: Create tinted vector drawables**
```xml
<!-- res/drawable/ic_tinted_icon.xml -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/your_tint_color"
        android:pathData="M..."/>
</vector>
```

---

## Dimension Customization

Override dimension resources in `res/values/dimens.xml` to adjust sizes and spacing.

### Available Dimensions

```xml
<!-- res/values/dimens.xml -->
<resources>
    <!-- Item padding (internal spacing) -->
    <dimen name="uicc_item_padding">16dp</dimen>
    
    <!-- Icon size -->
    <dimen name="uicc_icon_size">24dp</dimen>
    
    <!-- Icon margin (space between icon and text) -->
    <dimen name="uicc_icon_margin">16dp</dimen>
    
    <!-- Title text size -->
    <dimen name="uicc_title_text_size">16sp</dimen>
    
    <!-- Subtitle text size -->
    <dimen name="uicc_subtitle_text_size">14sp</dimen>
    
    <!-- Arrow size -->
    <dimen name="uicc_arrow_size">24dp</dimen>
    
    <!-- Card elevation -->
    <dimen name="uicc_card_elevation">2dp</dimen>
    
    <!-- Card corner radius -->
    <dimen name="uicc_card_radius">8dp</dimen>
</resources>
```

### Compact Layout Example

For denser lists with less spacing:

```xml
<resources>
    <dimen name="uicc_item_padding">8dp</dimen>
    <dimen name="uicc_icon_size">20dp</dimen>
    <dimen name="uicc_icon_margin">12dp</dimen>
    <dimen name="uicc_title_text_size">14sp</dimen>
    <dimen name="uicc_subtitle_text_size">12sp</dimen>
    <dimen name="uicc_card_elevation">1dp</dimen>
    <dimen name="uicc_card_radius">4dp</dimen>
</resources>
```

### Spacious Layout Example

For more breathing room:

```xml
<resources>
    <dimen name="uicc_item_padding">24dp</dimen>
    <dimen name="uicc_icon_size">32dp</dimen>
    <dimen name="uicc_icon_margin">20dp</dimen>
    <dimen name="uicc_title_text_size">18sp</dimen>
    <dimen name="uicc_subtitle_text_size">15sp</dimen>
    <dimen name="uicc_card_elevation">4dp</dimen>
    <dimen name="uicc_card_radius">12dp</dimen>
</resources>
```

---

## Text Styling

### Font Family

To use custom fonts, override the text appearance styles.

**Step 1: Add font resources**

Place font files in `res/font/`:
```
res/
└── font/
    ├── roboto_regular.ttf
    ├── roboto_bold.ttf
    └── custom_font.ttf
```

**Step 2: Create text appearance styles**

```xml
<!-- res/values/styles.xml -->
<resources>
    <style name="UICC.TitleTextStyle">
        <item name="android:fontFamily">@font/roboto_bold</item>
        <item name="android:textSize">@dimen/uicc_title_text_size</item>
        <item name="android:textColor">@color/uicc_title_text</item>
    </style>
    
    <style name="UICC.SubtitleTextStyle">
        <item name="android:fontFamily">@font/roboto_regular</item>
        <item name="android:textSize">@dimen/uicc_subtitle_text_size</item>
        <item name="android:textColor">@color/uicc_subtitle_text</item>
    </style>
</resources>
```

**Note:** Currently, the library uses default TextView styling. For full font customization, you may need to modify the layout file (see Layout Customization below).

### Text Alignment

To change text alignment, modify the layout file:

```xml
<!-- In uicc_list_item.xml -->
<TextView
    android:id="@+id/tvTitle"
    android:layout_width="0dp"
    android:layout_height="wrap_content"
    android:gravity="center_vertical|start"
    android:textAlignment="viewStart" />
```

Options:
- `start` - Left-aligned (LTR) / Right-aligned (RTL)
- `center` - Centered
- `end` - Right-aligned (LTR) / Left-aligned (RTL)

---

## Layout Customization

For advanced customization, you can modify the item layout.

### Step 1: Copy Layout File

Copy `uicc_list_item.xml` from the library to your project:

**From:**
```
uicc-library/src/main/res/layout/uicc_list_item.xml
```

**To:**
```
YourApp/src/main/res/layout/uicc_list_item.xml
```

### Step 2: Modify Layout

The default layout structure:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.cardview.widget.CardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/cardView"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="4dp"
    app:cardCornerRadius="@dimen/uicc_card_radius"
    app:cardElevation="@dimen/uicc_card_elevation">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="@dimen/uicc_item_padding"
        android:gravity="center_vertical">

        <!-- Icon -->
        <ImageView
            android:id="@+id/ivIcon"
            android:layout_width="@dimen/uicc_icon_size"
            android:layout_height="@dimen/uicc_icon_size"
            android:layout_marginEnd="@dimen/uicc_icon_margin"
            android:visibility="gone" />

        <!-- Text Container -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <!-- Title -->
            <TextView
                android:id="@+id/tvTitle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textSize="@dimen/uicc_title_text_size"
                android:textColor="@color/uicc_title_text" />

            <!-- Subtitle -->
            <TextView
                android:id="@+id/tvSubtitle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textSize="@dimen/uicc_subtitle_text_size"
                android:textColor="@color/uicc_subtitle_text"
                android:visibility="gone" />
        </LinearLayout>

        <!-- Arrow -->
        <ImageView
            android:id="@+id/ivArrow"
            android:layout_width="@dimen/uicc_arrow_size"
            android:layout_height="@dimen/uicc_arrow_size"
            android:src="@drawable/ic_arrow_right"
            android:visibility="gone" />

    </LinearLayout>

</androidx.cardview.widget.CardView>
```

### Customization Examples

#### Example 1: Add Divider Between Items

```xml
<CardView ...>
    <LinearLayout ...>
        <!-- Existing content -->
        
        <!-- Divider at bottom -->
        <View
            android:layout_width="match_parent"
            android:layout_height="1dp"
            android:background="#E0E0E0"
            android:layout_marginTop="8dp" />
    </LinearLayout>
</CardView>
```

#### Example 2: Add Badge/Counter

```xml
<LinearLayout ...>
    <!-- Icon -->
    <ImageView ... />
    
    <!-- Text Container -->
    <LinearLayout ...>
        <TextView android:id="@+id/tvTitle" ... />
        <TextView android:id="@+id/tvSubtitle" ... />
    </LinearLayout>
    
    <!-- Badge -->
    <TextView
        android:id="@+id/tvBadge"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/badge_background"
        android:textColor="@android:color/white"
        android:padding="4dp"
        android:layout_marginEnd="8dp" />
    
    <!-- Arrow -->
    <ImageView ... />
</LinearLayout>
```

Then update the adapter to show badge:

```kotlin
// In custom adapter
holder.tvBadge.text = item.tag as? String ?: ""
holder.tvBadge.visibility = if (item.tag != null) View.VISIBLE else View.GONE
```

#### Example 3: Two-Line Title

```xml
<TextView
    android:id="@+id/tvTitle"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:maxLines="2"
    android:ellipsize="end"
    android:textSize="@dimen/uicc_title_text_size" />
```

#### Example 4: Remove Card Background

Replace CardView with simple LinearLayout:

```xml
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="@dimen/uicc_item_padding"
    android:background="?attr/selectableItemBackground">
    
    <!-- Content without card -->
    
</LinearLayout>
```

---

## Advanced Customization

### Custom Adapter

For complete control, create a custom adapter by extending `UICCListAdapter`.

```kotlin
class CustomAdapter(
    items: List<UICCListItem>,
    onItemClick: ((UICCListItem, Int) -> Unit)? = null
) : UICCListAdapter(items, onItemClick) {

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        
        val item = items[position]
        
        // Custom logic
        when (item.id) {
            "special_item" -> {
                holder.cardView.setCardBackgroundColor(Color.YELLOW)
            }
            else -> {
                // Default behavior
            }
        }
    }
}
```

**Note:** This requires modifying `UICCListView` to use your custom adapter.

### Custom ListView

Extend `UICCListView` for additional functionality:

```kotlin
class EnhancedListView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : UICCListView(context, attrs, defStyleAttr) {

    fun enableSwipeToDelete() {
        // Add swipe-to-delete functionality
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.Callback() {
            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                return makeMovementFlags(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                removeItem(position)
            }
        })
        
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
```

### Theme-Aware Colors

Support both light and dark themes:

```xml
<!-- res/values/colors.xml (Light theme) -->
<resources>
    <color name="uicc_item_background">#FFFFFF</color>
    <color name="uicc_item_background_selected">#E3F2FD</color>
    <color name="uicc_title_text">#212121</color>
    <color name="uicc_subtitle_text">#757575</color>
</resources>

<!-- res/values-night/colors.xml (Dark theme) -->
<resources>
    <color name="uicc_item_background">#1E1E1E</color>
    <color name="uicc_item_background_selected">#2C3E50</color>
    <color name="uicc_title_text">#FFFFFF</color>
    <color name="uicc_subtitle_text">#B0B0B0</color>
</resources>
```

### Dynamic Theming

Change colors programmatically:

```kotlin
fun applyCustomTheme(listView: UICCListView, primaryColor: Int) {
    // This would require exposing internal adapter
    // or creating a custom implementation
    
    // Alternative: Use resource overrides
    val context = listView.context
    val typedValue = TypedValue()
    context.theme.resolveAttribute(android.R.attr.colorPrimary, typedValue, true)
    val themeColor = typedValue.data
    
    // Apply to items with tags or custom properties
}
```

---

## Best Practices

### 1. Consistency
- Use consistent colors across your app
- Maintain proper contrast ratios for accessibility
- Follow Material Design guidelines

### 2. Performance
- Avoid complex layouts in list items
- Use vector drawables instead of PNGs when possible
- Keep item height reasonable (48-72dp recommended)

### 3. Accessibility
- Ensure sufficient color contrast (WCAG AA standard)
- Provide content descriptions for icons
- Support dynamic text sizing

```xml
<TextView
    android:id="@+id/tvTitle"
    android:importantForAccessibility="yes"
    android:textSize="@dimen/uicc_title_text_size" />
```

### 4. RTL Support
- Use `start`/`end` instead of `left`/`right`
- Test with RTL languages (Arabic, Hebrew)

```xml
<ImageView
    android:layout_marginEnd="16dp"  <!-- Not layout_marginRight -->
    ... />
```

### 5. Responsive Design
- Test on different screen sizes
- Use dp/sp units (not px)
- Consider tablet layouts

---

## Common Customization Scenarios

### Scenario 1: Automotive HMI Style

```xml
<resources>
    <!-- Large, high-contrast for car display -->
    <dimen name="uicc_item_padding">24dp</dimen>
    <dimen name="uicc_icon_size">48dp</dimen>
    <dimen name="uicc_title_text_size">20sp</dimen>
    <dimen name="uicc_subtitle_text_size">16sp</dimen>
    
    <color name="uicc_item_background">#1A1A1A</color>
    <color name="uicc_item_background_selected">#FF6F00</color>
    <color name="uicc_title_text">#FFFFFF</color>
    <color name="uicc_subtitle_text">#CCCCCC</color>
</resources>
```

### Scenario 2: Minimalist Design

```xml
<resources>
    <!-- Clean, minimal appearance -->
    <dimen name="uicc_item_padding">12dp</dimen>
    <dimen name="uicc_icon_size">20dp</dimen>
    <dimen name="uicc_card_elevation">0dp</dimen>
    <dimen name="uicc_card_radius">0dp</dimen>
    
    <color name="uicc_item_background">#FFFFFF</color>
    <color name="uicc_item_background_selected">#F5F5F5</color>
    <color name="uicc_title_text">#333333</color>
    <color name="uicc_subtitle_text">#999999</color>
</resources>
```

### Scenario 3: Corporate Brand

```xml
<resources>
    <!-- Match company brand colors -->
    <color name="uicc_item_background">#FAFAFA</color>
    <color name="uicc_item_background_selected">#E8F5E9</color>
    <color name="uicc_title_text">#1B5E20</color>
    <color name="uicc_subtitle_text">#4CAF50</color>
</resources>
```

---

## Troubleshooting Customization

### Issue: Colors not changing

**Solution:**
1. Verify resource names match exactly
2. Clean and rebuild project
3. Check for typos in color values
4. Ensure you're editing the correct `colors.xml`

### Issue: Dimensions not applying

**Solution:**
1. Verify dimension names match library defaults
2. Check that values are in `res/values/dimens.xml`
3. Rebuild project after changes
4. Restart Android Studio if needed

### Issue: Custom layout not used

**Solution:**
1. Ensure layout file is named exactly `uicc_list_item.xml`
2. Place it in `res/layout/` directory
3. The library will automatically use your version if it has the same name

---

For more examples, check out the [sample-app](../sample-app/) in the repository.
