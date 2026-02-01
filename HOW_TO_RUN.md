# How to Run BloodBridge

## Prerequisites
- **Android Studio**: Ensure the latest version of Android Studio is installed on the computer.
- **Internet Connection**: Required for the first run to download necessary Gradle dependencies.

## Steps to Run the Android App

1.  **Unzip the Project**:
    - Extract the `BloodBridge.zip` file to a known location (e.g., Desktop or Documents).

2.  **Open in Android Studio**:
    - Launch Android Studio.
    - Click on **Open** (or File > Open).
    - Navigate to and select the `BloodBridge` folder.
    - Click **OK**.

3.  **Sync Project**:
    - Android Studio will automatically start syncing the project with Gradle files.
    - Wait for the indexing and sync process to complete (check the progress bar at the bottom right).
    - **Note**: If prompted to "Update Gradle plugin" or "Trust Project", click **Yes/Trust**.

4.  **Run the App**:
    - Once the sync is successful, ensure a device is selected in the top toolbar (an Emulator or a connected physical Android device).
    - Click the green **Run** (Play) icon in the toolbar.
    - The app should install and launch on the device.

## Steps to View the Web Component

1.  Navigate to the `BloodBridge/web` folder inside the project directory.
2.  Double-click `index.html` to open it in your default web browser.

## Troubleshooting
- **SDK Location**: If you see an error about "SDK location not found", Android Studio should automatically fix this by generating a new `local.properties` file. If not, go to `File > Project Structure > SDK Location` and ensure the Android SDK path is correct.
- **Gradle Errors**: Try clicking the "Try Again" button in the sync output or `File > Sync Project with Gradle Files`.

## Why this will work smoothly?
I have included a specific configuration (`debug.keystore` inside the app folder) so that **Firebase Authentication** and other Google services work correctly on your guide's laptop without any setup issues. The project carries its own "identity" key, so it doesn't depend on the specific computer configuration.

