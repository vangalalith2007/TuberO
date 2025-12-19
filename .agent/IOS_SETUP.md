# iOS Setup Guide - Upanta

## Prerequisites
- **macOS**: Monterey (12.0) or later
- **Xcode**: 14.0 or later
- **Swift**: 5.7+
- **iOS Deployment Target**: 15.0+

## Quick Start on Mac

### 1. Clone Repository
```bash
git clone <repository-url>
cd Upanta/ios
```

### 2. Firebase Configuration
1. Download `GoogleService-Info.plist` from Firebase Console
2. Add to Xcode project at `ios/Upanta/Upanta/GoogleService-Info.plist`
3. Ensure "Copy items if needed" is checked

### 3. Install Dependencies (Swift Package Manager)
1. Open `Upanta.xcodeproj` in Xcode
2. File → Add Packages
3. Add: `https://github.com/firebase/firebase-ios-sdk`
4. Select: FirebaseAuth, FirebaseFirestore, FirebaseFirestoreSwift

### 4. Configure Info.plist
Add location permissions:
```xml
<key>NSLocationWhenInUseUsageDescription</key>
<string>We need your location to show nearby operators</string>
<key>NSLocationAlwaysAndWhenInUseUsageDescription</key>
<string>We need your location to broadcast your availability</string>
```

### 5. Project Settings
- **Bundle Identifier**: com.upanta.Upanta
- **Deployment Target**: iOS 15.0
- **Capabilities**: Background Modes → Location updates

## Project Structure
```
ios/Upanta/Upanta/
├── App/UpantaApp.swift
├── Models/ (User, MachineryType, Inventory, Variant)
├── Views/ (SwiftUI views)
├── ViewModels/
├── Services/FirebaseService.swift
└── GoogleService-Info.plist
```

## Key Implementation Files

### FirebaseService.swift
```swift
import FirebaseFirestore

class FirebaseService: ObservableObject {
    private let db = Firestore.firestore()
    
    func fetchOnlineOperators(completion: @escaping ([User]) -> Void) {
        db.collection("users")
            .whereField("userType", isEqualTo: "OPERATOR")
            .whereField("isOnline", isEqualTo: true)
            .addSnapshotListener { snapshot, error in
                let operators = snapshot?.documents.compactMap { 
                    try? $0.data(as: User.self) 
                } ?? []
                completion(operators)
            }
    }
}
```

### UpantaApp.swift
```swift
import SwiftUI
import FirebaseCore

@main
struct UpantaApp: App {
    init() {
        FirebaseApp.configure()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
```

## Running & Testing
1. Open project in Xcode
2. Select simulator/device
3. Press Cmd+R to run
4. Use same test data as Android (shared Firebase database)

## Migration from Windows to Mac
1. Commit and push all changes from Windows
2. Clone repository on Mac
3. Add `GoogleService-Info.plist`
4. Install dependencies via SPM
5. Build and run in Xcode

## Troubleshooting
- **Firebase not configured**: Ensure `FirebaseApp.configure()` in app init
- **Location not updating**: Check Info.plist permissions and request authorization
- **Build errors**: Clean build folder (Cmd+Shift+K) and rebuild

## Resources
- [Firebase iOS Setup](https://firebase.google.com/docs/ios/setup)
- [SwiftUI Documentation](https://developer.apple.com/documentation/swiftui)
- [MapKit Guide](https://developer.apple.com/documentation/mapkit)
