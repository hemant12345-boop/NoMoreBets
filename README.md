# 🚫🎰 NoMoreBets

> A private, partner-based accountability app for quitting gambling. Detects gambling apps locally, sends instant alerts to trusted partners, and provides SOS crisis tools — all with **zero cloud storage**. Your recovery journey stays on your device.

---

## 💡 About

**NoMoreBets** is a compassionate Android app built to help people overcome gambling addiction. It works by monitoring your device for gambling apps, immediately alerting your accountability partners when a gambling app is detected, and giving you instant access to crisis support tools when urges are strongest — all while keeping your data completely private on-device.

No accounts. No cloud logs. No judgment.

---

## ✨ Features

- 🔍 **Local Gambling Detection** — Scans your device for known gambling apps without any data leaving your phone
- 👥 **Accountability Partners** — Instantly alerts your trusted contacts when gambling activity is detected
- 🆘 **SOS Crisis Tools** — One-tap access to crisis resources, breathing exercises, and emergency contacts when urges strike
- 🔒 **Zero Cloud Storage** — Your recovery data never leaves your device; complete privacy by design
- 📲 **Push Notifications** — Firebase Cloud Messaging delivers partner alerts in real time
- 💉 **Dependency Injection** — Clean, maintainable architecture powered by Hilt

---

## 🛠️ Tech Stack

| Technology | Details |
|---|---|
| Language | Kotlin (99%) + JavaScript (Firebase Functions) |
| UI Framework | Jetpack Compose |
| Dependency Injection | Dagger Hilt 2.59.2 |
| Backend / Notifications | Firebase (Cloud Functions, FCM) |
| Build System | Gradle (Kotlin DSL) |
| Annotation Processing | KSP 2.0.21 |
| Platform | Android |

---

## 📁 Project Structure

```
NoMoreBets/
├── app/                    # Main Android application module
│   └── src/                # Kotlin source code (detection, UI, partner alerts, SOS)
├── functions/              # Firebase Cloud Functions (JavaScript) for partner notifications
├── gradle/                 # Gradle wrapper
├── build.gradle.kts        # Root build config (Hilt, Google Services, Compose)
├── firebase.json           # Firebase project configuration
├── .firebaserc             # Firebase project aliases
└── settings.gradle.kts     # Project settings & module includes
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK 17+
- Android SDK
- A [Firebase project](https://console.firebase.google.com/) with Cloud Messaging and Cloud Functions enabled
- Node.js (for deploying Firebase Functions)

### 1. Clone the repository

```bash
git clone https://github.com/hemant12345-boop/NoMoreBets.git
cd NoMoreBets
```

### 2. Connect Firebase

1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an Android app and download `google-services.json`
3. Place `google-services.json` in the `app/` directory

### 3. Deploy Firebase Functions (optional, for partner alerts)

```bash
cd functions
npm install
firebase deploy --only functions
```

### 4. Build & Run

Open the project in **Android Studio**, let Gradle sync, then click **Run ▶** to launch on your device or emulator.

---

## 🔐 Privacy

NoMoreBets is built with a **privacy-first** philosophy:

- All gambling app detection happens **locally on-device**
- No usage data, logs, or personal information is stored in the cloud
- Partner alerts are sent via FCM without exposing recovery history
- No third-party analytics or ad SDKs

---

## 🤝 Contributing

Contributions are welcome — especially around expanding the gambling app detection list, adding crisis resources, or improving accessibility.

1. Fork the repo
2. Create your branch: `git checkout -b feature/my-feature`
3. Commit your changes: `git commit -m 'Add my feature'`
4. Push to your branch: `git push origin feature/my-feature`
5. Open a Pull Request

---

## 📄 License

This project is open source. See the repository for license details.

---

## 👤 Author

**hemant12345-boop**
- GitHub: [@hemant12345-boop](https://github.com/hemant12345-boop)

---

*Recovery is possible. You don't have to do it alone. 💪*
