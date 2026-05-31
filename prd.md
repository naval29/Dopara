# Product Requirements Document (PRD)

## Dopara - Smart Screen Time Manager with Facial Recognition

**Version:** 1.0  
**Platform:** Android (Native - Android Studio)  
**Language:** Kotlin  
**Min SDK:** 23 (Android 6.0)  
**Target SDK:** 34 (Android 14)  
**Last Updated:** [Current Date]

---

## 1. Executive Summary

### 1.1 Product Overview
Dopara is a native Android application built with Kotlin that uses facial recognition technology to manage and enforce screen time limits. The app automatically detects when a user starts using their phone, tracks usage time through periodic face scans every 30 seconds, and blocks pre-selected apps when the time limit is exceeded.

### 1.2 Key Features
- ML Kit-based facial recognition authentication
- Automatic face scanning every 30 seconds during phone usage
- Customizable usage timer with foreground service
- Selective app blocking using Accessibility Service
- Real-time usage monitoring with WorkManager
- Overtime warning interface with full-screen overlay

---

## 2. User Flow

### 2.1 Initial Setup Flow
1. User installs Dopara from Play Store
2. Grant Camera permission
3. Enable Accessibility Service
4. Grant Usage Access permission
5. Grant Display Over Other Apps permission
6. Register face (5 different angles)
7. Select apps to block from installed apps list
8. Set daily timer limit (15 mins - 12 hours)
9. Setup complete - Start monitoring

### 2.2 Daily Usage Flow
1. User unlocks phone → BroadcastReceiver detects SCREEN_ON
2. CameraService captures image and verifies face
3. If verified → TimerService starts countdown
4. Every 30 seconds → PeriodicFaceScanWorker captures and verifies
5. If face not detected → Timer pauses
6. When timer expires → AppBlockingService activates
7. User tries to open blocked app → AccessibilityService intercepts
8. Show OverlayActivity with overtime message
9. Block app launch and return to home screen
10. Reset at midnight via AlarmManager

---

## 3. Functional Requirements

### 3.1 Face Recognition Module
**Priority:** P0 (Critical)

| Feature | Description | Technical Implementation |
|---------|-------------|-------------------------|
| Face Registration | Capture and store face embeddings | ML Kit Face Detection API<br>Store embeddings in Room DB |
| Face Verification | Real-time face matching | Compare embeddings using cosine similarity<br>Threshold: 0.75 |
| Liveness Detection | Prevent photo spoofing | Detect blink using ML Kit Face Contour |
| Background Scanning | Scan every 30 seconds | WorkManager PeriodicWorkRequest |

### 3.2 Timer Management
**Priority:** P0 (Critical)

| Feature | Description | Technical Implementation |
|---------|-------------|-------------------------|
| Foreground Service | Continuous timer tracking | TimerForegroundService with notification |
| Timer Persistence | Save state across restarts | SharedPreferences + Room DB |
| Real-time Updates | Update UI every second | LiveData + ViewModel |
| Midnight Reset | Auto-reset daily | AlarmManager with PendingIntent |

### 3.3 App Blocking System
**Priority:** P0 (Critical)

| Feature | Description | Technical Implementation |
|---------|-------------|-------------------------|
| App Selection | Multi-select installed apps | PackageManager + RecyclerView |
| Launch Detection | Detect app launch events | AccessibilityService.onAccessibilityEvent() |
| Block Enforcement | Prevent app usage | Launch transparent Activity + finish blocked app |
| Overlay Display | Show overtime message | TYPE_APPLICATION_OVERLAY window |

---

## 4. Technical Architecture

### 4.1 Android Studio Project Structure

