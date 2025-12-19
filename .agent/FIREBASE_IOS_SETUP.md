# Firebase Console - iOS App Setup Guide

## Complete Step-by-Step Instructions

This guide shows you exactly how to set up iOS app in Firebase Console and download the required configuration file.

---

## Prerequisites

- Firebase project already exists: **upanta-app**
- You have access to Firebase Console
- You're logged in with the correct Google account

---

## Part 1: Access Firebase Console

### Step 1: Open Firebase Console

1. Open browser and go to: **https://console.firebase.google.com**
2. Sign in with your Google account (if not already signed in)
3. You should see your Firebase projects

### Step 2: Select Your Project

1. Find and click on: **upanta-app** (or your project name)
2. You'll be taken to the project overview page

---

## Part 2: Add iOS App (If Not Already Added)

### Check if iOS App Already Exists

1. In the left sidebar, click **Project Overview** (house icon at top)
2. Look at the center of the page under "Get started by adding Firebase to your app"
3. You should see icons for different platforms

**If you see an iOS app already registered:**
- You'll see an iOS icon with bundle ID `com.upanta.Upanta`
- Skip to **Part 3** to download the config file

**If iOS app is NOT registered yet:**
- Continue with the steps below

### Step 3: Add iOS App

1. Click the **iOS icon** (Apple logo)
2. You'll see "Add Firebase to your iOS app" dialog

### Step 4: Register App

**Fill in the form:**

1. **iOS bundle ID** (Required):
   ```
   com.upanta.Upanta
   ```
   ⚠️ **IMPORTANT**: Must match exactly what's in Xcode

2. **App nickname** (Optional):
   ```
   Upanta iOS
   ```

3. **App Store ID** (Optional):
   ```
   Leave blank for now
   ```

4. Click **Register app** button

---

## Part 3: Download Configuration File

### Step 5: Download GoogleService-Info.plist

After registering (or if app already exists):

1. You'll see "Download GoogleService-Info.plist" section
2. Click the **Download GoogleService-Info.plist** button
3. File will download to your Downloads folder

**File name:** `GoogleService-Info.plist`

**⚠️ CRITICAL**: This is the ONLY file you need to download!

### Alternative: Download Config File Later

If you already registered the app and need to download the file again:

1. Go to Firebase Console → Your Project
2. Click the **gear icon** (⚙️) next to "Project Overview"
3. Select **Project settings**
4. Scroll down to "Your apps" section
5. Find your iOS app (com.upanta.Upanta)
6. Click the **download icon** or "GoogleService-Info.plist" link
7. File downloads to your Downloads folder

---

## Part 4: Verify the Downloaded File

### What's in GoogleService-Info.plist?

Open the file in a text editor to verify it contains:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>API_KEY</key>
    <string>AIza...</string>
    <key>GCM_SENDER_ID</key>
    <string>...</string>
    <key>PLIST_VERSION</key>
    <string>1</string>
    <key>BUNDLE_ID</key>
    <string>com.upanta.Upanta</string>
    <key>PROJECT_ID</key>
    <string>upanta-app</string>
    ...
