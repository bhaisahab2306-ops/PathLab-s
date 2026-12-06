# Maa PathLab LIS — Complete Android source project

Offline-first Android LIS source, Java + SQLite. Package: `com.maapathlab.lis`.

## Included in this one-step project
- Light white/lavender interface with bundled system sans-serif (Roboto on Android)
- Bottom navigation: Home, Console, History, Lab Profile
- Android system back navigation
- Local SQLite patient registration, unique patient ID and patient search/history
- Multiple tests can be selected for one patient registration
- Manual result entry for every test
- CBC 3-Part starter profile (not CBC 5-Part)
- Manual kit / machine-category test catalog (machine integration is intentionally not included)
- Add custom tests and edit reference ranges
- Gender/age category reference-range auto-fill from seeded master
- H/L flag calculation for numeric ranges
- PDF report creation and Android share sheet
- LT signature image upload/change
- Lab profile editor
- Local database backup

## Important implementation notes
1. The supplied sample report is used as the visual/content reference: lab heading, patient demographics, doctor, date, test/result/unit/reference range, H/L and LT sign-off area.
2. PDF can be saved to a user-selected public folder using Android's system folder picker (Storage Access Framework). Open Lab Profile > Choose Public Reports Folder and select/create `Documents/MaaPathLab` (or another folder). PDF is also prepared in app cache for immediate sharing.
3. A signature image is stored inside app-private files and embedded in generated PDF.
4. Seeded reference intervals are illustrative defaults, not diagnostic authority. Verify all values against the analyzer, reagent insert, laboratory method, age and sex before clinical use. A blank result is permitted; review every report before release.
5. CBC 3-Part parameter list is a basic configurable starting profile. Confirm parameter names and units against your actual 3-part analyzer.
6. Database backup is copied to the app-specific Backup folder. Copy it elsewhere before uninstalling or changing phones.

## Build on GitHub / Android Studio
- Upload the contents of this folder to a GitHub repository (the files inside the folder, not the ZIP itself).
- Open the repository in Android Studio using **Open**.
- Use JDK 17 and Android Gradle Plugin 8.6.1.
- Install Android SDK Platform 35.
- Allow Gradle Sync.
- Build > Build Bundle(s) / APK(s) > Build APK(s). Alternatively, push to GitHub and use Actions > Build Maa PathLab LIS APK; download the workflow artifact.

## GitHub Actions
The included `.github/workflows/android.yml` builds a debug APK on push and provides it as a workflow artifact.

## Current scope / not included
- Direct analyzer hardware/serial/USB/LAN connectivity
- Cloud sync or multi-device sync
- Authentication and role-based access
- Full structured backup/restore UI
- User-selected public report folder via Storage Access Framework
- Medical validation/certification of reference ranges

This is a complete starter implementation for development and local testing, not a clinically validated or production-certified LIS. Test with dummy records before real patient data.
