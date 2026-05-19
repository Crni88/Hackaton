<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Min_SDK-26-orange?style=for-the-badge" />
</p>

# 🎓 Classroom 2.0

> **A next-generation classroom management app** built for the modern educational experience. Classroom 2.0 empowers professors and students with real-time tools for attendance tracking, live quizzes, AI-powered study assistance, and gamified learning — all wrapped in a beautiful, animated native Android interface.

---

## ✨ Features at a Glance

| Feature | Professor | Student |
|---|:---:|:---:|
| 📱 QR Attendance | Generate QR codes | Scan to mark presence |
| 📝 Live Quiz | Create & launch quizzes | Answer in real-time |
| 🎲 Random Student Picker | Pick students randomly | — |
| 🤖 AI Study Assistant | Ask anything | Get concept explanations |
| 🏆 Leaderboard | View class rankings | Track personal score |

---

## 📱 Screens & Functionality

### 🏠 Home Dashboard

The home screen serves as the central hub with a role-based interface. Users can toggle between **Professor** and **Student** modes via a single tap.

<p align="center">
  <img src="screenshots/professor_home.jpg" width="45%" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/student_home.jpg" width="45%" />
</p>

- **Today's Overview** — hero stats card showing present students, quizzes created, and average scores
- **Quick Actions** — grid of feature cards with one-tap navigation
- Adaptive UI that changes available actions based on the selected role

---

### 📱 QR Code Attendance

#### Professor — Generate QR Code
- Enter the course/lecture name
- Generates a unique, time-stamped session code
- Displays a scannable QR code powered by **ZXing**
- Live attendance counter updates as students scan in
- Each scan awards **10 points** to the student

#### Student — Scan QR Code
- Camera-based QR scanner using **CameraX** and **ML Kit Barcode Scanning**
- Animated scanning overlay with pulsing border frame
- Manual code entry fallback for accessibility
- Duplicate attendance prevention — cannot mark present twice
- Instant visual feedback (success ✅ / already marked ⚠️ / error ❌)

---

### 📝 Live Quiz System

A real-time quiz engine designed for classroom engagement.

<p align="center">
  <img src="screenshots/quiz.jpg" width="300" />
</p>

#### Professor Flow
1. Tap **+** to open the quiz creation dialog
2. Enter a title, question text, and four answer options (A–D)
3. Select the correct answer via radio buttons
4. Launch the quiz — it becomes active for all students immediately

#### Student Flow
1. See the active quiz with a countdown timer
2. Color-coded answer options (🔴 A, 🔵 B, 🟡 C, 🟣 D)
3. Select an answer before time runs out
4. Instant feedback showing correct/incorrect with points earned
5. **Scoring formula**: `100 base points + (remaining seconds × 2)` for correct answers — rewarding speed!

#### Live Results
- Real-time response counter and correct answer tracker
- Progress bar showing class accuracy
- Full results summary with total, correct, and accuracy percentage

---

### 🎲 Random Student Picker

A fun, engaging way for professors to call on students.

<p align="center">
  <img src="screenshots/picker.jpg" width="300" />
</p>

- **Slot-machine animation** — names rapidly cycle through with decreasing speed
- Animated gradient background shifts between warm colors during the spin
- Spinning dice icon on the button while picking
- Pulsing glow effect when a student is selected
- **Seed demo students** — quickly populate with 10 sample students for testing
- Reset and pick again as many times as needed

---

### 🤖 AI Study Assistant

An intelligent chat-based assistant that helps students understand course concepts.

<p align="center">
  <img src="screenshots/ai_assistant.jpg" width="300" />
</p>

- **Chat interface** with distinct user/AI message bubbles
- Gradient avatar and animated thinking dots (sequential pulse animation)
- **Quick suggestion chips** for common questions:
  - "What is polymorphism?"
  - "Explain recursion simply"
  - "What is MVVM architecture?"
  - "How do REST APIs work?"
- Detailed, formatted responses with code examples and key takeaways
- Chat history with auto-scroll to latest message
- Clear chat functionality
- *Powered by Google Generative AI (Gemini)* — currently uses intelligent mock responses with plans for full API integration

---

### 🏆 Leaderboard & Gamification

A competitive scoring system that makes learning engaging.

- **Podium display** — top 3 students with gold 🥇, silver 🥈, and bronze 🥉 styling
- Staggered bounce-in animation for podium items
- Shimmer gradient effect sweeping across the podium
- **Full ranking list** with:
  - Medal icons for top 3
  - Student name and index number
  - Attendance count and quizzes taken
  - Total points in emerald accent
- Points are earned through:
  - ✅ **Attendance** — 10 points per class
  - ✅ **Quiz answers** — up to 160 points per quiz (100 base + 30×2 time bonus)

---

## 🏗️ Architecture

The app follows a clean **MVVM (Model-View-ViewModel)** architecture:

