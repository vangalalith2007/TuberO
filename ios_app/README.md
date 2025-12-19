# TuberO iOS Project Setup Guide

This guide provides step-by-step instructions to set up and run the TuberO iOS application using the provided Swift source code.

## Prerequisites
- **Mac** with **Xcode 15+** installed.
- **CocoaPods** installed (`sudo gem install cocoapods`).
- A **Firebase Project** (you should have access to the one used for the Android app).
- A **Google Cloud Project** with Maps SDK for iOS enabled.

---

## Step 1: Project Structure
The source code is organized as follows:
- `Models/`: Data structures (Customer, Operator, etc.)
- `Views/`: SwiftUI views (Login, MainMenu, Splash, etc.)
- `ViewModels/`: Business logic and state management.
- `Services/`: Firebase, Keychain, and Logging utilities.
- `Theme.swift`: Centralized UI styling (colors, spacing).

---

## Step 2: Create Xcode Project
1. Open Xcode and select **"Create a new Xcode project"**.
2. Choose **iOS > App** and click Next.
3. **Product Name**: `TuberO`
4. **Organization Identifier**: `com.vjr` (to match `com.vjr.tubero`)
5. **Interface**: SwiftUI
6. **Language**: Swift
7. Save the project in a new folder.

---

## Step 3: Add Source Files
1. Copy all **files and subfolders** (Models, Views, ViewModels, Services, etc.) from the `ios_app` directory into your project's **inner** `TuberO` folder.
2. In Xcode's Project Navigator (the left sidebar), you will see two "TuberO" entries:
   - The top one with a **blue icon** is the Project Root.
   - The one below it with a **folder icon** is the Source Group.
3. Right-click the **folder icon** `TuberO` and select **"Add Files to 'TuberO'..."**.
4. Select the copied folders and files, ensure **"Create groups"** and **"Copy items if needed"** are checked.

---

## Step 4: Firebase Configuration
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Select your project and click **"Add app" > iOS**.
3. **iOS Bundle ID**: `com.vjr.tubero` (Must match your Xcode project).
4. Download the `GoogleService-Info.plist` file.
5. Drag and drop `GoogleService-Info.plist` into the **inner** `TuberO` folder in Xcode (the same folder where you added the source files).
6. Ensure **"Copy items if needed"** and **"Add to targets: TuberO"** are checked.

---

## Step 5: Install Dependencies (Swift Package Manager)
Xcode has a built-in UI for managing dependencies called Swift Package Manager (SPM).

1. In Xcode, go to **File > Add Package Dependencies...**.
2. **Add Firebase**:
   - Search for: `https://github.com/firebase/firebase-ios-sdk`
   - Select **Firebase Auth** and **Firebase Firestore** from the list of package products.
3. **MapKit (Apple Maps)**:
   - No external package is needed! MapKit is built into iOS.
4. Xcode will automatically download and link the Firebase libraries to your project.

---

## Step 6: Configure Phone Authentication
1. In Firebase Console, go to **Authentication > Sign-in method** and enable **Phone**.
2. In Xcode, go to the **Signing & Capabilities** tab.
3. Click **+ Capability** (top left of the tab).
4. **Search for "Push Notifications"**:
   - If it doesn't appear, ensure you have selected a **Team** in the "Signing" section.
   - *Note: If you are using a free personal Apple ID, Push Notifications might not be available. Firebase will automatically fall back to reCAPTCHA verification (URL Schemes).*
5. Click **+ Capability** again and add **Background Modes**.
   - Check **Remote notifications**.
6. Go to the **Info** tab.
7. Under **URL Types**, add a new one:
   - **Identifier**: `Firebase Phone Auth`
   - **URL Schemes**: Paste your **REVERSED_CLIENT_ID** here.
     - Based on your file, use: `com.googleusercontent.apps.346511906924-t3i6ulsgakqembkigam75sajgdu516fo`

---

## Step 7: Map Setup (Apple Maps)
Since we are using Apple Maps (MapKit), no API key initialization is required in code.
1. In Xcode, go to the **Signing & Capabilities** tab.
2. Click **+ Capability** and add **Maps**.
3. Ensure **Location Updates** is checked under **Background Modes** if you need to track user location in the background.
4. Add the following keys to your `Info.plist`:
   - **Option A (The Easy Way - UI)**:
     1. Click your project (blue icon) in the left sidebar.
     2. Select the **Info** tab at the top.
     3. Hover over any row and click the **(+)** button.
     4. Paste `Privacy - Location When In Use Usage Description` and enter the message.
     5. Repeat for `Privacy - Location Always and When In Use Usage Description`.
   - **Option B (The Raw Way - XML)**:
     1. Right-click `Info.plist` > **Open As > Source Code**.
     2. Paste these inside the `<dict>` tag:
        ```xml
        <key>NSLocationWhenInUseUsageDescription</key>
        <string>We need your location to find nearby machinery.</string>
        <key>NSLocationAlwaysAndWhenInUseUsageDescription</key>
        <string>We need your location to find nearby machinery even in the background.</string>
        ```

---

## Step 8: Run the App
1. Select a Simulator (e.g., iPhone 15) or a physical device.
2. Press **Cmd + R** to build and run.
3. Use the **Debug Bypass** on the Login screen (test number `1234567890`) for initial testing.

---

## UI Alignment Notes
The iOS app has been meticulously aligned with the Android version:
- **Colors**: Uses the TuberO Green theme (#2E7D32).
- **Spacing**: Matches Android's 16dp/24dp padding and 60dp button heights.
- **Icons**: Uses SF Symbols that correspond to Android's Material icons.
- **Logs**: Uses a custom `Logger` that prints tags like `TuberODebug` for easy filtering in the Xcode console.
