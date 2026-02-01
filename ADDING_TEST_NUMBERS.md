# How to Add New Phone Numbers for Login

You can log in with any phone number. However, if you are using an **Android Emulator** or avoiding real SMS costs, you should add **Phone Numbers for Testing** in the Firebase Console.

## Option 1: Using Real Numbers (Real Device)
If you are running the app on a physical phone:
1.  Simply enter your mobile number in the app login screen.
2.  You will receive a real SMS OTP.
3.  Enter the OTP to log in.

---

## Option 2: Adding Test Numbers (For Emulator / Testing)
This is the recommended way to test new users without using real SMS.

1.  Go to the [Firebase Console](https://console.firebase.google.com/).
2.  Select your project **BloodBridge**.
3.  In the left menu, click **Build** -> **Authentication**.
4.  Click on the **Sign-in method** tab.
5.  Click on the **Phone** provider (it should be 'Enabled').
6.  Scroll down to the section **"Phone numbers for testing (optional)"**.
7.  Click the arrow to expand it.
8.  Add a new number:
    *   **Phone number**: e.g., `+91 9999999999` (Use a dummy number that isn't real)
    *   **Verification code**: e.g., `123456`
9.  Click **Add**.

### How to use the Test Number
1.  Open your **BloodBridge** app in the emulator.
2.  Enter the test number: `9999999999`.
3.  Click **Send OTP**.
    *   *Note: No real SMS is sent.*
4.  The app will ask for the OTP.
5.  Enter the code you set (e.g., `123456`).
6.  The app will verify it instantly and let you proceed to registration!
