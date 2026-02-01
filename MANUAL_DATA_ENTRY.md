# How to Manually Create a User (Donor) in Firebase

You can manually add users to your database using the Firebase Console. This is useful for testing or adding admins/donors without going through the app flow.

There are two types of "Manual Users" you can create:
1.  **Dummy Donors**: Visible to others but cannot log in.
2.  **Real Login Users**: Can log in to the app.

---

## Option 1: Create a "Dummy Donor" (Visible in App)
Use this if you just want to populate the app with data to test search/filtering.

1.  Go to [Firebase Console](https://console.firebase.google.com/).
2.  Select your project **BloodBridge**.
3.  Navigate to **Build** -> **Firestore Database**.
4.  Select the **`donors`** collection (or click *Start collection* and name it `donors`).
5.  Click **Add document**.
6.  **Document ID**: Click *Auto-ID*.
7.  **Fields**: Add the following fields (make sure types match exactly):
    *   `name` (string): e.g., "Manual Tester"
    *   `bloodGroup` (string): e.g., "O+" (Must be one of: A+, A-, B+, B-, AB+, AB-, O+, O-)
    *   `location` (string): e.g., "Coimbatore"
    *   `hospital` (string): "N/A"
    *   `contact` (string): "9876543210"
    *   `email` (string): "test@example.com"
    *   `lastDonationDate` (string): "01/01/2024"
    *   `isAvailable` (boolean): `true`
    *   `address` (string): "123 Test St, City"
    *   `age` (string): "25"
    *   `weight` (string): "65"

8.  Click **Save**.
    *   *Result*: This user will now appear in the "Donors" list in the web panel and app searches, but no one can log in as them.

---

## Option 2: Create a "Real" User (Can Log In)
Use this if you want to manually set up an account that you can actually log into on the app.

### Step 1: Create Auth User
1.  Go to **Build** -> **Authentication**.
2.  Click **Add user**.
3.  Enter a phone number (for Phone Auth) or Email/Password if you enabled it.
    *   *Note*: Since your app primarily uses Phone Auth, manually creating a "Phone Auth" user in the console is just for whitelisting. You usually still need to verify OTP on the device.
    *   **Easier Method**: Just log in on the app once with a phone number to generate the User ID (UID).

### Step 2: Create Database Entry
Once the user has logged in (or you have a UID):
1.  Copy the **User UID** from the *Authentication* tab.
2.  Go to **Firestore Database** -> `donors`.
3.  Click **Add document**.
4.  **Document ID**: Paste the **User UID** here (Do NOT use Auto-ID).
5.  **Fields**: Add the same fields as listed in Option 1.
6.  Click **Save**.

---

## Troubleshooting
*   **Data not showing?**
    *   Check spelling: Field names are case-sensitive (`bloodGroup` vs `BloodGroup`).
    *   Check spaces: Ensure no trailing spaces in strings.
    *   Check collection name: Must be exactly `donors`.
