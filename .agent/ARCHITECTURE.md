# Upanta Architecture Documentation

## System Architecture Overview

Upanta follows a **client-server architecture** with native mobile clients (Android & iOS) communicating with Firebase Cloud Firestore as the backend.

```
┌─────────────────┐         ┌─────────────────┐
│  Android Client │         │   iOS Client    │
│    (Kotlin)     │         │    (Swift)      │
└────────┬────────┘         └────────┬────────┘
         │                           │
         │      Firebase SDK         │
         │                           │
         └───────────┬───────────────┘
                     │
         ┌───────────▼────────────┐
         │  Firebase Cloud        │
         │  Firestore             │
         │  (NoSQL Database)      │
         └────────────────────────┘
```

## Application Architecture Pattern: MVVM

Both Android and iOS implementations follow the **Model-View-ViewModel (MVVM)** pattern.

### MVVM Components

```
┌──────────────────────────────────────────┐
│                  VIEW                     │
│  (Activities/Fragments or SwiftUI Views) │
│  - User Interface                        │
│  - User Input Handling                   │
└──────────────┬───────────────────────────┘
               │ Observes
               │ Data Binding
┌──────────────▼───────────────────────────┐
│              VIEWMODEL                    │
│  - Presentation Logic                    │
│  - LiveData/Published Properties         │
│  - Business Logic Coordination           │
└──────────────┬───────────────────────────┘
               │ Calls
               │ Repository Methods
┌──────────────▼───────────────────────────┐
│             REPOSITORY                    │
│  - Data Source Abstraction               │
│  - Firebase Operations                   │
│  - Data Transformation                   │
└──────────────┬───────────────────────────┘
               │ Uses
               │ Firebase SDK
┌──────────────▼───────────────────────────┐
│              MODEL                        │
│  - Data Classes                          │
│  - Business Entities                     │
│  - Domain Objects                        │
└──────────────────────────────────────────┘
```

## Android Architecture Details

### Layer Breakdown

#### 1. View Layer (Activities/Fragments)
**Location**: `app/src/main/java/com/upanta/activities/`

**Key Activities**:
- `MainActivity.kt`: Customer dashboard with map and filters
- `VendorDashboardActivity.kt`: Operator dashboard with broadcast toggle
- `VariantSelectionActivity.kt`: Equipment variant selection
- `LoginActivity.kt`: Phone authentication

**Responsibilities**:
- Render UI based on ViewModel state
- Handle user interactions
- Navigate between screens
- Display dialogs and toasts

#### 2. ViewModel Layer
**Location**: `app/src/main/java/com/upanta/viewmodels/`

**Key ViewModels**:
- `MainViewModel.kt`: Customer dashboard logic
- `VendorViewModel.kt`: Operator dashboard logic
- `InventoryViewModel.kt`: Equipment management

**Responsibilities**:
- Expose LiveData for UI observation
- Handle user actions
- Coordinate repository calls
- Transform data for UI consumption

#### 3. Repository Layer
**Location**: `app/src/main/java/com/upanta/repositories/`

**Key Repository**:
- `FirebaseRepository.kt`: Single source of truth for all Firebase operations

**Responsibilities**:
- CRUD operations on Firestore
- Real-time listeners for data changes
- Query filtering and sorting
- Error handling and data validation

#### 4. Model Layer
**Location**: `app/src/main/java/com/upanta/models/`

**Key Models**:
- `User.kt`
- `MachineryType.kt`
- `Inventory.kt`
- `Variant.kt`
- `VendorCallLog.kt`

**Responsibilities**:
- Define data structures
- Firestore serialization/deserialization
- Data validation rules

### Data Flow Example: Customer Viewing Operators

```
1. MainActivity (View)
   └─> Observes LiveData from MainViewModel

2. MainViewModel (ViewModel)
   └─> Calls repository.getOnlineOperators()

3. FirebaseRepository (Repository)
   └─> Queries Firestore: users collection where isOnline = true
   └─> Returns Flow/LiveData of User objects

4. MainViewModel (ViewModel)
   └─> Transforms User objects to UI state
   └─> Updates LiveData

5. MainActivity (View)
   └─> Receives updated data
   └─> Updates map markers
```

## iOS Architecture Details

### Layer Breakdown

#### 1. View Layer (SwiftUI Views)
**Location**: `ios/Upanta/Upanta/Views/`

**Key Views**:
- `VariantSelectionView.swift`: Equipment variant selection

**Responsibilities**:
- Declarative UI rendering
- User interaction handling
- Navigation
- State observation via @ObservedObject/@StateObject

#### 2. ViewModel Layer
**Location**: `ios/Upanta/Upanta/ViewModels/`

**Responsibilities**:
- @Published properties for UI binding
- Business logic coordination
- Service layer calls
- Data transformation

#### 3. Service Layer
**Location**: `ios/Upanta/Upanta/Services/`

**Key Services**:
- `FirebaseService.swift`: Firebase operations wrapper

**Responsibilities**:
- Firestore CRUD operations
- Real-time listeners
- Authentication
- Error handling

#### 4. Model Layer
**Location**: `ios/Upanta/Upanta/Models/`

**Key Models**:
- `User.swift`
- `MachineryType.swift`
- `Inventory.swift`
- `Variant.swift`

**Responsibilities**:
- Codable conformance for Firebase
- Data structures
- Business logic methods

