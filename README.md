# ChitBook (చిట్‌బుక్) — Personal Chit Fund Manager

A minimal, 100% offline Android app in **Kotlin + Jetpack Compose + Room** designed for personal chit fund agents and elder users (50–60+ years).

## Included Features
- **One-Tap English ↔ Telugu (`EN | తెలుగు`)** toggle on every screen (instant switch, no restart).
- **Dynamic Monthly Math**: ₹5,000 before taking the chit, ₹6,000 from the next month after taking the chit; pool totals auto-calculate every month.
- **Flexible Agent Chit**: Claim your Agent Chit on Month 3 or any month you choose.
- **Start Mid-Way (Ongoing Chits)**: Start tracking a chit that began months ago (e.g., Month 13 of 21) by ticking who already took the chit.
- **Payment Mode & Date**: Record **PhonePe**, **Google Pay**, **Cash**, or **Other** (custom text) with an editable **Date of Payment**.
- **Member History & Reminders**: Tap any member for their 21-month log + one-tap Call / WhatsApp reminder.
- **Offline Backup & Restore**: Save/restore all records as a JSON file.
- **Private local storage**: Android device/cloud backup is disabled; use the in-app Backup action to save a copy you control.

## How to Build & Install on Your Mobile

### Option 1: Android Studio (Recommended)
1. Unzip `ChitBook-Android-Kotlin.zip`.
2. Open **Android Studio** -> **Open** -> select the `ChitBook` folder.
3. Wait for Gradle sync to finish.
4. Connect your phone via USB (with USB Debugging enabled) and click **Run ▶**, OR go to **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** and transfer `app-debug.apk` to your phone.

### Option 2: GitHub Actions (No Android Studio Needed)
1. Create a new private repository on GitHub and push the unzipped `ChitBook` folder to `main`.
2. Open the **Actions** tab -> click the **Build ChitBook APK** workflow run.
3. Download the **`ChitBook-debug-apk`** artifact, unzip it, and install `app-debug.apk` on your phone. The artifact is attached to the successful workflow run; it is not a permanent release download.
