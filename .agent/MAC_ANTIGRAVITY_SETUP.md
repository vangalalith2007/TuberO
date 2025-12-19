# Using Upanta with AntiGravity on Mac

## 📋 Complete Setup Guide

This guide shows you how to set up the Upanta iOS project on your Mac and use AntiGravity to continue development with full context.

---

## Part 1: Transfer Files to Mac

### Option A: Using the F Drive Transfer Folder (Recommended for USB Transfer)

1. **Copy from F Drive to USB/External Drive**
   ```
   - Insert USB drive into Windows PC
   - Copy entire folder: F:\Upanta-iOS-Transfer
   - Safely eject USB drive
   ```

2. **Transfer to Mac**
   ```
   - Connect USB drive to Mac
   - Copy Upanta-iOS-Transfer to Mac (e.g., ~/Documents/)
   - Eject USB drive
   ```

### Option B: Clone from GitHub (Best Option - Recommended)

```bash
# Open Terminal on Mac
cd ~/Documents
git clone https://github.com/ToLegaSystems/upanta.git
cd upanta
```

**Why this is better:**
- ✅ Gets latest code with full Git history
- ✅ Easier to sync changes
- ✅ Smaller download (no duplicates)
- ✅ Ready for Git operations

---

## Part 2: Mac System Setup

### 1. Install Required Software

**Xcode** (Required)
```bash
# Option 1: App Store (Recommended)
# Open App Store → Search "Xcode" → Install

# Option 2: Command Line Tools only (if you don't need full Xcode)
xcode-select --install
```

**Verify Installation:**
```bash
xcode-select -p
# Should output: /Applications/Xcode.app/Contents/Developer
```

**Git** (Pre-installed on macOS)
```bash
git --version
# Should show: git version 2.x.x
```

### 2. Configure Git on Mac

```bash
# Set your identity
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# Set up credential helper (stores passwords)
git config --global credential.helper osxkeychain
```

### 3. Set Up SSH Key (Optional but Recommended)

```bash
# Generate SSH key
ssh-keygen -t ed25519 -C "your.email@example.com"
# Press Enter to accept default location
# Press Enter twice for no passphrase (or set one)

# Copy public key
cat ~/.ssh/id_ed25519.pub
# Copy the output

# Add to GitHub:
# 1. Go to: https://github.com/settings/keys
# 2. Click "New SSH key"
# 3. Paste the key
# 4. Click "Add SSH key"

# Test connection
ssh -T git@github.com
# Should see: "Hi [username]! You've successfully authenticated..."
```

---

## Part 3: iOS Project Setup

### 1. Navigate to Project

**If using transferred folder:**
```bash
cd ~/Documents/Upanta-iOS-Transfer/Upanta
```

**If cloned from GitHub:**
```bash
cd ~/Documents/upanta/ios/Upanta
```

### 2. Download Firebase Configuration

**CRITICAL STEP - Don't skip!**

1. Go to: https://console.firebase.google.com
2. Select project: **upanta-app**
3. Click iOS app (or add iOS app if not exists)
4. Download **GoogleService-Info.plist**
5. Save it to your Downloads folder

### 3. Open Project in Xcode

```bash
# Open the Xcode project
open Upanta.xcodeproj
```

**Or double-click** `Upanta.xcodeproj` in Finder

### 4. Add Firebase Configuration to Xcode

1. In Xcode, find the project navigator (left sidebar)
2. Drag `GoogleService-Info.plist` from Downloads into the project
3. **Important**: Check these boxes in the dialog:
   - ✅ "Copy items if needed"
   - ✅ Select "Upanta" target
4. Click "Finish"

### 5. Install Firebase Dependencies

**In Xcode:**
1. File → Add Packages...
2. Enter URL: `https://github.com/firebase/firebase-ios-sdk`
3. Click "Add Package"
4. Select these products:
   - ✅ FirebaseAuth
   - ✅ FirebaseFirestore
   - ✅ FirebaseFirestoreSwift
5. Click "Add Package"

**Wait for packages to download** (may take a few minutes)

### 6. Configure Project Settings

1. Select project in navigator (top item)
2. Select "Upanta" target
3. **General tab:**
   - Bundle Identifier: `com.upanta.Upanta`
   - Deployment Target: iOS 15.0 or later
   - Team: Select your Apple Developer account

4. **Signing & Capabilities tab:**
   - ✅ Automatically manage signing
   - Select your Team
   - Add capability: **Background Modes** → Location updates

### 7. Build and Run

```bash
# In Xcode:
# 1. Select a simulator (e.g., iPhone 15)
# 2. Press Cmd+R (or click Play button)
```

**First build may take a few minutes**

---

## Part 4: Using AntiGravity on Mac

### 1. Open Project in AntiGravity

**If you transferred the folder:**
```
1. Open AntiGravity application
2. File → Open Folder
3. Navigate to: ~/Documents/Upanta-iOS-Transfer
4. Click "Open"
```

**If you cloned from GitHub:**
```
1. Open AntiGravity application
2. File → Open Folder
3. Navigate to: ~/Documents/upanta
4. Click "Open"
```

### 2. AntiGravity Will Auto-Load Context

AntiGravity will automatically read:
- ✅ `.agent/PROJECT_CONTEXT.md` - Complete project overview
- ✅ `.agent/ARCHITECTURE.md` - System architecture
- ✅ `.agent/FIREBASE_SCHEMA.md` - Database schema
- ✅ `.agent/IOS_SETUP.md` - iOS setup guide
- ✅ All other documentation files
- ✅ Git history and recent commits
- ✅ File structure and code