```
com.classroom2.app/
├── Classroom2App.kt              # Application class with DB initialization
├── MainActivity.kt               # Single activity entry point (edge-to-edge)
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt        # Room database (SQLite)
│   │   ├── dao/
│   │   │   ├── StudentDao.kt     # Student data access
│   │   │   ├── AttendanceDao.kt  # Attendance records access
│   │   │   └── QuizDao.kt       # Quiz & answers access
│   │   └── entity/
│   │       ├── Student.kt        # Student model
│   │       ├── AttendanceRecord.kt
│   │       ├── Quiz.kt
│   │       └── QuizAnswer.kt
│   └── repository/
│       ├── StudentRepository.kt
│       ├── AttendanceRepository.kt
│       └── QuizRepository.kt
├── navigation/
│   └── AppNavigation.kt          # Centralized NavHost with spring transitions
├── ui/
│   ├── theme/
│   │   ├── Color.kt              # Emerald-teal color palette
│   │   ├── Theme.kt              # Material 3 dark/light themes
│   │   └── Type.kt               # Typography system
│   └── screens/
│       ├── home/                  # Dashboard with role toggle
│       ├── attendance/            # QR generator + scanner
│       ├── quiz/                  # Quiz creation, answering, results
│       ├── picker/                # Random student picker
│       ├── ai/                    # AI chat assistant
│       └── leaderboard/           # Gamification rankings
└── util/
    ├── QrGenerator.kt             # ZXing QR code generation
    ├── QrCodeAnalyzer.kt          # ML Kit barcode analysis
    └── DateUtils.kt               # Date formatting utilities
```

---

## 🎨 Design System

### Color Palette

| Role | Color | Hex |
|---|---|---|
| **Primary** | Emerald | `#00C9A7` |
| **Accent 1** | Coral | `#FF6B6B` |
| **Accent 2** | Amber | `#FFBE0B` |
| **Accent 3** | Sky | `#48CAE4` |
| **Accent 4** | Lavender | `#A78BFA` |
| **Background** | Deep Navy | `#0A0E14` |
| **Surface** | Dark Slate | `#121820` |
| **Card** | Elevated Slate | `#151E2B` |
| **Success** | Green | `#3FB950` |
| **Warning** | Yellow | `#FFBE0B` |
| **Error** | Red | `#F85149` |

### Animations

The app features extensive micro-animations for a premium feel:

- ✦ **Staggered entry** — screen elements appear with progressive delays
- ✦ **Spring physics** — bouncy press interactions and result reveals
- ✦ **Animated gradients** — hero cards with slowly shifting color positions
- ✦ **Pulsing effects** — timers, attendance counters, selected states
- ✦ **Floating icons** — empty states gently bob with sinusoidal easing
- ✦ **Thinking dots** — AI assistant shows sequentially pulsing dots
- ✦ **Scale-on-press** — all interactive cards shrink slightly when pressed

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0 |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Navigation** | Navigation Compose (spring-animated transitions) |
| **Local Database** | Room (SQLite) with KSP annotation processing |
| **Camera** | CameraX (camera2 backend) |
| **QR Scanning** | Google ML Kit Barcode Scanning |
| **QR Generation** | ZXing Core |
| **AI Integration** | Google Generative AI SDK (Gemini) |
| **Async** | Kotlin Coroutines + StateFlow |
| **Architecture** | MVVM with Repository pattern |
| **Min SDK** | 26 (Android 8.0) |
| **Target SDK** | 35 (Android 15) |

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Ladybug (2024.2.1) or later
- **JDK 17**
- Android device or emulator running **API 26+**

### Build & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/classroom2.git
   cd classroom2
   ```

2. **Open in Android Studio**
   - File → Open → select the project root

3. **Sync Gradle**
   - Android Studio will automatically download dependencies

4. **Run the app**
   - Select a device/emulator and click ▶️ Run
   - The app launches in **dark mode** by default

### Permissions

The app requests the following runtime permission:
- 📷 **Camera** — required for QR code scanning (requested on first use)

---

## 📂 Database Schema

```mermaid
erDiagram
    STUDENTS {
        long id PK
        string name
        string indexNumber
        string email
        int totalPoints
        int attendanceCount
        int quizzesTaken
        long createdAt
    }
    ATTENDANCE_RECORDS {
        long id PK
        long studentId FK
        string sessionCode
        string courseName
        long timestamp
    }
    QUIZZES {
        long id PK
        string title
        string question
        string optionA
        string optionB
        string optionC
        string optionD
        int correctOption
        int timeLimitSeconds
    }
    QUIZ_ANSWERS {
        long id PK
        long quizId FK
        long studentId FK
        int selectedOption
        boolean isCorrect
        long responseTimeMs
        int pointsEarned
    }

    STUDENTS ||--o{ ATTENDANCE_RECORDS : "marks"
    STUDENTS ||--o{ QUIZ_ANSWERS : "submits"
    QUIZZES ||--o{ QUIZ_ANSWERS : "receives"
```

---

## 👥 Role-Based Access

| Capability | Professor | Student |
|---|:---:|:---:|
| Generate QR attendance codes | ✅ | — |
| Scan QR codes | — | ✅ |
| Create quizzes | ✅ | — |
| Answer quizzes | — | ✅ |
| Pick random students | ✅ | — |
| Use AI assistant | ✅ | ✅ |
| View leaderboard | ✅ | ✅ |
| Toggle role (demo) | ✅ | ✅ |

---

## 📄 License

This project was built for a hackathon and is open for educational use.

---

<p align="center">
  Built with ❤️ using Kotlin & Jetpack Compose
</p>
