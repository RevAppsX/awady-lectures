# Awady — دروس دكتور ضياء العوضي

Android app (`com.revapps.awady`) that plays lecture audio hosted on GitHub,
with search that reaches inside each lecture via keywords and per-topic
timestamps — not just the filename.

## How content flows

1. You run `awady_pipeline.py` (in the sibling `awady-pipeline/` folder) on a
   new lecture video: it downloads the audio, transcribes it, asks Claude to
   pull out keywords + topic timestamps, and updates `manifest.json` in your
   `awady-lectures` GitHub repo.
2. The app polls `manifest.json` (on launch, pull-to-refresh, the toolbar
   refresh button, and a 12-hour background WorkManager job) and reconciles
   it against its local Room database:
   - a new lecture id → inserted, audio downloaded on demand
   - an existing lecture whose `meta_version` changed → title/keywords/topics
     refreshed in place, **without** re-downloading the audio file
   - a lecture removed from the manifest → hidden locally
3. Search matches against normalized title + keywords (Arabic diacritics and
   hamza/alef variants are stripped before comparing, see
   `util/ArabicTextUtils.kt`), so results don't depend on exact spelling.
4. Opening a lecture shows its topic list; tapping a topic seeks straight to
   that timestamp instead of scrubbing through a long recording.

None of this requires a Play Store update — every lecture, keyword, and
topic timestamp lives in `manifest.json`, not in the app binary.

## Before you build

- **applicationId** is already set to `com.revapps.awady`.
- **Manifest URLs**: `data/remote/ManifestApiClient.kt` points at
  `RevAppsX/awady-lectures`. Change the GitHub username/repo there if yours
  differs.
- **App icon**: a minimal placeholder adaptive icon is included
  (`res/mipmap-anydpi-v26`, gold crescent + soundwave). Replace it with your
  branded icon via Android Studio's *File ▸ New ▸ Image Asset* before
  publishing.
- **AdMob / other monetization**: not wired in. Port whatever ad stack you
  use in TAKBEER the same way you did there.

## Module map

```
data/model      - JSON shape of manifest.json (kotlinx.serialization) -- now
                  matches the GitHub-Releases-based pipeline: assetFilename +
                  a titles map (language code -> display title) instead of a
                  flat filename/title pair
data/local      - Room entities, DAOs, database
data/remote     - manifest.json fetch (jsdelivr, with raw.githubusercontent.com fallback)
data/repository - sync (new vs. metadata-only-changed) + audio download
playback        - Media3 MediaSessionService + a small controller wrapper
work            - WorkManager periodic sync + "new lectures" notification
ui/splash       - Splash screen: branded image + golden rain overlay + a
                  rotating splash sound pulled from GitHub, playing while
                  manifest sync/download can happen in the background
ui              - Compose screens (list with search/refresh/watch-on-YouTube,
                  player with topic jump)
util            - Arabic text normalization, YouTube URL/thumbnail helpers,
                  splash sound manager
```

**Watch on YouTube**: when a lecture's `source_url` is a recognizable
YouTube link, its row shows a small tappable thumbnail (YouTube's own
`img.youtube.com/vi/<id>/hqdefault.jpg` convention) that opens the video
externally via a plain `ACTION_VIEW` intent -- no in-app video player, no
new permissions needed. If the thumbnail fails to load, a bundled
fallback icon (`ic_youtube_fallback`, from `yyticon.png`) shows instead,
still tappable. Lectures with no `source_url` show no thumbnail at all,
unchanged from before -- this never requires anything from the Python
pipeline beyond what it already publishes.

## Known simplifications (by design, for a first buildable version)

- No dependency-injection framework (Hilt, etc.) — dependencies are built
  directly in `MainActivity` and passed down. Swap in Hilt later if you want
  proper `ViewModelProvider` integration; the current `ViewModel`-named
  classes are plain state holders with a manually-managed coroutine scope,
  not `androidx.lifecycle.ViewModel` subclasses.
- No image loading library — there's no per-lecture artwork in the manifest
  schema. Add a `thumbnail_url` field and Coil if you want cover art.
- Favorites/resume-position exist in the schema and DAO but the list screen
  only surfaces favorites via the heart icon, not a dedicated favorites tab
  — a small follow-up if you want one.