```
Dopara/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/dopara/
│   │   │   │   │
│   │   │   │   ├── DoparaApplication.kt
│   │   │   │   │
│   │   │   │   ├── ui/
│   │   │   │   │   ├── splash/
│   │   │   │   │   │   ├── SplashActivity.kt
│   │   │   │   │   │   └── SplashViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── onboarding/
│   │   │   │   │   │   ├── OnboardingActivity.kt
│   │   │   │   │   │   ├── OnboardingPagerAdapter.kt
│   │   │   │   │   │   └── OnboardingViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── permissions/
│   │   │   │   │   │   ├── PermissionsActivity.kt
│   │   │   │   │   │   ├── PermissionsAdapter.kt
│   │   │   │   │   │   └── PermissionsViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── facesetup/
│   │   │   │   │   │   ├── FaceRegistrationActivity.kt
│   │   │   │   │   │   ├── FaceCaptureFragment.kt
│   │   │   │   │   │   ├── CameraPreviewView.kt
│   │   │   │   │   │   ├── FaceOverlayView.kt
│   │   │   │   │   │   └── FaceSetupViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── appselection/
│   │   │   │   │   │   ├── AppSelectionActivity.kt
│   │   │   │   │   │   ├── AppListAdapter.kt
│   │   │   │   │   │   ├── AppViewHolder.kt
│   │   │   │   │   │   └── AppSelectionViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── timersetup/
│   │   │   │   │   │   ├── TimerSetupActivity.kt
│   │   │   │   │   │   ├── TimePickerBottomSheet.kt
│   │   │   │   │   │   └── TimerSetupViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── home/
│   │   │   │   │   │   ├── MainActivity.kt
│   │   │   │   │   │   ├── HomeFragment.kt
│   │   │   │   │   │   ├── BlockedAppsFragment.kt
│   │   │   │   │   │   ├── StatsFragment.kt
│   │   │   │   │   │   ├── SettingsFragment.kt
│   │   │   │   │   │   ├── adapters/
│   │   │   │   │   │   │   ├── BlockedAppsAdapter.kt
│   │   │   │   │   │   │   └── UsageStatsAdapter.kt
│   │   │   │   │   │   ├── widgets/
│   │   │   │   │   │   │   ├── CircularTimerView.kt
│   │   │   │   │   │   │   ├── TimerControlView.kt
│   │   │   │   │   │   │   └── QuickStatsCard.kt
│   │   │   │   │   │   └── MainViewModel.kt
│   │   │   │   │   │
│   │   │   │   │   ├── overtime/
│   │   │   │   │   │   ├── OvertimeActivity.kt
│   │   │   │   │   │   ├── OvertimeViewModel.kt
│   │   │   │   │   │   └── EmergencyUnlockDialog.kt
│   │   │   │   │   │
│   │   │   │   │   └── common/
│   │   │   │   │       ├── BaseActivity.kt
│   │   │   │   │       ├── BaseFragment.kt
│   │   │   │   │       └── BaseViewModel.kt
│   │   │   │   │
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/
│   │   │   │   │   │   ├── database/
│   │   │   │   │   │   │   ├── DoparaDatabase.kt
│   │   │   │   │   │   │   ├── dao/
│   │   │   │   │   │   │   │   ├── FaceDataDao.kt
│   │   │   │   │   │   │   │   ├── BlockedAppDao.kt
│   │   │   │   │   │   │   │   ├── TimerConfigDao.kt
│   │   │   │   │   │   │   │   ├── UsageSessionDao.kt
│   │   │   │   │   │   │   │   └── FaceScanLogDao.kt
│   │   │   │   │   │   │   └── entities/
│   │   │   │   │   │   │       ├── FaceDataEntity.kt
│   │   │   │   │   │   │       ├── BlockedAppEntity.kt
│   │   │   │   │   │   │       ├── TimerConfigEntity.kt
│   │   │   │   │   │   │       ├── UsageSessionEntity.kt
│   │   │   │   │   │   │       └── FaceScanLogEntity.kt
│   │   │   │   │   │   │
│   │   │   │   │   │   ├── preferences/
│   │   │   │   │   │   │   ├── PreferencesManager.kt
│   │   │   │   │   │   │   └── EncryptedPreferencesManager.kt
│   │   │   │   │   │   │
│   │   │   │   │   │   └── converter/
│   │   │   │   │   │       └── DatabaseConverters.kt
│   │   │   │   │   │
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── FaceData.kt
│   │   │   │   │   │   ├── BlockedApp.kt
│   │   │   │   │   │   ├── TimerConfig.kt
│   │   │   │   │   │   ├── UsageSession.kt
│   │   │   │   │   │   ├── AppInfo.kt
│   │   │   │   │   │   ├── TimerState.kt
│   │   │   │   │   │   └── FaceScanResult.kt
│   │   │   │   │   │
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── FaceRecognitionRepository.kt
│   │   │   │   │       ├── AppBlockingRepository.kt
│   │   │   │   │       ├── TimerRepository.kt
│   │   │   │   │       ├── UsageStatsRepository.kt
│   │   │   │   │       └── SettingsRepository.kt
│   │   │   │   │
│   │   │   │   ├── domain/
│   │   │   │   │   ├── usecase/
│   │   │   │   │   │   ├── face/
│   │   │   │   │   │   │   ├── RegisterFaceUseCase.kt
│   │   │   │   │   │   │   ├── VerifyFaceUseCase.kt
│   │   │   │   │   │   │   ├── DetectLivenessUseCase.kt
│   │   │   │   │   │   │   └── UpdateFaceDataUseCase.kt
│   │   │   │   │   │   │
│   │   │   │   │   │   ├── timer/
│   │   │   │   │   │   │   ├── StartTimerUseCase.kt
│   │   │   │   │   │   │   ├── PauseTimerUseCase.kt
│   │   │   │   │   │   │   ├── ResumeTimerUseCase.kt
│   │   │   │   │   │   │   ├── ResetTimerUseCase.kt
│   │   │   │   │   │   │   └── GetTimerStateUseCase.kt
│   │   │   │   │   │   │
│   │   │   │   │   │   ├── blocking/
│   │   │   │   │   │   │   ├── BlockAppsUseCase.kt
│   │   │   │   │   │   │   ├── UnblockAppsUseCase.kt
│   │   │   │   │   │   │   ├── IsAppBlockedUseCase.kt
│   │   │   │   │   │   │   └── GetBlockedAppsUseCase.kt
│   │   │   │   │   │   │
│   │   │   │   │   │   └── apps/
│   │   │   │   │   │       ├── GetInstalledAppsUseCase.kt
│   │   │   │   │   │       ├── SaveSelectedAppsUseCase.kt
│   │   │   │   │   │       └── FilterSystemAppsUseCase.kt
│   │   │   │   │   │
│   │   │   │   │   └── mapper/
│   │   │   │   │       ├── FaceDataMapper.kt
│   │   │   │   │       ├── BlockedAppMapper.kt
│   │   │   │   │       └── TimerConfigMapper.kt
│   │   │   │   │
│   │   │   │   ├── service/
│   │   │   │   │   ├── accessibility/
│   │   │   │   │   │   ├── DoparaAccessibilityService.kt
│   │   │   │   │   │   └── AppLaunchDetector.kt
│   │   │   │   │   │
│   │   │   │   │   ├── timer/
│   │   │   │   │   │   ├── TimerForegroundService.kt
│   │   │   │   │   │   └── TimerNotificationManager.kt
│   │   │   │   │   │
│   │   │   │   │   ├── camera/
│   │   │   │   │   │   ├── CameraService.kt
│   │   │   │   │   │   ├── FaceScanService.kt
│   │   │   │   │   │   └── BackgroundCameraManager.kt
│   │   │   │   │   │
│   │   │   │   │   ├── blocking/
│   │   │   │   │   │   └── AppBlockingCoordinator.kt
│   │   │   │   │   │
│   │   │   │   │   └── monitoring/
│   │   │   │   │       └── ScreenStateMonitorService.kt
│   │   │   │   │
│   │   │   │   ├── worker/
│   │   │   │   │   ├── PeriodicFaceScanWorker.kt
│   │   │   │   │   ├── MidnightResetWorker.kt
│   │   │   │   │   ├── UsageStatsWorker.kt
│   │   │   │   │   └── CleanupWorker.kt
│   │   │   │   │
│   │   │   │   ├── receiver/
│   │   │   │   │   ├── BootCompletedReceiver.kt
│   │   │   │   │   ├── ScreenStateReceiver.kt
│   │   │   │   │   ├── MidnightResetReceiver.kt
│   │   │   │   │   └── PackageChangeReceiver.kt
│   │   │   │   │
│   │   │   │   ├── ml/
│   │   │   │   │   ├── FaceDetectionManager.kt
│   │   │   │   │   ├── FaceEmbeddingGenerator.kt
│   │   │   │   │   ├── FaceComparator.kt
│   │   │   │   │   └── LivenessDetector.kt
│   │   │   │   │
│   │   │   │   ├── util/
│   │   │   │   │   ├── extensions/
│   │   │   │   │   │   ├── ContextExtensions.kt
│   │   │   │   │   │   ├── ViewExtensions.kt
│   │   │   │   │   │   ├── BitmapExtensions.kt
│   │   │   │   │   │   └── DateTimeExtensions.kt
│   │   │   │   │   │
│   │   │   │   │   ├── permission/
│   │   │   │   │   │   ├── PermissionManager.kt
│   │   │   │   │   │   └── PermissionChecker.kt
│   │   │   │   │   │
│   │   │   │   │   ├── notification/
│   │   │   │   │   │   ├── NotificationHelper.kt
│   │   │   │   │   │   └── NotificationChannels.kt
│   │   │   │   │   │
│   │   │   │   │   ├── camera/
│   │   │   │   │   │   ├── CameraHelper.kt
│   │   │   │   │   │   └── ImageProcessor.kt
│   │   │   │   │   │
│   │   │   │   │   └── common/
│   │   │   │   │       ├── Constants.kt
│   │   │   │   │       ├── AppLogger.kt
│   │   │   │   │       ├── DateTimeUtil.kt
│   │   │   │   │       ├── BiometricUtil.kt
│   │   │   │   │       └── ResourceUtil.kt
│   │   │   │   │
│   │   │   │   └── di/
│   │   │   │       ├── AppModule.kt
│   │   │   │       ├── DatabaseModule.kt
│   │   │   │       ├── RepositoryModule.kt
│   │   │   │       ├── UseCaseModule.kt
│   │   │   │       ├── ViewModelModule.kt
│   │   │   │       └── ServiceModule.kt
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_splash.xml
│   │   │   │   │   ├── activity_onboarding.xml
│   │   │   │   │   ├── activity_permissions.xml
│   │   │   │   │   ├── activity_face_registration.xml
│   │   │   │   │   ├── activity_app_selection.xml
│   │   │   │   │   ├── activity_timer_setup.xml
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── activity_overtime.xml
│   │   │   │   │   ├── fragment_home.xml
│   │   │   │   │   ├── fragment_blocked_apps.xml
│   │   │   │   │   ├── fragment_stats.xml
│   │   │   │   │   ├── fragment_settings.xml
│   │   │   │   │   ├── fragment_face_capture.xml
│   │   │   │   │   ├── item_app.xml
│   │   │   │   │   ├── item_blocked_app.xml
│   │   │   │   │   ├── item_permission.xml
│   │   │   │   │   ├── item_usage_stat.xml
│   │   │   │   │   ├── view_circular_timer.xml
│   │   │   │   │   ├── view_face_overlay.xml
│   │   │   │   │   ├── bottom_sheet_time_picker.xml
│   │   │   │   │   └── dialog_emergency_unlock.xml
│   │   │   │   │
│   │   │   │   ├── drawable/
│   │   │   │   ├── mipmap/
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── styles.xml
│   │   │   │   │   ├── themes.xml
│   │   │   │   │   ├── dimens.xml
│   │   │   │   │   └── attrs.xml
│   │   │   │   │
│   │   │   │   ├── values-night/
│   │   │   │   │   └── themes.xml
│   │   │   │   │
│   │   │   │   ├── xml/
│   │   │   │   │   ├── accessibility_service_config.xml
│   │   │   │   │   ├── network_security_config.xml
│   │   │   │   │   └── backup_rules.xml
│   │   │   │   │
│   │   │   │   ├── navigation/
│   │   │   │   │   └── main_nav_graph.xml
│   │   │   │   │
│   │   │   │   └── anim/
│   │   │   │       ├── slide_in_right.xml
│   │   │   │       ├── slide_out_left.xml
│   │   │   │       ├── fade_in.xml
│   │   │   │       └── fade_out.xml
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   │   └── java/com/dopara/
│   │   │       ├── FaceRecognitionTest.kt
│   │   │       ├── TimerLogicTest.kt
│   │   │       ├── BlockingLogicTest.kt
│   │   │       └── RepositoryTest.kt
│   │   │
│   │   └── androidTest/
│   │       └── java/com/dopara/
│   │           ├── AccessibilityServiceTest.kt
│   │           ├── FaceRegistrationFlowTest.kt
│   │           └── EndToEndTest.kt
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 5. Detailed File Logic & Implementation

### 5.1 Application Class

#### **DoparaApplication.kt**
```kotlin
Purpose: Initialize app-wide dependencies and configurations
Logic:
- Initialize Hilt dependency injection
- Setup Room database
- Initialize WorkManager
- Setup notification channels
- Initialize crash reporting (if any)
- Configure SharedPreferences encryption
- Initialize ML Kit

