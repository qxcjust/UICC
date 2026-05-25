# Publishing Guide

Complete guide for building and publishing UICC Library to GitHub Packages.

## Table of Contents
- [Prerequisites](#prerequisites)
- [One-Time Setup](#one-time-setup)
- [Publishing Workflow](#publishing-workflow)
- [Automated Publishing (CI/CD)](#automated-publishing-cicd)
- [Using Published Packages](#using-published-packages)
- [Troubleshooting](#troubleshooting)
- [Best Practices](#best-practices)

---

## Prerequisites

Before you can publish UICC Library, ensure you have:

1. ✅ **GitHub Account** with repository access
2. ✅ **Git** installed and configured
3. ✅ **Android Studio** or command-line build tools
4. ✅ **JDK 17** or later
5. ✅ **Personal Access Token (PAT)** with appropriate scopes

---

## One-Time Setup

### Step 1: Generate GitHub Personal Access Token

#### Option A: Classic Token (Recommended for simplicity)

1. Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Click "Generate new token (classic)"
3. Enter a descriptive name (e.g., "UICC Library Publishing")
4. Select expiration (recommend 90 days or custom)
5. Select required scopes:
   - ✅ `read:packages` - Download packages
   - ✅ `write:packages` - Upload packages
   - ✅ `delete:packages` - Delete packages (optional, for cleanup)
6. Click "Generate token"
7. **Copy the token immediately** (starts with `ghp_`)
   - ⚠️ You won't be able to see it again!

#### Option B: Fine-grained Token (More secure)

1. Go to GitHub → Settings → Developer settings → Personal access tokens → Fine-grained tokens
2. Click "Generate new token"
3. Set token name and expiration
4. Under "Repository access", select:
   - ☑️ Only select repositories
   - Select `qxcjust/UICC`
5. Under "Permissions":
   - **Contents**: Read and write
   - **Packages**: Read and write
6. Generate and copy the token (starts with `github_pat_`)

---

### Step 2: Configure Credentials

Create or edit `gradle.properties` in the project root directory:

```properties
# GitHub Packages credentials
gpr.user=your_github_username
gpr.key=ghp_your_personal_access_token_here
```

**Example:**
```properties
gpr.user=qxcjust
gpr.key=ghp_ABC123xyz789YourTokenHere
```

⚠️ **Security Warning:**
- Never commit `gradle.properties` to version control
- The file is already in `.gitignore`
- Keep your token secret and secure
- Rotate tokens periodically

---

### Step 3: Verify Configuration

Test that credentials work by running:

```bash
./gradlew :uicc-library:tasks --all | grep publish
```

You should see publishing-related tasks listed.

---

## Publishing Workflow

### Manual Publishing (Step-by-Step)

#### Step 1: Update Version Number

Edit `uicc-library/build.gradle`:

```gradle
android {
    defaultConfig {
        versionCode 2          // Increment this (integer)
        versionName "1.1.0"    // Semantic version (string)
    }
}

// Also update in publishing block
publishing {
    publications {
        release(MavenPublication) {
            version = '1.1.0'  // Must match versionName
        }
    }
}
```

**Version Naming Convention:**
- Format: `MAJOR.MINOR.PATCH` (Semantic Versioning)
- **MAJOR**: Breaking changes (incompatible API changes)
- **MINOR**: New features (backward compatible)
- **PATCH**: Bug fixes (backward compatible)

**Examples:**
- `1.0.0` → `1.0.1` (bug fix)
- `1.0.1` → `1.1.0` (new feature)
- `1.1.0` → `2.0.0` (breaking change)

---

#### Step 2: Update Documentation

Before publishing, ensure documentation is up to date:

1. Update [CHANGELOG.md](./CHANGELOG.md) with new changes
2. Update API documentation if APIs changed
3. Update examples if needed
4. Review README for accuracy

---

#### Step 3: Run Tests

Ensure all tests pass:

```bash
# Run unit tests
./gradlew :uicc-library:test

# Run lint checks
./gradlew :uicc-library:lint

# Build debug version
./gradlew :uicc-library:assembleDebug
```

Fix any issues before proceeding.

---

#### Step 4: Test in Sample App

Verify the library works correctly:

```bash
# Build sample app
./gradlew :sample-app:assembleDebug

# Install on device/emulator
./gradlew :sample-app:installDebug
```

Manually test all features in the sample app.

---

#### Step 5: Clean Build

Remove previous build artifacts:

```bash
./gradlew clean
```

---

#### Step 6: Build Release AAR

Build the release version:

```bash
./gradlew :uicc-library:assembleRelease
```

**Output location:**
```
uicc-library/build/outputs/aar/uicc-library-release.aar
```

**Verify the AAR:**
```bash
ls -lh uicc-library/build/outputs/aar/
# Should show uicc-library-release.aar (~14 KB)
```

---

#### Step 7: Publish to GitHub Packages

Upload the library to GitHub Packages:

```bash
./gradlew :uicc-library:publish
```

**Expected output:**
```
> Task :uicc-library:generatePomFileForReleasePublication
> Task :uicc-library:publishReleasePublicationToGitHubPackagesRepository

BUILD SUCCESSFUL in XXs
XX actionable tasks: XX executed
```

---

#### Step 8: Verify Publication

1. Visit: `https://github.com/qxcjust/UICC/packages`
2. Check that the new version appears
3. Verify metadata:
   - Version number is correct
   - Description is present
   - License information is shown

---

#### Step 9: Create Git Tag

Tag the release in Git:

```bash
# Commit version changes
git add .
git commit -m "Bump version to 1.1.0"

# Create annotated tag
git tag -a v1.1.0 -m "Release version 1.1.0"

# Push to GitHub
git push origin main
git push origin v1.1.0
```

---

### Quick Publish Script

Create a script to automate the workflow:

**Linux/Mac (`publish.sh`):**
```bash
#!/bin/bash

set -e  # Exit on error

VERSION=$1

if [ -z "$VERSION" ]; then
    echo "Usage: ./publish.sh <version>"
    echo "Example: ./publish.sh 1.1.0"
    exit 1
fi

echo "🚀 Publishing UICC Library v$VERSION"

# Update version in build.gradle
echo "📝 Updating version..."
sed -i.bak "s/versionName \".*\"/versionName \"$VERSION\"/" uicc-library/build.gradle
sed -i.bak "s/version = '.*'/version = '$VERSION'/" uicc-library/build.gradle
rm uicc-library/build.gradle.bak

# Clean and build
echo "🔨 Building..."
./gradlew clean
./gradlew :uicc-library:assembleRelease

# Publish
echo "📦 Publishing to GitHub Packages..."
./gradlew :uicc-library:publish

# Tag release
echo "🏷️  Creating git tag..."
git add .
git commit -m "Release v$VERSION" || true
git tag -a "v$VERSION" -m "Release version $VERSION"
git push origin main
git push origin "v$VERSION"

echo "✅ Published successfully!"
echo "📍 View at: https://github.com/qxcjust/UICC/packages"
```

**Windows (`publish.bat`):**
```batch
@echo off
setlocal

if "%1"=="" (
    echo Usage: publish.bat ^<version^>
    echo Example: publish.bat 1.1.0
    exit /b 1
)

set VERSION=%1

echo Publishing UICC Library v%VERSION%

REM Clean and build
echo Building...
call gradlew.bat clean
call gradlew.bat :uicc-library:assembleRelease

REM Publish
echo Publishing to GitHub Packages...
call gradlew.bat :uicc-library:publish

echo Published successfully!
echo View at: https://github.com/qxcjust/UICC/packages

endlocal
```

**Usage:**
```bash
# Linux/Mac
chmod +x publish.sh
./publish.sh 1.1.0

# Windows
publish.bat 1.1.0
```

---

## Automated Publishing (CI/CD)

The project includes a GitHub Actions workflow for automated publishing.

### Workflow File

Located at: `.github/workflows/build-publish.yml`

### How It Works

```yaml
name: Build and Publish

on:
  push:
    tags:
      - 'v*'  # Trigger on version tags

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Build with Gradle
        run: ./gradlew :uicc-library:assembleRelease
      
      - name: Upload AAR artifact
        uses: actions/upload-artifact@v3
        with:
          name: uicc-library-release
          path: uicc-library/build/outputs/aar/*.aar
  
  publish:
    needs: build
    runs-on: ubuntu-latest
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Publish to GitHub Packages
        run: ./gradlew :uicc-library:publish
        env:
          GPR_USER: ${{ github.actor }}
          GPR_KEY: ${{ secrets.GITHUB_TOKEN }}
```

### Trigger Automated Publish

```bash
# Tag a release
git tag v1.1.0
git push origin v1.1.0
```

This triggers the workflow which:
1. ✅ Checks out code
2. ✅ Sets up JDK 17
3. ✅ Builds the library
4. ✅ Uploads AAR as artifact
5. ✅ Publishes to GitHub Packages
6. ✅ Creates GitHub release (if configured)

### Monitor Build

1. Go to: `https://github.com/qxcjust/UICC/actions`
2. Click on the running workflow
3. Watch the progress
4. Check logs for any errors

---

## Using Published Packages

### In Consumer Projects

#### Step 1: Add Repository

**settings.gradle:**
```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        
        // GitHub Packages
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

#### Step 2: Configure Credentials

**gradle.properties:**
```properties
gpr.user=your_github_username
gpr.key=ghp_your_token_with_read_packages_scope
```

**Note:** Token only needs `read:packages` scope for consuming packages.

#### Step 3: Add Dependency

**build.gradle:**
```gradle
dependencies {
    implementation 'com.uicc:uicc-library:1.1.0'
}
```

#### Step 4: Sync and Use

```kotlin
import com.uicc.library.UICCListView
import com.uicc.library.model.UICCListItem

// Use in your code
val listView = findViewById<UICCListView>(R.id.listView)
listView.setItems(myItems)
```

---

### Version Management

#### Specify Exact Version
```gradle
implementation 'com.uicc:uicc-library:1.1.0'
```

#### Use Latest Patch (1.1.x)
```gradle
implementation 'com.uicc:uicc-library:1.1.+'
```

#### Use Latest Minor (1.x.x)
```gradle
implementation 'com.uicc:uicc-library:1.+'
```

⚠️ **Recommendation:** Use exact versions for production to ensure reproducibility.

---

## Troubleshooting

### Issue: Authentication Failed

**Error:**
```
Could not PUT 'https://maven.pkg.github.com/...'
Received status code 401 from server: Unauthorized
```

**Solutions:**
1. Verify token is correct (no typos)
2. Check token hasn't expired
3. Ensure token has `write:packages` scope
4. Verify username matches GitHub account
5. Try regenerating the token

**Debug:**
```bash
# Test credentials
curl -H "Authorization: token ghp_YOUR_TOKEN" \
     https://api.github.com/user
```

---

### Issue: Package Already Exists

**Error:**
```
Package already exists with version 1.0.0
```

**Solutions:**

**Option 1: Increment version**
```gradle
versionName "1.0.1"  // or 1.1.0
```

**Option 2: Delete existing package**
1. Go to GitHub Packages page
2. Click on the package version
3. Click "Delete package"
4. Republish

**Option 3: Use different version suffix**
```gradle
versionName "1.0.0-SNAPSHOT"
```

---

### Issue: 403 Forbidden

**Error:**
```
Received status code 403 from server: Forbidden
```

**Solutions:**
1. Token lacks required permissions
2. Repository is private and token doesn't have access
3. Rate limit exceeded

**Check token scopes:**
- Needs `write:packages` for publishing
- Needs `read:packages` for downloading

---

### Issue: Build Fails

**Error:**
```
Execution failed for task ':uicc-library:compileReleaseKotlin'
```

**Solutions:**
1. Check Kotlin version compatibility
2. Ensure JDK 17 is installed
3. Clean build: `./gradlew clean`
4. Check for syntax errors in code
5. Verify all dependencies are available

**Debug:**
```bash
# Build with stacktrace
./gradlew :uicc-library:assembleRelease --stacktrace

# Build with info logging
./gradlew :uicc-library:assembleRelease --info
```

---

### Issue: Cannot Resolve Dependency in Consumer Project

**Error:**
```
Could not resolve com.uicc:uicc-library:1.1.0
```

**Solutions:**
1. Verify repository URL is correct
2. Check credentials in consumer project
3. Ensure package is published (check GitHub Packages page)
4. Sync Gradle files
5. Invalidate caches: File → Invalidate Caches / Restart

**Debug:**
```bash
# Refresh dependencies
./gradlew --refresh-dependencies

# Show dependency tree
./gradlew app:dependencies
```

---

### Issue: Wrong Version Published

**Solution:**
1. Delete the incorrect package from GitHub
2. Fix version in build.gradle
3. Republish with correct version

```bash
# Delete via GitHub UI or API
# Then republish
./gradlew :uicc-library:publish
```

---

### Issue: CI/CD Workflow Fails

**Common causes:**
1. Missing secrets (GITHUB_TOKEN)
2. Incorrect workflow configuration
3. Build errors in code

**Debug:**
1. Check workflow run logs
2. Verify secrets are configured
3. Test build locally first
4. Check workflow YAML syntax

---

## Best Practices

### 1. Version Management

✅ **Do:**
- Follow Semantic Versioning (SemVer)
- Increment versionCode with each release
- Document changes in CHANGELOG.md
- Use git tags for releases

❌ **Don't:**
- Reuse version numbers
- Skip version increments
- Publish untested code
- Forget to update documentation

---

### 2. Security

✅ **Do:**
- Store tokens securely
- Use environment variables in CI/CD
- Rotate tokens periodically (every 90 days)
- Use fine-grained tokens when possible
- Never commit credentials to Git

❌ **Don't:**
- Share tokens publicly
- Use tokens in client-side code
- Hardcode tokens in source files
- Use overly permissive token scopes

---

### 3. Testing

✅ **Do:**
- Test in sample app before publishing
- Run all unit tests
- Perform manual testing
- Test on multiple Android versions
- Verify AAR size is reasonable

❌ **Don't:**
- Publish without testing
- Skip lint checks
- Ignore test failures
- Assume it works because it compiled

---

### 4. Documentation

✅ **Do:**
- Update CHANGELOG.md with each release
- Document breaking changes clearly
- Provide migration guides
- Update API documentation
- Include code examples

❌ **Don't:**
- Publish undocumented changes
- Forget to update README
- Leave outdated examples
- Skip version notes

---

### 5. Release Process

**Checklist before publishing:**

- [ ] Version number updated in build.gradle
- [ ] CHANGELOG.md updated
- [ ] All tests passing
- [ ] Sample app tested manually
- [ ] Documentation reviewed and updated
- [ ] Code reviewed (if team project)
- [ ] Lint checks passed
- [ ] AAR size verified (< 1 MB typical)
- [ ] Git committed and pushed
- [ ] Git tag created
- [ ] Published to GitHub Packages
- [ ] Verified on GitHub Packages page
- [ ] Tested in consumer project

---

### 6. Communication

When releasing:

1. **Announce the release**
   - GitHub Releases page
   - Team communication channel
   - Project stakeholders

2. **Provide release notes**
   - New features
   - Bug fixes
   - Breaking changes
   - Migration instructions

3. **Update dependent projects**
   - Notify teams using the library
   - Provide upgrade timeline
   - Offer support for migration

---

## Advanced Topics

### Publishing to Multiple Repositories

Configure multiple Maven repositories:

```gradle
publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/qxcjust/UICC")
            credentials { /* ... */ }
        }
        
        maven {
            name = "LocalRepo"
            url = uri("${buildDir}/repo")
        }
        
        // Add more repositories as needed
    }
}
```

Publish to all:
```bash
./gradlew :uicc-library:publish
```

Publish to specific repo:
```bash
./gradlew :uicc-library:publishReleasePublicationToGitHubPackagesRepository
```

---

### Signing Releases

For production libraries, consider signing:

```gradle
plugins {
    id 'signing'
}

signing {
    sign publishing.publications.release
}
```

Requires GPG key setup.

---

### Snapshot Versions

For development builds:

```gradle
version = '1.2.0-SNAPSHOT'
```

Configure repository to allow snapshots:

```gradle
maven {
    url = uri("https://maven.pkg.github.com/qxcjust/UICC")
    credentials { /* ... */ }
    
    // Allow snapshot uploads
    authentication {
        basic(BasicAuthentication)
    }
}
```

---

## Resources

- [GitHub Packages Documentation](https://docs.github.com/en/packages)
- [Gradle Publishing Plugin](https://docs.gradle.org/current/userguide/publishing_maven.html)
- [Semantic Versioning](https://semver.org/)
- [Maven POM Reference](https://maven.apache.org/pom.html)

---

## Support

For publishing issues:
1. Check this guide's troubleshooting section
2. Review GitHub Actions logs (if using CI/CD)
3. Open an issue on GitHub
4. Contact maintainers

Happy publishing! 🚀
