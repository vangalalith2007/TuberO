# Mac AntiGravity Setup - Quick Visual Guide

## 🎯 Your Goal
Get iOS development running on Mac with full AntiGravity context

---

## 📦 Step 1: Get the Code on Mac

### Option A: Clone from GitHub ⭐ RECOMMENDED
```
┌─────────────────────────────────────┐
│  Open Terminal on Mac               │
│                                     │
│  $ cd ~/Documents                   │
│  $ git clone https://github.com/    │
│    ToLegaSystems/upanta.git         │
│  $ cd upanta                        │
└─────────────────────────────────────┘
```
**Why?** Latest code + Git history + Easy sync

### Option B: Transfer from F Drive
```
┌─────────────────────────────────────┐
│  1. Copy F:\Upanta-iOS-Transfer     │
│     to USB drive                    │
│                                     │
│  2. Connect USB to Mac              │
│                                     │
│  3. Copy to ~/Documents/            │
└─────────────────────────────────────┘
```

---

## 🔧 Step 2: Install Xcode

```
┌─────────────────────────────────────┐
│  App Store → Search "Xcode"         │
│  → Install (takes ~30 min)          │
│                                     │
│  Or: $ xcode-select --install       │
└─────────────────────────────────────┘
```

---

## 🔥 Step 3: Get Firebase Config

```
┌─────────────────────────────────────┐
│  1. https://console.firebase.google.com
│  2. Select: upanta-app              │
│  3. iOS app settings                │
│  4. Download:                       │
│     GoogleService-Info.plist        │
│  5. Save to Downloads               │
└─────────────────────────────────────┘
```

**⚠️ CRITICAL** - Don't skip this step!

---

## 📱 Step 4: Open in Xcode

```
┌─────────────────────────────────────┐
│  $ cd ~/Documents/upanta/ios/Upanta │
│  $ open Upanta.xcodeproj            │
│                                     │
│  Or: Double-click Upanta.xcodeproj  │
│      in Finder                      │
└─────────────────────────────────────┘
```

---

## ➕ Step 5: Add Firebase to Xcode

### 5a. Add GoogleService-Info.plist
```
┌─────────────────────────────────────┐
│  In Xcode:                          │
│  1. Drag GoogleService-Info.plist   │
│     from Downloads into project     │
│  2. ✅ "Copy items if needed"       │
│  3. ✅ Select "Upanta" target       │
│  4. Click "Finish"                  │
└─────────────────────────────────────┘
```

### 5b. Add Firebase Packages
```
┌─────────────────────────────────────┐
│  In Xcode:                          │
│  1. File → Add Packages             │
│  2. URL: https://github.com/        │
│     firebase/firebase-ios-sdk       │
│  3. Select:                         │
│     ✅ FirebaseAuth                 │
│     ✅ FirebaseFirestore            │
│     ✅ FirebaseFirestoreSwift       │
│  4. Click "Add Package"             │
└─────────────────────────────────────┘
```

---

## ▶️ Step 6: Build & Run

```
┌─────────────────────────────────────┐
│  In Xcode:                          │
│  1. Select simulator (iPhone 15)    │
│  2. Press Cmd+R                     │
│  3. Wait for build...               │
│  4. App launches in simulator! 🎉  │
└─────────────────────────────────────┘
```

---

## 🤖 Step 7: Open in AntiGravity

```
┌─────────────────────────────────────┐
│  1. Open AntiGravity app            │
│  2. File → Open Folder              │
│  3. Select: ~/Documents/upanta      │
│  4. Click "Open"                    │
└─────────────────────────────────────┘
```

---

## 💬 Step 8: Start Developing with AntiGravity

### First Message to AntiGravity:
```
"I'm now on my Mac. Help me continue iOS 
development for Upanta. What's the current 
status and what should I work on next?"
```

### What AntiGravity Knows:
```
✅ Complete project context
✅ MVVM architecture
✅ Firebase database schema
✅ All data models
✅ What's done vs. pending
✅ Android implementation (for reference)
✅ iOS setup and configuration
```

### AntiGravity Auto-Reads:
```
📄 .agent/PROJECT_CONTEXT.md
📄 .agent/ARCHITECTURE.md
📄 .agent/FIREBASE_SCHEMA.md
📄 .agent/IOS_SETUP.md
📄 All other documentation
📂 Git history
📂 File structure
```

---

## 🎯 Common AntiGravity Commands

### Getting Started
```
"Show me the iOS project structure"
"What's implemented and what's pending?"
"Explain the current architecture"
```

### Development
```
"Implement the customer dashboard with MapKit"
"Create the operator registration flow"
"Add real-time location tracking"
```

### Debugging
```
"The map isn't showing operators, help debug"
"Firebase isn't connecting, what's wrong?"
"Fix the location permissions issue"
```

---

## ✅ Verification Checklist

Before starting development:
```
□ Xcode installed and working
□ Project opens in Xcode
□ GoogleService-Info.plist added
□ Firebase packages installed
□ Project builds (Cmd+B)
□ App runs in simulator (Cmd+R)
□ AntiGravity has folder open
□ Can see .agent/ documentation
```

---

## 🆘 Quick Troubleshooting

### Build Fails
```
Cmd+Shift+K (Clean)
File → Packages → Reset Package Caches
Cmd+B (Rebuild)
```

### Firebase Error
```
Verify GoogleService-Info.plist is in project
Check target membership
Re-add file if needed
```

### Location Not Working
```
Simulator → Features → Location → Custom Location
Set: Lat 28.6139, Lon 77.2090
```

---

## 📚 Documentation Files

All in `.agent/` directory:

| File | What It Contains |
|------|------------------|
| `MAC_ANTIGRAVITY_SETUP.md` | **This complete guide** |
| `IOS_SETUP.md` | Detailed iOS setup |
| `PROJECT_CONTEXT.md` | Project overview |
| `ARCHITECTURE.md` | Technical architecture |
| `FIREBASE_SCHEMA.md` | Database structure |
| `QUICK_START.md` | Quick reference |

---

## 🔄 Syncing Between Windows & Mac

### Pull latest changes:
```bash
git pull origin master
```

### Push your changes:
```bash
git add .
git commit -m "Your message"
git push origin master
```

---

## 🎉 You're All Set!

```
✅ Code on Mac
✅ Xcode configured
✅ Firebase connected
✅ AntiGravity has full context
✅ Ready to develop!
```

**AntiGravity will guide you through iOS development with complete project knowledge!**

---

## 📞 Need More Help?

**Read the detailed guide:**
`.agent/MAC_ANTIGRAVITY_SETUP.md`

**In AntiGravity, just ask:**
"I need help with [anything]"