class DoparaApplication : Application(), Configuration.Provider {
    override fun onCreate() {
        super.onCreate()
        // Initialize Hilt
        // Setup WorkManager
        // Create notification channels
        // Initialize face detection
    }
}
```

---

### 5.2 UI Layer

#### **SplashActivity.kt**
```kotlin
Purpose: App entry point and routing logic
Logic:
1. Show splash screen (1-2 seconds)
2. Check if setup completed (SharedPreferences)
3. If first launch → Navigate to OnboardingActivity
4. If setup incomplete → Navigate to PermissionsActivity
5. If setup complete → Check timer state
6. Navigate to MainActivity
7. Start background services

Flow:
onCreate() {
    - Check setup status
    - Determine navigation route
    - Launch appropriate activity
    - Start TimerForegroundService if needed
}
```

#### **PermissionsActivity.kt**
```kotlin
Purpose: Request all required permissions
Permissions Required:
1. CAMERA - Face scanning
2. Accessibility Service - Detect app launches
3. PACKAGE_USAGE_STATS - Monitor app usage
4. SYSTEM_ALERT_WINDOW - Show overlay
5. FOREGROUND_SERVICE - Background timer
6. BOOT_COMPLETED - Auto-start on boot

Logic:
- Display list of permissions with explanations
- Request permissions one by one
- For special permissions, navigate to system settings
- Check Accessibility Service status
- Validate all permissions granted
- Navigate to FaceRegistrationActivity

UI Components:
- RecyclerView with permission items
- Each item shows: Icon, Title, Description, Status
- "Enable" button for each permission
- "Continue" button (enabled when all granted)
```

#### **FaceRegistrationActivity.kt**
```kotlin
Purpose: Register user's face for recognition
Logic:
1. Initialize Camera2 API
2. Setup ML Kit Face Detector
3. Guide user to capture 5 angles:
   - Front (straight)
   - Left profile (45°)
   - Right profile (45°)
   - Looking up (30°)
   - Looking down (30°)
4. For each capture:
   - Detect face in frame
   - Check face confidence >0.8
   - Extract face embeddings (128-dimensional vector)
   - Show visual feedback (green overlay on success)
5. Store all embeddings in Room DB
6. Navigate to AppSelectionActivity

Camera Setup:
- Preview size: 640x480 (balance quality/performance)
- YUV_420_888 format
- Front camera

ML Kit Processing:
val detector = FaceDetection.getClient(
    FaceDetectorOptions.Builder()
        .setPerformanceMode(PERFORMANCE_MODE_ACCURATE)
        .setLandmarkMode(LANDMARK_MODE_ALL)
        .setContourMode(CONTOUR_MODE_ALL)
        .build()
)

Embedding Generation:
- Use face landmarks (eyes, nose, mouth positions)
- Normalize to 128-dimensional vector
- Store as FloatArray in database
```

#### **AppSelectionActivity.kt**
```kotlin
Purpose: Select apps to block
Logic:
1. Get all installed apps using PackageManager
2. Filter out:
   - System apps (Settings, Phone, etc.)
   - Dopara itself
3. Sort alphabetically
4. Display in RecyclerView with:
   - App icon (loaded from PackageManager)
   - App name
   - Checkbox (multi-select)
5. Search functionality (filter by name)
6. Category filter (Social, Games, Entertainment)
7. Save selected apps to Room DB
8. Navigate to TimerSetupActivity

PackageManager Query:
val apps = packageManager.getInstalledApplications(
    PackageManager.GET_META_DATA
).filter { 
    !it.flags.and(ApplicationInfo.FLAG_SYSTEM) != 0 
}.map { appInfo ->
    BlockedApp(
        packageName = appInfo.packageName,
        appName = packageManager.getApplicationLabel(appInfo).toString(),
        icon = packageManager.getApplicationIcon(appInfo).toBitmap()
    )
}

Database Storage:
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val iconBytes: ByteArray,
    val isBlocked: Boolean = false,
    val category: String? = null
)
```

#### **TimerSetupActivity.kt**
```kotlin
Purpose: Configure daily time limit
UI Components:
- Circular time picker (Material TimePicker)
- Preset buttons (30 min, 1 hour, 2 hours, 3 hours)
- Custom input field
- Start time selection (optional)
- Auto-reset toggle (default: midnight)

Logic:
1. Display time picker
2. Validate input (min: 15 mins, max: 12 hours)
3. Save to Room DB:
   TimerConfigEntity(
       dailyLimitMinutes = selectedMinutes,
       startTime = null,
       autoResetTime = "00:00",
       isEnabled = true
   )
4. Start TimerForegroundService
5. Navigate to MainActivity
6. Show "Setup Complete" dialog
```

#### **MainActivity.kt**
```kotlin
Purpose: Main app dashboard
Structure: BottomNavigationView with 4 fragments
1. HomeFragment - Timer display and controls
2. BlockedAppsFragment - Manage blocked apps
3. StatsFragment - Usage statistics
4. SettingsFragment - App settings

Logic:
onCreate() {
    - Setup BottomNavigationView
    - Load HomeFragment by default
    - Observe timer state from ViewModel
    - Check if timer service running
    - Register for service broadcasts
}

ViewModel:
class MainViewModel @Inject constructor(
    private val timerRepository: TimerRepository,
    private val faceScanService: FaceScanService
) : ViewModel() {
    
    val timerState: LiveData<TimerState> = 
        timerRepository.getTimerState().asLiveData()
    
    val remainingTime: LiveData<Long> = 
        timerRepository.getRemainingTimeMillis().asLiveData()
    
    fun pauseTimer() {
        timerRepository.pauseTimer()
    }
    
    fun resumeTimer() {
        timerRepository.resumeTimer()
    }
}
```

#### **HomeFragment.kt**
```kotlin
Purpose: Display timer and controls
UI Components:
- CircularTimerView (custom view)
  - Circular progress indicator
  - Remaining time in center
  - Color changes: Green → Yellow → Red
- Timer controls (Pause/Resume buttons)
- Face scan status indicator
- Quick stats cards:
  - Apps blocked today
  - Total screen time
  - Streak counter

Logic:
onViewCreated() {
    - Observe timerState from ViewModel
    - Update CircularTimerView every second
    - Change colors based on remaining percentage:
      > 50% = Green
      20-50% = Yellow
      < 20% = Red
    - Listen for face scan results
    - Update UI accordingly
}

CircularTimerView Logic:
class CircularTimerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    
    private var totalTimeMillis: Long = 0
    private var remainingTimeMillis: Long = 0
    
    override fun onDraw(canvas: Canvas) {
        // Draw background circle
        // Draw progress arc
        // Draw center text (remaining time)
    }
    
    fun setTime(total: Long, remaining: Long) {
        totalTimeMillis = total
        remainingTimeMillis = remaining
        invalidate()
    }
}
```

#### **OvertimeActivity.kt**
```kotlin
Purpose: Full-screen overlay when blocked app is launched
Window Configuration:
window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
window.setFlags(
    WindowManager.LayoutParams.FLAG_FULLSCREEN or
    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
    WindowManager.LayoutParams.FLAG_FULLSCREEN or
    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
)

