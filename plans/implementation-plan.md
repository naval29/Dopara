# Dopara — Complete Implementation Plan

## Architecture Overview

```mermaid
graph TD
    A[DoparaApplication.kt] --> B[Hilt DI Graph]
    
    B --> C[UI Layer - 8 Activities + Fragments]
    B --> D[Domain Layer - UseCases]
    B --> E[Data Layer - Room DB + Repos]
    B --> F[Service Layer - 5 Services]
    B --> G[Worker Layer - 4 Workers]
    B --> H[Receiver Layer - 4 Receivers]
    B --> I[ML Layer - 4 Managers]
    
    C --> D
    D --> E
    F --> D
    F --> E
    G --> E
    G --> I
    H --> F
    H --> G
    I --> E

    subgraph CORE_FLOW
        J[Screen On] --> K[Face Scan]
        K --> L{Timer Active?}
        L -->|Yes| M[Countdown]
        L -->|No| N[Pause]
        M --> O{Every 30s}
        O --> K
        M --> P[Timer Expired]
        P --> Q[Block Apps]
        Q --> R[AccessibilityService]
        R --> S[Overtime Overlay]
    end
```

## Project Root Structure

```
dopara/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── java/com/dopara/
│       │   │   ├── DoparaApplication.kt
│       │   │   ├── di/                    (6 files)
│       │   │   ├── ui/                    (8 packages, ~30 files)
│       │   │   ├── data/                  (4 packages, ~20 files)
│       │   │   ├── domain/                (2 packages, ~18 files)
│       │   │   ├── service/               (5 packages, ~10 files)
│       │   │   ├── worker/                (4 files)
│       │   │   ├── receiver/              (4 files)
│       │   │   ├── ml/                    (4 files)
│       │   │   └── util/                  (5 packages, ~15 files)
│       │   ├── res/                       (~35 files)
│       │   └── AndroidManifest.xml
│       ├── test/                           (4 files)
│       └── androidTest/                    (3 files)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/
```

## Phased Execution Plan

### Phase 1 — Project Setup & Build Configuration
**Goal:** Skeleton project that compiles with all dependencies.

| # | File | Key Contents |
|---|------|--------------|
| 1.1 | `settings.gradle.kts` | Root project name, plugin repos, dependency repos |
| 1.2 | `build.gradle.kts` (root) | Plugin classpath declarations (Android, Kotlin, Hilt, gms) |
| 1.3 | `gradle.properties` | AndroidX opt-in, Kotlin code style, JVM args |
| 1.4 | `app/build.gradle.kts` | All 25+ dependencies, build config, Room schema dir |
| 1.5 | `app/proguard-rules.pro` | ML Kit keep rules, Room entity keep rules |
| 1.6 | `gradle/wrapper/gradle-wrapper.properties` | Gradle 8.2+ |

---

### Phase 2 — Core / Foundation Layer
**Goal:** Application class, DI modules, constants, utility classes.

| # | File | Purpose |
|---|------|---------|
| 2.1 | `DoparaApplication.kt` | Hilt app, notification channels, WorkManager init, Timber planting |
| 2.2 | `di/AppModule.kt` | Provides: Context, SharedPreferences, PackageManager, etc. |
| 2.3 | `di/DatabaseModule.kt` | Provides: Room DB instance, all 5 DAOs |
| 2.4 | `di/RepositoryModule.kt` | Binds: 5 Repository implementations |
| 2.5 | `di/UseCaseModule.kt` | Provides: All UseCases (no binding needed, simple constructs) |
| 2.6 | `di/ViewModelModule.kt` | Binds/Factories: All ViewModels |
| 2.7 | `di/ServiceModule.kt` | Provides: CameraHelper, NotificationHelper, ML managers |
| 2.8 | `util/common/Constants.kt` | All companion object constants (actions, thresholds, IDs) |
| 2.9 | `util/common/AppLogger.kt` | Timber wrapper (d/i/w/e with tags) |
| 2.10 | `util/common/DateTimeUtil.kt` | Format elapsed, getCurrentDateString, calendar helpers |
| 2.11 | `util/common/BiometricUtil.kt` | Biometric prompt wrapper for emergency unlock |
| 2.12 | `util/common/ResourceUtil.kt` | String/dimen helpers from resources |
| 2.13 | `util/extensions/ContextExtensions.kt` | Context.getSystemService shortcuts |
| 2.14 | `util/extensions/ViewExtensions.kt` | View.show/hide, View.gone |
| 2.15 | `util/extensions/BitmapExtensions.kt` | Bitmap.toByteArray, ByteArray.toBitmap, resize |
| 2.16 | `util/extensions/DateTimeExtensions.kt` | Long.formatElapsed, String.toCalendar |
| 2.17 | `util/permission/PermissionManager.kt` | Request CAMERA, check SYSTEM_ALERT_WINDOW, open settings |
| 2.18 | `util/permission/PermissionChecker.kt` | Boolean checks for each permission |
| 2.19 | `util/notification/NotificationChannels.kt` | Channel creation (timer, alerts) |
| 2.20 | `util/notification/NotificationHelper.kt` | Build timer/face/overtime/reset notifications |
| 2.21 | `util/camera/CameraHelper.kt` | Camera2 front-camera capture, Image.toBitmap |
| 2.22 | `util/camera/ImageProcessor.kt` | Rotate, resize, convert Image to Bitmap |

