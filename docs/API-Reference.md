# API Reference

Complete documentation for all public APIs in the UICC Library.

## Table of Contents
- [UICCListView](#uicclistview)
- [UICCListItem](#uiccitem)
- [UICCListAdapter](#uicclistadapter)

---

## UICCListView

The main custom view component for displaying lists. This is a `FrameLayout` that wraps a `RecyclerView` to provide a simple, high-level API for list management.

### Package
```kotlin
package com.uicc.library
```

### Inheritance
```
android.view.View
  └─ android.view.ViewGroup
      └─ android.widget.FrameLayout
          └─ com.uicc.library.UICCListView
```

### Constructors

#### Constructor 1: Context Only
```kotlin
UICCListView(context: Context)
```

**Parameters:**
- `context`: The context in which the view is created

**Example:**
```kotlin
val listView = UICCListView(this)
```

#### Constructor 2: Context and Attributes
```kotlin
UICCListView(context: Context, attrs: AttributeSet?)
```

**Parameters:**
- `context`: The context in which the view is created
- `attrs`: Attribute set from XML layout

**Example (XML):**
```xml
<com.uicc.library.UICCListView
    android:id="@+id/listView"
    android:layout_width="match_parent"
    android:layout_height="match_parent" />
```

#### Constructor 3: Full Constructor
```kotlin
UICCListView(context: Context, attrs: AttributeSet?, defStyleAttr: Int)
```

**Parameters:**
- `context`: The context in which the view is created
- `attrs`: Attribute set from XML layout
- `defStyleAttr`: Default style attribute

---

### Public Methods

#### setItems
Sets the list data.

```kotlin
fun setItems(items: List<UICCListItem>)
```

**Parameters:**
- `items`: List of `UICCListItem` objects to display

**Returns:** `Unit`

**Example:**
```kotlin
val items = listOf(
    UICCListItem(title = "Item 1"),
    UICCListItem(title = "Item 2")
)
listView.setItems(items)
```

**Notes:**
- Replaces all existing items
- Clears any selection state
- Triggers full list refresh

---

#### getItems
Returns the current list items.

```kotlin
fun getItems(): List<UICCListItem>
```

**Returns:** `List<UICCListItem>` - Current list items (empty list if none)

**Example:**
```kotlin
val currentItems = listView.getItems()
Log.d("UICC", "Total items: ${currentItems.size}")
```

---

#### setOnItemClickListener
Sets a click listener for list items.

```kotlin
fun setOnItemClickListener(listener: (UICCListItem, Int) -> Unit)
```

**Parameters:**
- `listener`: Lambda function receiving:
  - `UICCListItem`: The clicked item
  - `Int`: The position in the list (0-based)

**Returns:** `Unit`

**Example:**
```kotlin
listView.setOnItemClickListener { item, position ->
    Log.d("UICC", "Clicked item at position $position: ${item.title}")
    
    when (item.id) {
        "settings" -> openSettings()
        "profile" -> openProfile()
    }
}
```

**Notes:**
- Can only have one listener at a time
- Setting a new listener replaces the previous one
- Listener is called after selection state is updated

---

#### clearSelection
Clears the currently selected item.

```kotlin
fun clearSelection()
```

**Returns:** `Unit`

**Example:**
```kotlin
// Clear selection when navigating away
override fun onPause() {
    super.onPause()
    listView.clearSelection()
}
```

**Notes:**
- Visually deselects the currently selected item
- Does not affect the data or trigger click listener
- Useful for resetting state

---

#### getSelectedItem
Returns the currently selected item.

```kotlin
fun getSelectedItem(): UICCListItem?
```

**Returns:** `UICCListItem?` - The selected item, or `null` if no item is selected

**Example:**
```kotlin
val selected = listView.getSelectedItem()
if (selected != null) {
    Log.d("UICC", "Selected: ${selected.title}")
} else {
    Log.d("UICC", "No item selected")
}
```

**Notes:**
- Returns `null` if no item has been clicked yet
- Selection persists until `clearSelection()` is called or new items are set

---

#### addItem
Adds a single item to the end of the list.

```kotlin
fun addItem(item: UICCListItem)
```

**Parameters:**
- `item`: The `UICCListItem` to add

**Returns:** `Unit`

**Example:**
```kotlin
val newItem = UICCListItem(
    id = "new_1",
    title = "New Item",
    subtitle = "Just added"
)
listView.addItem(newItem)
```

**Notes:**
- ⚠️ **Current Limitation**: This method has a known issue where it doesn't properly retrieve current items before adding. Consider using `setItems()` with a modified list instead.
- Appends to the end of the list
- Triggers full list refresh

**Workaround:**
```kotlin
val currentItems = mutableListOf<UICCListItem>()
currentItems.addAll(listView.getItems())
currentItems.add(newItem)
listView.setItems(currentItems)
```

---

#### removeItem
Removes an item at the specified position.

```kotlin
fun removeItem(position: Int)
```

**Parameters:**
- `position`: The index of the item to remove (0-based)

**Returns:** `Unit`

**Example:**
```kotlin
// Remove first item
listView.removeItem(0)

// Remove last item
val lastPosition = listView.getItems().size - 1
listView.removeItem(lastPosition)
```

**Notes:**
- ⚠️ **Current Limitation**: This method is not fully implemented. Use `setItems()` with a filtered list instead.
- Position must be valid (0 to size-1)

**Workaround:**
```kotlin
val currentItems = listView.getItems().toMutableList()
if (position in currentItems.indices) {
    currentItems.removeAt(position)
    listView.setItems(currentItems)
}
```

---

#### clearItems
Removes all items from the list.

```kotlin
fun clearItems()
```

**Returns:** `Unit`

**Example:**
```kotlin
// Clear all items
listView.clearItems()

// Verify list is empty
Log.d("UICC", "Item count: ${listView.getItems().size}") // 0
```

**Notes:**
- Also clears selection state
- Useful for refreshing with completely new data
- More efficient than setting empty list manually

---

#### showEmptyView
Displays a custom view when the list is empty.

```kotlin
fun showEmptyView(emptyView: View)
```

**Parameters:**
- `emptyView`: The view to display when list is empty

**Returns:** `Unit`

**Example:**
```kotlin
// Create empty state view
val emptyView = layoutInflater.inflate(R.layout.empty_state, listView, false)

// Show when no data
if (dataList.isEmpty()) {
    listView.showEmptyView(emptyView)
} else {
    listView.setItems(dataList)
}
```

**Notes:**
- Automatically shows/hides based on item count
- Empty view is added as a child of the ListView
- Remember to remove empty view when data arrives

**Better Pattern:**
```kotlin
fun updateList(newItems: List<UICCListItem>) {
    if (newItems.isEmpty()) {
        val emptyView = LayoutInflater.from(context)
            .inflate(R.layout.empty_state, listView, false)
        listView.showEmptyView(emptyView)
    } else {
        listView.setItems(newItems)
        // Remove empty view if it exists
        listView.removeView(emptyView)
    }
}
```

---

## UICCListItem

Data model representing a single list item. This is an immutable data class that holds all information needed to display a list item.

### Package
```kotlin
package com.uicc.library.model
```

### Class Definition
```kotlin
data class UICCListItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val icon: Drawable? = null,
    val iconResId: Int? = null,
    val showArrow: Boolean = false,
    val tag: Any? = null
)
```

### Properties

#### id
Unique identifier for the item.

**Type:** `String`  
**Default:** `""` (empty string)  
**Required:** No

**Usage:**
```kotlin
UICCListItem(
    id = "menu_home",
    title = "Home"
)
```

**Best Practices:**
- Use meaningful, unique IDs
- Helpful for identifying items in click handlers
- Can be used for analytics tracking

---

#### title
Main text displayed in the list item.

**Type:** `String`  
**Default:** `""` (empty string)  
**Required:** Yes (for meaningful display)

**Usage:**
```kotlin
UICCListItem(
    title = "Vehicle Settings"
)
```

**Notes:**
- Displayed in larger, bold font
- Should be concise and descriptive
- Supports all Unicode characters

---

#### subtitle
Secondary text displayed below the title.

**Type:** `String?` (nullable)  
**Default:** `null`  
**Required:** No

**Usage:**
```kotlin
UICCListItem(
    title = "Climate Control",
    subtitle = "Temperature: 22°C, Fan: Auto"
)
```

**Notes:**
- Displayed in smaller, lighter font
- Hidden if `null` or empty
- Great for providing additional context

---

#### icon
Icon displayed on the left side as a `Drawable`.

**Type:** `Drawable?` (nullable)  
**Default:** `null`  
**Required:** No

**Usage:**
```kotlin
val icon = ContextCompat.getDrawable(context, R.drawable.ic_settings)
UICCListItem(
    title = "Settings",
    icon = icon
)
```

**Notes:**
- Takes precedence over `iconResId` if both are provided
- Useful for dynamic icons loaded at runtime
- Recommended size: 24x24 dp

---

#### iconResId
Icon resource ID displayed on the left side.

**Type:** `Int?` (nullable)  
**Default:** `null`  
**Required:** No

**Usage:**
```kotlin
UICCListItem(
    title = "Navigation",
    iconResId = R.drawable.ic_navigation
)
```

**Notes:**
- Simpler than using `icon` Drawable
- Resource is loaded automatically
- Set to `0` or `null` to hide icon

---

#### showArrow
Whether to display a trailing arrow indicator.

**Type:** `Boolean`  
**Default:** `false`  
**Required:** No

**Usage:**
```kotlin
UICCListItem(
    title = "Advanced Settings",
    showArrow = true  // Shows ">" arrow on right
)
```

**Notes:**
- Typically used for navigable items
- Arrow appears on the right side
- Visual cue that tapping will navigate

---

#### tag
Custom data attachment for the item.

**Type:** `Any?` (nullable)  
**Default:** `null`  
**Required:** No

**Usage:**
```kotlin
data class VehicleConfig(val temp: Int, val fanSpeed: Int)

UICCListItem(
    title = "Climate Control",
    tag = VehicleConfig(temp = 22, fanSpeed = 3)
)

// Later, retrieve the tag
listView.setOnItemClickListener { item, _ ->
    val config = item.tag as? VehicleConfig
    config?.let {
        applyClimateSettings(it.temp, it.fanSpeed)
    }
}
```

**Notes:**
- Can store any object type
- Useful for associating business logic data
- Must cast to appropriate type when retrieving
- Not serialized or persisted

---

### Data Class Features

As a Kotlin data class, `UICCListItem` automatically provides:

- `equals()` and `hashCode()` based on all properties
- `toString()` for easy debugging
- `copy()` for creating modified copies
- Component functions (`component1()`, `component2()`, etc.)

**Example using copy():**
```kotlin
val original = UICCListItem(
    id = "1",
    title = "Original",
    subtitle = "First"
)

val modified = original.copy(
    title = "Modified",
    subtitle = "Updated"
)
```

---

## UICCListAdapter

Internal RecyclerView adapter that manages the list items. Usually not accessed directly by library users, but documented for advanced customization.

### Package
```kotlin
package com.uicc.library.adapter
```

### Class Definition
```kotlin
class UICCListAdapter(
    private var items: List<UICCListItem>,
    private val onItemClick: ((UICCListItem, Int) -> Unit)? = null
) : RecyclerView.Adapter<UICCListAdapter.ViewHolder>()
```

### Constructor Parameters

#### items
Initial list of items to display.

**Type:** `List<UICCListItem>`

#### onItemClick
Optional click callback.

**Type:** `((UICCListItem, Int) -> Unit)?`

---

### Public Methods

#### updateItems
Updates the adapter's data set.

```kotlin
fun updateItems(newItems: List<UICCListItem>)
```

**Parameters:**
- `newItems`: New list of items

**Notes:**
- Called internally by `UICCListView.setItems()`
- Clears selection state
- Triggers `notifyDataSetChanged()`

---

#### getSelectedItem
Gets the currently selected item.

```kotlin
fun getSelectedItem(): UICCListItem?
```

**Returns:** Selected item or `null`

**Notes:**
- Called internally by `UICCListView.getSelectedItem()`

---

#### clearSelection
Clears the selection state.

```kotlin
fun clearSelection()
```

**Notes:**
- Called internally by `UICCListView.clearSelection()`
- Triggers UI update for previously selected item

---

### ViewHolder

Internal holder class for list item views.

```kotlin
class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val cardView: CardView
    val ivIcon: ImageView
    val tvTitle: TextView
    val tvSubtitle: TextView
    val ivArrow: ImageView
}
```

**Notes:**
- Not intended for direct use
- Views are bound automatically by the adapter

---

## Usage Patterns

### Pattern 1: Basic List
```kotlin
val items = listOf(
    UICCListItem(title = "Item 1"),
    UICCListItem(title = "Item 2"),
    UICCListItem(title = "Item 3")
)
listView.setItems(items)
```

### Pattern 2: Rich List Items
```kotlin
val items = listOf(
    UICCListItem(
        id = "nav_001",
        title = "Navigation",
        subtitle = "Set destination",
        iconResId = R.drawable.ic_nav,
        showArrow = true,
        tag = NavigationData()
    )
)
```

### Pattern 3: Dynamic Updates
```kotlin
// Add item
val mutableList = listView.getItems().toMutableList()
mutableList.add(newItem)
listView.setItems(mutableList)

// Remove item
mutableList.removeAt(position)
listView.setItems(mutableList)

// Update item
val updatedItem = oldItem.copy(title = "New Title")
val index = mutableList.indexOf(oldItem)
if (index >= 0) {
    mutableList[index] = updatedItem
    listView.setItems(mutableList)
}
```

### Pattern 4: Selection Management
```kotlin
// Track selection
var selectedItem: UICCListItem? = null

listView.setOnItemClickListener { item, position ->
    selectedItem = item
    Log.d("UICC", "Selected: ${item.title}")
}

// Get current selection
val current = listView.getSelectedItem()

// Clear selection
listView.clearSelection()
selectedItem = null
```

---

## Thread Safety

⚠️ **Important:** All public methods must be called from the main (UI) thread.

**Correct:**
```kotlin
runOnUiThread {
    listView.setItems(items)
}
```

**Incorrect:**
```kotlin
// Don't do this from background thread
thread {
    listView.setItems(items) // ❌ Will crash
}
```

If you need to update from a background thread:
```kotlin
lifecycleScope.launch(Dispatchers.Main) {
    listView.setItems(items)
}
```

---

## Error Handling

The library does not throw exceptions for normal operations. However:

- Invalid positions in `removeItem()` are silently ignored
- Null items in the list may cause unexpected behavior
- Always ensure items have valid data

**Defensive Programming:**
```kotlin
// Validate before removing
if (position in 0 until listView.getItems().size) {
    listView.removeItem(position)
}

// Check for null
listView.getSelectedItem()?.let { item ->
    // Safe to use item
}
```

---

## Performance Tips

1. **Limit List Size**: Keep visible items under 1000 for smooth scrolling
2. **Reuse Items**: Use `copy()` to modify existing items instead of creating new ones
3. **Lazy Loading**: Load icons asynchronously if they're large or remote
4. **Avoid Frequent Updates**: Batch changes instead of updating one item at a time

---

For more examples, see the [Examples](./Examples.md) documentation.