UI Display:
- "Time's Up!" header
- Blocked app icon and name
- Message: "You've exceeded your daily limit"
- Usage summary:
  - Time spent today
  - Timer limit
  - Time exceeded
- "Come back tomorrow" message
- Emergency unlock button (requires PIN/Biometric)

Logic:
onCreate() {
    - Get blocked app package name from intent
    - Load app info (icon, name)
    - Display overtime message
    - Auto-dismiss after 3 seconds
    - Force blocked app to close
    - Return to home screen
}

// Prevent back button
override fun onBackPressed() {
    // Do nothing - cannot exit
}

// Emergency unlock (optional)
fun showEmergencyUnlock() {
    BiometricPrompt.authenticate { success ->
        if (success) {
            // Temporarily disable blocking (15 mins)
            finishAndRemoveTask()
        }
    }
}
```

---

### 5.3 Data Layer

#### **DoparaDatabase.kt**
```kotlin
Purpose: Room database configuration
Database Schema:

@Database(
    entities = [
        FaceDataEntity::class,
        BlockedAppEntity::class,
        TimerConfigEntity::class,
        UsageSessionEntity::class,
        FaceScanLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class DoparaDatabase : RoomDatabase() {
    abstract fun faceDataDao(): FaceDataDao
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun timerConfigDao(): TimerConfigDao
    abstract fun usageSessionDao(): UsageSessionDao
    abstract fun faceScanLogDao(): FaceScanLogDao
}

Migration Strategy:
- Auto-migration for minor changes
- Manual migration for major schema changes
- Fallback: destructive migration (dev only)
```

#### **Entities**

**FaceDataEntity.kt**
```kotlin
@Entity(tableName = "face_data")
data class FaceDataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "embedding_vector")
    val embeddingVector: FloatArray, // 128-dimensional
    
    @ColumnInfo(name = "capture_angle")
    val captureAngle: String, // "FRONT", "LEFT", "RIGHT", "UP", "DOWN"
    
    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
```

**BlockedAppEntity.kt**
```kotlin
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey
    val packageName: String,
    
    @ColumnInfo(name = "app_name")
    val appName: String,
    
    @ColumnInfo(name = "icon_bytes")
    val iconBytes: ByteArray,
    
    @ColumnInfo(name = "is_blocked")
    val isBlocked: Boolean = false,
    
    @ColumnInfo(name = "category")
    val category: String? = null,
    
    @ColumnInfo(name = "added_at")
    val addedAt: Long = System.currentTimeMillis()
)
```

**TimerConfigEntity.kt**
```kotlin
@Entity(tableName = "timer_config")
data class TimerConfigEntity(
    @PrimaryKey
    val id: Int = 1, // Single row
    
    @ColumnInfo(name = "daily_limit_millis")
    val dailyLimitMillis: Long,
    
    @ColumnInfo(name = "elapsed_time_millis")
    val elapsedTimeMillis: Long = 0L,
    
    @ColumnInfo(name = "is_paused")
    val isPaused: Boolean = false,
    
    @ColumnInfo(name = "timer_start_time")
    val timerStartTime: Long? = null,
    
    @ColumnInfo(name = "last_reset_time")
    val lastResetTime: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "auto_reset_hour")
    val autoResetHour: Int = 0 // Midnight
)
```

**UsageSessionEntity.kt**
```kotlin
@Entity(tableName = "usage_sessions")
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "session_start")
    val sessionStart: Long,
    
    @ColumnInfo(name = "session_end")
    val sessionEnd: Long? = null,
    
    @ColumnInfo(name = "duration_millis")
    val durationMillis: Long = 0L,
    
    @ColumnInfo(name = "face_scans_count")
    val faceScansCount: Int = 0,
    
    @ColumnInfo(name = "failed_scans_count")
    val failedScansCount: Int = 0,
    
    @ColumnInfo(name = "date")
    val date: String // Format: "2024-01-15"
)
```

**FaceScanLogEntity.kt**
```kotlin
@Entity(tableName = "face_scan_logs")
data class FaceScanLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "scan_time")
    val scanTime: Long,
    
    @ColumnInfo(name = "is_verified")
    val isVerified: Boolean,
    
    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float,
    
    @ColumnInfo(name = "scan_type")
    val scanType: String, // "INITIAL", "PERIODIC", "MANUAL"
    
    @ColumnInfo(name = "session_id")
    val sessionId: Long
)
```

#### **DAOs**

**FaceDataDao.kt**
```kotlin
@Dao
interface FaceDataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaceData(faceData: FaceDataEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFaceData(faceDataList: List<FaceDataEntity>)
    
    @Query("SELECT * FROM face_data")
    fun getAllFaceData(): Flow<List<FaceDataEntity>>
    
    @Query("SELECT * FROM face_data WHERE capture_angle = :angle LIMIT 1")
    suspend fun getFaceDataByAngle(angle: String): FaceDataEntity?
    
    @Query("DELETE FROM face_data")
    suspend fun deleteAllFaceData()
    
    @Query("SELECT COUNT(*) FROM face_data")
    suspend fun getFaceDataCount(): Int
}
```

**TimerConfigDao.kt**
```kotlin
@Dao
interface TimerConfigDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerConfig(config: TimerConfigEntity)
    
    @Update
    suspend fun updateTimerConfig(config: TimerConfigEntity)
    
    @Query("SELECT * FROM timer_config WHERE id = 1")
    fun getTimerConfig(): Flow<TimerConfigEntity?>
    
    @Query("SELECT * FROM timer_config WHERE id = 1")
    suspend fun getTimerConfigOnce(): TimerConfigEntity?
    
    @Query("UPDATE timer_config SET elapsed_time_millis = :elapsed WHERE id = 1")
    suspend fun updateElapsedTime(elapsed: Long)
    
    @Query("UPDATE timer_config SET is_paused = :isPaused WHERE id = 1")
    suspend fun updatePausedState(isPaused: Boolean)
    
    @Query("UPDATE timer_config SET elapsed_time_millis = 0, last_reset_time = :resetTime WHERE id = 1")
    suspend fun resetTimer(resetTime: Long = System.currentTimeMillis())
}
```

#### **Repositories**

**FaceRecognitionRepository.kt**
```kotlin
Purpose: Manage face recognition operations
class FaceRecognitionRepository @Inject constructor(
    private val faceDataDao: FaceDataDao,
    private val faceDetectionManager: FaceDetectionManager,
    private val faceEmbeddingGenerator: FaceEmbeddingGenerator,
    private val faceComparator: FaceComparator
) {
    // Register face embeddings
    suspend fun registerFace(imageBitmaps: List<Bitmap>): Result<Unit> {
        return try {
            val faceDataList = imageBitmaps.mapIndexed { index, bitmap ->
                val embedding = faceEmbeddingGenerator.generateEmbedding(bitmap)
                val angle = getAngleForIndex(index)
                
                FaceDataEntity(
                    embeddingVector = embedding,
                    captureAngle = angle,
                    confidenceScore = 0.95f
                )
            }
            
            faceDataDao.insertAllFaceData(faceDataList)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Verify face against stored data
    suspend fun verifyFace(bitmap: Bitmap): FaceScanResult {
        val currentEmbedding = faceEmbeddingGenerator.generateEmbedding(bitmap)
        val storedFaceData = faceDataDao.getAllFaceData().first()
        
        if (storedFaceData.isEmpty()) {
            return FaceScanResult.NoDataStored
        }
        
        val similarities = storedFaceData.map { faceData ->
            faceComparator.calculateSimilarity(
                currentEmbedding, 
                faceData.embeddingVector
            )
        }
        
        val maxSimilarity = similarities.maxOrNull() ?: 0f
        
        return if (maxSimilarity >= SIMILARITY_THRESHOLD) {
            FaceScanResult.Verified(confidenceScore = maxSimilarity)
        } else {
            FaceScanResult.NotVerified(confidenceScore = maxSimilarity)
        }
    }
    
    companion object {
        private const val SIMILARITY_THRESHOLD = 0.75f
    }
}

sealed class FaceScanResult {
    data class Verified(val confidenceScore: Float) : FaceScanResult()
    data class NotVerified(val confidenceScore: Float) : FaceScanResult()
    object NoDataStored : FaceScanResult()
    object FaceNotDetected : FaceScanResult()
}
```

**TimerRepository.kt**
```kotlin
Purpose: Manage timer state and operations
class TimerRepository @Inject constructor(
    private val timerConfigDao: TimerConfigDao,
    private val usageSessionDao: UsageSessionDao,
    private val preferencesManager: PreferencesManager
) {
    // Get timer state as Flow
    fun getTimerState(): Flow<TimerState> = timerConfigDao.getTimerConfig()
        .map { config ->
            config?.let {
                val remaining = it.dailyLimitMillis - it.elapsedTimeMillis
                TimerState(
                    totalTimeMillis = it.dailyLimitMillis,
                    elapsedTimeMillis = it.elapsedTimeMillis,
                    remainingTimeMillis = remaining.coerceAtLeast(0),
                    isPaused = it.isPaused,
                    isExpired = remaining <= 0
                )
            } ?: TimerState.NotConfigured
        }
    
    // Start timer
    suspend fun startTimer() {
        val config = timerConfigDao.getTimerConfigOnce()
        config?.let {
            val updatedConfig = it.copy(
                timerStartTime = System.currentTimeMillis(),
                isPaused = false
            )
            timerConfigDao.updateTimerConfig(updatedConfig)
            
            // Create new session
            val session = UsageSessionEntity(
                sessionStart = System.currentTimeMillis(),
                date = getCurrentDateString()
            )
            usageSessionDao.insertSession(session)
        }
    }
    
    // Update elapsed time
    suspend fun updateElapsedTime(additionalMillis: Long) {
        val config = timerConfigDao.getTimerConfigOnce()
        config?.let {
            val newElapsed = it.elapsedTimeMillis + additionalMillis
            timerConfigDao.updateElapsedTime(newElapsed)
        }
    }
    
    // Pause timer
    suspend fun pauseTimer() {
        timerConfigDao.updatePausedState(true)
    }
    
    // Resume timer
    suspend fun resumeTimer() {
        timerConfigDao.updatePausedState(false)
    }
    
    // Reset timer (midnight or manual)
    suspend fun resetTimer() {
        timerConfigDao.resetTimer()
        
        // End current session
        usageSessionDao.endCurrentSession(System.currentTimeMillis())
    }
    
    // Check if timer expired
    suspend fun isTimerExpired(): Boolean {
        val config = timerConfigDao.getTimerConfigOnce()
        return config?.let {
            it.elapsedTimeMillis >= it.dailyLimitMillis
        } ?: false
    }
}

data class TimerState(
    val totalTimeMillis: Long,
    val elapsedTimeMillis: Long,
    val remainingTimeMillis: Long,
    val isPaused: Boolean,
    val isExpired: Boolean
) {
    companion object {
        val NotConfigured = TimerState(0, 0, 0, false, false)
    }
}
```

**AppBlockingRepository.kt**
```kotlin
Purpose: Manage app blocking logic
class AppBlockingRepository @Inject constructor(
    private val blockedAppDao: BlockedAppDao,
    private val packageManager: PackageManager,
    private val timerRepository: TimerRepository
) {
    // Get all installed apps
    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { !isSystemApp(it) }
            .map { appInfo ->
                AppInfo(
                    packageName = appInfo.packageName,
                    appName = packageManager.getApplicationLabel(appInfo).toString(),
                    icon = packageManager.getApplicationIcon(appInfo)
                )
            }
            .sortedBy { it.appName }
    }
    
    // Save selected apps
    suspend fun saveBlockedApps(apps: List<AppInfo>) {
        val entities = apps.map { app ->
            BlockedAppEntity(
                packageName = app.packageName,
                appName = app.appName,
                iconBytes = app.icon.toBitmap().toByteArray(),
                isBlocked = false
            )
        }
        blockedAppDao.insertApps(entities)
    }
    
    // Check if app should be blocked
    suspend fun shouldBlockApp(packageName: String): Boolean {
        val isTimerExpired = timerRepository.isTimerExpired()
        val isAppInBlockList = blockedAppDao.isAppBlocked(packageName)
        
        return isTimerExpired && isAppInBlockList
    }
    
    // Get all blocked apps
    fun getBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getAllBlockedApps().map { entities ->
            entities.map { entity ->
                BlockedApp(
                    packageName = entity.packageName,
                    appName = entity.appName,
                    icon = entity.iconBytes.toBitmap()
                )
            }
        }
    }
    
    // Activate blocking
    suspend fun activateBlocking() {
        blockedAppDao.updateAllAppsBlockedState(true)
    }
    
    // Deactivate blocking
    suspend fun deactivateBlocking() {
        blockedAppDao.updateAllAppsBlockedState(false)
    }
    
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
    }
}
```

---

### 5.4 Service Layer

#### **TimerForegroundService.kt**
```kotlin
Purpose: Run timer in background with notification
class TimerForegroundService : Service() {
    
