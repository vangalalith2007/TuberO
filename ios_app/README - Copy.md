    *   Find and **copy** the value for `REVERSED_CLIENT_ID` (e.g., `com.googleusercontent.apps...`).
    *   Click the **blue project icon** at the top of the left sidebar.
    *   Select your app under **TARGETS** > Click the **Info** tab.
    *   Scroll to the bottom to **URL Types** > Click the **plus (+)** button.
    *   Paste the copied ID into the **URL Schemes** field.
2.  **App Initialization**:
    Update your `TuberoApp.swift` (the entry point):
    ```swift
    import SwiftUI
    import FirebaseCore
    import GoogleMaps

    @main
    struct TuberoApp: App {
        init() {
            FirebaseApp.configure()
            // Using the key from Config.swift
            GMSServices.provideAPIKey(Config.googleMapsApiKey)
        }
        
        var body: some Scene {
            WindowGroup {
                ContentView()
            }
        }
    }
    ```

## Key Components
*   **`AppViewModel.swift`**: Deterministic launch flow (Auth -> Profile -> Role).
*   **`KeychainManager.swift`**: Secure storage for phone numbers.
*   **`GoogleMapView.swift`**: SwiftUI wrapper for Google Maps.
*   **`FirebaseService.swift`**: Async/Await Firestore interactions.