</dict>
</plist>
```

**Verify these values:**
- ✅ `BUNDLE_ID` = `com.upanta.Upanta`
- ✅ `PROJECT_ID` = `upanta-app`
- ✅ File has API keys and configuration

---

## Part 5: Enable Firebase Services (Optional but Recommended)

### Step 6: Enable Authentication

1. In Firebase Console, click **Authentication** in left sidebar
2. Click **Get started** (if first time)
3. Click **Sign-in method** tab
4. Enable **Phone** authentication:
   - Click on "Phone"
   - Toggle "Enable"
   - Click "Save"

### Step 7: Verify Firestore Database

1. Click **Firestore Database** in left sidebar
2. You should see your existing database with collections:
   - `users`
   - `machineryTypes`
   - `inventory`
   - `callLogs`
3. No action needed - already set up from Android

### Step 8: Set Up Security Rules (If Needed)

1. In Firestore Database, click **Rules** tab
2. Verify rules allow iOS app access
3. Rules should already be configured from Android setup

---

## Part 6: Complete Firebase Setup in Console

### Step 9: Skip SDK Setup (We'll Do This in Xcode)

In the Firebase Console setup wizard:

1. You may see "Add Firebase SDK" step
2. **Skip this** - we'll add packages in Xcode using Swift Package Manager
3. Click **Next** or **Continue to console**

### Step 10: Skip Initialization Code

1. You may see "Add initialization code" step
2. **Skip this** - already done in `UpantaApp.swift`
3. Click **Next** or **Continue to console**

### Step 11: Finish Setup

1. Click **Continue to console** or **Finish**
2. You're done with Firebase Console!

---

## Summary: Files to Download

### Required File (Only 1 file needed!)

| File Name | Where to Download | Required? | Purpose |
|-----------|-------------------|-----------|---------|
| `GoogleService-Info.plist` | Firebase Console → Project Settings → iOS App | ✅ **YES** | Firebase configuration for iOS |

### NOT Required (Don't Download These)

| File | Why Not Needed |
|------|----------------|
| Firebase SDK files | Added via Swift Package Manager in Xcode |
| google-services.json | Android only (already have it) |
| Any .framework files | Using Swift Package Manager instead |

---

## What to Do with GoogleService-Info.plist

### On Windows (Before Mac Transfer)

**Option 1: Email to yourself**
```
1. Attach GoogleService-Info.plist to email
2. Send to your email address
3. Download on Mac later
```

**Option 2: Cloud storage**
```
1. Upload to Google Drive / Dropbox / iCloud
2. Download on Mac later
```

**Option 3: Copy to USB**
```
1. Copy GoogleService-Info.plist to USB drive
2. Transfer to Mac
```

### On Mac (During Xcode Setup)

1. **Download** GoogleService-Info.plist (from email/cloud/USB)
2. **Save** to Downloads folder
3. **Drag** into Xcode project
4. **Check** "Copy items if needed"
5. **Select** "Upanta" target
6. **Click** "Finish"

---

## Verification Checklist

Before leaving Firebase Console:

```
✅ iOS app registered with bundle ID: com.upanta.Upanta
✅ GoogleService-Info.plist downloaded
✅ File contains correct PROJECT_ID and BUNDLE_ID
✅ Phone authentication enabled
✅ Firestore database accessible
✅ Security rules configured
```

---

## Firebase Console Navigation Reference

### Quick Links

| Task | Navigation Path |
|------|-----------------|
| Download config file | ⚙️ Project Settings → Your apps → iOS app → Download |
| View Firestore data | Firestore Database → Data tab |
| Manage authentication | Authentication → Sign-in method |
| Check security rules | Firestore Database → Rules tab |
| View app settings | ⚙️ Project Settings → General tab |

---

## Troubleshooting

### Issue: Can't Find iOS App

**Solution:**
1. Go to Project Settings (⚙️ icon)
2. Scroll to "Your apps" section
3. If no iOS app, click "Add app" → iOS icon
4. Register with bundle ID: `com.upanta.Upanta`

### Issue: Downloaded Wrong File

**Check:**
- File name should be exactly: `GoogleService-Info.plist`
- NOT: `google-services.json` (that's Android)
- NOT: Any .framework or .zip files

### Issue: File Doesn't Have Correct Bundle ID

**Solution:**
1. Delete the iOS app from Firebase Console
2. Re-register with correct bundle ID: `com.upanta.Upanta`
3. Download new GoogleService-Info.plist

### Issue: Can't Download File Again

**Solution:**
1. Firebase Console → ⚙️ Project Settings
2. Scroll to "Your apps"
3. Find iOS app
4. Click download icon next to app name

---

## Security Notes

### Keep GoogleService-Info.plist Safe

- ✅ **DO**: Keep in your project (Xcode will include it)
- ✅ **DO**: Add to Git (it's needed for the app to work)
- ⚠️ **DON'T**: Share publicly or post online
- ⚠️ **DON'T**: Commit API keys to public repositories

### API Key Security

The API keys in GoogleService-Info.plist are:
- ✅ Safe to include in your app
- ✅ Protected by bundle ID restrictions
- ✅ Only work with your specific app

---

## Next Steps After Download

1. ✅ **Save** GoogleService-Info.plist safely
2. ✅ **Transfer** to Mac (email/cloud/USB)
3. ✅ **Add** to Xcode project when setting up
4. ✅ **Verify** app connects to Firebase
5. ✅ **Test** with Firebase Authentication

---

## Quick Reference Card

### Essential Information

```
Firebase Project: upanta-app
iOS Bundle ID: com.upanta.Upanta
Required File: GoogleService-Info.plist
Download From: Firebase Console → Project Settings → iOS App
```

### Firebase Console URL

```
https://console.firebase.google.com/project/upanta-app
```

### Direct Links (Replace PROJECT_ID with your project ID)

```
Project Settings:
https://console.firebase.google.com/project/upanta-app/settings/general

Firestore Database:
https://console.firebase.google.com/project/upanta-app/firestore

Authentication:
https://console.firebase.google.com/project/upanta-app/authentication
```

---

## Visual Step Summary

```
1. Open Firebase Console
   ↓
2. Select "upanta-app" project
   ↓
3. Click ⚙️ Project Settings
   ↓
4. Scroll to "Your apps"
   ↓
5. Find iOS app OR click "Add app" → iOS
   ↓
6. Download GoogleService-Info.plist
   ↓
7. Save file safely
   ↓
8. Transfer to Mac
   ↓
9. Add to Xcode project
   ↓
10. Done! ✅
```

---

## That's It!

You only need **ONE file**: `GoogleService-Info.plist`

Everything else (Firebase SDK, packages, etc.) will be added in Xcode using Swift Package Manager.

**Next**: Follow the Mac setup guide to add this file to your Xcode project!
