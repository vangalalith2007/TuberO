# Firebase Firestore Database Schema

## Overview
This document provides a complete reference for the Upanta Firestore database schema, including all collections, fields, data types, and relationships.

## Collections

### 1. users

**Purpose**: Store user profiles for both customers and operators

**Document ID**: Auto-generated unique ID or phone-based ID

**Fields**:
| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| userId | String | Yes | Unique identifier | "user_001" |
| phoneNumber | String | Yes | 12-digit phone with country code | "919876543210" |
| countryCode | String | Yes | ISO country code | "IN" |
| userType | String | Yes | User role | "CUSTOMER" or "OPERATOR" |
| name | String | Yes | User's full name | "John Doe" |
| isOnline | Boolean | Conditional | Online status (operators only) | true |
| latitude | Double | Conditional | Current latitude (operators only) | 28.6139 |
| longitude | Double | Conditional | Current longitude (operators only) | 77.2090 |
| createdAt | Timestamp | Yes | Account creation time | Firestore Timestamp |
| updatedAt | Timestamp | Yes | Last update time | Firestore Timestamp |

**Indexes**:
- Composite: `userType` (ASC) + `isOnline` (ASC)
- Single: `phoneNumber` (ASC) - for login lookup

**Sample Document**:
```json
{
  "userId": "op_12345",
  "phoneNumber": "919876543210",
  "countryCode": "IN",
  "userType": "OPERATOR",
  "name": "Rajesh Kumar",
  "isOnline": true,
  "latitude": 28.6139,
  "longitude": 77.2090,
  "createdAt": "2024-12-01T10:30:00Z",
  "updatedAt": "2024-12-06T08:45:00Z"
}
```

---

### 2. machineryTypes

**Purpose**: Master data for equipment/machinery categories

**Document ID**: Auto-generated or custom type ID

**Fields**:
| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| typeId | String | Yes | Unique machinery type ID | "mt_excavator_001" |
| typeName | String | Yes | Display name | "Excavator" |
| categoryId | String | Yes | Parent category | "cat_construction" |
| iconUrl | String | No | Icon/image URL | "https://..." |
| description | String | No | Type description | "Heavy excavation equipment" |

**Indexes**:
- Single: `categoryId` (ASC)

**Sample Document**:
```json
{
  "typeId": "mt_excavator_001",
  "typeName": "Excavator",
  "categoryId": "cat_construction",
  "iconUrl": "https://storage.googleapis.com/upanta/icons/excavator.png",
  "description": "Heavy excavation equipment for construction"
}
```

---

### 3. inventory

**Purpose**: Store operator equipment listings with variants

**Document ID**: Auto-generated unique ID

**Fields**:
| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| inventoryId | String | Yes | Unique inventory ID | "inv_001" |
| operatorId | String | Yes | Reference to users.userId | "op_12345" |
| machineryTypeId | String | Yes | Reference to machineryTypes.typeId | "mt_excavator_001" |
| isAvailable | Boolean | Yes | Availability status | true |
| variants | Array<Map> | Yes | List of equipment variants | See below |
| createdAt | Timestamp | Yes | Creation time | Firestore Timestamp |
| updatedAt | Timestamp | Yes | Last update time | Firestore Timestamp |

**Variant Object Structure**:
| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| variantId | String | Yes | Unique variant ID | "var_001" |
| capacity | String | Yes | Equipment capacity | "20 Ton" |
| make | String | Yes | Manufacturer/brand | "Caterpillar" |
| pricePerDay | Number | Yes | Daily rental price | 5000.00 |
| registrationNumber | String | Yes | Vehicle registration | "DL-01-AB-1234" |
| addOns | Array<String> | No | Additional features | ["GPS", "Operator Included"] |

**Indexes**:
- Composite: `operatorId` (ASC) + `isAvailable` (ASC)
- Single: `machineryTypeId` (ASC)

**Sample Document**:
```json
{
  "inventoryId": "inv_001",
  "operatorId": "op_12345",
  "machineryTypeId": "mt_excavator_001",
  "isAvailable": true,
  "variants": [
    {
      "variantId": "var_001",
      "capacity": "20 Ton",
      "make": "Caterpillar",
      "pricePerDay": 5000.00,
      "registrationNumber": "DL-01-AB-1234",
      "addOns": ["GPS Tracking", "Operator Included"]
    },
    {
      "variantId": "var_002",
      "capacity": "15 Ton",
      "make": "JCB",
      "pricePerDay": 4000.00,
      "registrationNumber": "DL-02-CD-5678",
      "addOns": ["Basic Package"]
    }
  ],
  "createdAt": "2024-11-15T09:00:00Z",
  "updatedAt": "2024-12-05T14:30:00Z"
}
```

---

### 4. callLogs

**Purpose**: Track customer-operator call interactions and feedback

**Document ID**: Auto-generated unique ID