## Firebase Firestore Schema Design

### Collection Structure

```
firestore/
├── users/
│   └── {userId}
│       ├── phoneNumber: String
│       ├── countryCode: String
│       ├── userType: String
│       ├── name: String
│       ├── isOnline: Boolean
│       ├── latitude: Double
│       └── longitude: Double
│
├── machineryTypes/
│   └── {typeId}
│       ├── typeName: String
│       ├── categoryId: String
│       └── iconUrl: String
│
├── inventory/
│   └── {inventoryId}
│       ├── operatorId: String
│       ├── machineryTypeId: String
│       ├── isAvailable: Boolean
│       └── variants: Array<Map>
│           ├── variantId: String
│           ├── capacity: String
│           ├── make: String
│           ├── pricePerDay: Number
│           ├── registrationNumber: String
│           └── addOns: Array<String>
│
└── callLogs/
    └── {logId}
        ├── customerId: String
        ├── vendorId: String
        ├── timestamp: Number
        └── status: String
```

### Indexing Strategy

**Composite Indexes**:
1. `users`: `userType` + `isOnline` (for finding online operators)
2. `inventory`: `operatorId` + `isAvailable` (for operator's available equipment)
3. `callLogs`: `customerId` + `timestamp` (for customer call history)
4. `callLogs`: `vendorId` + `timestamp` (for vendor call history)

## Real-Time Data Synchronization

### Firestore Listeners

**Android Example**:
```kotlin
// In FirebaseRepository.kt
fun observeOnlineOperators(): Flow<List<User>> {
    return callbackFlow {
        val listener = firestore.collection("users")
            .whereEqualTo("userType", "OPERATOR")
            .whereEqualTo("isOnline", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val operators = snapshot?.toObjects(User::class.java) ?: emptyList()
                trySend(operators)
            }
        awaitClose { listener.remove() }
    }
}
```

**iOS Example**:
```swift
// In FirebaseService.swift
func observeOnlineOperators(completion: @escaping ([User]) -> Void) {
    db.collection("users")
        .whereField("userType", isEqualTo: "OPERATOR")
        .whereField("isOnline", isEqualTo: true)
        .addSnapshotListener { snapshot, error in
            guard let documents = snapshot?.documents else { return }
            let operators = documents.compactMap { try? $0.data(as: User.self) }
            completion(operators)
        }
}
```

## Location Services Architecture

### Android Location Updates
- **Provider**: Google Play Services FusedLocationProviderClient
- **Update Frequency**: Every 10 seconds when broadcasting
- **Accuracy**: High accuracy (GPS + Network)
- **Battery Optimization**: Location updates stop when offline

### iOS Location Updates
- **Provider**: CoreLocation CLLocationManager
- **Update Frequency**: Continuous when broadcasting
- **Accuracy**: Best accuracy
- **Background Mode**: Location updates enabled

## Security & Permissions

### Android Permissions
```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
<uses-permission android:name="android.permission.READ_PHONE_NUMBERS"/>
<uses-permission android:name="android.permission.CALL_PHONE"/>
```

### iOS Permissions (Info.plist)
```xml
<key>NSLocationWhenInUseUsageDescription</key>
<string>We need your location to show nearby operators</string>
<key>NSLocationAlwaysAndWhenInUseUsageDescription</key>
<string>We need your location to broadcast your availability</string>
```

### Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can read all users but only update their own
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }
    
    // Anyone can read machinery types
    match /machineryTypes/{typeId} {
      allow read: if true;
      allow write: if false; // Admin only
    }
    
    // Operators can manage their own inventory
    match /inventory/{inventoryId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == resource.data.operatorId;
    }
    
    // Call logs readable by participants
    match /callLogs/{logId} {
      allow read: if request.auth.uid == resource.data.customerId 
                  || request.auth.uid == resource.data.vendorId;
      allow create: if request.auth.uid == request.resource.data.customerId;
      allow update: if request.auth.uid == resource.data.vendorId;
    }
  }
}
```

## Error Handling Strategy

### Android
- Repository returns `Result<T>` or `Flow<Result<T>>`
- ViewModel catches exceptions and updates error LiveData
- View displays error messages via Snackbar/Toast

### iOS
- Service methods use completion handlers with Result type
- ViewModel publishes error states
- View displays alerts for errors

## Offline Support

### Strategy
- Firestore SDK provides automatic offline persistence
- Local cache available for read operations
- Writes queued and synced when online
- Conflict resolution: Last write wins

## Performance Optimizations

1. **Pagination**: Limit queries to 50 results, load more on scroll
2. **Caching**: Firestore automatic caching for offline access
3. **Lazy Loading**: Load equipment variants only when selected
4. **Debouncing**: Filter changes debounced by 500ms
5. **Index Optimization**: Composite indexes for common queries

## Scalability Considerations

1. **Firestore Limits**: 
   - Max 1 write/second per document
   - Max 10,000 writes/second per database
   
2. **Sharding Strategy**: If needed, shard by geographic region

3. **Cloud Functions**: For complex operations (not yet implemented)

4. **CDN**: For static assets like equipment images

## Monitoring & Analytics

- **Firebase Analytics**: User behavior tracking
- **Crashlytics**: Crash reporting (to be implemented)
- **Performance Monitoring**: App performance metrics (to be implemented)
