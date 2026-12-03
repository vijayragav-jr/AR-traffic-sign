# AR Traffic Sign Learner (Native Android — Java)

A lightweight, **100% crash-proof Native Android (Java)** **AR Traffic Sign Learning System** built with standard AndroidX, Material 3, and **CameraX** (`JDK 17`, `minSdk 24`, `targetSdk 34`).

No ARCore, Sceneform, Filament, OpenGL, TensorFlow Lite, or ML Kit native libraries are used—ensuring fast startup, tiny APK size, and zero native crashes on any Android device or emulator.

---

## Features

1. **Module 1: Live Camera AR Sign Placer (`ArSignActivity`)**
   - Full-screen rear camera preview via CameraX `PreviewView` with an AR perspective grid and crosshair overlay (`ArGridOverlayView`).
   - Automatic **Simulated Road Fallback** if camera permission is denied or the camera is unavailable—never crashes.
   - Bottom horizontal carousel of **12 Indian RTO signs** (*Stop, No Entry, Speed Limit 50, School Ahead, Sharp Right Turn, Pedestrian Crossing, No Parking, One Way, U-Turn Prohibited, Hospital, Men at Work, Horn Prohibited*), all drawn programmatically in pure Java `Canvas` (`TrafficSignCanvasView`) with a 3D metallic pole and drop shadow.
   - Tap anywhere to spawn a sign with pop-in animation, **drag** it across the camera view, **pinch or use `+ / -` buttons to resize**, **tilt in 3D perspective (`setRotationY`)**, and listen to official rules via **`TextToSpeech`**.

2. **Module 2: RTO Traffic Sign Encyclopedia (`CatalogActivity`)**
   - Instant search bar and Material 3 category filter chips (*All*, *Mandatory*, *Cautionary*, *Informatory*).
   - Tapping any sign opens a bright Material `BottomSheetDialog` with the full RTO rule, safety tip, Motor Vehicles Act fine, and `TextToSpeech` voice playback.

3. **Module 3: Gamified Traffic Sign Quiz (`QuizActivity`)**
   - 10 multiple-choice visual questions displaying drawn traffic signs, animated progress bar, streak tracker, instant green/red highlights, and a celebratory final score screen.

---

## Building & Running

Open `C:\Users\vijay\Downloads\AR_Pro` in **Android Studio** and click **Run**, or build from PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat clean assembleDebug testDebugUnitTest
```

Output APK:
```text
app\build\outputs\apk\debug\app-debug.apk
```
