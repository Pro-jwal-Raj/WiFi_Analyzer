# 📡 WiFi Analyzer

A modern Android WiFi Analyzer built with **Kotlin**, **Jetpack Compose**, and **Clean Architecture**. Features real-time network scanning, signal strength visualization, channel interference graphs, and connected network diagnostics.

## ✨ Features

- 📊 **Dashboard** — Connected network health score, signal meter (arc gauge), network details (IP, gateway, DNS, frequency, band, channel, link speed)
- 📶 **Scanner** — Live network list with sort (signal/name/channel/distance/security) and band filter (All/2.4/5/6 GHz)
- 📈 **Channel Graph** — Bell-curve RF interference visualization per channel with tap-to-select and color-coded APs
- ⚙️ **Settings** — Theme (Light/Dark/System), scan interval, data retention, device info
- 🔒 **Security detection** — WPA3, WPA2, WPA, WEP, Open
- 📡 **WiFi generation** — WiFi 4/5/6/6E/7 detection
- 📏 **Distance estimation** — Based on RSSI and frequency

---

## 🏗 Architecture

- **Multi-module Clean Architecture** with MVVM
- **Dependency Injection** via Hilt
- **Reactive UI** with Jetpack Compose + Material 3 (dynamic colors on Android 12+)
- **Local persistence** with Room + DataStore
- **Navigation** via Navigation Compose with bottom bar

---

## 🛠 Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin 1.9.22 |
| UI | Jetpack Compose (BOM 2024.02.00) |
| DI | Hilt 2.50 |
| Database | Room 2.6.1 |
| Preferences | DataStore 1.0.0 |
| Navigation | Navigation Compose 2.7.7 |
| Async | Coroutines 1.7.3 |
| Build | Gradle 8.4, AGP 8.2.2, KSP 1.9.22 |
| Min SDK | 24 (Android 7.0+) |
| Target SDK | 35 |

---

## 🚀 Build & Install

### Android Studio
1. Open project in Android Studio Hedgehog+
2. Let Gradle sync
3. Click **Run ▶** or `Shift+F10`

### Command line

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch
adb shell am start -n com.wifianalyzer/.MainActivity
```

---

## 📱 ADB Commands

```bash
adb uninstall com.wifianalyzer
adb logcat -s WiFiAnalyzer
adb shell am force-stop com.wifianalyzer
```

---

## 🔑 Permissions

| Permission | Purpose |
|-----------|---------|
| `ACCESS_FINE_LOCATION` | Required by Android for WiFi scanning |
| `ACCESS_COARSE_LOCATION` | Required by Android for WiFi scanning |
| `ACCESS_WIFI_STATE` | Read scan results & connection info |
| `CHANGE_WIFI_STATE` | Trigger WiFi scans |
| `ACCESS_NETWORK_STATE` | Network connectivity status |
| `NEARBY_WIFI_DEVICES` | Android 13+ WiFi scanning |

> **Note:** Location permission is an Android platform requirement for WiFi scanning — not used for tracking.

---

## 📁 Project Structure

```
WiFiAnalyzer/
├── app/                          # Application module (DI, Navigation, Theme)
│   └── src/main/java/.../
│       ├── WiFiAnalyzerApp.kt    # @HiltAndroidApp
│       ├── MainActivity.kt       # Single Activity + Compose NavHost
│       └── ui/theme/Theme.kt     # Material 3 dynamic theming
├── core/                         # Core domain module
│   └── src/main/java/.../
│       ├── model/                # AccessPoint, ConnectedNetwork, ChannelRating
│       ├── util/                 # ChannelUtil, SignalUtil, SecurityParser
│       ├── WifiScannerImpl.kt    # WiFi scanning implementation
│       └── di/CoreModule.kt      # Hilt bindings
├── core-database/                # Persistence module
│   └── src/main/java/.../
│       ├── AppDatabase.kt        # Room database
│       ├── Entities.kt           # SignalHistory, ScanSession
│       └── Daos.kt               # Data access objects
├── feature-dashboard/            # Dashboard feature
│   └── src/main/java/.../
│       ├── DashboardViewModel.kt
│       └── DashboardScreen.kt    # Health score, signal gauge, network details
├── feature-scanner/              # Scanner feature
│   └── src/main/java/.../
│       ├── ScannerViewModel.kt
│       └── ScannerScreen.kt      # Network list with filters & sorting
├── feature-channel-graph/        # Channel graph feature
│   └── src/main/java/.../
│       ├── ChannelGraphViewModel.kt
│       └── ChannelGraphScreen.kt # Canvas bell-curve RF visualization
├── feature-settings/             # Settings feature
│   └── src/main/java/.../
│       ├── SettingsViewModel.kt
│       └── SettingsScreen.kt     # Theme, scan interval, data retention
├── gradle/
│   └── libs.versions.toml       # Version catalog
├── build.gradle.kts             # Root build config
└── settings.gradle.kts          # Module includes
```

---

## 📄 License

MIT License — free to use, modify, and distribute.