    @Inject lateinit var timerRepository: TimerRepository
    @Inject lateinit var notificationHelper: NotificationHelper
    
    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    override fun onCreate() {
        super.onCreate()
        AndroidInjection.inject(this)
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> startTimer()
            ACTION_PAUSE_TIMER -> pauseTimer()
            ACTION_RESUME_TIMER -> resumeTimer()
            ACTION_STOP_TIMER -> stopTimer()
        }
        
        return START_STICKY
    }
    
    private fun startTimer() {
        val notification = notificationHelper.createTimerNotification(
            remainingTime = "Calculating..."
        )
        startForeground(NOTIFICATION_ID, notification)
        
        // Start timer tick
        timerJob = scope.launch {
            var lastTickTime = System.currentTimeMillis()
            
            while (isActive) {
                delay(1000) // Tick every second
                
                val currentTime = System.currentTimeMillis()
                val elapsed = currentTime - lastTickTime
                lastTickTime = currentTime
                
                // Update elapsed time in database
                timerRepository.updateElapsedTime(elapsed)
                
                // Get current timer state
                val timerState = timerRepository.getTimerState().first()
                
                // Update notification
                updateNotification(timerState)
                
                // Check if timer expired
                if (timerState.isExpired) {
                    handleTimerExpired()
                }
            }
        }
    }
    
    private fun updateNotification(timerState: TimerState) {
        val remainingFormatted = formatTime(timerState.remainingTimeMillis)
        val notification = notificationHelper.createTimerNotification(
            remainingTime = remainingFormatted,
            isPaused = timerState.isPaused,
            isExpired = timerState.isExpired
        )
        
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }
    
    private suspend fun handleTimerExpired() {
        // Activate app blocking
        val appBlockingRepository: AppBlockingRepository = ... // inject
        appBlockingRepository.activateBlocking()
        
        // Send broadcast
        sendBroadcast(Intent(ACTION_TIMER_EXPIRED))
        
        // Show overtime notification
        notificationHelper.showOvertimeNotification()
    }
    
    private fun pauseTimer() {
        scope.launch {
            timerRepository.pauseTimer()
        }
    }
    
    private fun resumeTimer() {
        scope.launch {
            timerRepository.resumeTimer()
        }
    }
    
    private fun stopTimer() {
        timerJob?.cancel()
        stopForeground(true)
        stopSelf()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    companion object {
        const val ACTION_START_TIMER = "com.dopara.START_TIMER"
        const val ACTION_PAUSE_TIMER = "com.dopara.PAUSE_TIMER"
        const val ACTION_RESUME_TIMER = "com.dopara.RESUME_TIMER"
        const val ACTION_STOP_TIMER = "com.dopara.STOP_TIMER"
        const val ACTION_TIMER_EXPIRED = "com.dopara.TIMER_EXPIRED"
        const val NOTIFICATION_ID = 1001
    }
}
```

#### **DoparaAccessibilityService.kt**
```kotlin
Purpose: Detect app launches and block if necessary
class DoparaAccessibilityService : AccessibilityService() {
    
    @Inject lateinit var appBlockingRepository: AppBlockingRepository
    
