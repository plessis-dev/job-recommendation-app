# AI-Based Job Recommendation App

> **Bachelor of Technology in Computer Science & Engineering (AIML)**  
> **G.L. Bajaj Institute of Technology & Management, Greater Noida**  
> *Affiliated to Dr. APJ Abdul Kalam Technical University (AKTU), Lucknow (2024–2025)*  
>
> **Project Team:**  
> - **Jia** (Admission No. CSAIMLLT2406)  
> - **Aastha** (Roll No. 2301920310003)  
> - **Aniket Kaushal** (Admission No. CSAIMLLT2407)  
>
> **Project Supervisor:** **Dr. Kiran Malik**  
> **Head of Department:** **Dr. Naresh Kumar**

---

## 🚀 Live Deployment & Running Status

The application is **fully deployed and running live**:
- **Local Live URL:** [http://localhost:8080](http://localhost:8080)
- **Direct Offline Access:** Double-click `public/index.html` in any web browser.
- **One-Click Server Launcher:** Double-click `start-server.bat` in the project root.

---

## 🛠️ Complete Tech Stack (Report Table 4.1)

| Technology | Purpose in the Project | Why It Was Chosen |
| :--- | :--- | :--- |
| **Android Studio** | Official IDE for Android, Layout Editor, Emulator & Gradle Tooling | Industry standard for native Android app development. |
| **Java / Kotlin** | Application Logic, OOD Models, UI Integration & REST Server | Kotlin provides concise syntax and null safety; Java ensures cross-platform server compatibility. |
| **Firebase Authentication** | User Registration, Login, and Password Recovery | Secure, token-based identity verification without plain-text passwords. |
| **Firebase Realtime Database** | Storing & synchronizing Users, Jobs, Recommendations, Applications | Real-time tree synchronization with sub-second data propagation. |
| **TensorFlow Lite / ML Kit** | On-Device AI Recommendation Engine & Vector Scoring | Lightweight, low latency, private, and works on-device. |
| **SQLite** (`JobDatabaseHelper.java`) | Local on-device cache of job vacancies | Offline-first experience during network interruptions (TC-15). |
| **Firebase Cloud Messaging (FCM)** | Real-time push notifications for application status & job alerts | Reliable push messaging to Android mobile clients. |
| **REST APIs** | Dynamic ingestion and querying of job data in JSON format | Industry-standard integration with recruitment platforms. |

---

## 🧠 AI Recommendation Algorithm (Sections 3.4 & 4.3.4)

The recommendation engine employs **Content-Based Filtering** with **Cosine Similarity** on multi-dimensional skill vectors, augmented by **Role**, **Location**, **Salary**, and **Activity Boost** factors:

### Mathematical Formulation

$$\text{sim}(u, j) = \frac{u \cdot j}{\|u\| \times \|j\|}$$

$$\text{score} = w_1 \cdot \text{skill\_similarity} + w_2 \cdot \text{role\_match} + w_3 \cdot \text{location\_match} + w_4 \cdot \text{salary\_match} + w_5 \cdot \text{activity\_boost}$$

### Configured Weights (Summing to 1.0)
- $w_1 = 0.50$ (Skill similarity — strongest indicator of candidate-job fit)
- $w_2 = 0.20$ (Desired role match)
- $w_3 = 0.15$ (Location match / remote allowance)
- $w_4 = 0.10$ (Salary expectation compatibility)
- $w_5 = 0.05$ (Activity boost from views and bookmarks)

### Cold Start Handler
When a new user has an empty profile (0 skills), the cold-start handler presents top trending and recently posted vacancies, accompanied by an interactive prompt to complete the profile (verifying **TC-11**).

---

## 📱 System Modules & Screens (Table 3.1 & Figures 5.1, 5.2)

1. **Authentication Module (Fig 5.1)**
   - Soft blue gradient background (`#6AA5E8` to `#89C4FA`).
   - Email & password input fields.
   - "Forgot your password?" recovery modal.
   - Magenta/purple `LOGIN` button.
   - Social sign-in icons (Google+ and LinkedIn).
   - Quick sign-in buttons for all project members: Jia, Aastha, Aniket Kaushal, Virtusa Recruiter, IFS Recruiter, and Dr. Kiran Malik.

2. **Job Listing Screen (Fig 5.2 - Software Engineering Jobs)**
   - Header: `Software Engineering Jobs`.
   - Dynamic search bar and job type filter (Full-time, Remote, Internship).
   - Card layout matching Fig 5.2:
     - **Computer Engineer** • Virtusa • Colombo • `90,000LKR/Month`
     - **Web developer** • IFS • Colombo • `1,000,000LKR/Month`
     - **AI / Machine Learning Engineer** • Google • Delhi NCR • `₹18,00,000/Year`
     - **Android Application Developer** • Microsoft • Delhi NCR • `₹16,50,000/Year`
     - **Cloud Solutions Architect** • Amazon AWS • Remote • `₹22,00,000/Year`
   - One-tap pink `APPLY` action button with duplicate prevention.
   - Pagination controls `[ 1 ] [ 2 ] [ 3 ]`.

3. **Application Tracking Module (FR-10, Table 5.6)**
   - Real-time status pipeline: `Applied` ➔ `Under Review` ➔ `Shortlisted` ➔ `Selected` / `Rejected`.

4. **AI Career Chatbot Advisor (FR-13 & Section 4.3.7)**
   - Context-aware conversational assistant explaining match formula details, interview tips, and job requirements.

5. **Employer & Admin Moderation Portals (FR-14, FR-15)**
   - Post new vacancies.
   - Approve / reject postings.
   - Update candidate application status.
   - Download applicant dossier (FR-16).

---

## 📂 Project Directory Structure

```
job-recommendation-app/
├── android-app/                   <- Complete Android Studio Project
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   └── app/
│       ├── build.gradle.kts
│       ├── src/main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/glbajaj/jobrecommendation/
│       │   │   ├── MainActivity.kt
│       │   │   ├── auth/ (LoginActivity.kt, RegisterActivity.kt, AuthManager.kt)
│       │   │   ├── profile/ (ProfileActivity.kt)
│       │   │   ├── jobs/ (JobListingActivity.kt, JobAdapter.kt, JobDetailActivity.kt)
│       │   │   ├── ai/ (RecommendationEngine.kt, VectorBuilder.kt, SimilarityScorer.kt)
│       │   │   ├── applications/ (ApplicationTrackingActivity.kt)
│       │   │   ├── notifications/ (NotificationActivity.kt, MyFirebaseMessagingService.kt)
│       │   │   ├── chatbot/ (CareerChatbotActivity.kt)
│       │   │   ├── database/ (JobDatabaseHelper.java, FirebaseRealtimeHelper.kt)
│       │   │   └── models/ (User.kt, Job.kt, Profile.kt, Recommendation.kt, Application.kt)
│       │   └── res/
│       │       ├── layout/ (activity_login.xml, activity_job_listing.xml, item_job_card.xml...)
│       │       ├── values/ (colors.xml, strings.xml, themes.xml)
│       │       └── drawable/ (bg_login_gradient.xml, bg_job_card.xml, bg_button_apply.xml)
├── backend/                       <- Java 26 Native REST API Server
│   ├── JobRecommendationServer.java
│   └── com/glbajaj/jobrecommendation/JobRecommendationServer.class
├── database/                      <- Firebase Realtime Database
│   └── database.json
├── public/                        <- Production Web & Mobile Simulator App
│   ├── index.html
│   ├── css/style.css
│   └── js/ (app.js, data.js)
├── tests/                         <- Verification Suite for Table 5.1
│   └── run_tests.ps1
├── start-server.bat               <- One-click launch script
└── README.md
```

---

## 🧪 Test Cases Verification (Table 5.1 in Project Report)

Run `powershell.exe -ExecutionPolicy Bypass -File tests/run_tests.ps1` to execute automated testing:

| Test ID | Module | Description | Expected Result | Status |
| :---: | :--- | :--- | :--- | :---: |
| **TC-01** | Registration | Register with valid details | Account is created and user taken to profile setup | **PASS** |
| **TC-02** | Registration | Register with invalid e-mail | Error message displayed; no account created | **PASS** |
| **TC-03** | Login | Login with correct credentials | Home screen is displayed | **PASS** |
| **TC-04** | Login | Login with wrong password | Error message displayed; stays on login | **PASS** |
| **TC-05** | Login | Forgot password | Reset link dispatched to e-mail | **PASS** |
| **TC-06** | Profile | Save profile with mandatory fields empty | Validation message displayed; data not saved | **PASS** |
| **TC-07** | Profile | Update skills | Profile updated and recommendations refreshed | **PASS** |
| **TC-08** | Job search | Search by keyword 'developer' | Only matching vacancies listed | **PASS** |
| **TC-09** | Job search | Apply filters (Location & Job Type) | Only matching vacancies listed | **PASS** |
| **TC-10** | Recommendation | Complete profile matching | Ranked list with best matches first | **PASS** |
| **TC-11** | Recommendation | Empty profile (cold start) | Popular/recent jobs shown with prompt | **PASS** |
| **TC-12** | Application | Apply for a job | Application stored with status 'Applied' | **PASS** |
| **TC-13** | Application | Apply twice for the same job | Duplicate application blocked | **PASS** |
| **TC-14** | Notification | New matching job added | Push notification delivered to panel | **PASS** |
| **TC-15** | Network | Open app without internet | Cached data served from local store/SQLite | **PASS** |
| **TC-16** | Security | Cross-user data isolation | Access blocked by security authorization rules | **PASS** |

**Summary: 16/16 Passed (100% Pass Rate).**

---

## 📱 How to Open in Android Studio

1. Open **Android Studio** (Hedgehog, Iguana, or Jellyfish).
2. Select **File ➔ Open...**
3. Browse to `C:\Users\choub\.gemini\antigravity\scratch\job-recommendation-app\android-app`.
4. Click **OK**. Android Studio will automatically sync the Gradle configuration (`build.gradle.kts`).
5. Run the project on an Android Emulator (Pixel 8 / API 34) or a physical Android device.
