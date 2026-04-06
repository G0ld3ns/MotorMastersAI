# SonarQube Integration Guide

## Overview

SonarQube (via SonarCloud) analyzes your code for bugs, vulnerabilities, code smells, and code coverage. It integrates into your CI/CD pipeline and blocks builds if quality gates aren't met.

## Setup Steps

### 1. Create SonarCloud Account

1. Go to [sonarcloud.io](https://sonarcloud.io)
2. Sign up with your GitHub account
3. Click **Create new organization**
4. Choose **GitHub** as the platform
5. Select your GitHub organization/user
6. Authorize SonarCloud to access your GitHub repositories

### 2. Generate SonarCloud Token

1. Click your profile icon → **My Account**
2. Go to **Security** tab
3. Under "Tokens", click **Generate**
4. Name it "github-actions"
5. Copy the token (you won't see it again!)

### 3. Add GitHub Secrets

In your GitHub repository:

1. Settings → **Secrets and variables** → **Actions**
2. Click **New repository secret**
3. Add these two secrets:
   - **Name**: `SONAR_TOKEN`
     **Value**: `<paste your SonarCloud token>`
   - **Name**: `SONAR_ORGANIZATION`
     **Value**: `<your-github-username-or-org>` (or your SonarCloud organization key)

### 4. Verify Your Setup

1. Push code to `main` or `develop` branch
2. Go to **Actions** tab in GitHub
3. Wait for the SonarQube Scan step to complete
4. Visit `https://sonarcloud.io/dashboard?id=motormastersai` to view results

## Dashboard Features

SonarCloud dashboard shows:

- **Bugs**: Code defects that should be fixed
- **Vulnerabilities**: Security risks
- **Code Smells**: Code quality issues
- **Coverage**: Test code coverage percentage
- **Duplicates**: Duplicated code blocks
- **Hotspots**: Code areas with security implications

## Quality Gates

The CI pipeline checks SonarCloud Quality Gates:

- Must pass to allow merge
- Default gate requires:
  - No critical issues
  - New code coverage ≥ 80%
  - Zero security hotspots

Edit quality gates in SonarCloud → Project settings

## Local Development

To run SonarQube locally:

```bash
cd MotorMastersAI
./gradlew sonarqube -Dsonar.host.url=https://sonarcloud.io \
  -Dsonar.login=<YOUR_TOKEN> \
  -Dsonar.organization=<YOUR_ORG>
```

## Troubleshooting

**Error: "Unauthorized"**
- Check your `SONAR_TOKEN` is correct and not expired
- Verify secret is set in GitHub Settings

**Error: "Project not found"**
- Ensure `SONAR_ORGANIZATION` matches your SonarCloud org key
- Check projectKey in `sonar-project.properties` matches

**Scan skipped**
- PR scans only work if SonarCloud can access your repo
- Ensure GitHub permissions are granted

## References

- [SonarCloud Documentation](https://docs.sonarcloud.io)
- [SonarQube Gradle Plugin](https://docs.sonarcloud.io/advanced-setup/ci-cd-integrations/github-actions-integration/)
