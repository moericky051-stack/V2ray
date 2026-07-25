# V2Ray VPN Pro - Production-Ready VPN Application

[![Android CI / CD Workflow](https://github.com/aistudio/v2ray-vpn-pro/actions/workflows/android.yml/badge.svg)](https://github.com/aistudio/v2ray-vpn-pro/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-M3-brightgreen.svg)](https://developer.android.com/jetpack/compose)

A feature-rich, high-performance V2Ray / Xray VPN application for Android built with Clean Architecture, Jetpack Compose Material 3, Room local persistence, and anti-censorship stealth routing.

---

## 🌟 Key Features

1. **Splash Screen & Onboarding**: Smooth animated entrance and guided multi-slide feature introduction.
2. **Authentication**: Email/Password login, Google Sign-In structure, and instant Guest Mode access.
3. **Home Dashboard**:
   - One-tap glowing connect button with dynamic pulse animations.
   - Real-time connection timer (`HH:MM:SS`).
   - Live Download & Upload speed meters with data counters.
   - Ping latency color badge (<100ms green, <200ms yellow, >200ms red).
   - Real-time animated canvas traffic graph.
   - Active server selector card.
4. **Server List & Filtering**:
   - Nodes in **Japan 🇯🇵**, **Singapore 🇸🇬**, **United States 🇺🇸**, **Thailand 🇹🇭**, **Germany 🇩🇪**, **United Kingdom 🇬🇧**.
   - Filter tabs & dynamic search bar.
   - One-click "Ping All Nodes" ping test execution.
   - Favorites star marking.
5. **Multi-Protocol Core**:
   - **VMess** (`vmess://`)
   - **VLESS** (`vless://` with Reality stealth support)
   - **Trojan** (`trojan://`)
   - **Shadowsocks** (`ss://`)
6. **Config & Subscription Import**:
   - Clipboard auto-parser.
   - QR Code camera scanner integration.
   - Remote subscription URL sync.
   - Raw JSON outbound config editor.
7. **System & Security Settings**:
   - Dark / Light Theme toggle.
   - Auto-Connect on system boot.
   - System-wide Kill Switch UI.
   - Split Tunneling (App Bypass) UI.
   - Multi-language selection (English, Japanese, Spanish, German, Bahasa Indonesia).
   - Custom notification controls.
8. **User Profile & VIP Tier**:
   - Traffic consumption tracker.
   - VIP 10Gbps dedicated server upgrade options.
9. **Zero-Logs Privacy Policy & Terms of Service**.

---

## 🏗️ Architecture

- **UI Layer**: Jetpack Compose, Material 3, StateFlow, ViewModel
- **Domain Layer**: Models (`V2RayServer`, `Subscription`), Parsers (`V2RayUriParser`, `V2RayConfigGenerator`)
- **Data Layer**: Room Database (`AppDatabase`, `V2RayDao`), `SharedPreferences` for settings, Repository Pattern
- **VPN Engine**: `android.net.VpnService` foreground service with persistent status notification

---

## 🛠️ Build Instructions

### Prerequisites
- JDK 17
- Android Studio Ladybug or newer
- Gradle 8.x or modern AGP

### Command Line
```bash
# Clone repository
git clone https://github.com/aistudio/v2ray-vpn-pro.git
cd v2ray-vpn-pro

# Build Debug APK
./gradlew assembleDebug

# Build Release APK
./gradlew assembleRelease
```

---

## ⚙️ GitHub Actions Workflow (`.github/workflows/android.yml`)

The project includes a production CI/CD workflow that:
- Automatically builds the Release APK on every push to `main` / `master`.
- Caches Gradle & Pub dependencies for fast build times.
- Uploads the compiled APK as a GitHub Actions Artifact.
- Automatically creates a GitHub Release and attaches the APK when a version tag (e.g. `v2.4.0`) is pushed.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