**Fields**:
| Field Name | Type | Required | Description | Example |
|------------|------|----------|-------------|---------|
| logId | String | Yes | Unique log ID | "log_001" |
| customerId | String | Yes | Reference to users.userId | "cust_789" |
| vendorId | String | Yes | Reference to users.userId (operator) | "op_12345" |
| timestamp | Number | Yes | Unix timestamp (milliseconds) | 1701864000000 |
| status | String | Yes | Call outcome | "PENDING", "ACCEPTED", "REJECTED" |
| notes | String | No | Additional notes | "Customer requested callback" |

**Indexes**:
- Composite: `customerId` (ASC) + `timestamp` (DESC)
- Composite: `vendorId` (ASC) + `timestamp` (DESC)
- Composite: `vendorId` (ASC) + `status` (ASC)

**Sample Document**:
```json
{
  "logId": "log_001",
  "customerId": "cust_789",
  "vendorId": "op_12345",
  "timestamp": 1701864000000,
  "status": "ACCEPTED",
  "notes": "Call attended, service booked for tomorrow"
}
```

---

## Data Relationships

```
users (OPERATOR)
    │
    ├─── inventory (1:N)
    │       └─── variants (embedded array)
    │
    └─── callLogs (1:N as vendorId)

users (CUSTOMER)
    │
    └─── callLogs (1:N as customerId)

machineryTypes
    │
    └─── inventory (1:N)
```

## Query Patterns

### Common Queries

#### 1. Get Online Operators Near Location
```javascript
// Firestore query (pseudo-code)
db.collection('users')
  .where('userType', '==', 'OPERATOR')
  .where('isOnline', '==', true)
  .get()
  
// Then filter by proximity in application code using latitude/longitude
```

#### 2. Get Operator's Available Equipment
```javascript
db.collection('inventory')
  .where('operatorId', '==', operatorId)
  .where('isAvailable', '==', true)
  .get()
```

#### 3. Get Customer Call History
```javascript
db.collection('callLogs')
  .where('customerId', '==', customerId)
  .orderBy('timestamp', 'desc')
  .limit(50)
  .get()
```

#### 4. Get Equipment by Type
```javascript
db.collection('inventory')
  .where('machineryTypeId', '==', typeId)
  .where('isAvailable', '==', true)
  .get()
```

#### 5. Count Accepted Calls for Operator
```javascript
db.collection('callLogs')
  .where('vendorId', '==', operatorId)
  .where('status', '==', 'ACCEPTED')
  .get()
  .then(snapshot => snapshot.size)
```

## Data Validation Rules

### User Validation
- `phoneNumber`: Must be exactly 12 digits
- `userType`: Must be either "CUSTOMER" or "OPERATOR"
- `isOnline`: Required only if userType is "OPERATOR"
- `latitude`, `longitude`: Required only if isOnline is true

### Inventory Validation
- `pricePerDay`: Must be positive number
- `variants`: Must contain at least one variant
- `registrationNumber`: Must follow vehicle registration format

### CallLog Validation
- `status`: Must be one of ["PENDING", "ACCEPTED", "REJECTED"]
- `timestamp`: Must be valid Unix timestamp

## Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection
    match /users/{userId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && isOwner(userId);
      allow update: if isAuthenticated() && isOwner(userId);
      allow delete: if false; // Prevent deletion
    }
    
    // Machinery types (read-only for users)
    match /machineryTypes/{typeId} {
      allow read: if true;
      allow write: if false; // Admin only via backend
    }
    
    // Inventory
    match /inventory/{inventoryId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated() && 
                      isOwner(request.resource.data.operatorId);
      allow update: if isAuthenticated() && 
                      isOwner(resource.data.operatorId);
      allow delete: if isAuthenticated() && 
                      isOwner(resource.data.operatorId);
    }
    
    // Call logs
    match /callLogs/{logId} {
      allow read: if isAuthenticated() && 
                    (isOwner(resource.data.customerId) || 
                     isOwner(resource.data.vendorId));
      allow create: if isAuthenticated() && 
                      isOwner(request.resource.data.customerId);
      allow update: if isAuthenticated() && 
                      isOwner(resource.data.vendorId);
      allow delete: if false; // Prevent deletion
    }
  }
}
```

## Migration Notes

### From Room to Firestore (Android)
- Previous local SQLite database migrated to cloud Firestore
- All DAO methods replaced with FirebaseRepository methods
- LiveData replaced with Firestore snapshot listeners
- Relationships changed from foreign keys to document references

## Backup & Recovery

### Firestore Automatic Backups
- Daily automated backups (if configured in Firebase Console)
- Point-in-time recovery available
- Export to Cloud Storage for long-term archival

## Performance Considerations

1. **Read Optimization**: Use Firestore caching for frequently accessed data
2. **Write Optimization**: Batch writes when updating multiple documents
3. **Query Optimization**: Ensure all queries have appropriate indexes
4. **Data Size**: Keep documents under 1MB (variants array should be reasonable)
5. **Listener Management**: Detach listeners when not needed to save bandwidth

## Future Schema Extensions

### Potential Additions
1. **bookings** collection: For formal service bookings
2. **payments** collection: For payment tracking
3. **reviews** collection: For customer reviews and ratings
4. **notifications** collection: For push notification logs
5. **geoHashes** field in users: For efficient geospatial queries
