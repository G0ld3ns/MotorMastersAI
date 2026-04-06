# CI/CD Setup Guide

## GitHub Actions Pipeline

Your project now has automated CI/CD configured with GitHub Actions. The pipeline includes:

### 📋 Pipeline Stages

1. **Backend Job** - Build and test Spring Boot application
   - Sets up JDK 21
   - Starts MySQL service for testing
   - Builds with Gradle
   - Runs unit tests
   - Runs Checkstyle code quality checks

2. **Frontend Job** - Build and lint React application
   - Sets up Node.js 20
   - Installs dependencies
   - Runs ESLint
   - Builds production bundle

3. **Docker Job** - Build and push Docker images
   - Requires both backend and frontend jobs to pass
   - Builds backend Docker image
   - Builds frontend Docker image
   - Pushes to Docker Hub (on main branch only)

### 🔐 Setup Instructions

1. **Push to GitHub**
   ```bash
   git init
   git add .
   git commit -m "Initial commit with CI/CD setup"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/MotorMastersAI.git
   git push -u origin main
   ```

2. **Configure GitHub Secrets** (for Docker push)
   - Go to: Settings → Secrets and variables → Actions
   - Add these secrets:
     - `DOCKER_USERNAME`: Your Docker Hub username
     - `DOCKER_PASSWORD`: Your Docker Hub access token or password

3. **Trigger Pipeline**
   - Push code to `main` or `develop` branch
   - Or create a pull request
   - Check the "Actions" tab to monitor build status

### 📦 Artifacts

- Backend JAR: Built at `MotorMastersAI/build/libs/`
- Frontend dist: Built at `Frontend/dist/`
- Docker images: Pushed to Docker Hub with tags:
  - `username/motormastersai-backend:latest`
  - `username/motormastersai-frontend:latest`

### 🚀 Deployment (Optional Next Steps)

To add deployment, extend the CI workflow with:
- Deploy to cloud platforms (AWS, GCP, Azure)
- Update docker-compose on production server
- Send notifications (Slack, email)

Edit `.github/workflows/ci.yml` to add deployment jobs as needed.