    private var currentPackage: String? = null
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
        }
        serviceInfo = info
        
        AppLogger.d("AccessibilityService connected")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            // Ignore if same package
            if (packageName == currentPackage) return
            
            currentPackage = packageName
            
            // Check if app should be blocked
            CoroutineScope(Dispatchers.IO).launch {
                val shouldBlock = appBlockingRepository.shouldBlockApp(packageName)
                
                if (shouldBlock) {
                    withContext(Dispatchers.Main) {
                        blockApp(packageName)
                    }
                }
            }
        }
    }
    
    private fun blockApp(packageName: String) {
        AppLogger.d("Blocking app: $packageName")
        
        // Launch overlay activity
        val intent = Intent(this, OvertimeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(EXTRA_BLOCKED_PACKAGE, packageName)
        }
        startActivity(intent)
        
        // Return to home screen
        performGlobalAction(GLOBAL_ACTION_HOME)
    }
    
    override fun onInterrupt() {
        AppLogger.d("AccessibilityService interrupted")
    }
    
    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "blocked_package"
        
        fun isEnabled(context: Context): Boolean {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
            return enabledServices?.contains(context.packageName) == true
        }
    }
}
```

#### **FaceScanService.kt**
```kotlin
Purpose: Handle face scanning operations
class FaceScanService @Inject constructor(
    private val context: Context,
    private val faceRecognitionRepository: FaceRecognitionRepository,
    private val cameraHelper: CameraHelper
) {
    
    suspend fun scanFace(): FaceScanResult = withContext(Dispatchers.Default) {
        try {
            // Capture image from front camera
            val bitmap = cameraHelper.captureFrontCameraImage()
            
            if (bitmap == null) {
                return@withContext FaceScanResult.FaceNotDetected
            }
            
            // Verify face
            val result = faceRecognitionRepository.verifyFace(bitmap)
            
            AppLogger.d("Face scan result: $result")
            result
            
        } catch (e: Exception) {
            AppLogger.e("Face scan error", e)
            FaceScanResult.FaceNotDetected
        }
    }
    
    suspend fun scanFaceInBackground(): FaceScanResult {
        // Use background camera capture (no preview)
        return withContext(Dispatchers.Default) {
            val bitmap = cameraHelper.captureBackgroundImage()
            bitmap?.let { 
                faceRecognitionRepository.verifyFace(it) 
            } ?: FaceScanResult.FaceNotDetected
        }
    }
}
```

---

### 5.5 Worker Layer (Background Tasks)

#### **PeriodicFaceScanWorker.kt**
```kotlin
Purpose: Scan face every 30 seconds in background
class PeriodicFaceScanWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        AppLogger.d("PeriodicFaceScanWorker started")
        
        // Check if timer is running
        val timerRepository: TimerRepository = ... // inject
        val timerState = timerRepository.getTimerState().first()
        
        if (timerState.isPaused || timerState.isExpired) {
            AppLogger.d("Timer not active, skipping face scan")
            return Result.success()
        }
        
        // Perform face scan
        val faceScanService: FaceScanService = ... // inject
        val scanResult = faceScanService.scanFaceInBackground()
        
        when (scanResult) {
            is FaceScanResult.Verified -> {
                AppLogger.d("Face verified, continuing timer")
                // Log successful scan
                logFaceScan(true, scanResult.confidenceScore)
            }
            
            is FaceScanResult.NotVerified -> {
                AppLogger.w("Face not verified, pausing timer")
                timerRepository.pauseTimer()
                logFaceScan(false, scanResult.confidenceScore)
                
                // Show notification
                showFaceNotDetectedNotification()
            }
            
            FaceScanResult.FaceNotDetected -> {
                AppLogger.w("No face detected, pausing timer")
                timerRepository.pauseTimer()
                showFaceNotDetectedNotification()
            }
            
            else -> {
                AppLogger.e("Face scan error")
            }
        }
        
        return Result.success()
    }
    
    private fun showFaceNotDetectedNotification() {
        val notificationHelper: NotificationHelper = ... // inject
        notificationHelper.showFaceNotDetectedNotification()
    }
    
    private suspend fun logFaceScan(verified: Boolean, confidence: Float) {
        val faceScanLogDao: FaceScanLogDao = ... // inject
        val sessionDao: UsageSessionDao = ... // inject
        
        val currentSession = sessionDao.getCurrentSession()
        currentSession?.let {
            val log = FaceScanLogEntity(
                scanTime = System.currentTimeMillis(),
                isVerified = verified,
                confidenceScore = confidence,
                scanType = "PERIODIC",
                sessionId = it.id
            )
            faceScanLogDao.insertLog(log)
        }
    }
    
    companion object {
        const val WORK_NAME = "periodic_face_scan"
        
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<PeriodicFaceScanWorker>(
                30, TimeUnit.SECONDS // Every 30 seconds
            ).setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false)
                    .build()
            ).build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
        
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
```

#### **MidnightResetWorker.kt**
```kotlin
Purpose: Reset timer at midnight
class MidnightResetWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        AppLogger.d("MidnightResetWorker: Resetting timer")
        
        val timerRepository: TimerRepository = ... // inject
        val appBlockingRepository: AppBlockingRepository = ... // inject
        
        // Reset timer
        timerRepository.resetTimer()
        
        // Deactivate app blocking
        appBlockingRepository.deactivateBlocking()
        
        // Show notification
        val notificationHelper: NotificationHelper = ... // inject
        notificationHelper.showTimerResetNotification()
        
        // Schedule next midnight reset
        scheduleNextReset(applicationContext)
        
        return Result.success()
    }
    
    companion object {
        const val WORK_NAME = "midnight_reset"
        
        fun scheduleNextReset(context: Context) {
            val currentTime = Calendar.getInstance()
            val midnight = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1) // Next midnight
            }
            
            val delay = midnight.timeInMillis - currentTime.timeInMillis
            
            val workRequest = OneTimeWorkRequestBuilder<MidnightResetWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
}
```

---

### 5.6 Receiver Layer

#### **BootCompletedReceiver.kt**
```kotlin
Purpose: Start services on device boot
class BootCompletedReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AppLogger.d("Device booted, starting services")
            
            // Check if setup completed
            val preferencesManager = PreferencesManager(context)
            if (!preferencesManager.isSetupCompleted()) {
                return
            }
            
            // Start timer service
            val serviceIntent = Intent(context, TimerForegroundService::class.java).apply {
                action = TimerForegroundService.ACTION_START_TIMER
            }
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            
            // Schedule periodic face scan
            PeriodicFaceScanWorker.schedule(context)
            
            // Schedule midnight reset
            MidnightResetWorker.scheduleNextReset(context)
        }
    }
}
```

#### **ScreenStateReceiver.kt**
```kotlin
Purpose: Detect screen on/off events
class ScreenStateReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
                AppLogger.d("Screen turned on")
                handleScreenOn(context)
            }
            
            Intent.ACTION_SCREEN_OFF -> {
                AppLogger.d("Screen turned off")
                handleScreenOff(context)
            }
        }
    }
    
    private fun handleScreenOn(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            // Perform face scan
            val faceScanService: FaceScanService = ... // inject
            val result = faceScanService.scanFace()
            
            when (result) {
                is FaceScanResult.Verified -> {
                    // Start/resume timer
                    val timerRepository: TimerRepository = ... // inject
                    timerRepository.resumeTimer()
                }
                
                else -> {
                    AppLogger.w("Face verification failed on screen on")
                }
            }
        }
    }
    
    private fun handleScreenOff(context: Context) {
        // Optional: Pause timer when screen off
        // This depends on product requirements
    }
    
    companion object {
        fun register(context: Context): ScreenStateReceiver {
            val receiver = ScreenStateReceiver()
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
            context.registerReceiver(receiver, filter)
            return receiver
        }
    }
}
```

---

### 5.7 ML Layer

#### **FaceDetectionManager.kt**
```kotlin
Purpose: ML Kit face detection wrapper
class FaceDetectionManager @Inject constructor(
    private val context: Context
) {
    private val detector: FaceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.15f)
            .enableTracking()
            .build()
        
        FaceDetection.getClient(options)
    }
    
    suspend fun detectFace(bitmap: Bitmap): Face? = suspendCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)
        
        detector.process(image)
            .addOnSuccessListener { faces ->
                continuation.resume(faces.firstOrNull())
            }
            .addOnFailureListener { e ->
                AppLogger.e("Face detection failed", e)
                continuation.resume(null)
            }
    }
    
    fun detectLiveness(face: Face): Boolean {
        // Check eye open probability
        val leftEyeOpen = face.leftEyeOpenProbability ?: 0f
        val rightEyeOpen = face.rightEyeOpenProbability ?: 0f
        
        // Check smile probability
        val smilingProbability = face.smilingProbability ?: 0f
        
        // Simple liveness check
        return leftEyeOpen > 0.1f && rightEyeOpen > 0.1f
    }
}
```

#### **FaceEmbeddingGenerator.kt**
```kotlin
Purpose: Generate face embeddings for comparison
class FaceEmbeddingGenerator @Inject constructor(
    private val faceDetectionManager: FaceDetectionManager
) {
    
    suspend fun generateEmbedding(bitmap: Bitmap): FloatArray {
        val face = faceDetectionManager.detectFace(bitmap)
            ?: throw FaceNotFoundException()
        
        // Extract facial landmarks
        val landmarks = extractLandmarks(face)
        
        // Normalize to 128-dimensional vector
        return normalizeToEmbedding(landmarks)
    }
    
    private fun extractLandmarks(face: Face): Map<Int, PointF> {
        val landmarks = mutableMapOf<Int, PointF>()
        
        // Get all facial landmarks
        face.getLandmark(FaceLandmark.LEFT_EYE)?.position?.let { 
            landmarks[FaceLandmark.LEFT_EYE] = it 
        }
        face.getLandmark(FaceLandmark.RIGHT_EYE)?.position?.let { 
            landmarks[FaceLandmark.RIGHT_EYE] = it 
        }
        face.getLandmark(FaceLandmark.NOSE_BASE)?.position?.let { 
            landmarks[FaceLandmark.NOSE_BASE] = it 
        }
        face.getLandmark(FaceLandmark.LEFT_MOUTH)?.position?.let { 
            landmarks[FaceLandmark.LEFT_MOUTH] = it 
        }
        face.getLandmark(FaceLandmark.RIGHT_MOUTH)?.position?.let { 
            landmarks[FaceLandmark.RIGHT_MOUTH] = it 
        }
        
        return landmarks
    }
    
    private fun normalizeToEmbedding(landmarks: Map<Int, PointF>): FloatArray {
        // Create 128-dimensional embedding
        val embedding = FloatArray(128) { 0f }
        
        // Calculate distances and angles between landmarks
        // This is a simplified version - in production, use a trained model
        
        var index = 0
        landmarks.forEach { (type, point) ->
            if (index < 126) {
                embedding[index++] = point.x / 1000f // Normalize
                embedding[index++] = point.y / 1000f
            }
        }
        
        // Normalize the vector
        val magnitude = sqrt(embedding.sumOf { (it * it).toDouble() }.toFloat())
        return embedding.map { it / magnitude }.toFloatArray()
    }
}
```

#### **FaceComparator.kt**
```kotlin
Purpose: Compare face embeddings
class FaceComparator @Inject constructor() {
    
