# RideSentry Android APK Source

An Android `AccessibilityService` application that monitors ride offer cards inside `com.ubercab.driver`, extracts fare, pickup duration, and trip duration from the screen hierarchy, calculates the true hourly earnings rate, and automatically taps **Accept** when the offer meets your **$30.00/hr** target (or **Decline** when it falls below).

## Your Baked-In Default Rules
- Target App Package: `com.ubercab.driver`
- Minimum Hourly Rate: `$30.00/hr`
- Include Pickup Time in Calculation: `true`
- Minimum $/Mile Filter: `$1.00/mi`
- Auto-Accept Qualifying Rides: `true`
- Auto-Decline Low-Rate Rides: `true`
- Dry-Run Mode (Log Only): `false`
- Action Delay: `450 ms`
- Offer Cooldown: `3000 ms`

*(All settings can also be changed live inside the Android app without rebuilding.)*

---

## Option 1: Build the APK in Android Studio (Fastest Local Build)
1. Unzip this folder and open it in **Android Studio** (Jellyfish or newer).
2. Let Gradle sync automatically (Android SDK Platform 34).
3. In the top menu, click **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. When finished, click **locate** in the notification banner to grab `app/build/outputs/apk/debug/app-debug.apk`.
5. Transfer `app-debug.apk` to your Android phone and install it (allow "Install unknown apps" if prompted).

## Option 2: Build the APK Automatically in the Cloud (GitHub Actions)
If you do not have Android Studio installed:
1. Create a new GitHub repository and upload all files from this ZIP (including `.github/workflows/build-apk.yml`).
2. Open the **Actions** tab in your GitHub repository.
3. Wait ~2 minutes for **Build Debug APK** to finish, then download the **ridesentry-debug-apk** artifact.

## Enabling Screen Reading on Your Phone
1. Open **RideSentry** on your Android device.
2. Tap **Open Accessibility Settings**.
3. On Android 13+, if "Restricted setting" appears: open **Settings > Apps > RideSentry > ⋮ (top right) > Allow restricted settings**, then return to Accessibility.
4. Enable **RideSentry Screen Evaluator**.
5. Open the Uber Driver app—RideSentry evaluates each upfront offer card automatically.

> Note: Automated interaction with third-party apps may conflict with platform Terms of Service. Use **Dry-Run Mode** first to verify parsing accuracy in your market.
