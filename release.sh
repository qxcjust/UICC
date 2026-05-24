#!/bin/bash

# UICC Library Release Script
# This script helps to release a new version of the library

set -e

# Check if version parameter is provided
if [ -z "$1" ]; then
    echo "Error: Version parameter is required"
    echo "Usage: ./release.sh <version>"
    echo "Example: ./release.sh 1.0.1"
    exit 1
fi

VERSION=$1

echo "Releasing UICC Library version $VERSION..."

# Update version in build.gradle
sed -i "s/version = \".*\"/version = \"$VERSION\"/" uicc-library/build.gradle

# Commit the version change
git add uicc-library/build.gradle
git commit -m "Bump version to $VERSION"

# Create a git tag
git tag -a "v$VERSION" -m "Release version $VERSION"

echo ""
echo "Version $VERSION has been tagged."
echo "Push the tag to GitHub to trigger the release:"
echo "  git push origin master"
echo "  git push origin v$VERSION"
echo ""
echo "Or use these commands to publish locally:"
echo "  ./gradlew :uicc-library:publish"
