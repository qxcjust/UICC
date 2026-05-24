# Contributing to UICC Library

Thank you for your interest in contributing to UICC Library! This document provides guidelines and instructions for contributing.

## Code of Conduct

By participating in this project, you agree to abide by our code of conduct: be respectful, inclusive, and constructive.

## How to Contribute

### Reporting Bugs

Before creating bug reports, please check existing issues to avoid duplicates. When creating a bug report, include:

- A clear and descriptive title
- Steps to reproduce the issue
- Expected behavior vs actual behavior
- Screenshots if applicable
- Environment details (Android version, device, etc.)

### Suggesting Enhancements

Enhancement suggestions are welcome! Please provide:

- A clear description of the proposed feature
- The motivation behind it
- Any relevant examples or mockups

### Pull Requests

1. Fork the repository
2. Create a new branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Test your changes thoroughly
5. Commit your changes (`git commit -m 'Add amazing feature'`)
6. Push to the branch (`git push origin feature/amazing-feature`)
7. Open a Pull Request

#### Pull Request Guidelines

- Follow the existing code style
- Add tests for new features
- Update documentation as needed
- Ensure all tests pass
- Keep pull requests focused on a single feature or fix

## Development Setup

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build the library: `./gradlew :uicc-library:assembleRelease`

## Coding Standards

- Use Kotlin for all new code
- Follow Android coding conventions
- Write meaningful comments for complex logic
- Use descriptive variable and function names
- Keep functions small and focused

## Testing

- Write unit tests for business logic
- Test on multiple Android versions when possible
- Ensure backward compatibility

## Documentation

- Update README.md for user-facing changes
- Add inline comments for complex code
- Update CHANGELOG.md with your changes

## Release Process

Maintainers will handle releases using the release scripts. Contributors should:

1. Update CHANGELOG.md with their changes
2. Mention if a version bump is needed

## Questions?

Feel free to open an issue for any questions not covered here.

Thank you for contributing!
