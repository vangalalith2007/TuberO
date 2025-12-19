# Android Setup Guide - Upanta

## Prerequisites

### Required Software
- **Android Studio**: Arctic Fox (2020.3.1) or later
- **JDK**: Version 11 or later
- **Gradle**: 7.0+ (managed by wrapper)
- **Android SDK**: API Level 34 (Android 14)
- **Min SDK**: API Level 24 (Android 7.0)

### Firebase Setup
1. Firebase project created: `upanta-app`
2. Android app registered in Firebase Console
3. Package name: `com.upanta`

## Project Setup Steps

### 1. Clone Repository
```bash
git clone <repository-url>
cd Upanta/android
```

### 2. Firebase Configuration

#### Download google-services.json
1. Go to Firebase Console → Project Settings
2. Select Android app
3. Download `google-services.json`
4. Place in `app/` directory

**File location**: `c:\Dec\Upanta\android\app\google-services.json`

### 3. Google Maps API Key

#### Get API Key
1. Go to Google Cloud Console
2. Enable Maps SDK for Android
3. Create API key with Android restrictions

#### Add to AndroidManifest.xml
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_API_KEY_HERE"/>
```

**File location**: `app/src/main/AndroidManifest.xml`

### 4. Build Configuration

#### build.gradle (Project level)
```gradle
buildscript {
    ext.kotlin_version = "1.9.0"
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.1.0'
        classpath "org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlin_version"
        classpath 'com.google.gms:google-services:4.4.0'
    }
}
```

#### build.gradle (App level)
```gradle
plugins {
    id 'com.android.application'
    id 'kotlin-android'
    id 'kotlin-kapt'
    id 'com.google.gms.google-services'
}

