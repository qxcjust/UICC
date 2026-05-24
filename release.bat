@echo off
REM UICC Library Release Script for Windows
REM This script helps to release a new version of the library

if "%1"=="" (
    echo Error: Version parameter is required
    echo Usage: release.bat ^<version^>
    echo Example: release.bat 1.0.1
    exit /b 1
)

set VERSION=%1

echo Releasing UICC Library version %VERSION%...

REM Update version in build.gradle
powershell -Command "(Get-Content uicc-library\build.gradle) -replace 'version = \".*\"', 'version = \"%VERSION%\"' | Set-Content uicc-library\build.gradle"

REM Commit the version change
git add uicc-library\build.gradle
git commit -m "Bump version to %VERSION%"

REM Create a git tag
git tag -a "v%VERSION%" -m "Release version %VERSION%"

echo.
echo Version %VERSION% has been tagged.
echo Push the tag to GitHub to trigger the release:
echo   git push origin master
echo   git push origin v%VERSION%
echo.
echo Or use these commands to publish locally:
echo   gradlew.bat :uicc-library:publish
