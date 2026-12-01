# Rupee — Personal Finance (Android)

A native Kotlin + Jetpack Compose + Material 3 Android app. Financial records are stored locally in a Room database; no account or internet connection is required by the app.

## Starting balance and money rules

- The first launch seeds a settings row with an **opening balance of LKR 110,000.00**. This is an opening balance, not an income transaction.
- All stored money uses integer cents (`Long`) to avoid floating-point balance arithmetic.
- Available balance = opening balance + recorded income − recorded expenses − total money currently held in savings goals.
- Moving money into or out of a savings goal changes the goal balance only. It is never recorded as income or expense.
- Savings withdrawals cannot exceed the amount saved in that goal.

## Current features

- Dashboard with available balance, lifetime income/expenses, savings, monthly overview and recent activity.
- Add, edit and delete income/expense records; built-in categories and editable custom category names.
- Savings goals, contributions and withdrawals.
- Monthly and weekly spending-limit values can be configured (monthly limit is shown on the dashboard).
- Transaction search, category spending breakdown and CSV export through Android's share sheet.
- Dark interface and offline Room persistence.

## Build the APK with GitHub Actions (recommended)

This repository includes `.github/workflows/android.yml`. It builds a debug APK whenever you push to `main`/`master`, and publishes an APK to GitHub Releases when you push a version tag such as `v1.0.0`.

1. Create an empty GitHub repository, for example `rupee-manager`.
2. From the extracted project folder, run the commands in the README's **Push to GitHub** section below.
3. On GitHub, open **Actions** and wait for the **Android APK** workflow to finish.
4. Open the successful workflow run and download **rupee-debug-apk** under Artifacts. The APK inside is `app-debug.apk`.
5. For a permanent Releases download, push a tag: `git tag v1.0.0` then `git push origin v1.0.0`. Open the repository's **Releases** page and download `app-debug.apk`.

## Push to GitHub (Windows CMD)

Replace `YOUR_USERNAME` with your GitHub username. Create the empty repository on GitHub first; do not initialise it with a README or licence.

```bat
git init
git add .
git commit -m "Initial Rupee finance app"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/rupee-manager.git
git push -u origin main
```

If Git says `remote origin already exists`, use:

```bat
git remote set-url origin https://github.com/YOUR_USERNAME/rupee-manager.git
git push -u origin main
```

## Build locally in Android Studio

1. Install Android Studio and the Android SDK Platform 35.
2. Open this folder as an Android Studio project.
3. Let Android Studio install/sync the Android Gradle Plugin and dependencies.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

The CI workflow uses Gradle 8.9 and Java 17. This source bundle does not include a Gradle wrapper JAR, so use Android Studio's Gradle sync or the supplied GitHub Actions workflow to build it.

## Notes

This is the first functional version, not a Play Store release. The current UI is dark-only. A full backup/restore flow, scheduled reminders, a date picker, multi-account support, and dedicated weekly-limit warning UI are not included yet. CSV export shares the CSV contents through Android's share sheet rather than writing to a fixed public folder.
