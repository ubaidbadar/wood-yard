# Firebase setup

The app stores everything in Firebase. Nothing identifying your Firebase project is committed to the repository.

## 1. Create the project

1. In the Firebase console create a project and add an **Android app** with the package name `pk.woodyard`.
2. Open **Authentication → Sign-in method** and enable **Email/Password**.
3. Open **Firestore Database** and create a database in production mode.
4. Open the **Android app settings** and copy three values: the Web API key, the app id (`1:…:android:…`) and the project id.

## 2. Give the build the three values

The build reads them from environment variables or Gradle properties and puts them in `BuildConfig`. Use one of:

```bash
# environment variables (CI secrets work the same way)
export FIREBASE_API_KEY=...
export FIREBASE_APP_ID=...
export FIREBASE_PROJECT_ID=...
./gradlew :app:assembleDebug

# or ~/.gradle/gradle.properties (never the repository's file)
FIREBASE_API_KEY=...
FIREBASE_APP_ID=...
FIREBASE_PROJECT_ID=...
```

Without the three values the app starts and shows a "not connected to Firebase" screen instead of crashing. For GitHub Actions add the same names as repository secrets; the CI workflow passes them to the build when they exist.

Do not commit `google-services.json`, the values above or any service-account file. Debug and release builds each need their own SHA-1 registered only if you later add Google sign-in; email and password does not need it.

## 3. Deploy the security rules

```bash
npm install -g firebase-tools
firebase login
firebase use <your-project-id>
firebase deploy --only firestore:rules --config firebase/firebase.json
```

If you do not want a `firebase.json`, paste `firebase/firestore.rules` into **Firestore → Rules** in the console and publish it.

What the rules guarantee:

- A signed-in user can read and write only `users/{their uid}/…`.
- `publicInvoices/{code}` can be read by anyone who knows the code (that is how invoice verification works) but cannot be listed, and only its owner can create, change or delete it.
- Everything else is denied.

## 4. Data layout

```
users/{uid}                     profile map: businessName, city, phone
users/{uid}/warehouses/{id}
users/{uid}/people/{id}         laborers, receivers, arris
users/{uid}/entries/{id}        immutable ledger records; voiding sets voidedAt
users/{uid}/slips/{id}          compressed JPEG of a slip (at most about 700 KB)
publicInvoices/{D0142-XXXXXX}   what the verify screen shows; ownerUid ties it to the business
```

Money is stored as paisa (whole numbers), weights as kilograms, business dates as days since 1970-01-01.

## 5. Offline behaviour

Firestore's on-device cache is on. A save completes against the cache; if the server does not confirm within three seconds the app treats the entry as queued, shows "Waiting to sync" and uploads it when the phone is online. A late rejection is shown as a message. Signing out does not delete the cache, but a different account never reads it.

## 6. Costs and limits to know about

- Slips are stored as documents. A busy business with many photos will grow the database; if that becomes costly, move slips to Cloud Storage behind the same `SlipRepository` interface.
- Account deletion needs a connection, and the user must type their password again.