    fun calculateSimilarity(embedding1: FloatArray, embedding2: FloatArray): Float {
        require(embedding1.size == embedding2.size) {
            "Embeddings must have same dimensions"
        }
        
        // Cosine similarity
        val dotProduct = embedding1.zip(embedding2) { a, b -> a * b }.sum()
        val magnitude1 = sqrt(embedding1.sumOf { (it * it).toDouble() }.toFloat())
        val magnitude2 = sqrt(embedding2.sumOf { (it * it).toDouble() }.toFloat())
        
        return dotProduct / (magnitude1 * magnitude2)
    }
    
    fun isMatch(similarity: Float, threshold: Float = 0.75f): Boolean {
        return similarity >= threshold
    }
}
```

---

### 5.8 Utility Classes

#### **CameraHelper.kt**
```kotlin
Purpose: Camera operations helper
class CameraHelper @Inject constructor(
    private val context: Context
) {
    private var cameraManager: CameraManager = 
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    
    suspend fun captureFrontCameraImage(): Bitmap? = suspendCoroutine { continuation ->
        try {
            val frontCameraId = getFrontCameraId() ?: run {
                continuation.resume(null)
                return@suspendCoroutine
            }
            
            // Open camera
            cameraManager.openCamera(frontCameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    // Create capture request
                    val imageReader = ImageReader.newInstance(
                        640, 480, 
                        ImageFormat.JPEG, 
                        1
                    )
                    
                    imageReader.setOnImageAvailableListener({ reader ->
                        val image = reader.acquireLatestImage()
                        val bitmap = image?.toBitmap()
                        image?.close()
                        camera.close()
                        continuation.resume(bitmap)
                    }, null)
                    
                    val captureRequest = camera.createCaptureRequest(
                        CameraDevice.TEMPLATE_STILL_CAPTURE
                    ).apply {
                        addTarget(imageReader.surface)
                    }
                    
                    camera.createCaptureSession(
                        listOf(imageReader.surface),
                        object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(session: CameraCaptureSession) {
                                session.capture(captureRequest.build(), null, null)
                            }
                            override fun onConfigureFailed(session: CameraCaptureSession) {
                                continuation.resume(null)
                            }
                        },
                        null
                    )
                }
                
                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    continuation.resume(null)
                }
                
                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    continuation.resume(null)
                }
            }, null)
            
        } catch (e: Exception) {
            AppLogger.e("Camera capture error", e)
            continuation.resume(null)
        }
    }
    
    private fun getFrontCameraId(): String? {
        return cameraManager.cameraIdList.firstOrNull { cameraId ->
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
            facing == CameraCharacteristics.LENS_FACING_FRONT
        }
    }
    
    suspend fun captureBackgroundImage(): Bitmap? {
        // Similar to captureFrontCameraImage but optimized for background
        // Use lower resolution for battery efficiency
        return captureFrontCameraImage()
    }
}

private fun Image.toBitmap(): Bitmap {
    val buffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}
