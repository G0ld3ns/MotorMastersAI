# Checkstyle Setup Guide

## Overview

Checkstyle is a development tool to help programmers write Java code that adheres to a coding standard. It enforces code style rules and helps maintain consistency across your codebase.

## What Checkstyle Checks

Checkstyle validates:
- **Naming conventions** - Variable, method, and class naming standards
- **Javadoc comments** - Public method documentation
- **Imports** - Unused or star imports
- **Line length** - Maximum line width (100 chars)
- **Spacing** - Whitespace around operators and keywords
- **Braces** - Proper brace placement
- **Code style** - Boolean expressions, equals/hashCode consistency
- **Complexity** - Cyclomatic complexity limits (max 15)

## Configuration

### Default Configuration

The default configuration is in `checkstyle.xml` and includes:
- Line length limit: 100 characters
- Max cyclomatic complexity: 15
- Javadoc required for public methods
- Standard Java naming conventions

### Customize Checkstyle

To modify rules, edit `MotorMastersAI/checkstyle.xml`:

```xml
<!-- Change line length limit -->
<module name="LineLength">
    <property name="max" value="120"/>
</module>

<!-- Change cyclomatic complexity -->
<module name="CyclomaticComplexity">
    <property name="max" value="10"/>
</module>
```

## Running Checkstyle

### In CI/CD Pipeline

Checkstyle runs automatically when you push code:
```bash
./gradlew checkstyleMain checkstyleTest
```

Reports are generated in: `build/reports/checkstyle/`

### Locally

Run Checkstyle on your machine before pushing:

```bash
cd MotorMastersAI
./gradlew checkstyleMain    # Check main code
./gradlew checkstyleTest    # Check test code
./gradlew check             # Run all checks including tests
```

### View Reports

After running checks, view HTML reports:
- Main code: `MotorMastersAI/build/reports/checkstyle/main.html`
- Test code: `MotorMastersAI/build/reports/checkstyle/test.html`

## Build Behavior

- **Violations fail the build** - Any Checkstyle violation blocks the build
- **Configure strictness** in `build.gradle`:
  ```gradle
  checkstyle {
      ignoreFailures = false  // true = warnings only
      showViolations = true   // Display violations in output
  }
  ```

## Common Issues

**Issue**: Build fails with line too long
- **Solution**: Break long lines into multiple statements or adjust the limit in `checkstyle.xml`

**Issue**: Missing Javadoc
- **Solution**: Add `/** ... */` comments to public methods

**Issue**: Unused imports
- **Solution**: Remove unused `import` statements

## Integration with IDE

### IntelliJ IDEA
1. Settings → Editor → Code Style → Java
2. Select "Spring Boot" style from the dropdown
3. Or import `checkstyle.xml` as a code style scheme

### Eclipse
1. Java → Code Style → Checkstyle
2. Configure active Checkstyle configuration
3. Point to your `checkstyle.xml` file

### VS Code
1. Install "Checkstyle for Java" extension
2. Configure to use `checkstyle.xml`

## References

- [Checkstyle Documentation](https://checkstyle.sourceforge.io/)
- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Checkstyle Rules](https://checkstyle.sourceforge.io/checks.html)
