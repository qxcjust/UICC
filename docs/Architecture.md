# Architecture Documentation

Technical architecture and design decisions for UICC Library.

## Table of Contents
- [Overview](#overview)
- [Component Architecture](#component-architecture)
- [Design Patterns](#design-patterns)
- [Data Flow](#data-flow)
- [Dependencies](#dependencies)
- [Performance Considerations](#performance-considerations)
- [Thread Safety](#thread-safety)
- [Extensibility](#extensibility)

---

## Overview

UICC Library follows the **Model-View-Adapter (MVA)** pattern, a variation of MVC specifically designed for RecyclerView-based list components in Android.

### High-Level Architecture

```
┌─────────────────────────────────────┐
│      Application Layer              │
│   (Your Activity/Fragment)          │
└──────────────┬──────────────────────┘
               │ uses
┌──────────────▼──────────────────────┐
│      UICC Library                   │
│                                     │
│  ┌─────────────────────────────┐   │
│  │    UICCListView (View)      │   │
│  │  - Custom ViewGroup         │   │
│  │  - Manages RecyclerView     │   │
│  │  - Public API surface       │   │
│  └──────────┬──────────────────┘   │
│             │ delegates to         │
│  ┌──────────▼──────────────────┐   │
│  │  UICCListAdapter (Adapter)  │   │
│  │  - Binds data to views      │   │
│  │  - Manages selection state  │   │
│  │  - Handles view recycling   │   │
│  └──────────┬──────────────────┘   │
│             │ displays              │
│  ┌──────────▼──────────────────┐   │
│  │  UICCListItem (Model)       │   │
│  │  - Immutable data class     │   │
│  │  - Contains item metadata   │   │
│  └─────────────────────────────┘   │
└─────────────────────────────────────┘
```

### Key Design Principles

1. **Encapsulation**: Internal complexity hidden behind simple API
2. **Immutability**: Data models are immutable (Kotlin data classes)
3. **Separation of Concerns**: Clear boundaries between View, Adapter, and Model
4. **Reusability**: Component can be used across multiple projects
5. **Customizability**: Easy to customize appearance and behavior

---

## Component Architecture

### 1. UICCListView (View Layer)

**Location:** `com.uicc.library.UICCListView`  
**Type:** Custom ViewGroup (extends FrameLayout)  
**Responsibility:** Public API and user interaction management

#### Structure
```kotlin
class UICCListView : FrameLayout {
    private var recyclerView: RecyclerView
    private var adapter: UICCListAdapter
    private var onItemClickListener: ((UICCListItem, Int) -> Unit)?
    
    // Public methods
    fun setItems(items: List<UICCListItem>)
    fun setOnItemClickListener(listener: ...)
    fun getSelectedItem(): UICCListItem?
    // ...
}
```

#### Responsibilities
- Initialize and configure RecyclerView
- Create and manage UICCListAdapter instance
- Provide high-level API for application code
- Handle user interactions (clicks, selections)
- Manage empty state views
- Coordinate with adapter for data updates

#### Initialization Flow
```
UICCListView Constructor
    ↓
Create RecyclerView instance
    ↓
Set LinearLayoutManager
    ↓
Create UICCListAdapter
    ↓
Set adapter to RecyclerView
    ↓
Add RecyclerView as child view
```

---

### 2. UICCListAdapter (Adapter Layer)

**Location:** `com.uicc.library.adapter.UICCListAdapter`  
**Type:** RecyclerView.Adapter  
**Responsibility:** Data binding and view management

#### Structure
```kotlin
class UICCListAdapter : RecyclerView.Adapter<UICCListAdapter.ViewHolder> {
    private var items: List<UICCListItem>
    private var selectedPosition: Int = -1
    private val onItemClick: ((UICCListItem, Int) -> Unit)?
    
    inner class ViewHolder(view: View) {
        val cardView: CardView
        val ivIcon: ImageView
        val tvTitle: TextView
        val tvSubtitle: TextView
        val ivArrow: ImageView
    }
    
    override fun onCreateViewHolder(...): ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int)
    override fun getItemCount(): Int
    
    fun updateItems(newItems: List<UICCListItem>)
    fun getSelectedItem(): UICCListItem?
    fun clearSelection()
}
```

#### Responsibilities
- Inflate and bind list item layouts
- Manage view holder recycling
- Track and update selection state
- Handle click events
- Notify RecyclerView of data changes
- Apply visual states (selected, normal)

#### ViewHolder Pattern
```
ViewHolder Creation (onCreateViewHolder)
    ↓
Inflate uicc_list_item.xml
    ↓
Find and cache view references
    ↓
Return ViewHolder

View Binding (onBindViewHolder)
    ↓
Get UICCListItem for position
    ↓
Bind title, subtitle, icon, arrow
    ↓
Apply selection state styling
    ↓
Set click listener
```

---

### 3. UICCListItem (Model Layer)

**Location:** `com.uicc.library.model.UICCListItem`  
**Type:** Kotlin data class  
**Responsibility:** Data representation

#### Structure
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

#### Characteristics
- **Immutable**: All properties are `val` (read-only)
- **Default values**: All properties have sensible defaults
- **Flexible**: Supports various content types via `tag`
- **Serializable-friendly**: Can be easily serialized if needed

#### Benefits of Immutability
- Thread-safe by default
- Predictable state
- Easy to reason about
- Simplifies debugging
- Enables functional programming patterns

---

## Design Patterns

### 1. Model-View-Adapter (MVA)

**Purpose:** Separate data, presentation, and binding logic

**Implementation:**
- **Model**: `UICCListItem` - Pure data structure
- **View**: `UICCListView` - UI component and user interaction
- **Adapter**: `UICCListAdapter` - Bridges model and view

**Benefits:**
- Clear separation of concerns
- Easy to test each layer independently
- Flexible - can swap adapters or views
- Follows Android best practices

---

### 2. ViewHolder Pattern

**Purpose:** Efficient view recycling in RecyclerView

**Implementation:**
```kotlin
class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    val cardView: CardView = view.findViewById(R.id.cardView)
    val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
    val tvTitle: TextView = view.findViewById(R.id.tvTitle)
    val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle)
    val ivArrow: ImageView = view.findViewById(R.id.ivArrow)
}
```

**Benefits:**
- Avoids repeated `findViewById()` calls
- Improves scrolling performance
- Reduces memory allocations
- Standard Android pattern

---

### 3. Observer Pattern

**Purpose:** Notify listeners of user interactions

**Implementation:**
```kotlin
// In UICCListView
private var onItemClickListener: ((UICCListItem, Int) -> Unit)? = null

fun setOnItemClickListener(listener: (UICCListItem, Int) -> Unit) {
    onItemClickListener = listener
}

// When item clicked
onItemClickListener?.invoke(item, position)
```

**Benefits:**
- Decouples event source from handlers
- Multiple observers can listen (if needed)
- Clean callback mechanism
- Follows reactive programming principles

---

### 4. Factory Pattern (Implicit)

**Purpose:** Create list items with consistent structure

**Usage:**
```kotlin
// Client code creates items using constructor
val item = UICCListItem(
    id = "1",
    title = "Item",
    // ...
)
```

**Benefits:**
- Simple object creation
- Type safety
- IDE support (autocomplete, type checking)
- No complex factory classes needed

---

### 5. Strategy Pattern (Potential)

**Purpose:** Allow customization of adapter behavior

**Current State:** Not fully implemented, but architecture supports it

**Future Enhancement:**
```kotlin
interface ItemBindingStrategy {
    fun bind(holder: ViewHolder, item: UICCListItem)
}

class DefaultBindingStrategy : ItemBindingStrategy { ... }
class CustomBindingStrategy : ItemBindingStrategy { ... }
```

---

## Data Flow

### Setting Items

```
Application Code
    ↓
listView.setItems(items)
    ↓
UICCListView receives List<UICCListItem>
    ↓
Calls adapter.updateItems(items)
    ↓
UICCListAdapter updates internal items list
    ↓
Clears selection state (selectedPosition = -1)
    ↓
Calls notifyDataSetChanged()
    ↓
RecyclerView refreshes all visible items
    ↓
onBindViewHolder() called for each visible position
    ↓
Views updated with new data
```

### Handling Clicks

```
User taps list item
    ↓
ViewHolder.itemView onClickListener triggered
    ↓
UICCListAdapter receives click
    ↓
Updates selectedPosition
    ↓
Notifies RecyclerView of position changes
    ↓
Previous selection cleared (notifyItemChanged)
    ↓
New selection highlighted (notifyItemChanged)
    ↓
Callback invoked: onItemClick(item, position)
    ↓
UICCListView receives callback
    ↓
Invokes onItemClickListener lambda
    ↓
Application code handles the click
```

### Getting Selected Item

```
Application calls listView.getSelectedItem()
    ↓
UICCListView delegates to adapter.getSelectedItem()
    ↓
UICCListAdapter checks selectedPosition
    ↓
If valid (-1 < position < items.size):
    Returns items[selectedPosition]
Else:
    Returns null
    ↓
Result returned to application
```

---

## Dependencies

### Direct Dependencies

```gradle
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.cardview:cardview:1.0.0'
```

### Dependency Rationale

| Dependency | Purpose | Why This Version |
|------------|---------|------------------|
| core-ktx | Kotlin extensions for Android | Latest stable, Kotlin 1.9 compatible |
| appcompat | Backward compatibility | Material Design support, theme handling |
| material | Material Design components | CardView styling, modern UI |
| recyclerview | Efficient list display | Core functionality, well-tested |
| cardview | Card-based item layout | Visual appeal, elevation support |

### Transitive Dependencies

These are pulled in automatically:
- `androidx.annotation` - Nullability annotations
- `androidx.collection` - Collection utilities
- `androidx.lifecycle` - Lifecycle awareness (via appcompat)

### Minimum SDK Requirements

- **Minimum SDK**: 21 (Android 5.0 Lollipop)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34

**Rationale for API 21:**
- Covers ~95% of active Android devices
- Material Design components available
- RecyclerView stable and performant
- Good balance of features vs. coverage

---

## Performance Considerations

### 1. View Recycling

**Mechanism:** RecyclerView's built-in view recycling

**Impact:**
- Only visible items + buffer are in memory
- Typical buffer: 2-3 items above/below viewport
- For 10-item visible list: ~15 ViewHolders in memory

**Best Practice:**
```kotlin
// RecyclerView handles this automatically
// No manual intervention needed
```

---

### 2. Diffing and Updates

**Current Approach:** `notifyDataSetChanged()`

**Pros:**
- Simple implementation
- Works for all change types
- Guarantees full refresh

**Cons:**
- Less efficient than granular updates
- No animations
- Refreshes all visible items

**Optimization Opportunity:**
```kotlin
// Future enhancement: Use DiffUtil
fun updateItems(newItems: List<UICCListItem>) {
    val diffCallback = object : DiffUtil.Callback() {
        override fun getOldListSize() = items.size
        override fun getNewListSize() = newItems.size
        
        override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean {
            return items[oldPos].id == newItems[newPos].id
        }
        
        override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
            return items[oldPos] == newItems[newPos]
        }
    }
    
    val diffResult = DiffUtil.calculateDiff(diffCallback)
    items = newItems
    diffResult.dispatchUpdatesTo(this)
}
```

**Benefits of DiffUtil:**
- Only updates changed items
- Enables animations
- Better performance for large lists
- Smoother user experience

---

### 3. Memory Management

**Memory Usage per Item:**
- ViewHolder: ~2-4 KB (view references)
- UICCListItem: ~100-500 bytes (depending on content)
- Drawable icons: Variable (vector: ~1-5 KB, bitmap: larger)

**For 1000 items:**
- Models: ~100-500 KB
- Active ViewHolders: ~30-60 KB (15 items × 2-4 KB)
- Total: ~130-560 KB (very reasonable)

**Optimization Tips:**
```kotlin
// Use vector drawables instead of bitmaps
iconResId = R.drawable.ic_vector_icon  // Good
iconResId = R.drawable.ic_bitmap_png   // Avoid for many items

// Reuse drawables when possible
val sharedIcon = ContextCompat.getDrawable(context, R.drawable.ic_common)
items.map { it.copy(icon = sharedIcon) }

// Avoid storing large objects in tag
item.tag = SmallDataClass(...)  // Good
item.tag = LargeBitmapObject     // Bad
```

---

### 4. Layout Complexity

**Current Layout Hierarchy:**
```
CardView (1)
  └─ LinearLayout (1)
      ├─ ImageView (icon)
      ├─ LinearLayout (text container)
      │   ├─ TextView (title)
      │   └─ TextView (subtitle)
      └─ ImageView (arrow)
Total: 7 views per item
```

**Performance Impact:**
- Moderate complexity
- Acceptable for most use cases
- Could be optimized with ConstraintLayout

**Optimization (Future):**
```xml
<!-- Flatten hierarchy with ConstraintLayout -->
<androidx.cardview.widget.CardView>
    <androidx.constraintlayout.widget.ConstraintLayout>
        <ImageView android:id="@+id/ivIcon" ... />
        <TextView android:id="@+id/tvTitle" ... />
        <TextView android:id="@+id/tvSubtitle" ... />
        <ImageView android:id="@+id/ivArrow" ... />
    </androidx.constraintlayout.widget.ConstraintLayout>
</androidx.cardview.widget.CardView>
```

**Benefits:**
- Reduced view count (5 views)
- Faster layout passes
- Better measure/layout performance

---

### 5. Recommended Limits

| Metric | Recommended | Maximum | Notes |
|--------|-------------|---------|-------|
| Visible items | 5-15 | 20-30 | Depends on screen size |
| Total items | < 1000 | 5000+ | Use pagination for more |
| Icon size | 24-48 dp | 96 dp | Larger = more memory |
| Item height | 48-72 dp | 120 dp | Affects visible count |
| Update frequency | < 10/sec | As needed | Batch updates when possible |

---

## Thread Safety

### Main Thread Requirement

**Rule:** All public API methods must be called from the main (UI) thread.

**Why:**
- View operations require UI thread
- RecyclerView is not thread-safe
- Android framework enforcement

**Correct Usage:**
```kotlin
// From Activity/Fragment (already on UI thread)
listView.setItems(items)  // ✅

// From background thread
runOnUiThread {
    listView.setItems(items)  // ✅
}

// With Coroutines
lifecycleScope.launch(Dispatchers.Main) {
    listView.setItems(items)  // ✅
}
```

**Incorrect Usage:**
```kotlin
// From background thread without switching
thread {
    listView.setItems(items)  // ❌ CRASH!
}

// With wrong dispatcher
lifecycleScope.launch(Dispatchers.IO) {
    listView.setItems(items)  // ❌ CRASH!
}
```

---

### Internal Thread Safety

**UICCListItem (Model):**
- ✅ Thread-safe (immutable data class)
- Can be created on any thread
- Can be passed between threads safely

**UICCListAdapter:**
- ⚠️ Not thread-safe
- Must be accessed from UI thread only
- Internal state (selectedPosition) not synchronized

**UICCListView:**
- ⚠️ Not thread-safe
- Delegates to adapter (UI thread only)
- View operations require UI thread

---

### Async Data Loading Pattern

**Recommended approach:**
```kotlin
class MyActivity : AppCompatActivity() {
    
    private val viewModel: MyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Observe LiveData (automatically on UI thread)
        viewModel.items.observe(this) { items ->
            listView.setItems(items)  // ✅ Safe
        }
        
        // Trigger async load
        viewModel.loadItems()
    }
}

class MyViewModel : ViewModel() {
    
    private val _items = MutableLiveData<List<UICCListItem>>()
    val items: LiveData<List<UICCListItem>> = _items

    fun loadItems() {
        viewModelScope.launch(Dispatchers.IO) {
            // Background work
            val data = repository.fetchItems()
            
            // Transform to UICCListItem
            val items = data.map { /* ... */ }
            
            // Post to main thread
            withContext(Dispatchers.Main) {
                _items.value = items  // ✅ Observed on UI thread
            }
        }
    }
}
```

---

## Extensibility

### Extension Points

#### 1. Custom Item Types

**Approach:** Use `tag` property for custom data

```kotlin
data class CustomData(val value: Int, val label: String)

val item = UICCListItem(
    title = "Custom Item",
    tag = CustomData(42, "Answer")
)

// Retrieve later
listView.setOnItemClickListener { item, _ ->
    val data = item.tag as? CustomData
    data?.let {
        Log.d("UICC", "Value: ${it.value}, Label: ${it.label}")
    }
}
```

---

#### 2. Custom Adapter

**Approach:** Extend UICCListAdapter

```kotlin
class CustomAdapter(
    items: List<UICCListItem>,
    onItemClick: ((UICCListItem, Int) -> Unit)? = null
) : UICCListAdapter(items, onItemClick) {

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        
        // Add custom behavior
        val item = items[position]
        if (item.id.startsWith("special_")) {
            holder.cardView.setCardBackgroundColor(Color.YELLOW)
        }
    }
}
```

**Limitation:** Requires modifying UICCListView to use custom adapter

---

#### 3. Custom ListView

**Approach:** Extend UICCListView

```kotlin
class EnhancedListView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : UICCListView(context, attrs, defStyleAttr) {

    fun enablePullToRefresh() {
        // Add SwipeRefreshLayout
        val swipeRefresh = SwipeRefreshLayout(context)
        // ... setup refresh logic
    }

    fun enableSwipeActions() {
        // Add ItemTouchHelper for swipe-to-delete
        val callback = object : ItemTouchHelper.Callback() {
            // ... implement swipe logic
        }
        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }
}
```

---

#### 4. Custom Layout

**Approach:** Override layout resource

**Step 1:** Copy `uicc_list_item.xml` to your project

**Step 2:** Modify as needed

**Step 3:** Library will use your version automatically (same filename)

**Example - Add badge:**
```xml
<!-- Your res/layout/uicc_list_item.xml -->
<LinearLayout ...>
    <!-- Existing views -->
    
    <!-- Add badge -->
    <TextView
        android:id="@+id/tvBadge"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:background="@drawable/badge_bg"
        android:textColor="@android:color/white" />
</LinearLayout>
```

---

#### 5. Custom Styling

**Approach:** Override resources

```xml
<!-- Your res/values/colors.xml -->
<resources>
    <color name="uicc_item_background">#YOUR_COLOR</color>
    <color name="uicc_item_background_selected">#YOUR_COLOR</color>
    <color name="uicc_title_text">#YOUR_COLOR</color>
    <color name="uicc_subtitle_text">#YOUR_COLOR</color>
</resources>

<!-- Your res/values/dimens.xml -->
<resources>
    <dimen name="uicc_item_padding">YOUR_VALUE</dimen>
    <dimen name="uicc_icon_size">YOUR_VALUE</dimen>
    <dimen name="uicc_title_text_size">YOUR_VALUE</dimen>
</resources>
```

Library automatically uses your overridden values.

---

### Future Enhancement Ideas

1. **Multiple Selection Mode**
   - Track multiple selected positions
   - Visual indicators for all selected items
   - API: `getSelectedItems(): List<UICCListItem>`

2. **Drag and Drop**
   - ItemTouchHelper integration
   - Reorder items via drag
   - Callback for reorder events

3. **Swipe Actions**
   - Swipe left/right for actions
   - Configurable swipe behaviors
   - Undo support

4. **Animations**
   - Item add/remove animations
   - Transition animations
   - Custom interpolators

5. **Header/Footer Support**
   - Multiple view types
   - Sticky headers
   - Section dividers

6. **Search/Filter**
   - Built-in search functionality
   - Filter predicates
   - Highlight matches

7. **Pagination**
   - Load more on scroll
   - Progress indicators
   - Infinite scroll support

8. **Accessibility Enhancements**
   - TalkBack support
   - Content descriptions
   - Keyboard navigation

---

## Testing Strategy

### Unit Tests

**Test Model:**
```kotlin
@Test
fun `UICCListItem should be immutable`() {
    val item = UICCListItem(id = "1", title = "Test")
    assertEquals("1", item.id)
    assertEquals("Test", item.title)
}

@Test
fun `UICCListItem copy should create new instance`() {
    val original = UICCListItem(id = "1", title = "Original")
    val modified = original.copy(title = "Modified")
    
    assertNotEquals(original, modified)
    assertEquals("Original", original.title)
    assertEquals("Modified", modified.title)
}
```

**Test Adapter:**
```kotlin
@Test
fun `Adapter should return correct item count`() {
    val items = listOf(
        UICCListItem(title = "Item 1"),
        UICCListItem(title = "Item 2")
    )
    val adapter = UICCListAdapter(items)
    
    assertEquals(2, adapter.itemCount)
}

@Test
fun `Adapter should track selection`() {
    val items = listOf(UICCListItem(title = "Item 1"))
    val adapter = UICCListAdapter(items)
    
    assertNull(adapter.getSelectedItem())
    
    // Simulate selection (would need to expose method or use reflection)
    // adapter.selectItem(0)
    // assertNotNull(adapter.getSelectedItem())
}
```

### Instrumentation Tests

```kotlin
@RunWith(AndroidJUnit4::class)
class UICCListViewTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testListDisplaysItems() {
        activityRule.scenario.onActivity { activity ->
            val listView = activity.findViewById<UICCListView>(R.id.listView)
            
            assertEquals(8, listView.getItems().size)
        }
    }

    @Test
    fun testItemClickTriggersCallback() {
        activityRule.scenario.onActivity { activity ->
            val listView = activity.findViewById<UICCListView>(R.id.listView)
            var clicked = false
            
            listView.setOnItemClickListener { _, _ ->
                clicked = true
            }
            
            // Simulate click on first item
            val recyclerView = listView.getChildAt(0) as RecyclerView
            val viewHolder = recyclerView.findViewHolderForAdapterPosition(0)
            viewHolder?.itemView?.performClick()
            
            assertTrue(clicked)
        }
    }
}
```

---

## Migration Guide

### From Version 0.x to 1.0

**Breaking Changes:**
- None (initial release)

**Deprecations:**
- None

**New Features:**
- Initial release with full feature set

---

### Future Version Planning

**Version 1.1.0 Planned:**
- DiffUtil support for better performance
- Animation support
- Bug fixes and optimizations

**Version 2.0.0 Planned:**
- Jetpack Compose version
- Breaking API changes for improved ergonomics
- Advanced theming system

---

## Conclusion

UICC Library provides a clean, maintainable architecture for list-based HMI components in Android applications. The MVA pattern ensures separation of concerns, while the use of Kotlin data classes and modern AndroidX libraries provides type safety and performance.

The architecture is designed to be:
- ✅ **Simple** - Easy to understand and use
- ✅ **Extensible** - Multiple extension points
- ✅ **Performant** - Efficient view recycling and memory usage
- ✅ **Maintainable** - Clear separation of concerns
- ✅ **Testable** - Each layer can be tested independently

For questions or contributions, see the [Contributing Guide](./Contributing-Guide.md).
