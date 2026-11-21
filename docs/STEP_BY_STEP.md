# HerTrail HW3: step-by-step student guide

## Step 1 — Open the project

Unzip `HerTrail_HW3.zip`. In Android Studio, click **Open** and select the extracted `HerTrail_HW3` folder. It must contain `settings.gradle.kts`, `gradlew`, and `app/` directly inside it.

Android Studio loads the Gradle project. Allow it to download missing plugins/libraries and complete Gradle Sync. Keep the existing package name `com.example.hertrail`.

> This project is based on the user's initial `HerTrail(1).zip` Android project, but includes new source files and Gradle dependencies for Room, Navigation Compose and lifecycle integration.

## Step 2 — Understand the new architecture

- `data/TrailEntity.kt`: the trail columns stored in SQLite.
- `data/HikeEntity.kt`: a hiking plan linked to a trail, with checklist flags and workflow status.
- `data/HerTrailDao.kt`: actual database operations and reactive `Flow` queries.
- `data/HerTrailDatabase.kt`: database singleton and first-run sample routes.
- `repository/HerTrailRepository.kt`: clean interface between ViewModel and DAO.
- `viewmodel/HerTrailViewModel.kt`: input validation, `StateFlow`, user actions.
- `MainActivity.kt`: owns navigation; Compose screens access ViewModel actions through callbacks.
- `ui/screens/`: reusable cards, forms, checklist, stats and confirmation dialogs.

**Data flow:** Tap button → Composable callback → ViewModel → Repository → DAO → Room database → Room `Flow` emits → ViewModel `StateFlow` emits → `collectAsStateWithLifecycle()` → Compose recomposes.

## Step 3 — Run it

Choose a virtual device or physical Android device running Android 10/API 29 or later. Press Run ▶. If Android SDK 37 is missing, install it from **Tools → SDK Manager** (the source project uses SDK 37).

## Step 4 — Test HW2 functionality

Open the Welcome screen; tap **Explore trails**. Find the sample trails. Search for **Kok**, switch filters, open trail details, add a custom trail and edit its values. Attempt to save a blank trail name or distance `-2` — the form should reject it.

Rotate the emulator after entering a search term. Search should be retained by `rememberSaveable` during normal recreation.

## Step 5 — Test the HW3 advanced feature

1. From a trail card, tap **Plan this hike**.
2. Enter a valid date, e.g. `2026-12-01`, and optional notes; tap **Create plan**.
3. Go to **My Hikes**, tap the newly created plan.
4. Check `Water bottle` and `Snacks / food`. The progress bar now shows 2/4. Capture screenshot 01.
5. Check `First-aid kit` and `Offline map`. The button **Mark as Ready** becomes active.
6. Tap it; status becomes **Ready**. Capture screenshot 02.
7. Uncheck `Offline map`. The status changes back to **Planned** because the prerequisite is missing.
8. Re-check it and mark the hike Ready again. Tap **Mark as Completed**.
9. Open **Progress**. The hike now appears in the history and completed distance increases. Capture screenshot 03.
10. Close and reopen the app. Data must still be present: it lives in Room rather than being hardcoded in Compose.

## Step 6 — Test complete CRUD and deletion

- **Trail CRUD:** add new trail → open trail detail → edit trail → delete trail with confirmation.
- **Hike CRUD:** create a plan → view it → edit date/notes → delete with confirmation.
- Deleting a **trail** also deletes its linked **hiking plans** (Room foreign key cascade); the dialog explicitly warns about this.

## Step 7 — Capture and add actual screenshots

In Android Studio emulator, use the emulator toolbar **Take Screenshot**. Put PNGs in the `screenshots/` folder of the project. In `README.md`, replace the placeholder snippet with actual Markdown image links. Add at least three screenshots that demonstrate *the additional feature*, not only the Welcome screen.

If the emulator does not start, resolve that before screenshot submission. You can use a physical Android device instead; do not fabricate screenshots from mockups.

## Step 8 — Push to GitHub

From the project directory in Terminal:

```bash
git init
git add .
git commit -m "Implement HerTrail HW3 MVVM Room Navigation and hiking workflow"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/HerTrail-Android.git
git push -u origin main
```

You must create the GitHub repository in your account and replace `YOUR_USERNAME`. If the directory is already a Git repository, don't run `git init` again and check `git remote -v` before adding a new remote. After pushing screenshots, commit and push again.

## How to answer defense questions in simple terms

**What's MVVM?** Model = Room data, View = Compose UI, ViewModel = the middle part that takes user actions and exposes UI state.

**Why Repository?** It prevents the UI/ViewModel from knowing SQL details and keeps database access in one place.

**What is Room?** A library for storing and querying data in SQLite, using Kotlin entities and DAOs. Data remains after restarting the app.

**What's StateFlow?** A stream that always has a latest value. The ViewModel updates it when Room emits new data.

**Why collectAsStateWithLifecycle()?** It observes StateFlow only when appropriate for the Android lifecycle and causes Compose to recompose on data changes.

**Why stable keys?** In a list, `key = { it.id }` lets Compose track the same item across insertions, deletions and moves.

**What is the advanced feature?** Checklist prerequisites + Planned → Ready → Completed + statistics/history, saved persistently in Room. It has multiple real interactions and cannot be achieved by search or sorting alone.

**Remember vs rememberSaveable vs ViewModel?** `remember` survives normal recomposition, `rememberSaveable` also saves simple UI state for recreation, `ViewModel` owns screen logic and survives normal rotation, while Room stores data across restarts.
