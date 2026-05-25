# Code Examples

Complete code examples demonstrating various use cases for UICC Library.

## Table of Contents
- [Basic Examples](#basic-examples)
- [Intermediate Examples](#intermediate-examples)
- [Advanced Examples](#advanced-examples)
- [Real-World Scenarios](#real-world-scenarios)

---

## Basic Examples

### Example 1: Simple Menu List

A basic menu with icons and navigation arrows.

```kotlin
class MenuActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        listView = findViewById(R.id.listView)

        val menuItems = listOf(
            UICCListItem(
                id = "home",
                title = "Home",
                iconResId = R.drawable.ic_home,
                showArrow = true
            ),
            UICCListItem(
                id = "profile",
                title = "Profile",
                iconResId = R.drawable.ic_person,
                showArrow = true
            ),
            UICCListItem(
                id = "settings",
                title = "Settings",
                iconResId = R.drawable.ic_settings,
                showArrow = true
            ),
            UICCListItem(
                id = "help",
                title = "Help & Support",
                iconResId = R.drawable.ic_help,
                showArrow = true
            )
        )

        listView.setItems(menuItems)

        listView.setOnItemClickListener { item, position ->
            when (item.id) {
                "home" -> navigateToHome()
                "profile" -> navigateToProfile()
                "settings" -> navigateToSettings()
                "help" -> navigateToHelp()
            }
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
    }

    private fun navigateToProfile() {
        startActivity(Intent(this, ProfileActivity::class.java))
    }

    private fun navigateToSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    private fun navigateToHelp() {
        startActivity(Intent(this, HelpActivity::class.java))
    }
}
```

---

### Example 2: Settings List with Subtitles

Display settings with descriptions as subtitles.

```kotlin
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        listView = findViewById(R.id.listView)

        val settingsItems = listOf(
            UICCListItem(
                id = "wifi",
                title = "Wi-Fi",
                subtitle = "Connected to HomeNetwork",
                iconResId = R.drawable.ic_wifi,
                showArrow = true
            ),
            UICCListItem(
                id = "bluetooth",
                title = "Bluetooth",
                subtitle = "On - 2 devices connected",
                iconResId = R.drawable.ic_bluetooth,
                showArrow = true
            ),
            UICCListItem(
                id = "display",
                title = "Display",
                subtitle = "Brightness, wallpaper, sleep",
                iconResId = R.drawable.ic_display,
                showArrow = true
            ),
            UICCListItem(
                id = "sound",
                title = "Sound & Vibration",
                subtitle = "Volume, ringtone, do not disturb",
                iconResId = R.drawable.ic_volume,
                showArrow = true
            ),
            UICCListItem(
                id = "battery",
                title = "Battery",
                subtitle = "85% - About 12 hours left",
                iconResId = R.drawable.ic_battery,
                showArrow = true
            )
        )

        listView.setItems(settingsItems)

        listView.setOnItemClickListener { item, _ ->
            Toast.makeText(this, "Opening ${item.title}", Toast.LENGTH_SHORT).show()
        }
    }
}
```

---

### Example 3: Contact List

Simple contact list without icons.

```kotlin
class ContactListActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private val contacts = listOf(
        "John Doe" to "+1 234-567-8900",
        "Jane Smith" to "+1 234-567-8901",
        "Bob Johnson" to "+1 234-567-8902",
        "Alice Williams" to "+1 234-567-8903"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contacts)

        listView = findViewById(R.id.listView)

        val contactItems = contacts.map { (name, phone) ->
            UICCListItem(
                id = phone,
                title = name,
                subtitle = phone
            )
        }

        listView.setItems(contactItems)

        listView.setOnItemClickListener { item, _ ->
            // Initiate call
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${item.id}")
            }
            startActivity(intent)
        }
    }
}
```

---

## Intermediate Examples

### Example 4: Vehicle Dashboard Menu

Automotive HMI-style menu for vehicle controls.

```kotlin
class VehicleDashboardActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var vehicleManager: VehicleManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        listView = findViewById(R.id.listView)
        vehicleManager = VehicleManager.getInstance(this)

        updateMenu()
        
        listView.setOnItemClickListener { item, _ ->
            handleMenuItem(item)
        }
    }

    private fun updateMenu() {
        val climateStatus = vehicleManager.getClimateStatus()
        val fuelLevel = vehicleManager.getFuelLevel()
        
        val menuItems = listOf(
            UICCListItem(
                id = "climate",
                title = "Climate Control",
                subtitle = "${climateStatus.temperature}°C, Fan: ${climateStatus.fanSpeed}",
                iconResId = R.drawable.ic_climate,
                showArrow = true,
                tag = climateStatus
            ),
            UICCListItem(
                id = "navigation",
                title = "Navigation",
                subtitle = "No active route",
                iconResId = R.drawable.ic_navigation,
                showArrow = true
            ),
            UICCListItem(
                id = "media",
                title = "Media",
                subtitle = "Radio - FM 98.5",
                iconResId = R.drawable.ic_media,
                showArrow = true
            ),
            UICCListItem(
                id = "vehicle_info",
                title = "Vehicle Info",
                subtitle = "Fuel: ${fuelLevel}%",
                iconResId = R.drawable.ic_car,
                showArrow = true,
                tag = fuelLevel
            ),
            UICCListItem(
                id = "phone",
                title = "Phone",
                subtitle = "Connected: iPhone 13",
                iconResId = R.drawable.ic_phone,
                showArrow = true
            )
        )

        listView.setItems(menuItems)
    }

    private fun handleMenuItem(item: UICCListItem) {
        when (item.id) {
            "climate" -> {
                val status = item.tag as? ClimateStatus
                openClimateControl(status)
            }
            "navigation" -> openNavigation()
            "media" -> openMediaPlayer()
            "vehicle_info" -> showVehicleInfo()
            "phone" -> openPhone()
        }
    }

    private fun openClimateControl(status: ClimateStatus?) {
        val intent = Intent(this, ClimateControlActivity::class.java).apply {
            status?.let {
                putExtra("temperature", it.temperature)
                putExtra("fan_speed", it.fanSpeed)
            }
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning to dashboard
        updateMenu()
    }
}

data class ClimateStatus(val temperature: Int, val fanSpeed: Int)
```

---

### Example 5: Dynamic List with Add/Remove

Demonstrates dynamic list modifications.

```kotlin
class TaskManagerActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var etTask: EditText
    private lateinit var btnAdd: Button
    
    private val taskList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        listView = findViewById(R.id.listView)
        etTask = findViewById(R.id.etTask)
        btnAdd = findViewById(R.id.btnAdd)

        // Load initial tasks
        loadTasks()
        
        // Add button click
        btnAdd.setOnClickListener {
            val task = etTask.text.toString().trim()
            if (task.isNotEmpty()) {
                addTask(task)
                etTask.text.clear()
            }
        }

        // Long press to delete
        listView.setOnItemClickListener { item, position ->
            showDeleteDialog(item, position)
        }
    }

    private fun loadTasks() {
        // Simulate loading from database
        taskList.addAll(listOf(
            "Buy groceries",
            "Call dentist",
            "Finish project report"
        ))
        updateListView()
    }

    private fun addTask(task: String) {
        taskList.add(task)
        updateListView()
        Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show()
    }

    private fun removeTask(position: Int) {
        if (position in taskList.indices) {
            taskList.removeAt(position)
            updateListView()
            Toast.makeText(this, "Task removed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateListView() {
        val items = taskList.mapIndexed { index, task ->
            UICCListItem(
                id = "task_$index",
                title = task,
                subtitle = "Tap to delete",
                iconResId = R.drawable.ic_task
            )
        }
        listView.setItems(items)
    }

    private fun showDeleteDialog(item: UICCListItem, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Delete '${item.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                removeTask(position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
```

---

### Example 6: Searchable List

Implement search/filter functionality.

```kotlin
class SearchableListActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var searchView: SearchView
    
    private val allItems = listOf(
        UICCListItem(id = "1", title = "Apple", subtitle = "Fruit"),
        UICCListItem(id = "2", title = "Banana", subtitle = "Fruit"),
        UICCListItem(id = "3", title = "Carrot", subtitle = "Vegetable"),
        UICCListItem(id = "4", title = "Broccoli", subtitle = "Vegetable"),
        UICCListItem(id = "5", title = "Orange", subtitle = "Fruit"),
        UICCListItem(id = "6", title = "Spinach", subtitle = "Vegetable")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searchable)

        listView = findViewById(R.id.listView)
        searchView = findViewById(R.id.searchView)

        // Show all items initially
        listView.setItems(allItems)

        // Setup search
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText ?: "")
                return true
            }
        })
    }

    private fun filterList(query: String) {
        val filtered = if (query.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.title.contains(query, ignoreCase = true) ||
                item.subtitle?.contains(query, ignoreCase = true) == true
            }
        }
        
        listView.setItems(filtered)
        
        // Show empty state if no results
        if (filtered.isEmpty() && query.isNotEmpty()) {
            val emptyView = layoutInflater.inflate(R.layout.empty_search, listView, false)
            listView.showEmptyView(emptyView)
        }
    }
}
```

---

## Advanced Examples

### Example 7: Multi-Type List with Tags

Using tags to store complex data and handle different item types.

```kotlin
sealed class MenuItemType {
    object Header : MenuItemType()
    data class Action(val action: () -> Unit) : MenuItemType()
    object Divider : MenuItemType()
}

class AdvancedMenuActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_advanced_menu)

        listView = findViewById(R.id.listView)

        val menuItems = listOf(
            // Section 1: Account
            UICCListItem(
                id = "header_account",
                title = "ACCOUNT",
                tag = MenuItemType.Header
            ),
            UICCListItem(
                id = "profile",
                title = "Profile",
                subtitle = "View and edit profile",
                iconResId = R.drawable.ic_profile,
                showArrow = true,
                tag = MenuItemType.Action { navigateToProfile() }
            ),
            UICCListItem(
                id = "security",
                title = "Security",
                subtitle = "Password, 2FA",
                iconResId = R.drawable.ic_security,
                showArrow = true,
                tag = MenuItemType.Action { navigateToSecurity() }
            ),
            
            // Divider
            UICCListItem(
                id = "divider_1",
                title = "",
                tag = MenuItemType.Divider
            ),
            
            // Section 2: Preferences
            UICCListItem(
                id = "header_prefs",
                title = "PREFERENCES",
                tag = MenuItemType.Header
            ),
            UICCListItem(
                id = "notifications",
                title = "Notifications",
                subtitle = "Manage notification settings",
                iconResId = R.drawable.ic_notifications,
                showArrow = true,
                tag = MenuItemType.Action { navigateToNotifications() }
            ),
            UICCListItem(
                id = "privacy",
                title = "Privacy",
                subtitle = "Data and privacy controls",
                iconResId = R.drawable.ic_privacy,
                showArrow = true,
                tag = MenuItemType.Action { navigateToPrivacy() }
            )
        )

        listView.setItems(menuItems)

        listView.setOnItemClickListener { item, _ ->
            val type = item.tag as? MenuItemType
            when (type) {
                is MenuItemType.Action -> type.action()
                is MenuItemType.Header, is MenuItemType.Divider -> {
                    // Ignore clicks on headers and dividers
                }
                else -> {}
            }
        }
    }

    private fun navigateToProfile() {
        startActivity(Intent(this, ProfileActivity::class.java))
    }

    private fun navigateToSecurity() {
        startActivity(Intent(this, SecurityActivity::class.java))
    }

    private fun navigateToNotifications() {
        startActivity(Intent(this, NotificationsActivity::class.java))
    }

    private fun navigateToPrivacy() {
        startActivity(Intent(this, PrivacyActivity::class.java))
    }
}
```

**Note:** To visually distinguish headers and dividers, you would need to customize the adapter or layout.

---

### Example 8: Asynchronous Data Loading

Load list data from network or database asynchronously.

```kotlin
class AsyncListActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var progressBar: ProgressBar
    
    private val viewModel: ProductViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_async_list)

        listView = findViewById(R.id.listView)
        progressBar = findViewById(R.id.progressBar)

        // Show loading state
        showLoading(true)

        // Observe data from ViewModel
        viewModel.products.observe(this) { products ->
            showLoading(false)
            
            if (products.isEmpty()) {
                showEmptyState()
            } else {
                val items = products.map { product ->
                    UICCListItem(
                        id = product.id.toString(),
                        title = product.name,
                        subtitle = "$${product.price}",
                        iconResId = R.drawable.ic_product,
                        showArrow = true,
                        tag = product
                    )
                }
                listView.setItems(items)
            }
        }

        // Handle errors
        viewModel.error.observe(this) { errorMessage ->
            showLoading(false)
            showError(errorMessage)
        }

        // Trigger data load
        viewModel.loadProducts()
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        listView.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun showEmptyState() {
        val emptyView = layoutInflater.inflate(R.layout.empty_products, listView, false)
        listView.showEmptyView(emptyView)
    }

    private fun showError(message: String) {
        Snackbar.make(listView, message, Snackbar.LENGTH_LONG)
            .setAction("Retry") {
                viewModel.loadProducts()
            }
            .show()
    }
}

// ViewModel example
class ProductViewModel : ViewModel() {
    
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products
    
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadProducts() {
        viewModelScope.launch {
            try {
                val productList = repository.getProducts()
                _products.value = productList
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load products"
            }
        }
    }
}

data class Product(val id: Int, val name: String, val price: Double)
```

---

### Example 9: RecyclerView Integration

Use UICCListView within a larger RecyclerView setup.

```kotlin
class DashboardFragment : Fragment() {
    
    private lateinit var mainRecyclerView: RecyclerView
    private lateinit var listView: UICCListView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainRecyclerView = view.findViewById(R.id.mainRecyclerView)
        listView = view.findViewById(R.id.quickActionsList)

        setupQuickActions()
        setupMainContent()
    }

    private fun setupQuickActions() {
        val quickActions = listOf(
            UICCListItem(
                id = "scan",
                title = "Scan QR Code",
                iconResId = R.drawable.ic_qr_scan,
                showArrow = false
            ),
            UICCListItem(
                id = "payment",
                title = "Make Payment",
                iconResId = R.drawable.ic_payment,
                showArrow = false
            ),
            UICCListItem(
                id = "transfer",
                title = "Transfer Money",
                iconResId = R.drawable.ic_transfer,
                showArrow = false
            )
        )

        listView.setItems(quickActions)
        
        listView.setOnItemClickListener { item, _ ->
            when (item.id) {
                "scan" -> openScanner()
                "payment" -> openPayment()
                "transfer" -> openTransfer()
            }
        }
    }

    private fun setupMainContent() {
        // Setup main RecyclerView with other content
        mainRecyclerView.layoutManager = LinearLayoutManager(context)
        mainRecyclerView.adapter = ContentAdapter(getContentItems())
    }
}
```

---

## Real-World Scenarios

### Scenario 1: E-Commerce Category Browser

```kotlin
class CategoryBrowserActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var breadcrumbView: TextView
    
    private val categoryHierarchy = mapOf(
        "Electronics" to listOf("Phones", "Laptops", "Tablets", "Accessories"),
        "Clothing" to listOf("Men", "Women", "Kids", "Shoes"),
        "Home" to listOf("Furniture", "Decor", "Kitchen", "Garden")
    )
    
    private var currentCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        listView = findViewById(R.id.listView)
        breadcrumbView = findViewById(R.id.breadcrumbView)

        showCategories()
        
        listView.setOnItemClickListener { item, _ ->
            if (currentCategory == null) {
                // Top-level category selected
                currentCategory = item.title
                showSubcategories(item.title)
            } else {
                // Subcategory selected - navigate to products
                navigateToProducts(currentCategory!!, item.title)
            }
        }
    }

    private fun showCategories() {
        currentCategory = null
        breadcrumbView.text = "Categories"
        
        val items = categoryHierarchy.keys.map { category ->
            UICCListItem(
                id = category,
                title = category,
                subtitle = "${categoryHierarchy[category]?.size} subcategories",
                iconResId = R.drawable.ic_category,
                showArrow = true
            )
        }
        
        listView.setItems(items)
    }

    private fun showSubcategories(category: String) {
        breadcrumbView.text = "Categories > $category"
        
        val subcategories = categoryHierarchy[category] ?: emptyList()
        val items = subcategories.map { subcat ->
            UICCListItem(
                id = subcat,
                title = subcat,
                showArrow = true
            )
        }
        
        listView.setItems(items)
    }

    private fun navigateToProducts(category: String, subcategory: String) {
        val intent = Intent(this, ProductListActivity::class.java).apply {
            putExtra("category", category)
            putExtra("subcategory", subcategory)
        }
        startActivity(intent)
    }

    override fun onBackPressed() {
        if (currentCategory != null) {
            // Go back to top level
            showCategories()
        } else {
            super.onBackPressed()
        }
    }
}
```

---

### Scenario 2: Music Playlist Manager

```kotlin
class PlaylistActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var playerService: MusicPlayerService
    
    private var playlist = mutableListOf<Song>()
    private var currentlyPlaying: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)

        listView = findViewById(R.id.listView)
        playerService = MusicPlayerService.getInstance(this)

        loadPlaylist()
        
        listView.setOnItemClickListener { item, _ ->
            val song = item.tag as? Song
            song?.let { playSong(it) }
        }
    }

    private fun loadPlaylist() {
        // Load from database or API
        playlist = musicDatabase.getPlaylist("My Favorites")
        updateListView()
    }

    private fun updateListView() {
        val items = playlist.map { song ->
            val isPlaying = song.id == currentlyPlaying
            UICCListItem(
                id = song.id,
                title = song.title,
                subtitle = "${song.artist} • ${formatDuration(song.duration)}",
                iconResId = if (isPlaying) R.drawable.ic_playing else R.drawable.ic_music,
                showArrow = false,
                tag = song
            )
        }
        
        listView.setItems(items)
    }

    private fun playSong(song: Song) {
        currentlyPlaying = song.id
        playerService.play(song)
        updateListView() // Update to show playing indicator
        
        // Show now playing notification
        showNowPlayingNotification(song)
    }

    private fun formatDuration(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%d:%02d", minutes, secs)
    }

    private fun showNowPlayingNotification(song: Song) {
        // Implementation depends on your notification system
    }
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val duration: Int // in seconds
)
```

---

### Scenario 3: File Explorer

```kotlin
class FileExplorerActivity : AppCompatActivity() {
    
    private lateinit var listView: UICCListView
    private lateinit var pathView: TextView
    
    private var currentPath: File = Environment.getExternalStorageDirectory()
    private val fileStack = Stack<File>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_file_explorer)

        listView = findViewById(R.id.listView)
        pathView = findViewById(R.id.pathView)

        browseDirectory(currentPath)
        
        listView.setOnItemClickListener { item, _ ->
            val file = item.tag as? File
            file?.let { handleFileSelection(it) }
        }
    }

    private fun browseDirectory(directory: File) {
        currentPath = directory
        pathView.text = directory.absolutePath
        
        val files = directory.listFiles()?.sortedBy { it.name } ?: emptyArray()
        
        val items = files.map { file ->
            val iconRes = if (file.isDirectory) {
                R.drawable.ic_folder
            } else {
                getFileIcon(file.extension)
            }
            
            val size = if (file.isFile) {
                formatFileSize(file.length())
            } else {
                null
            }
            
            UICCListItem(
                id = file.absolutePath,
                title = file.name,
                subtitle = size,
                iconResId = iconRes,
                showArrow = file.isDirectory,
                tag = file
            )
        }
        
        listView.setItems(items)
    }

    private fun handleFileSelection(file: File) {
        if (file.isDirectory) {
            // Navigate into directory
            fileStack.push(currentPath)
            browseDirectory(file)
        } else {
            // Open file
            openFile(file)
        }
    }

    private fun getFileIcon(extension: String): Int {
        return when (extension.lowercase()) {
            "pdf" -> R.drawable.ic_pdf
            "jpg", "jpeg", "png" -> R.drawable.ic_image
            "mp3", "wav" -> R.drawable.ic_audio
            "mp4", "avi" -> R.drawable.ic_video
            else -> R.drawable.ic_file
        }
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    private fun openFile(file: File) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            val uri = FileProvider.getUriForFile(
                this@FileExplorerActivity,
                "${packageName}.provider",
                file
            )
            setDataAndType(uri, getMimeType(file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getMimeType(file: File): String {
        return MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(file.extension) ?: "*/*"
    }

    override fun onBackPressed() {
        if (fileStack.isNotEmpty()) {
            // Go back to parent directory
            val parentDir = fileStack.pop()
            browseDirectory(parentDir)
        } else {
            super.onBackPressed()
        }
    }
}
```

---

## Complete Sample App

For a fully working example, check out the sample application included in the repository:

📁 [sample-app/src/main/java/com/uicc/sample/MainActivity.kt](../sample-app/src/main/java/com/uicc/sample/MainActivity.kt)

This demonstrates:
- ✅ Basic list setup
- ✅ Click handling
- ✅ Icon usage
- ✅ Subtitle display
- ✅ Arrow indicators

---

## Tips and Best Practices

### 1. Use Meaningful IDs
```kotlin
// Good
UICCListItem(id = "settings_notifications", title = "Notifications")

// Bad
UICCListItem(id = "1", title = "Notifications")
```

### 2. Leverage Tags for Complex Data
```kotlin
UICCListItem(
    title = "User Profile",
    tag = UserProfile(id = 123, name = "John", email = "john@example.com")
)
```

### 3. Handle Empty States
```kotlin
if (items.isEmpty()) {
    val emptyView = layoutInflater.inflate(R.layout.empty_state, listView, false)
    listView.showEmptyView(emptyView)
} else {
    listView.setItems(items)
}
```

### 4. Optimize for Performance
```kotlin
// Batch updates instead of individual adds
val newItems = oldItems.toMutableList()
newItems.addAll(additionalItems)
listView.setItems(newItems)
```

### 5. Provide Visual Feedback
```kotlin
listView.setOnItemClickListener { item, position ->
    // Show selection
    Log.d("UICC", "Selected: ${item.title}")
    
    // Provide haptic feedback
    vibrate()
    
    // Navigate or perform action
    performAction(item)
}
```

---

For more information, see:
- 📖 [API Reference](./API-Reference.md)
- 🎨 [Customization Guide](./Customization-Guide.md)
- 🏗️ [Architecture](./Architecture.md)