```

#### **NotificationHelper.kt**
```kotlin
Purpose: Manage all notifications
class NotificationHelper @Inject constructor(
    private val context: Context
) {
    private val notificationManager = 
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Timer channel
            val timerChannel = NotificationChannel(
                CHANNEL_TIMER,
                "Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays remaining time"
                setShowBadge(false)
            }
            
            // Alerts channel
            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important alerts"
                enableVibration(true)
            }
            
            notificationManager.createNotificationChannels(
                listOf(timerChannel, alertsChannel)
            )
        }
    }
    
    fun createTimerNotification(
        remainingTime: String,
        isPaused: Boolean = false,
        isExpired: Boolean = false
    ): Notification {
        val title = when {
            isExpired -> "Time's Up!"
            isPaused -> "Timer Paused"
            else -> "Dopara Active"
        }
        
        val text = when {
            isExpired -> "Daily limit reached"
            isPaused -> "Face not detected"
            else -> "Time remaining: $remainingTime"
        }
        
        // Create pending intents for actions
        val pauseIntent = PendingIntent.getService(
            context,
            0,
            Intent(context, TimerForegroundService::class.java).apply {
                action = TimerForegroundService.ACTION_PAUSE_TIMER
            },
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val resumeIntent = PendingIntent.getService(
            context,
            1,
            Intent(context, TimerForegroundService::class.java).apply {
                action = TimerForegroundService.ACTION_RESUME_TIMER
            },
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(context, CHANNEL_TIMER)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_timer)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                R.drawable.ic_pause, 
                "Pause", 
                if (isPaused) resumeIntent else pauseIntent
            )
            .build()
    }
    
    fun showFaceNotDetectedNotification() {
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setContentTitle("Face Not Detected")
            .setContentText("Timer paused. Look at your phone to resume.")
            .setSmallIcon(R.drawable.ic_face_scan)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_FACE_ALERT, notification)
    }
    
    fun showOvertimeNotification() {
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setContentTitle("Daily Limit Reached")
            .setContentText("Selected apps are now blocked")
            .setSmallIcon(R.drawable.ic_block)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_OVERTIME, notification)
    }
    
    companion object {
        const val CHANNEL_TIMER = "timer_channel"
        const val CHANNEL_ALERTS = "alerts_channel"
        const val NOTIFICATION_ID_FACE_ALERT = 2001
        const val NOTIFICATION_ID_OVERTIME = 2002
    }
}
```

---

### 5.9 AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    package="com.dopara">

    <!-- Permissions -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
    <uses-permission android:name="android.permission.PACKAGE_USAGE_STATS"
        tools:ignore="ProtectedPermissions" />
    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES"
        tools:ignore="QueryAllPackagesPermission" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_CAMERA" />

    <uses-feature android:name="android.hardware.camera" />
    <uses-feature android:name="android.hardware.camera.front" />

    <application
        android:name=".DoparaApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Dopara"
        tools:targetApi="31">

        <!-- Activities -->
        <activity
            android:name=".ui.splash.SplashActivity"
            android:exported="true"
            android:theme="@style/Theme.Dopara.Splash">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".ui.onboarding.OnboardingActivity"
            android:screenOrientation="portrait" />

        <activity
            android:name=".ui.permissions.PermissionsActivity"
            android:screenOrientation="portrait" />

        <activity
            android:name=".ui.facesetup.FaceRegistrationActivity"
            android:screenOrientation="portrait" />

        <activity
            android:name=".ui.appselection.AppSelectionActivity"
            android:screenOrientation="portrait" />

        <activity
            android:name=".ui.timersetup.TimerSetupActivity"
            android:screenOrientation="portrait" />

        <activity
            android:name=".ui.home.MainActivity"
            android:screenOrientation="portrait"
            android:launchMode="singleTask" />

        <activity
            android:name=".ui.overtime.OvertimeActivity"
            android:excludeFromRecents="true"
            android:launchMode="singleInstance"
            android:taskAffinity=""
            android:theme="@style/Theme.Dopara.Transparent" />

        <!-- Services -->
        <service
            android:name=".service.timer.TimerForegroundService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="camera" />

        <service
            android:name=".service.accessibility.DoparaAccessibilityService"
            android:enabled="true"
            android:exported="true"
            android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
            <intent-filter>
                <action android:name="android.accessibilityservice.AccessibilityService" />
            </intent-filter>
            <meta-data
                android:name="android.accessibilityservice"
                android:resource="@xml/accessibility_service_config" />
        </service>

        <!-- Receivers -->
        <receiver
            android:name=".receiver.BootCompletedReceiver"
            android:enabled="true"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
            </intent-filter>
        </receiver>

        <receiver
            android:name=".receiver.ScreenStateReceiver"
            android:enabled="true"
            android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.SCREEN_ON" />
                <action android:name="android.intent.action.SCREEN_OFF" />
            </intent-filter>
        </receiver>

        <receiver
            android:name=".receiver.MidnightResetReceiver"
            android:enabled="true"
            android:exported="false" />

        <!-- WorkManager initialization -->
        <provider
            android:name="androidx.startup.InitializationProvider"
            android:authorities="${applicationId}.androidx-startup"
            android:exported="false"
            tools:node="merge">
            <meta-data
                android:name="androidx.work.WorkManagerInitializer"
                android:value="androidx.startup" />
        </provider>

    </application>

</manifest>
```

---

### 5.10 Build Configuration

#### **build.gradle.kts (Project level)**
```kotlin
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    id("com.google.dagger.hilt.android") version "2.48" apply false
    id("com.google.gms.google-services") version "4.4.0" apply false
}
```

#### **build.gradle.kts (App level)**
```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("dagger.hilt.android.plugin")
}

android {
    namespace = "com.dopara"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.dopara"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        kapt {
            arguments {
                arg("room.schemaLocation", "$projectDir/schemas")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
    }
}

dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Lifecycle & ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // Navigation
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Hilt Dependency Injection
    implementation("com.google.dagger:hilt-android:2.48")
    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("androidx.hilt:hilt-work:1.1.0")
    kapt("androidx.hilt:hilt-compiler:1.1.0")

    // ML Kit Face Detection
    implementation("com.google.mlkit:face-detection:16.1.5")
    implementation("com.google.android.gms:play-services-mlkit-face-detection:17.1.0")

    // CameraX
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // Encrypted SharedPreferences
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Biometric
    implementation("androidx.biometric:biometric:1.1.0")

    // Gson
    implementation("com.google.code.gson:gson:2.10.1")

    // Timber (Logging)
    implementation("com.jakewharton.timber:timber:5.0.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.8.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.work:work-testing:2.9.0")
}
```

---

## 6. Key Implementation Details

### 6.1 Face Recognition Flow

1. **Registration Phase:**
   ```
   User captures 5 angles → ML Kit detects faces → Extract landmarks → 
   Generate 128D embeddings → Store in Room DB (encrypted)
   ```

2. **Verification Phase (Every 30 seconds):**
   ```
   Background camera capture → Detect face → Extract landmarks →
   Generate embedding → Compare with stored embeddings (cosine similarity) →
   If similarity > 0.75 → Verified → Continue timer
   If similarity < 0.75 → Not verified → Pause timer
   ```

### 6.2 Timer Management Flow

```
App Start → Face Scan → Start TimerForegroundService →
Every second: Update elapsed time in DB → Update notification →
Every 30 seconds: PeriodicFaceScanWorker runs →
If verified: Continue → If not: Pause timer →
When expired: Activate blocking → Show overtime notification
```

### 6.3 App Blocking Flow

```
User opens blocked app → AccessibilityService detects TYPE_WINDOW_STATE_CHANGED →
Get package name → Check if in blocked list & timer expired →
If true: Launch OvertimeActivity (full screen overlay) →
Perform GLOBAL_ACTION_HOME (return to home) →
Block app from loading
```

---

## 7. Security Considerations

### 7.1 Face Data Protection
- Face embeddings stored encrypted in Room DB
- Use Android Keystore for encryption keys
- Never store actual face images
- Embeddings never leave device

### 7.2 Bypass Prevention
- Liveness detection (eye blink, head movement)
- Accessibility Service cannot be disabled while timer active
- Foreground service with notification cannot be swiped away
- Boot receiver restarts services

### 7.3 Data Privacy
- No network calls
- No analytics tracking
- All processing on-device
- Open source friendly

---

## 8. Performance Optimization

### 8.1 Battery Optimization
- Use low-resolution images for background face scans (320x240)
- WorkManager respects Doze mode
- Efficient ML Kit configuration
- Minimal background processing

### 8.2 Memory Management
- Bitmap recycling after face detection
- Database query optimization with indices
- Flow-based reactive architecture
- Proper lifecycle awareness

### 8.3 Camera Optimization
- Quick capture (< 500ms)
- No preview for background scans
- Immediate camera release after capture

---

## 9. Testing Strategy

### 9.1 Unit Tests
```kotlin
// Example test
class TimerRepositoryTest {
    @Test
    fun `test timer expiration`() = runTest {
        val repo = TimerRepository(...)
        repo.updateElapsedTime(3600000) // 1 hour
        assertTrue(repo.isTimerExpired())
    }
}
```

### 9.2 Instrumented Tests
- Accessibility Service integration
- Database migrations
- WorkManager execution
- Camera capture

---

## 10. Deployment Checklist

- [ ] All permissions properly documented
- [ ] Accessibility Service config tested
- [ ] ProGuard rules for ML Kit
- [ ] Play Store privacy policy
- [ ] Battery optimization exemption request
- [ ] Edge case handling (no face, multiple faces)
- [ ] Crash reporting setup
- [ ] Analytics (optional, privacy-focused)

---

## 11. Future Enhancements

1. **Phase 2:**
   - Multiple user profiles
   - Family sharing
   - Usage reports & analytics
   - App-specific time limits

2. **Phase 3:**
   - Scheduled breaks
   - Focus mode
   - Reward system
   - Cloud backup (optional)

---

**Document Version:** 1.0  
**Platform:** Android Native (Kotlin)  
**Build Tool:** Gradle (Kotlin DSL)  
**Architecture:** MVVM + Clean Architecture  
**Minimum SDK:** 23 (Android 6.0)  
**Target SDK:** 34 (Android 14)