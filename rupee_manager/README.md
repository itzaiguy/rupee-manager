# Rupee — Personal Finance & Tasks for Android

Rupee is a native Android application built with Kotlin, Jetpack Compose, Material 3 and Room. Financial records and tasks are stored locally on the device. The app works offline and does not require an account.

## What's new in v1.1

- Responsive transaction editor: category chips wrap to available width, form content scrolls on short screens, and Save/Cancel actions remain accessible.
- Light and dark themes: dark uses a restrained black/white palette; light uses white surfaces with blue accents. The selection is saved locally.
- Tasks / to-do list: create, edit, complete and delete tasks; add notes, due dates and priorities; filter open, all and completed tasks.
- Improved dashboard with quick actions, weekly/monthly budget progress and warning states, food/snacks/drinks tracking, upcoming tasks and recent transactions.
- Better insights with a seven-day spending chart and category breakdown.
- Search and type filters for transaction history.
- Stable keys for lazy lists, remembered summaries, small native charts and restrained motion to reduce unnecessary UI work on slower phones.
- Room database migration from v1 to v2 preserves existing transactions, goals, settings and balances while adding tasks and theme preference.
- Unit tests cover the opening balance, income/expense arithmetic, savings separation and decimal-to-cents parsing.

## Money rules

- Initial bank balance: **LKR 110,000.00**. This is an opening balance, not income.
- Store money as integer cents (`Long`) and parse entry amounts with `BigDecimal`.
- Available balance = opening balance + income − expenses − money currently held in savings goals.
- Adding to or withdrawing from a savings goal changes only the savings balance. It is not income or an expense.

## Build on GitHub

The workflow is at repository root `.github/workflows/android.yml`. The Android Studio project itself is in `rupee_manager/`.

1. Push the updated project to the `main` branch.
2. Open the repository's **Actions** tab and select **Android APK**.
3. When the workflow succeeds, download `rupee-debug-apk` under Artifacts. The APK is `app-debug.apk`.
4. To create a permanent release download, run `git tag v1.1.0` and `git push origin v1.1.0`. The workflow attaches the APK to the GitHub Release.

## Windows CMD update

Run these from your existing repository root (the folder that contains `.github` and `rupee_manager`):

```bat
git add .
git commit -m "Upgrade Rupee UI, performance and tasks"
git push
```

If the commit says there is nothing to commit, check that you extracted the updated files over the existing project and replaced the old files.

## Open in Android Studio

Open the `rupee_manager` folder as the Android Studio project. Use JDK 17 and Android SDK Platform 35. Build with **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk` inside `rupee_manager/`.

## Compatibility

- Minimum Android version: Android 8.0 (API 26)
- Target SDK: 35
- Kotlin/JVM target: 17
- Room database: v2, with a migration from v1
