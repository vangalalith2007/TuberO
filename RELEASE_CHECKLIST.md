# Google Play Store Submission Checklist

Follow these steps to successfully submit TuberO to the Google Play Store.

## 1. Prepare Release Signing
1.  [x] **Generate Keystore**: Generated `app/tubero-release.keystore`.
2.  [x] **Configure `keystore.properties`**: Configured with release credentials.
3.  [ ] **Update SHA-1 in Firebase**:
    - Go to [Firebase Console](https://console.firebase.google.com/).
    - Open your project (`my-project-tubero-6aa3e`).
    - Click the **Gear Icon** (Settings) -> **Project settings**.
    - Scroll down to the **Your apps** section.
    - Select your Android app (`com.vjr.tubero`).
    - Click **Add fingerprint**.
    - Paste the **Release SHA-1** (and SHA-256).
    - *Note: Also add the Play Console SHA-1 later!*

4.  [ ] **Update SHA-1 in Google Cloud**:
    - Go to [Google Cloud Console](https://console.cloud.google.com/apis/credentials).
    - Select your project.
    - Click on your **Maps API Key** (e.g., "Android Maps Key").
    - Under **API restrictions** -> **Application restrictions**, select **Android apps**.
    - Click **ADD AN ITEM**.
    - Package name: `com.vjr.tubero`
    - SHA-1 certificate fingerprint: Paste the **Release SHA-1**.
    - Click **Save**.
    - *Note: Also add the Play Console SHA-1 later!*

### SHA-1 Fingerprints (For Reference)
- **Debug SHA-1**: `D9:C7:81:32:95:13:BF:4C:A0:3A:69:CC:7F:25:88:8C:51:B4:1B:44`
- **Release SHA-1 (Upload Key)**: `9D:98:CC:27:B3:16:65:16:5A:34:0B:52:2D:23:DE:FB:86:FC:B0:D7`
- **Release SHA-256 (Upload Key)**: `18:38:65:EE:AC:79:EF:78:96:1C:67:2B:FE:A9:70:15:67:F6:63:11:D4:6F:92:3A:05:D2:EE:79:F7:7B:1C:BF`

> [!IMPORTANT]
> **Play App Signing**: When you upload this bundle to the Play Console, Google will re-sign it with a new key (the **App Signing Key**).
> You **MUST** go to **Play Console -> Release -> Setup -> App Integrity** and copy the **SHA-1 and SHA-256** from there.
> Add *those* fingerprints to your **Firebase Project Settings** and **Google Cloud Console (Maps Key)**.
> If you don't do this, Maps and Login will **FAIL** for users who download the app from the Play Store.

## 2. Build Release Bundle
1.  [x] **Build Bundle**: Successfully built the `.aab` file.
    - **Path**: `app/build/outputs/bundle/release/app-release.aab`
    - **Date**: 2025-12-24

## 3. Google Play Console Submission
1.  **Create App**:
    - Go to [Google Play Console](https://play.google.com/console).
    - Click **Create app**.
    - Name: **TuberO**
    - Language: **English (India)** (or your preference).
    - App or Game: **App**.
    - Free or Paid: **Free**.

2.  **Set Up App**:
    - Complete the **Dashboard** tasks (Privacy Policy, App Access, Ads, Content Rating, Target Audience, News Apps, COVID-19, Data Safety).
    - **Privacy Policy URL**: (Use the GitHub Pages URL we set up earlier).
    - **App Access**: "All functionality is available without special access" (or provide test credentials if you want them to test the Operator flow).
# Google Play Store Submission Checklist

Follow these steps to successfully submit TuberO to the Google Play Store.

## 1. Prepare Release Signing
1.  [x] **Generate Keystore**: Generated `app/tubero-release.keystore`.
2.  [x] **Configure `keystore.properties`**: Configured with release credentials.
3.  [ ] **Update SHA-1 in Firebase**:
    - Go to [Firebase Console](https://console.firebase.google.com/).
    - Open your project (`my-project-tubero-6aa3e`).
    - Click the **Gear Icon** (Settings) -> **Project settings**.
    - Scroll down to the **Your apps** section.
    - Select your Android app (`com.vjr.tubero`).
    - Click **Add fingerprint**.
    - Paste the **Release SHA-1** (and SHA-256).
    - *Note: Also add the Play Console SHA-1 later!*

4.  [ ] **Update SHA-1 in Google Cloud**:
    - Go to [Google Cloud Console](https://console.cloud.google.com/apis/credentials).
    - Select your project.
    - Click on your **Maps API Key** (e.g., "Android Maps Key").
    - Under **API restrictions** -> **Application restrictions**, select **Android apps**.
    - Click **ADD AN ITEM**.
    - Package name: `com.vjr.tubero`
    - SHA-1 certificate fingerprint: Paste the **Release SHA-1**.
    - Click **Save**.
    - *Note: Also add the Play Console SHA-1 later!*

### SHA-1 Fingerprints (For Reference)
- **Debug SHA-1**: `D9:C7:81:32:95:13:BF:4C:A0:3A:69:CC:7F:25:88:8C:51:B4:1B:44`
- **Release SHA-1 (Upload Key)**: `9D:98:CC:27:B3:16:65:16:5A:34:0B:52:2D:23:DE:FB:86:FC:B0:D7`
- **Release SHA-256 (Upload Key)**: `18:38:65:EE:AC:79:EF:78:96:1C:67:2B:FE:A9:70:15:67:F6:63:11:D4:6F:92:3A:05:D2:EE:79:F7:7B:1C:BF`

> [!IMPORTANT]
> **Play App Signing**: When you upload this bundle to the Play Console, Google will re-sign it with a new key (the **App Signing Key**).
> You **MUST** go to **Play Console -> Release -> Setup -> App Integrity** and copy the **SHA-1 and SHA-256** from there.
> Add *those* fingerprints to your **Firebase Project Settings** and **Google Cloud Console (Maps Key)**.
> If you don't do this, Maps and Login will **FAIL** for users who download the app from the Play Store.

## 2. Build Release Bundle
1.  [x] **Build Bundle**: Successfully built the `.aab` file.
    - **Path**: `app/build/outputs/bundle/release/app-release.aab`
    - **Date**: 2025-12-24

## 3. Google Play Console Submission
1.  **Create App**:
    - Go to [Google Play Console](https://play.google.com/console).
    - Click **Create app**.
    - Name: **TuberO**
    - Language: **English (India)** (or your preference).
    - App or Game: **App**.
    - Free or Paid: **Free**.

2.  **Set Up App**:
    - Complete the **Dashboard** tasks (Privacy Policy, App Access, Ads, Content Rating, Target Audience, News Apps, COVID-19, Data Safety).
    - **Privacy Policy URL**: (Use the GitHub Pages URL we set up earlier).
    - **App Access**: "All functionality is available without special access" (or provide test credentials if you want them to test the Operator flow).

3.  **Store Listing**:
    - Upload **App Icon** (512x512).
    - Upload **Feature Graphic** (1024x500).
    - Upload **Phone Screenshots** (at least 2).

4. ## 4. Closed Testing (REQUIRED)
**Google Policy**: New developer accounts must run a **Closed Test** with **20 testers** for **14 days** before publishing to Production.

1.  **Create Closed Track**:
    - Go to **Release** -> **Testing** -> **Closed testing**.
    - Click **Create track** (Name it "Alpha").
    - Click **Create new release**.
    - Upload the `app-release.aab` file.
    - Click **Next** -> **Save** -> **Start rollout to Closed testing**.

2.  **Add Testers**:
    - In the "Closed testing" page, click **Testers**.
    - Create an email list (add your email and 19 friends/colleagues).
    - **Copy the "Join on Web" link** and send it to them.
    - **CRITICAL**: They MUST accept the invite to be counted.

3.  **Apply for Production**:
    - After 14 days of testing, the "Apply for access to production" button will unlock.


## 4. Post-Submission
- The review process typically takes 1-3 days.
- Monitor your email for any rejection reasons or policy violations.
