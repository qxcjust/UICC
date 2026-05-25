# Contributing Guide

Thank you for your interest in contributing to UICC Library! This guide will help you get started.

## Table of Contents
- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Workflow](#development-workflow)
- [Coding Standards](#coding-standards)
- [Testing Guidelines](#testing-guidelines)
- [Documentation](#documentation)
- [Pull Request Process](#pull-request-process)
- [Reporting Issues](#reporting-issues)
- [Feature Requests](#feature-requests)

---

## Code of Conduct

### Our Pledge

We pledge to make participation in our project a harassment-free experience for everyone, regardless of:
- Age, body size, disability
- Ethnicity, gender identity and expression
- Level of experience, nationality
- Personal appearance, race, religion
- Sexual identity and orientation

### Our Standards

**Positive behaviors:**
- Using welcoming and inclusive language
- Being respectful of differing viewpoints
- Gracefully accepting constructive criticism
- Focusing on what's best for the community
- Showing empathy towards other community members

**Unacceptable behaviors:**
- Use of sexualized language or imagery
- Trolling, insulting/derogatory comments
- Public or private harassment
- Publishing others' private information
- Other unprofessional conduct

---

## Getting Started

### Prerequisites

Before contributing, ensure you have:

1. **Git** installed
2. **Android Studio** Arctic Fox or later
3. **JDK 17** or later
4. **Kotlin** knowledge (1.9.0+)
5. **Android development** experience

### Fork and Clone

1. **Fork the repository**
   - Visit: `https://github.com/qxcjust/UICC`
   - Click "Fork" button (top right)

2. **Clone your fork**
   ```bash
   git clone https://github.com/YOUR_USERNAME/UICC.git
   cd UICC
   ```

3. **Add upstream remote**
   ```bash
   git remote add upstream https://github.com/qxcjust/UICC.git
   ```

4. **Verify remotes**
   ```bash
   git remote -v
   # Should show:
   # origin    https://github.com/YOUR_USERNAME/UICC.git (fetch)
   # origin    https://github.com/YOUR_USERNAME/UICC.git (push)
   # upstream  https://github.com/qxcjust/UICC.git (fetch)
   # upstream  https://github.com/qxcjust/UICC.git (push)
   ```

### Setup Development Environment

1. **Open in Android Studio**
   ```bash
   studio .  # Or open via File → Open
   ```

2. **Sync Gradle**
   - Wait for Gradle sync to complete
   - Resolve any dependency issues

3. **Build the project**
   ```bash
   ./gradlew build
   ```

4. **Run sample app**
   - Select `sample-app` configuration
   - Run on emulator or device
   - Verify everything works

---

## Development Workflow

### Branch Strategy

We use a simple branching model:

- **main**: Stable release branch
- **feature/\***: Feature branches
- **bugfix/\***: Bug fix branches
- **release/\***: Release preparation branches

### Creating a Feature Branch

```bash
# Update from upstream
git checkout main
git pull upstream main

# Create feature branch
git checkout -b feature/your-feature-name

# Example names:
# feature/add-dark-mode-support
# feature/improve-performance
# feature/add-swipe-actions
```

### Making Changes

1. **Write code** following coding standards
2. **Test thoroughly** (see Testing Guidelines)
3. **Update documentation** if needed
4. **Commit changes** with clear messages

### Commit Message Format

Use conventional commits:

```
type(scope): description

[optional body]

[optional footer]
```

**Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation only
- `style`: Code style (formatting, semicolons, etc.)
- `refactor`: Code refactoring
- `test`: Adding tests
- `chore`: Maintenance tasks

**Examples:**
```bash
# Good commit messages
git commit -m "feat(list): add swipe-to-delete functionality"
git commit -m "fix(adapter): resolve null pointer in onBindViewHolder"
git commit -m "docs(readme): update installation instructions"
git commit -m "refactor(model): simplify UICCListItem constructor"

# Bad commit messages
git commit -m "fixed stuff"
git commit -m "changes"
git commit -m "wip"
```

### Keeping Your Branch Updated

```bash
# Fetch upstream changes
git fetch upstream

# Rebase your branch
git checkout feature/your-feature
git rebase upstream/main

# Resolve conflicts if any
# Then continue rebase
git rebase --continue

# Force push to your fork (if already pushed)
git push origin feature/your-feature --force-with-lease
```

---

## Coding Standards

### Kotlin Style Guide

Follow the [official Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html).

#### Key Points:

**1. Naming Conventions**
```kotlin
// Classes: PascalCase
class UICCListView { }

// Functions and properties: camelCase
fun setItems(items: List<UICCListItem>) { }
val selectedItem: UICCListItem? = null

// Constants: UPPER_SNAKE_CASE
const val MAX_ITEMS = 1000

// Private properties: prefix with underscore (optional)
private var _selectedPosition: Int = -1
```

**2. Indentation**
- Use 4 spaces (no tabs)
- Consistent throughout file

**3. Line Length**
- Maximum 100 characters
- Break long lines appropriately

**4. Braces**
```kotlin
// Correct
if (condition) {
    // code
} else {
    // code
}

// Incorrect
if (condition) 
{
    // code
}
else 
{
    // code
}
```

**5. Null Safety**
```kotlin
// Prefer safe calls
item.subtitle?.let { subtitle ->
    holder.tvSubtitle.text = subtitle
}

// Avoid !! operator unless absolutely necessary
val value = nullableValue ?: defaultValue  // Good
val value = nullableValue!!  // Avoid
```

**6. Data Classes**
```kotlin
// Use data classes for models
data class UICCListItem(
    val id: String = "",
    val title: String = ""
)
```

**7. Lambdas**
```kotlin
// Use trailing lambda syntax
listView.setOnItemClickListener { item, position ->
    handleItemClick(item, position)
}

// Use it for single-parameter lambdas
items.filter { it.title.isNotEmpty() }
```

---

### Architecture Guidelines

**1. Follow MVA Pattern**
- Keep logic separated: Model, View, Adapter
- Don't mix concerns between layers

**2. Immutability**
- Prefer `val` over `var`
- Use data classes for models
- Avoid mutable state when possible

**3. Single Responsibility**
- Each class has one reason to change
- Functions do one thing well
- Keep functions small (< 50 lines ideal)

**4. Dependency Injection**
- Pass dependencies via constructor
- Avoid global state
- Use interfaces for testability

**Example:**
```kotlin
// Good
class UICCListAdapter(
    private var items: List<UICCListItem>,
    private val onItemClick: ((UICCListItem, Int) -> Unit)? = null
) : RecyclerView.Adapter<UICCListAdapter.ViewHolder>() {
    // Implementation
}

// Bad
class UICCListAdapter : RecyclerView.Adapter<UICCListAdapter.ViewHolder>() {
    private var items: List<UICCListItem> = emptyList()
    
    fun setItems(items: List<UICCListItem>) {
        this.items = items
    }
}
```

---

### Code Organization

**File Structure:**
```kotlin
package com.uicc.library

import android.content.Context
import android.util.AttributeSet
// ... other imports

/**
 * Class documentation
 */
class UICCListView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    // Properties
    private var recyclerView: RecyclerView
    private var adapter: UICCListAdapter
    
    // Initialization
    init {
        // Setup code
    }
    
    // Public methods
    fun setItems(items: List<UICCListItem>) {
        // Implementation
    }
    
    // Private methods
    private fun setupRecyclerView() {
        // Implementation
    }
}
```

**Order within class:**
1. Constructors
2. Properties
3. Init blocks
4. Public methods
5. Protected/internal methods
6. Private methods
7. Nested classes/objects

---

### Documentation Standards

**KDoc Comments:**

```kotlin
/**
 * Sets the list data and updates the display.
 *
 * This method replaces all existing items with the new list and clears
 * any current selection state. The list will be refreshed immediately.
 *
 * @param items List of UICCListItem objects to display. Can be empty.
 * @throws IllegalStateException If called from background thread
 * 
 * @sample com.uicc.sample.MainActivity.createSampleData
 */
fun setItems(items: List<UICCListItem>) {
    adapter.updateItems(items)
}
```

**When to document:**
- ✅ All public APIs
- ✅ Complex algorithms
- ✅ Non-obvious behavior
- ✅ Parameters with constraints
- ✅ Return values and edge cases

**When NOT to document:**
- ❌ Obvious getters/setters
- ❌ Self-explanatory code
- ❌ Trivial implementations

---

## Testing Guidelines

### Test Types

**1. Unit Tests**
- Test individual components in isolation
- Fast execution (< 1 second per test)
- No Android framework dependencies
- Location: `src/test/java/`

**2. Instrumentation Tests**
- Test with Android framework
- Require device/emulator
- Slower execution
- Location: `src/androidTest/java/`

**3. UI Tests**
- Test user interactions
- Use Espresso framework
- Validate visual behavior
- Location: `src/androidTest/java/`

---

### Writing Unit Tests

**Example:**
```kotlin
package com.uicc.library.model

import org.junit.Test
import org.junit.Assert.*

class UICCListItemTest {

    @Test
    fun `create item with default values`() {
        val item = UICCListItem()
        
        assertEquals("", item.id)
        assertEquals("", item.title)
        assertNull(item.subtitle)
        assertNull(item.icon)
        assertNull(item.iconResId)
        assertFalse(item.showArrow)
        assertNull(item.tag)
    }

    @Test
    fun `create item with custom values`() {
        val item = UICCListItem(
            id = "test_1",
            title = "Test Item",
            subtitle = "Subtitle",
            showArrow = true
        )
        
        assertEquals("test_1", item.id)
        assertEquals("Test Item", item.title)
        assertEquals("Subtitle", item.subtitle)
        assertTrue(item.showArrow)
    }

    @Test
    fun `copy creates new instance`() {
        val original = UICCListItem(id = "1", title = "Original")
        val modified = original.copy(title = "Modified")
        
        assertNotEquals(original, modified)
        assertEquals("Original", original.title)
        assertEquals("Modified", modified.title)
        assertEquals("1", modified.id)  // Unchanged properties preserved
    }

    @Test
    fun `data class equality works correctly`() {
        val item1 = UICCListItem(id = "1", title = "Item")
        val item2 = UICCListItem(id = "1", title = "Item")
        val item3 = UICCListItem(id = "2", title = "Item")
        
        assertEquals(item1, item2)
        assertNotEquals(item1, item3)
    }
}
```

**Test naming convention:**
```kotlin
@Test
fun `method should expectedBehavior when condition`() {
    // Example:
    // `setItems should update adapter when called with valid list`
    // `getSelectedItem should return null when no item selected`
}
```

---

### Writing Instrumentation Tests

**Example:**
```kotlin
package com.uicc.library

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.ActivityTestRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UICCListViewInstrumentationTest {

    @get:Rule
    val activityRule = ActivityTestRule(MainActivity::class.java)

    @Test
    fun testListDisplaysCorrectItemCount() {
        activityRule.scenario.onActivity { activity ->
            val listView = activity.findViewById<UICCListView>(R.id.listView)
            
            assertEquals(8, listView.getItems().size)
        }
    }

    @Test
    fun testItemClickTriggersCallback() {
        var clickedItem: UICCListItem? = null
        
        activityRule.scenario.onActivity { activity ->
            val listView = activity.findViewById<UICCListView>(R.id.listView)
            
            listView.setOnItemClickListener { item, _ ->
                clickedItem = item
            }
            
            // Simulate click
            val recyclerView = listView.getChildAt(0) as RecyclerView
            val viewHolder = recyclerView.findViewHolderForAdapterPosition(0)
            viewHolder?.itemView?.performClick()
            
            assertNotNull(clickedItem)
        }
    }
}
```

---

### Running Tests

```bash
# Run all unit tests
./gradlew :uicc-library:test

# Run unit tests for specific class
./gradlew :uicc-library:test --tests UICCListItemTest

# Run instrumentation tests
./gradlew :uicc-library:connectedAndroidTest

# Run all tests
./gradlew test

# Generate test coverage report
./gradlew :uicc-library:testDebugUnitTestCoverage
```

---

### Test Coverage Goals

- **Unit tests**: ≥ 80% code coverage
- **Critical paths**: 100% coverage
- **Public APIs**: All tested
- **Edge cases**: Documented and tested

**Check coverage:**
```bash
./gradlew :uicc-library:jacocoTestReport
# Open: uicc-library/build/reports/jacoco/test/html/index.html
```

---

## Documentation

### What to Document

**When making changes, update:**

1. **API documentation** (KDoc comments)
2. **User guides** (docs/*.md files)
3. **Examples** (if adding new features)
4. **CHANGELOG.md** (all changes)
5. **README.md** (if overview changes)

### Documentation Style

**Be clear and concise:**
```kotlin
// Good
/**
 * Sets the list data.
 * 
 * @param items List of items to display
 */

// Bad
/**
 * This function is used to set the items in the list view
 * so that they can be displayed to the user when the view
 * is rendered on the screen.
 */
```

**Include examples:**
```kotlin
/**
 * Adds an item to the end of the list.
 *
 * Example:
 * ```kotlin
 * val newItem = UICCListItem(title = "New Item")
 * listView.addItem(newItem)
 * ```
 */
fun addItem(item: UICCListItem) {
    // Implementation
}
```

---

## Pull Request Process

### Before Submitting

**Checklist:**

- [ ] Code follows coding standards
- [ ] All tests pass (`./gradlew test`)
- [ ] Lint checks pass (`./gradlew lint`)
- [ ] Sample app works correctly
- [ ] Documentation updated
- [ ] CHANGELOG.md updated
- [ ] Commit messages are clear
- [ ] Branch is rebased on latest main
- [ ] No merge conflicts
- [ ] Code reviewed (self-review first)

### Creating a Pull Request

1. **Push your branch**
   ```bash
   git push origin feature/your-feature
   ```

2. **Open PR on GitHub**
   - Go to: `https://github.com/qxcjust/UICC/pulls`
   - Click "New pull request"
   - Select your branch

3. **Fill out PR template**
   - Clear title
   - Detailed description
   - Link related issues
   - Add screenshots (if UI changes)

4. **Submit PR**

---

### PR Title Format

```
type(scope): brief description

Examples:
feat(list): add swipe-to-delete functionality
fix(adapter): resolve NPE in onBindViewHolder
docs(readme): update installation guide
refactor(model): simplify UICCListItem
```

---

### PR Description Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Related Issues
Closes #123
Fixes #456

## Testing
- [ ] Unit tests added/updated
- [ ] Instrumentation tests added/updated
- [ ] Manual testing completed
- [ ] Sample app tested

## Screenshots (if applicable)
[Add screenshots here]

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] Tests pass locally
- [ ] No new warnings introduced
```

---

### Review Process

1. **Automated checks run**
   - CI/CD pipeline
   - Tests
   - Lint checks
   - Build verification

2. **Maintainers review**
   - Code quality
   - Architecture alignment
   - Test coverage
   - Documentation

3. **Feedback and iteration**
   - Address review comments
   - Make requested changes
   - Push updates to branch
   - PR automatically updates

4. **Approval and merge**
   - Maintainer approves
   - Squash and merge (typically)
   - Branch deleted

---

### Review Timeline

- **Simple changes**: 1-2 days
- **Complex features**: 3-5 days
- **Breaking changes**: 1-2 weeks (discussion needed)

If no response after 3 days, politely ping maintainers.

---

## Reporting Issues

### Before Creating an Issue

1. **Search existing issues**
   - Check if issue already reported
   - Look for similar problems
   - See if there's a workaround

2. **Reproduce the issue**
   - Can you consistently reproduce it?
   - Does it happen in sample app?
   - What are the exact steps?

3. **Gather information**
   - Android version
   - Device model
   - Library version
   - Error logs/stack traces

---

### Issue Template

**Bug Report:**
```markdown
## Description
Clear description of the bug

## Steps to Reproduce
1. Step one
2. Step two
3. Step three

## Expected Behavior
What should happen

## Actual Behavior
What actually happens

## Environment
- Library version: 1.0.0
- Android version: 13
- Device: Pixel 6
- Kotlin version: 1.9.0

## Code Sample
```kotlin
// Minimal code that reproduces the issue
```

## Logs/Stack Trace
```
Paste relevant error logs here
```

## Additional Context
Any other relevant information
```

---

### Issue Labels

Maintainers will label issues:
- `bug`: Confirmed bug
- `enhancement`: Feature request
- `documentation`: Docs improvement
- `good first issue`: Beginner-friendly
- `help wanted`: Community help needed
- `question`: Needs clarification

---

## Feature Requests

### How to Request Features

1. **Open an issue** with "Enhancement" label
2. **Describe the use case** (why is this needed?)
3. **Propose a solution** (how should it work?)
4. **Discuss with maintainers**

### Feature Request Template

```markdown
## Feature Description
What feature would you like to see?

## Use Case
Why is this feature needed? What problem does it solve?

## Proposed Solution
How should this feature work? Include API design if applicable.

## Alternatives Considered
Other solutions you've thought about

## Additional Context
Mockups, examples, references to similar features in other libraries
```

---

### Feature Prioritization

Features are prioritized based on:
1. **Community demand** (votes, requests)
2. **Impact** (how many users benefit)
3. **Complexity** (effort required)
4. **Alignment** (fits project vision)
5. **Maintainability** (long-term support)

---

## Recognition

Contributors are recognized in:
- README.md contributors section
- Release notes
- GitHub contributors page

**Top contributors may become maintainers!**

---

## Questions?

- 💬 Open a discussion on GitHub
- 📧 Contact maintainers
- 🐛 Report bugs via issues
- 💡 Suggest features via issues

Thank you for contributing! 🎉