---

### Phase 3 — Data Layer & Models
**Goal:** Room database, entities, DAOs, type converters, repositories, models.

| # | File | Key Contents |
|---|------|--------------|
| 3.1 | `data/model/FaceData.kt` | Domain model: id, embedding FloatArray, angle, confidence |
| 3.2 | `data/model/BlockedApp.kt` | Domain model: packageName, appName, icon Bitmap |
| 3.3 | `data/model/TimerConfig.kt` | Domain model: dailyLimit, elapsed, isPaused, startTime |
| 3.4 | `data/model/UsageSession.kt` | Domain model: id, start, end, duration, scan counts |
| 3.5 | `data/model/AppInfo.kt` | Domain model: packageName, appName, icon Drawable |
| 3.6 | `data/model/TimerState.kt` | Sealed/data class: total, elapsed, remaining, isPaused, isExpired |
| 3.7 | `data/model/FaceScanResult.kt` | Sealed class: Verified, NotVerified, NoDataStored, FaceNotDetected |
| 3.8 | `data/local/converter/DatabaseConverters.kt` | TypeConverters: FloatArray↔String, ByteArray↔ByteArray, Long↔Date |
| 3.9 | `data/local/database/entities/FaceDataEntity.kt` | Room Entity: id, embeddingVector, captureAngle, confidence, createdAt |
| 3.10 | `data/local/database/entities/BlockedAppEntity.kt` | Room Entity: packageName, appName, iconBytes, isBlocked, category |
| 3.11 | `data/local/database/entities/TimerConfigEntity.kt` | Room Entity: id=1, dailyLimitMillis, elapsed, isPaused, lastReset |
| 3.12 | `data/local/database/entities/UsageSessionEntity.kt` | Room Entity: id, sessionStart, sessionEnd, duration, scanCounts, date |
| 3.13 | `data/local/database/entities/FaceScanLogEntity.kt` | Room Entity: id, scanTime, isVerified, confidence, scanType, sessionId |
| 3.14 | `data/local/database/dao/FaceDataDao.kt` | Insert, getAll Flow, getByAngle, deleteAll, count |
| 3.15 | `data/local/database/dao/BlockedAppDao.kt` | Insert, getAll Flow, isAppBlocked, updateBlockedState, delete |
| 3.16 | `data/local/database/dao/TimerConfigDao.kt` | Insert, get Flow, updateElapsed, updatePaused, reset |
| 3.17 | `data/local/database/dao/UsageSessionDao.kt` | Insert, getCurrent, endCurrent, getAllByDate Flow, stats queries |
| 3.18 | `data/local/database/dao/FaceScanLogDao.kt` | Insert, getBySessionId Flow, getTodayCount, deleteOldLogs |
| 3.19 | `data/local/database/DoparaDatabase.kt` | Abstract Room DB, entities list, type converters, version=1 |
| 3.20 | `data/local/preferences/PreferencesManager.kt` | SetupCompleted, lastSetupStep, emergency unlock timestamps |
| 3.21 | `data/local/preferences/EncryptedPreferencesManager.kt` | EncryptedSharedPreferences for sensitive config |
| 3.22 | `data/repository/FaceRecognitionRepository.kt` | registerFace, verifyFace, deleteFaceData, getFaceCount |
| 3.23 | `data/repository/AppBlockingRepository.kt` | getInstalledApps, saveBlockedApps, shouldBlockApp, activateBlocking, deactivate |
| 3.24 | `data/repository/TimerRepository.kt` | startTimer, updateElapsed, pause, resume, reset, isExpired, getState Flow |
| 3.25 | `data/repository/UsageStatsRepository.kt` | Get daily stats, get sessions, get app usage per day |
| 3.26 | `data/repository/SettingsRepository.kt` | Get/set daily limit, get/set blocked apps, export config |

---

