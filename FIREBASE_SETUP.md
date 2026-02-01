# Firebase Setup Instructions

It seems you are encountering an error when saving data. This is most likely due to **Firestore Security Rules**. By default, new Firebase projects start in "Locked Mode", which prevents any data from being read or saved.

## How to Fix

1.  Go to the [Firebase Console](https://console.firebase.google.com/).
2.  Select your project **BloodBridge**.
3.  In the left menu, click on **Build** -> **Firestore Database**.
4.  Click on the **Rules** tab.
5.  Replace the existing rules with the following (for development purposes):

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

6.  Click **Publish**.

This allows any authenticated user (users who have signed in via Phone Auth) to read and write data.

## Verify

1.  Restart your app.
2.  Try to Donate or Request Blood again.
3.  If it succeeds, the error message will disappear.