android {
    namespace 'com.upanta'
    compileSdk 34

    defaultConfig {
        applicationId "com.upanta"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    buildTypes {
        release {
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = '11'
    }
}

dependencies {
    // Firebase
    implementation platform('com.google.firebase:firebase-bom:32.7.0')
    implementation 'com.google.firebase:firebase-firestore-ktx'
    implementation 'com.google.firebase:firebase-auth-ktx'
    
    // Google Maps
    implementation 'com.google.android.gms:play-services-maps:18.2.0'
    implementation 'com.google.android.gms:play-services-location:21.0.1'
    
    // AndroidX
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Lifecycle
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.7.0'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3'
}
```

### 5. Sync and Build

```bash
# In Android Studio
File → Sync Project with Gradle Files

# Or via command line
./gradlew build
```

## Project Structure

```
android/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/upanta/
│   │   │   │   ├── activities/
│   │   │   │   │   ├── LoginActivity.kt
│   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   ├── VendorDashboardActivity.kt
│   │   │   │   │   └── VariantSelectionActivity.kt
│   │   │   │   ├── models/
│   │   │   │   │   ├── User.kt
│   │   │   │   │   ├── MachineryType.kt
│   │   │   │   │   ├── Inventory.kt
│   │   │   │   │   ├── Variant.kt
│   │   │   │   │   └── VendorCallLog.kt
│   │   │   │   ├── repositories/
│   │   │   │   │   └── FirebaseRepository.kt
│   │   │   │   ├── viewmodels/
│   │   │   │   │   ├── MainViewModel.kt
│   │   │   │   │   └── VendorViewModel.kt
│   │   │   │   ├── utils/
│   │   │   │   │   ├── CountryCodeMapper.kt
│   │   │   │   │   └── PhoneUtils.kt
│   │   │   │   └── services/
│   │   │   │       └── FirebaseSeeder.kt
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── drawable/
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   └── themes.xml
│   │   │   │   └── mipmap/
│   │   │   ├── AndroidManifest.xml
│   │   │   └── google-services.json
│   │   └── test/
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── gradle.properties
└── settings.gradle
```

## Running the App

### Development Build
1. Connect Android device or start emulator
2. Click Run button in Android Studio
3. Or use command line:
```bash
./gradlew installDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

**Output**: `app/build/outputs/apk/release/app-release.apk`

## Testing

### Seeding Test Data
1. Launch app
2. On login screen, click "Test (Seed Data)" button
3. Wait for confirmation toast
4. Login with test phone number

### Test Users
- **Customer**: `919876543210`
- **Operator 1**: `919876543211`
- **Operator 2**: `919876543212`

## Permissions

### Required Permissions (AndroidManifest.xml)
```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
<uses-permission android:name="android.permission.READ_PHONE_NUMBERS"/>
<uses-permission android:name="android.permission.CALL_PHONE"/>
```

### Runtime Permissions
Handled in `MainActivity.kt` and `VendorDashboardActivity.kt`:
- Location permissions
- Phone state permissions
- Call permissions

## Troubleshooting

### Common Issues

#### 1. Google Services Plugin Error
**Error**: `google-services.json is missing`
**Solution**: Ensure `google-services.json` is in `app/` directory

#### 2. Maps Not Showing
**Error**: Blank map or "For development purposes only" watermark
**Solution**: 
- Verify API key in AndroidManifest.xml
- Enable Maps SDK in Google Cloud Console
- Check API key restrictions

#### 3. Firebase Connection Failed
**Error**: `FirebaseException: Failed to get document`
**Solution**:
- Check internet connection
- Verify Firebase project configuration
- Check Firestore security rules

#### 4. Build Failed - Duplicate Class
**Error**: `Duplicate class found`
**Solution**: Clean and rebuild
```bash
./gradlew clean build
```

#### 5. Location Not Updating
**Error**: Operator location not showing on map
**Solution**:
- Grant location permissions
- Enable GPS on device
- Check `isOnline` status in Firestore

## Debugging

### Enable Logging
Add to `Application` class or `MainActivity`:
```kotlin
FirebaseFirestore.setLoggingEnabled(true)
```

### Logcat Filters
```
Tag: Upanta
Tag: FirebaseRepository
Tag: MainActivity
```

## Performance Optimization

### ProGuard Rules (proguard-rules.pro)
```proguard
# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Models
-keep class com.upanta.models.** { *; }

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
```

## Deployment

### Play Store Release Checklist
- [ ] Update version code and version name
- [ ] Generate signed APK/AAB
- [ ] Test on multiple devices
- [ ] Verify all permissions are justified
- [ ] Update app description and screenshots
- [ ] Set up Firebase App Distribution for beta testing

### Signing Configuration
1. Generate keystore:
```bash
keytool -genkey -v -keystore upanta-release.keystore -alias upanta -keyalg RSA -keysize 2048 -validity 10000
```

2. Add to `build.gradle`:
```gradle
android {
    signingConfigs {
        release {
            storeFile file('upanta-release.keystore')
            storePassword 'YOUR_STORE_PASSWORD'
            keyAlias 'upanta'
            keyPassword 'YOUR_KEY_PASSWORD'
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
        }
    }
}
```

## Environment Variables

### gradle.properties
```properties
# Firebase
FIREBASE_PROJECT_ID=upanta-app

# Maps
GOOGLE_MAPS_API_KEY=YOUR_API_KEY

# Signing (for CI/CD)
RELEASE_STORE_FILE=upanta-release.keystore
RELEASE_STORE_PASSWORD=***
RELEASE_KEY_ALIAS=upanta
RELEASE_KEY_PASSWORD=***
```

## Continuous Integration

### GitHub Actions Example
```yaml
name: Android CI

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Set up JDK 11
      uses: actions/setup-java@v2
      with:
        java-version: '11'
    - name: Build with Gradle
      run: ./gradlew build
```

## Additional Resources

- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Google Maps Android API](https://developers.google.com/maps/documentation/android-sdk)
- [Android Developer Guide](https://developer.android.com/guide)