### Phase 4 — ML / Face Recognition Layer
**Goal:** ML Kit integration, face detection, embedding generation, comparison.

| # | File | Purpose |
|---|------|---------|
| 4.1 | `ml/FaceDetectionManager.kt` | ML Kit FaceDetector init, detectFace(suspend), detectLiveness |
| 4.2 | `ml/FaceEmbeddingGenerator.kt` | Extract landmarks, normalize to 128D FloatArray vector |
| 4.3 | `ml/FaceComparator.kt` | Cosine similarity calculation, isMatch with 0.75 threshold |
| 4.4 | `ml/LivenessDetector.kt` | Blink detection via eye-open probability, head rotation check |

---

### Phase 5 — Domain Layer
**Goal:** Use cases and mappers — thin, testable business logic.

| # | File | Purpose |
|---|------|---------|
| 5.1 | `domain/usecase/face/RegisterFaceUseCase.kt` | Validate 5 angles, call repo.registerFace |
| 5.2 | `domain/usecase/face/VerifyFaceUseCase.kt` | Call repo.verifyFace, wrap result |
| 5.3 | `domain/usecase/face/DetectLivenessUseCase.kt` | Check liveness before accepting scan |
| 5.4 | `domain/usecase/face/UpdateFaceDataUseCase.kt` | Re-register face with new embeddings |
| 5.5 | `domain/usecase/timer/StartTimerUseCase.kt` | Validate config exists, call repo.startTimer |
| 5.6 | `domain/usecase/timer/PauseTimerUseCase.kt` | Call repo.pauseTimer |
| 5.7 | `domain/usecase/timer/ResumeTimerUseCase.kt` | Call repo.resumeTimer |
| 5.8 | `domain/usecase/timer/ResetTimerUseCase.kt` | Call repo.resetTimer, clear blocking |
| 5.9 | `domain/usecase/timer/GetTimerStateUseCase.kt` | Return repo.getTimerState Flow |
| 5.10 | `domain/usecase/blocking/BlockAppsUseCase.kt` | Activate blocking for all selected apps |
| 5.11 | `domain/usecase/blocking/UnblockAppsUseCase.kt` | Deactivate blocking |
| 5.12 | `domain/usecase/blocking/IsAppBlockedUseCase.kt` | Check single app blocked status |
| 5.13 | `domain/usecase/blocking/GetBlockedAppsUseCase.kt` | Return repo.getBlockedApps Flow |
| 5.14 | `domain/usecase/apps/GetInstalledAppsUseCase.kt` | Fetch + filter system apps |
| 5.15 | `domain/usecase/apps/SaveSelectedAppsUseCase.kt` | Persist selected apps to DB |
| 5.16 | `domain/usecase/apps/FilterSystemAppsUseCase.kt` | Filter FLAG_SYSTEM apps |
| 5.17 | `domain/mapper/FaceDataMapper.kt` | Entity ↔ Domain model |
| 5.18 | `domain/mapper/BlockedAppMapper.kt` | Entity ↔ Domain model |
| 5.19 | `domain/mapper/TimerConfigMapper.kt` | Entity ↔ Domain model |

---

### Phase 6 — Service Layer
**Goal:** Foreground services for timer, accessibility, camera, blocking, monitoring.

| # | File | Purpose |
|---|------|---------|
| 6.1 | `service/timer/TimerForegroundService.kt` | START_STICKY, 1s tick loop, update DB, update notification, expire handling |
| 6.2 | `service/timer/TimerNotificationManager.kt` | Update notification with actions (pause/resume/stop) |
| 6.3 | `service/accessibility/DoparaAccessibilityService.kt` | onAccessibilityEvent TYPE_WINDOW_STATE_CHANGED, check & block |
| 6.4 | `service/accessibility/AppLaunchDetector.kt` | Extract package from event, debounce duplicate events |
| 6.5 | `service/camera/CameraService.kt` | Lifecycle-aware camera for registration preview (CameraX) |
| 6.6 | `service/camera/FaceScanService.kt` | scanFace (with preview), scanFaceInBackground (no preview) |
| 6.7 | `service/camera/BackgroundCameraManager.kt` | Capture single frame via Camera2 without preview |
| 6.8 | `service/blocking/AppBlockingCoordinator.kt` | Orchestrate: timer expired → activate → launch overlay → home |
| 6.9 | `service/monitoring/ScreenStateMonitorService.kt` | Register/unregister ScreenStateReceiver, lifecycle management |

---

### Phase 7 — Worker Layer
**Goal:** WorkManager workers for periodic face scan, midnight reset, stats, cleanup.