### 3. Start Your First AntiGravity Session

**Say something like:**

> "I'm now on my Mac. Help me continue iOS development for Upanta. What's the current status and what should I work on next?"

**Or:**

> "Review the iOS project and tell me what views and features are complete and what still needs to be implemented."

**Or:**

> "I want to implement the customer dashboard view with MapKit. Guide me through it."

### 4. AntiGravity Context Awareness

AntiGravity will know:
- ✅ This is a dual-platform app (Android complete, iOS in progress)
- ✅ MVVM architecture pattern
- ✅ Firebase Firestore database structure
- ✅ All data models (User, Machinery, Inventory, etc.)
- ✅ What's implemented vs. what's pending
- ✅ Android implementation for reference
- ✅ Project goals and requirements

---

## Part 5: Verify Everything Works

### Checklist

```bash
# 1. Verify Git
git status
# Should show: On branch master

# 2. Verify Firebase config exists
ls -la Upanta/GoogleService-Info.plist
# Should show the file

# 3. Verify Xcode can build
# In Xcode: Cmd+B (Build)
# Should succeed with no errors

# 4. Verify simulator runs
# In Xcode: Cmd+R (Run)
# Simulator should launch with app
```

### Test the App

1. **Run in Simulator**
   - Select iPhone simulator
   - Press Cmd+R
   - App should launch

2. **Test Location Permissions**
   - Simulator → Features → Location → Custom Location
   - Set: Latitude 28.6139, Longitude 77.2090 (Delhi)

3. **Test Firebase Connection**
   - Use test phone number: `919876543210`
   - Should connect to Firebase database

---

## Part 6: Common AntiGravity Commands

### Getting Started
```
"Show me the current iOS project structure"
"What iOS views have been implemented?"
"What's the status of the iOS app?"
```

### Development Tasks
```
"Implement the customer dashboard view with MapKit"
"Create the operator registration flow"
"Add real-time location tracking for operators"
"Implement the machinery selection screen"
```

### Understanding Code
```
"Explain how the FirebaseService works"
"Show me the data flow for fetching online operators"
"How does the location service integrate with Firebase?"
```

### Debugging
```
"The map is not showing operators, help me debug"
"Firebase data is not loading, what could be wrong?"
"Location permissions are not working, fix it"
```

---

## Part 7: Troubleshooting

### Issue: Xcode Won't Build

**Error: "No such module 'Firebase'"**
```
Solution:
1. File → Packages → Reset Package Caches
2. Clean build folder: Cmd+Shift+K
3. Rebuild: Cmd+B
```

**Error: "GoogleService-Info.plist not found"**
```
Solution:
1. Verify file is in project navigator
2. Check target membership (should be checked)
3. Re-add the file if needed
```

### Issue: Location Not Working

```
Solution:
1. Check Info.plist has location usage descriptions
2. In simulator: Features → Location → Custom Location
3. Verify location permissions in code
```

### Issue: Firebase Connection Failed

```
Solution:
1. Verify GoogleService-Info.plist is correct file
2. Check internet connection
3. Verify Firebase project ID matches
4. Check Firestore security rules
```

### Issue: Git Authentication Failed

```bash
# Set up credential helper
git config --global credential.helper osxkeychain

# Or use SSH (recommended)
git remote set-url origin git@github.com:ToLegaSystems/upanta.git
```

---

## Part 8: Syncing Changes

### Pull Latest Changes from GitHub

```bash
cd ~/Documents/upanta
git pull origin master
```

### Push Your Changes

```bash
git add .
git commit -m "Implement customer dashboard view"
git push origin master
```

### Sync Between Windows and Mac

**On Windows:**
```bash
git add .
git commit -m "Update Android features"
git push origin master
```

**On Mac:**
```bash
git pull origin master
# Your Mac now has Windows changes
```

---

## Quick Reference Card

### Essential Paths
```
Project Root: ~/Documents/upanta
iOS Project: ~/Documents/upanta/ios/Upanta
Documentation: ~/Documents/upanta/.agent
Xcode Project: ~/Documents/upanta/ios/Upanta/Upanta.xcodeproj
```

### Essential Commands
```bash
# Open in Xcode
open Upanta.xcodeproj

# Build
Cmd+B

# Run
Cmd+R

# Clean
Cmd+Shift+K

# Git status
git status

# Pull changes
git pull origin master
```

### Essential Files
```
GoogleService-Info.plist - Firebase config (download separately)
Info.plist - App configuration
UpantaApp.swift - App entry point
.agent/IOS_SETUP.md - Detailed setup guide
.agent/PROJECT_CONTEXT.md - Project overview
```

---

## 🎉 You're Ready!

1. ✅ Transfer files to Mac (or clone from GitHub)
2. ✅ Install Xcode
3. ✅ Download GoogleService-Info.plist
4. ✅ Open project in Xcode
5. ✅ Add Firebase packages
6. ✅ Build and run
7. ✅ Open in AntiGravity
8. ✅ Start developing!

**AntiGravity will have full context** from all the documentation files and will guide you through iOS development!

---

## Need Help?

**In AntiGravity, just ask:**
- "I'm stuck on [specific issue]"
- "How do I implement [feature]?"
- "Explain [code/concept]"
- "What should I work on next?"

AntiGravity has complete context of your project and can help with any development task!
