# Quick Start Guide - Upanta

## For Resuming Work (Windows)

### 1. Review Context
Read these files in order:
1. `PROJECT_CONTEXT.md` - Complete project overview
2. `ARCHITECTURE.md` - System architecture and patterns
3. `FIREBASE_SCHEMA.md` - Database structure
4. `ANDROID_SETUP.md` - Android-specific setup

### 2. Check Current Status
- Review recent conversation history
- Check Firebase Console for data
- Verify Android Studio project opens correctly

### 3. Continue Development
- Android app is complete and ready for Play Store
- iOS app is in progress - continue with Views and ViewModels

## For Mac Migration (iOS Development)

### 1. Prepare on Windows
```bash
cd c:\Dec\Upanta
git add .
git commit -m "Sync before Mac migration"
git push origin main
```

### 2. Setup on Mac
```bash
# Clone repository
git clone <repository-url>
cd Upanta

# Read setup guide
cat .agent/IOS_SETUP.md

# Open iOS project
cd ios
open Upanta.xcodeproj
```

### 3. Configure iOS
1. Add `GoogleService-Info.plist` (download from Firebase Console)
2. Install Firebase packages via Swift Package Manager
3. Build and run

## Essential Context Files

| File | Purpose |
|------|---------|
| `PROJECT_CONTEXT.md` | Complete project overview, tech stack, status |
| `ARCHITECTURE.md` | MVVM architecture, data flow, Firebase design |
| `FIREBASE_SCHEMA.md` | Database collections, fields, queries |
| `ANDROID_SETUP.md` | Android configuration and troubleshooting |
| `IOS_SETUP.md` | iOS/Mac setup and development guide |

## Key Information

### Firebase Project
- **Project ID**: upanta-app
- **Android Package**: com.upanta
- **iOS Bundle**: com.upanta.Upanta

### Test Users
- Customer: `919876543210`
- Operator 1: `919876543211`
- Operator 2: `919876543212`

### Current Status
- ✅ Android: Complete, ready for Play Store
- 🚧 iOS: Models and services created, views in progress

## AntiGravity Context Restoration

When starting a new session, AntiGravity will:
1. Read conversation history for recent work
2. Access these `.agent/` documentation files
3. Understand project structure from file system
4. Review open files for current focus area

All context is preserved in:
- Git repository (code)
- `.agent/` directory (documentation)
- Firebase (data and schema)
- Conversation history (decisions and changes)