| # | File | Purpose |
|---|------|---------|
| 7.1 | `worker/PeriodicFaceScanWorker.kt` | Every 30s: check timer active→ scan→ verify→ pause if fail→ log |
| 7.2 | `worker/MidnightResetWorker.kt` | Reset timer, deactivate blocking, schedule next midnight |
| 7.3 | `worker/UsageStatsWorker.kt` | Aggregate daily usage stats from sessions |
| 7.4 | `worker/CleanupWorker.kt` | Delete old scan logs (>30 days), trim database |

---

### Phase 8 — Receiver Layer
**Goal:** BroadcastReceivers for boot, screen state, midnight, package changes.

| # | File | Purpose |
|---|------|---------|
| 8.1 | `receiver/BootCompletedReceiver.kt` | On boot: check setup, start TimerService, schedule workers |
| 8.2 | `receiver/ScreenStateReceiver.kt` | SCREEN_ON: face scan + resume timer; SCREEN_OFF: (optional pause) |
| 8.3 | `receiver/MidnightResetReceiver.kt` | AlarmManager PendingIntent → trigger MidnightResetWorker |
| 8.4 | `receiver/PackageChangeReceiver.kt` | On app uninstall/install → refresh blocked apps list |

---

### Phase 9 — UI: Common Base Classes & Resources
**Goal:** Base Activity/Fragment/ViewModel, all XML resources.

| # | File | Purpose |
|---|------|---------|
| 9.1 | `ui/common/BaseActivity.kt` | ViewBinding setup, progress dialog, error handling |
| 9.2 | `ui/common/BaseFragment.kt` | ViewBinding setup, navigation helpers |
| 9.3 | `ui/common/BaseViewModel.kt` | Coroutine scope, loading/error state |
| 9.4-9.24 | **All XML Resources** | |
| | `res/values/colors.xml` | Primary, secondary, timer green/yellow/red |
| | `res/values/strings.xml` | All user-facing strings |
| | `res/values/styles.xml` | Base app styles |
| | `res/values/themes.xml` | Light theme (Material 3) |
| | `res/values-night/themes.xml` | Dark theme |
| | `res/values/dimens.xml` | Spacing, text sizes |
| | `res/values/attrs.xml` | Custom view attributes |
| | `res/navigation/main_nav_graph.xml` | Bottom nav: Home, Blocked, Stats, Settings |
| | `res/xml/accessibility_service_config.xml` | Accessibility service meta |
| | `res/xml/network_security_config.xml` | No-cleartext policy |
| | `res/xml/backup_rules.xml` | Backup include/exclude |
| | `res/anim/` (4 files) | slide_in_right, slide_out_left, fade_in, fade_out |
| 9.25-9.40 | **All Layout XMLs** (16 layouts, see PRD section 4.1 res/layout/) | |

---

### Phase 10 — UI: Splash & Setup Flow Screens
**Goal:** Onboarding wizard screens.

| # | File | Purpose |
|---|------|---------|
| 10.1 | `ui/splash/SplashActivity.kt` | 1-2s splash, route to correct next screen |
| 10.2 | `ui/splash/SplashViewModel.kt` | Check setup status, determine route |
| 10.3 | `ui/onboarding/OnboardingActivity.kt` | ViewPager2 with 3 intro slides |
| 10.4 | `ui/onboarding/OnboardingPagerAdapter.kt` | Pager adapter for onboarding fragments |
| 10.5 | `ui/onboarding/OnboardingViewModel.kt` | Track current page, skip/done actions |
| 10.6 | `ui/permissions/PermissionsActivity.kt` | RecyclerView of 5 permissions with enable buttons |
| 10.7 | `ui/permissions/PermissionsAdapter.kt` | Adapter for permission items |
| 10.8 | `ui/permissions/PermissionsViewModel.kt` | Check each permission status, open settings intents |
| 10.9 | `ui/facesetup/FaceRegistrationActivity.kt` | CameraX preview, guide overlay, 5 angle capture |
| 10.10 | `ui/facesetup/FaceCaptureFragment.kt` | Individual angle capture screen |
| 10.11 | `ui/facesetup/CameraPreviewView.kt` | Custom CameraX preview view |
| 10.12 | `ui/facesetup/FaceOverlayView.kt` | Oval guide + success/failure overlay |
| 10.13 | `ui/facesetup/FaceSetupViewModel.kt` | Track angles, trigger ML capture, store embeddings |
| 10.14 | `ui/appselection/AppSelectionActivity.kt` | RecyclerView + search + category filter |
| 10.15 | `ui/appselection/AppListAdapter.kt` | App list with checkbox + icon |
| 10.16 | `ui/appselection/AppViewHolder.kt` | ViewHolder for app item |
| 10.17 | `ui/appselection/AppSelectionViewModel.kt` | Load installed apps, filter, save selection |
| 10.18 | `ui/timersetup/TimerSetupActivity.kt` | Time picker + presets, save config |
| 10.19 | `ui/timersetup/TimePickerBottomSheet.kt` | Material TimePicker bottom sheet |
| 10.20 | `ui/timersetup/TimerSetupViewModel.kt` | Validate time, save to DB, start service |

