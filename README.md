<p align="center">
  <img src="docs/banner.svg" alt="SpartanLink: an Android campus lost-and-found app" width="100%">
</p>

<p align="center">
  <i>A final project for <b>CS 3104 · Mobile Computing</b><br>Batangas State University, The National Engineering University</i>
</p>

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-17233C?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-C45B72?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-17233C?style=for-the-badge&logo=firebase&logoColor=white)
![Android Studio](https://img.shields.io/badge/Android_Studio-C45B72?style=for-the-badge&logo=androidstudio&logoColor=white)

![Platform](https://img.shields.io/badge/Platform-Android_7.0%2B-C45B72?style=flat-square&labelColor=17233C&logo=android&logoColor=white)
![Tested](https://img.shields.io/badge/Tested_on-Android_16-C45B72?style=flat-square&labelColor=17233C)
![Course](https://img.shields.io/badge/CS_3104-Mobile_Computing-C45B72?style=flat-square&labelColor=17233C)
![Group](https://img.shields.io/badge/Group-8-C45B72?style=flat-square&labelColor=17233C)

<br>

[About](#-about-spartanlink) &nbsp;·&nbsp; [Features](#-features) &nbsp;·&nbsp; [Screenshots](#-a-peek-at-the-app) &nbsp;·&nbsp; [How it works](#-how-it-works) &nbsp;·&nbsp; [Testing](#-testing) &nbsp;·&nbsp; [Run it](#-run-it-locally) &nbsp;·&nbsp; [Team](#the-team)

</div>

<img src="docs/divider.svg" width="100%" alt="">

# 🔎 About SpartanLink

> *Built by Red Spartans, for Red Spartans.* SpartanLink links the Spartan who found something with the Spartan who lost it.

Students at Batangas State University sometimes lose personal belongings, or find items left behind in classrooms, hallways, and laboratories. Getting them back is hard because there is no single, organized place to report lost items, post found ones, and talk to possible owners. Students end up relying on classroom announcements, social media posts, and group chats, which makes it difficult to locate specific items, track reports, and verify ownership.

**SpartanLink** is a centralized **Android lost-and-found app** for the BatStateU community. Users can create lost or found item reports, browse listings, submit claims, chat with the other party, and confirm the handover once the item is returned.

<table>
<tr>
<td width="68%">

### 🎯 What SpartanLink is built to do

- 🔐 **Register and log in** with email/password or Google
- 📝 **Report** lost or found items, with descriptions, categories, and photos
- 🔍 **Browse and search** listings, filtered by Lost, Found, or your own posts
- 🙋 **Claim** found items, with owners approving or rejecting claims
- 💬 **Chat** in-app to verify ownership and arrange the handover
- 🔔 **Get notified** about new messages, with unread indicators
- 🤝 **Confirm handovers** from both sides before an item is marked Returned

</td>
<td width="32%" align="center">

<img src="docs/icon.png" width="190" alt="The SpartanLink Spartan mascot">

<sub><i>Our Spartan says: let's find it!</i></sub>

</td>
</tr>
</table>

<img src="docs/divider.svg" width="100%" alt="">

# ✨ Features

| | Feature | What it does |
|:---:|---|---|
| 👤 | **User Account Management** | Register, log in with email/password or Google, recover passwords, delete accounts, and manage your profile. |
| 📦 | **Lost and Found Item Management** | Post lost or found items with descriptions, categories, and photos. Browse listings and manage your own posts. |
| 🔍 | **Search and Filters** | Search by item, place, or description, and filter by type, category, and date range. |
| 📨 | **Item Claim Management** | Submit claims on found items. Item owners can approve or reject them. |
| 💬 | **In-App Messaging and Notifications** | Chat with other users and receive notifications about relevant conversations. |
| 🤝 | **Item Handover and Completion** | Both parties confirm the physical handover, and the item's status updates once it's done. |
| 📶 | **Offline Viewing and Network Status** | Listings you've already loaded stay visible when the connection drops, under an offline banner. A "Back online" banner appears when it returns. |
| 🌙 | **Light and Dark Mode** | Switch the app's appearance from Settings. The choice is remembered. |

### 👥 Who uses it

| User | What they do | Outcome |
|---|---|---|
| **Student / Item Owner** | Reports a lost item, browses found-item listings, and submits a claim when a match turns up. | Can locate a possible match and coordinate recovery. |
| **Student / Finder** | Creates a found-item listing, views claims on it, and chats with the claimant. | Can return discovered belongings to the rightful owner. |
| **Student / Claimant** | Browses listings, views item details, submits a claim, and chats with the finder. | Can request an item and coordinate its recovery. |

<img src="docs/divider.svg" width="100%" alt="">

# 📸 A Peek at the App

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/home.jpg" alt="Home" width="230"><br><sub><b>Home</b><br>Browse, search, and filter Lost and Found listings</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/post.jpg" alt="Report an item" width="230"><br><sub><b>Report an Item</b><br>Post something you lost or found, with an optional photo</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/claims.jpg" alt="Claims and messages" width="230"><br><sub><b>Claims &amp; Messages</b><br>Claims received, claims submitted, messages, and returned items</sub></td>
</tr>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/chat.jpg" alt="Chat" width="230"><br><sub><b>Chat</b><br>A conversation tied to the item, with a handover option</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/notifications.jpg" alt="Notification Center" width="230"><br><sub><b>Notifications</b><br>Message updates with unread indicators</sub></td>
<td></td>
</tr>
</table>

<details>
<summary><b>📝 More on reporting and claims</b></summary>
<br>
<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/post-details.jpg" alt="Description and category" width="230"><br><sub><b>Description &amp; category</b><br>Describe the item and pick one of 8 categories</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/post-submit.jpg" alt="Location and date" width="230"><br><sub><b>Location &amp; date</b><br>Say where and when, then post</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/claims-submitted.jpg" alt="Claims submitted" width="230"><br><sub><b>Claims submitted</b><br>Track the status of your requests</sub></td>
</tr>
</table>
</details>

<img src="docs/divider.svg" width="100%" alt="">

# ⚙️ How It Works

When a user does something in the app, the Kotlin application logic and Jetpack Compose interface handle it. Anything involving accounts or application records goes to Firebase over the internet.

```mermaid
flowchart TD
    U([🧑‍🎓 Student]) --> A["📱 SpartanLink Android App<br/><i>Kotlin · Jetpack Compose · ViewModels</i>"]
    A -- "Internet (HTTPS)" --> F["🔥 Firebase Services"]
    F --> AU["Firebase Authentication"]
    F --> FS[("Cloud Firestore")]
    FS --> D["User Profiles · Public Profiles<br/>Items and Claims<br/>Chats and Messages · Notifications"]
    FS -- "Data responses + listeners" --> A
```

**The chat and notification flow**

1. A user sends a chat message. The app saves it and updates the chat information in Firestore.
2. The app also creates a notification under the **recipient's** account.
3. The recipient sees the unread count on the dashboard and the notification in the Notification Center.
4. Tapping the notification opens the related conversation and marks it as read.
5. Firestore listeners keep the notification list and unread count up to date.

**Mobile computing concepts used**

| | Concept | How SpartanLink uses it |
|:---:|---|---|
| 📡 | **Data communication** | The app exchanges data with Firebase when users log in, post items, send messages, or open notifications, so data is stored centrally and shared with authorized users. |
| 📶 | **Wi-Fi and cellular** | The app works over whichever connection the phone has. If it drops, operations that need Firebase may be delayed or fail until it returns. |

### 🧰 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose, Material 3, Material Icons Extended |
| **Architecture** | ViewModels and repositories, with Navigation Compose |
| **Auth** | Firebase Authentication, Google sign-in through Android Credential Manager |
| **Database** | Cloud Firestore (with Firestore security rules) |
| **Images** | Coil |
| **Settings** | Jetpack DataStore (remembers light/dark mode) |
| **Build** | Gradle (Kotlin DSL), Android Studio |
| **Android** | minSdk 24 (Android 7.0), targetSdk 35 |

### 🔐 Permissions and protection

The app asks for only two Android permissions: `ACCESS_NETWORK_STATE` (to detect online and offline) and `VIBRATE` (for haptic feedback). It needs internet access to talk to Firebase.

**Firestore security rules** (`firestore.rules`) restrict access to protected records, including each user's notification data, so only authorized users can read or change the records they're allowed to.

<details>
<summary><b>📁 Project structure</b></summary>

```
SpartanLink/
├── app/
│   ├── google-services.json            # Firebase config
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/spartanlink/
│           ├── MainActivity.kt
│           ├── navigation/             # AppNavigation
│           ├── data/                   # Auth, Item, Claim, Chat, Notification
│           │   │                       # repositories + theme preferences
│           │   └── model/              # Item, Claim, Chat, Message, Notification
│           ├── viewmodel/              # Auth, Item, Claim, Chat, Notification
│           ├── ui/
│           │   ├── screens/            # Welcome, Login, Register, Home (items),
│           │   │                       # Create item, Item details, Claims, Chat,
│           │   │                       # Notifications, Returned items, Settings
│           │   ├── components/         # Shared UI, connection banner, haptics
│           │   └── theme/              # Colors, typography, theme
│           └── util/                   # Connectivity observer, dates, images
├── firestore.rules                     # Firestore security rules
├── build.gradle.kts
└── settings.gradle.kts
```

</details>

<details>
<summary><b>🗂️ Sample notification record (Firestore)</b></summary>
<br>

Each notification is stored under the recipient's `notifications` collection with these fields:

| Field | Description |
|---|---|
| `notificationId` | ID of the notification |
| `userId` | The recipient |
| `senderId` | The user who sent the message |
| `title` / `message` | Notification title and message preview |
| `type` | Notification type (a chat message) |
| `relatedId` | ID of the related record (the conversation) |
| `createdAt` | Timestamp |
| `isRead` | Read status |

</details>

<img src="docs/divider.svg" width="100%" alt="">

# 🧪 Testing

Tested on a physical **Android phone running Android 16** (11/29/2026, over Wi-Fi and mobile data). Chat messages and notifications reached Firestore, the unread badge and read status updated correctly, the offline and "Back online" banners appeared, and the app built and installed with no blocking errors.

<img src="docs/divider.svg" width="100%" alt="">

# ⚠️ Limitations

- 📱 **Android only.** There is no web or iOS version.
- 🌐 **Cloud features need internet.** You can still view listings you've already loaded while offline, but posting, claiming, chatting, and live updates may be delayed until you're back online.
- ✍️ **Relies on users** to give accurate item descriptions when reporting or claiming belongings.
- 🤝 **Verification and handover are manual.** They need the users' cooperation and are not done automatically by the app.

<img src="docs/divider.svg" width="100%" alt="">

# 🚀 Run It Locally

### 📋 Requirements

- 🤖 **Android Studio**, which also provides the Android SDK
- 📱 An **Android phone** (Android 7.0 or newer) with USB debugging turned on
- ☕ **JDK 25.** The project asks Gradle for it, and Gradle downloads it automatically on the first build if you have an internet connection.

The Firebase config (`app/google-services.json`) is already in the repo.

### 🛠️ Setup

```bash
git clone https://github.com/JamesMendozaRiniya/SpartanLink.git
cd SpartanLink
```

**Option A: Android Studio**

1. Open the project in **Android Studio**.
2. **Sync Gradle** dependencies.
3. Connect your phone with USB debugging on.
4. Press **Run** to build and install the app.

**Option B: Terminal or VS Code**

1. Open the project folder in your editor.
2. Create a `local.properties` file in the project root that points to your Android SDK (Windows example):
   ```properties
   sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
   ```
3. Connect your phone and check that it shows up:
   ```bash
   adb devices
   ```
4. Build and install:
   ```bash
   ./gradlew installDebug        # Windows PowerShell: .\gradlew installDebug
   ```

The debug APK is also saved at `app/build/outputs/apk/debug/app-debug.apk`.

<details>
<summary><b>🧯 Troubleshooting</b></summary>
<br>

- **`SDK location not found`:** check `local.properties`.
- **`jlink executable ... does not exist`:** Gradle picked a Java runtime without `jlink` (for example the one bundled with a VS Code extension). Point Gradle at a full JDK, such as the one in Android Studio, by adding this line to `~/.gradle/gradle.properties`:
  ```properties
  org.gradle.java.home=C:/Program Files/Android/Android Studio/jbr
  ```
- **Google sign-in fails on your machine:** Firebase only accepts debug keystores whose SHA-1 is registered in the project. Run `./gradlew signingReport` to get yours and add it in the Firebase console. Email login works without it.
- **Phone shows `unauthorized` in `adb devices`:** accept the USB debugging prompt on the phone.

</details>

<img src="docs/divider.svg" width="100%" alt="">

# 🗺️ Future Work

| Priority | Improvement | Why |
|:---:|---|---|
| **1** | **Input validation and error handling** | Keep improving validation and error messages so users know how to fix incomplete or incorrect submissions. |
| **2** | **Fuller offline support** | Go beyond viewing saved listings: queue posts and messages made while offline, and show clearer feedback when something can't be sent yet. |
| **3** | **Device compatibility testing** | Test on more Android devices and OS versions for consistent performance. |

<img src="docs/divider.svg" width="100%" alt="">

<a id="the-team"></a>
# 👥 The Team

**CS 3104 · Group 8**

<table>
<tr>
<td align="center" width="33%">
<a href="https://github.com/JaredAningalan"><img src="https://avatars.githubusercontent.com/u/191443793?v=4" width="110" alt="Jared Lance S. Aningalan"></a><br>
<b>Jared Lance S. Aningalan</b><br>
<a href="https://github.com/JaredAningalan">@JaredAningalan</a><br>
<sub>👑 Group Leader</sub>
</td>
<td align="center" width="33%">
<a href="https://github.com/JamesMendozaRiniya"><img src="https://avatars.githubusercontent.com/u/191589293?v=4" width="110" alt="James Gabriel S. Mendoza"></a><br>
<b>James Gabriel S. Mendoza</b><br>
<a href="https://github.com/JamesMendozaRiniya">@JamesMendozaRiniya</a><br>
<sub>Member</sub>
</td>
<td align="center" width="33%">
<a href="https://github.com/sleepingPotato17"><img src="https://avatars.githubusercontent.com/u/191584212?v=4" width="110" alt="Lance Kert O. Mendoza"></a><br>
<b>Lance Kert O. Mendoza</b><br>
<a href="https://github.com/sleepingPotato17">@sleepingPotato17</a><br>
<sub>Member</sub>
</td>
</tr>
</table>

<img src="docs/divider.svg" width="100%" alt="">

<div align="center">

🎓 **CS 3104 · Mobile Computing**
College of Informatics and Computing Sciences
**Batangas State University, The National Engineering University, Alangilan Campus**

<br>

<b>Lose less. Find more.</b> 🔎

</div>
