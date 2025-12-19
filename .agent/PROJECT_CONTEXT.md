# Upanta Project Context

## Project Overview
**Upanta** is a dual-platform (Android & iOS) real-time, location-based service marketplace application connecting customers with heavy machinery/equipment operators.

### Application Type
- **Platform**: Native Android (Kotlin) + Native iOS (Swift)
- **Architecture**: MVVM pattern with Firebase backend
- **Primary Use Case**: Real-time operator location tracking and service booking

## Core Functionality

### User Roles
1. **Customer**: Browse available operators, view real-time locations on map, filter by equipment type and proximity
2. **Operator/Vendor**: Broadcast availability, manage equipment listings, receive service requests

### Key Features
- Real-time location tracking and map display
- Equipment/machinery type filtering
- Proximity-based search
- Call logging and feedback system
- Online/offline status broadcasting
- Multi-variant equipment selection (capacity, make, add-ons)

## Technology Stack

### Android Application
- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Firebase Cloud Firestore (migrated from Room)
- **Maps**: Google Maps SDK
- **Authentication**: Firebase Auth (Phone-based)
- **Build System**: Gradle
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### iOS Application
- **Language**: Swift
- **Architecture**: MVVM
- **Database**: Firebase Cloud Firestore
- **Maps**: MapKit
- **Authentication**: Firebase Auth
- **Build System**: Xcode
- **Deployment Target**: iOS 15.0+

### Backend Services
- **Firebase Cloud Firestore**: Primary database
- **Firebase Authentication**: User authentication
- **Firebase Storage**: (if applicable for images)

## Project Structure

### Android (`c:\Dec\Upanta\android\`)
```
app/src/main/
├── java/com/upanta/
│   ├── activities/          # UI Activities
│   ├── models/              # Data models
│   ├── repositories/        # Data layer (FirebaseRepository)
│   ├── viewmodels/          # ViewModels
│   ├── utils/               # Utility classes
│   └── services/            # Background services
├── res/                     # Resources (layouts, drawables, values)
└── AndroidManifest.xml
```

### iOS (`c:\Dec\Upanta\ios\Upanta\`)
```
Upanta/
├── App/                     # App entry point
├── Models/                  # Data models
├── Views/                   # SwiftUI views
├── ViewModels/              # ViewModels
├── Services/                # Firebase and other services
└── Utils/                   # Utility classes
```

## Data Models

### Core Entities

#### User
- `userId`: String (unique identifier)
- `phoneNumber`: String (12-digit format with country code)
- `countryCode`: String
- `userType`: String ("CUSTOMER" | "OPERATOR")
- `name`: String
- `isOnline`: Boolean (for operators)
- `latitude`: Double (for operators)
- `longitude`: Double (for operators)

#### MachineryType (Equipment)
- `typeId`: String
- `typeName`: String (e.g., "Excavator", "Bulldozer")
- `categoryId`: String
- `iconUrl`: String

#### Inventory (Operator's Equipment)
- `inventoryId`: String
- `operatorId`: String (userId)
- `machineryTypeId`: String
- `variants`: List of Variant objects
- `isAvailable`: Boolean

#### Variant
- `variantId`: String
- `capacity`: String
- `make`: String
- `pricePerDay`: Double
- `registrationNumber`: String
- `addOns`: List<String>

#### VendorCallLog
- `logId`: String
- `customerId`: String
- `vendorId`: String
- `timestamp`: Long
- `status`: String ("PENDING" | "ACCEPTED" | "REJECTED")

## Firebase Firestore Structure

```
/users/{userId}
  - phoneNumber
  - countryCode
  - userType
  - name
  - isOnline
  - latitude
  - longitude

/machineryTypes/{typeId}
  - typeName
  - categoryId
  - iconUrl

/inventory/{inventoryId}
  - operatorId
  - machineryTypeId
  - variants (array)
  - isAvailable

/callLogs/{logId}
  - customerId
  - vendorId
  - timestamp
  - status
```

## Key Workflows

### Customer Flow
1. Login with phone number (auto-detected)
2. View dashboard with map showing online operators
3. Filter by equipment type and proximity
4. Select operator and view equipment variants
5. Initiate call to operator
6. Provide call feedback (Attended/Not Attended)

### Operator Flow
1. Login with phone number
2. View operator dashboard
3. Toggle online/offline status (broadcasts location)
4. Manage equipment inventory
5. View alerts and call logs
6. Receive service requests

## Current Development Status

### Android
- ✅ Complete migration from Room to Firebase Firestore
- ✅ Phone number auto-detection with country code
- ✅ Real-time location tracking and map display
- ✅ Equipment filtering and proximity search
- ✅ Call logging and feedback system
- ✅ Variant selection UI
- ✅ Ready for Play Store upload (build and signing configured)

### iOS
- 🚧 In Progress: Initial project setup
- 🚧 Core models created (User, MachineryType, Inventory, Variant)
- 🚧 FirebaseService implementation started
- ⏳ Pending: Complete UI views and ViewModels
- ⏳ Pending: Map integration with MapKit
- ⏳ Pending: Authentication flow

## Important Configuration

### Firebase Configuration
- **Android**: `google-services.json` in `app/` directory
- **iOS**: `GoogleService-Info.plist` in project root

### API Keys
- **Google Maps Android**: Configured in `AndroidManifest.xml`
- **Apple Maps**: No API key required (native MapKit)

### App Branding
- **Name**: Upanta
- **Package**: `com.upanta` (Android), `com.upanta.Upanta` (iOS)
- **Theme Colors**: Based on Upanta logo (primary colors defined in resources)

## Known Issues & Resolutions

### Android
- ✅ Fixed: Map marker not displaying operator location when online
- ✅ Fixed: Vendor dashboard not persisting broadcast state
- ✅ Fixed: Missing filter options on customer dashboard
- ✅ Fixed: Deprecated `onBackPressed()` methods updated to `OnBackPressedCallback`

### iOS
- 🔍 To verify: Firebase integration and data fetching
- 🔍 To verify: Real-time location updates

## Testing Approach

### Test Data Seeding
- Android: `FirebaseSeeder.kt` for populating test data
- iOS: Similar seeder to be implemented

### Test Users
- Customer: Various phone numbers with country codes
- Operators: Multiple operators with different equipment types and locations

## Next Steps

### For Resuming Work
1. Review this context document
2. Check `task.md` for current task status
3. Review recent conversation history
4. Verify Firebase connection
5. Continue from last checkpoint

### For Mac Migration
1. Clone repository to Mac
2. Install Xcode and dependencies
3. Add Firebase configuration files
4. Review iOS-specific setup in `IOS_SETUP.md`
5. Continue iOS development

## Additional Resources
- See `ARCHITECTURE.md` for detailed architecture
- See `FIREBASE_SCHEMA.md` for complete database schema
- See `IOS_SETUP.md` for iOS-specific setup instructions
- See `ANDROID_SETUP.md` for Android-specific setup instructions