---

### Phase 11 — UI: Main Dashboard & Overtime
**Goal:** Main app with 4 tabs + overtime blocking overlay.

| # | File | Purpose |
|---|------|---------|
| 11.1 | `ui/home/MainActivity.kt` | BottomNavigationView host, NavController |
| 11.2 | `ui/home/HomeFragment.kt` | CircularTimerView + quick stats cards |
| 11.3 | `ui/home/BlockedAppsFragment.kt` | List of blocked apps, edit capability |
| 11.4 | `ui/home/StatsFragment.kt` | Usage charts, daily sessions, scan history |
| 11.5 | `ui/home/SettingsFragment.kt` | Timer config, face re-register, about |
| 11.6 | `ui/home/adapters/BlockedAppsAdapter.kt` | Adapter for blocked apps list |
| 11.7 | `ui/home/adapters/UsageStatsAdapter.kt` | Adapter for usage stats list |
| 11.8 | `ui/home/widgets/CircularTimerView.kt` | Custom View: arc progress, center text, color transitions |
| 11.9 | `ui/home/widgets/TimerControlView.kt` | Pause/Resume/Reset buttons |
| 11.10 | `ui/home/widgets/QuickStatsCard.kt` | CardView: apps blocked, screen time, streak |
| 11.11 | `ui/home/MainViewModel.kt` | Timer state, face scan status, aggregated stats |
| 11.12 | `ui/overtime/OvertimeActivity.kt` | Full-screen TYPE_APPLICATION_OVERLAY, back disabled |
| 11.13 | `ui/overtime/OvertimeViewModel.kt` | Load blocked app info, emergency unlock logic |
| 11.14 | `ui/overtime/EmergencyUnlockDialog.kt` | Biometric prompt dialog for 15min unlock |

---

### Phase 12 — AndroidManifest & XML Configurations
**Goal:** Full manifest with all activities, services, receivers, permissions.

| # | File | Purpose |
|---|------|---------|
| 12.1 | `AndroidManifest.xml` | All 9 permissions, 8 activities, 5 services, 4 receivers, WorkManager provider |

---

### Phase 13 — Testing
**Goal:** Unit tests and instrumented tests.

| # | File | Purpose |
|---|------|---------|
| 13.1 | `test/FaceRecognitionTest.kt` | Unit test: embedding generation, cosine similarity |
| 13.2 | `test/TimerLogicTest.kt` | Unit test: elapsed time, expiration, pause/resume |
| 13.3 | `test/BlockingLogicTest.kt` | Unit test: shouldBlockApp logic |
| 13.4 | `test/RepositoryTest.kt` | Unit test: Room DAO queries with in-memory DB |
| 13.5 | `androidTest/AccessibilityServiceTest.kt` | Instrumented: service detects app launches |
| 13.6 | `androidTest/FaceRegistrationFlowTest.kt` | Instrumented: full registration flow |
| 13.7 | `androidTest/EndToEndTest.kt` | Instrumented: register → select apps → timer → block |

---

## Execution Order Within Each Phase

All files within a phase are listed in **dependency order** — each file must be created before the next can compile. Files that have no dependencies on each other are grouped together and can be created in parallel.

## Architecture Decision: Hilt DI

The PRD uses Hilt (`@Inject`, `@Module`, `@InstallIn`). Hilt is the correct choice for this project since we need:
- `@AndroidEntryPoint` on Activities/Fragments
- `@HiltWorker` on WorkManager workers
- `@ServiceScoped` for services

## Key Risks & Mitigations

| Risk | Mitigation |
|------|------------|
| ML Kit embedding accuracy | Use ACCURATE mode, 0.75 threshold is tunable |
| Background camera restrictions (Android 11+) | FOREGROUND_SERVICE_CAMERA permission + CameraService |
| Accessibility Service killed by system | BootReceiver restarts, notification keeps service alive |
| WorkManager 15-min minimum interval | Use `setInitialDelay` with 30s for PeriodicWork (Android allows <15min for foreground apps) |
| Battery drain from 30s scans | Low-res captures (320x240), immediate camera release |