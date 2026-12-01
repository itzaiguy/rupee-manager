# Rupee v1.1 — Updated Android project bundle

This bundle is arranged to overlay the existing GitHub repository:

- `.github/workflows/android.yml` — root GitHub Actions workflow
- `rupee_manager/` — Android Studio project

Extract the ZIP into your existing repository root and allow it to replace the files. Do not delete your `.git` folder. Then run:

```cmd
git add .
git commit -m "Upgrade Rupee UI, performance and tasks"
git push
```

The workflow runs the local unit tests and builds `rupee_manager/app/build/outputs/apk/debug/app-debug.apk`. Download `rupee-debug-apk` from GitHub Actions Artifacts after a successful run.
