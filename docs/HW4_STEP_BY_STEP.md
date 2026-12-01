# HW4 setup — HerTrail Weather API

## What's new

A new bottom navigation tab **Weather** displays seven days of weather for **Almaty city**, fetched over HTTP from Open-Meteo using Retrofit. Existing Room-based trails and hiking plans are unchanged.

## Recommended way to update your existing GitHub clone on Mac

Your original repository is https://github.com/mapofthemoon/HerTrail. Keep its Git history; do **not** create a new repository and do **not** delete the original clone.

1. Make sure any pending changes in your clone are saved and committed first.
2. Download `HerTrail_HW4_patch.zip` and extract it. The archive contains **only the code/config files changed for HW4**, plus this guide. It does not contain a `.git` folder or overwrite `README.md`.
3. Copy the extracted files into the root of the clone, merging folders and replacing matching paths, or run this Terminal command (adjust your clone path if different):

```bash
cd ~/Desktop/HerTrail_Submission
git status
# Only continue after you've reviewed and saved any uncommitted edits.
rsync -av ~/Downloads/HerTrail_HW4_patch/ ./
```

The `~/Downloads/HerTrail_HW4_patch/` path assumes the archive is extracted there. If Finder put it elsewhere, change that path. **Do not use `--delete`.**

4. In Android Studio open the **existing cloned project** (`HerTrail_Submission`). Sync Gradle and run `app`.
5. Verify the new **Weather** tab, then verify Trails and My Hikes still work.
6. Update your existing README with the short HW4 summary below. Push using:

```bash
cd ~/Desktop/HerTrail_Submission
git status
git add -A
git commit -m "Add Retrofit weather forecast for HW4"
git push origin main
```

If Git says "nothing to commit", inspect your folder paths to make sure files were copied into the existing project.

## What to show during defense

- **network/WeatherApiService.kt**: `@GET`, `@Query`, and suspend API call.
- **network/WeatherDtos.kt**: Kotlin `data class` objects representing the Open-Meteo JSON.
- **network/RetrofitClient.kt**: Retrofit base URL and Gson converter.
- **repository/WeatherRepository.kt**: converts the parallel daily arrays into `WeatherDay` objects.
- **viewmodel/WeatherViewModel.kt**: `viewModelScope.launch`, Loading / Success / Error via StateFlow, Retry.
- **ui/screens/WeatherScreen.kt**: `LazyColumn`, stable item keys, UI state rendering.
- **MainActivity.kt**: Weather tab/route and `collectAsStateWithLifecycle()`.
- **AndroidManifest.xml**: `INTERNET` permission.

## App demonstration

1. Launch HerTrail on an emulator with internet access.
2. Tap **Weather**. Show loading and seven forecast cards.
3. Tap **Refresh**: another API call is made through the ViewModel.
4. Disable Wi-Fi or internet on emulator and tap Refresh. Show the **error state**.
5. Restore internet, tap **Retry** and show that the list returns.
6. Explain: UI → ViewModel → Repository → Retrofit → Open-Meteo. Response → Repository → StateFlow → Compose UI.

## README section (copy into your current README)

```markdown
## HW4: Weather REST API

I added a seven-day weather forecast for Almaty to HerTrail using Retrofit and Open-Meteo. The response is mapped into Kotlin data classes and passed through a Repository and ViewModel. I use coroutines for asynchronous requests and StateFlow for Loading, Success, and Error states. The Weather screen displays daily forecasts with LazyColumn and provides Refresh and Retry buttons. No API key is required for this example.

API: https://open-meteo.com/en/docs
```

## Important details

- Weather comes from the network and requires internet; trail and hike records remain stored locally in Room.
- The forecast uses fixed Almaty coordinates, so no GPS permission is needed.
- Open-Meteo may fail when the emulator has no internet. This should show the Error state, not crash the application.
- City weather does not represent mountain summit conditions. Check mountain-specific forecasts before a real hike.
- The existing `android.disallowKotlinSourceSets=false` workaround remains in `gradle.properties` because this project uses AGP built-in Kotlin and KSP.
