# CLAUDE.md — Personalized Study Planner (MDI Capstone)

## Working with me
- I'm Pao (Paola Gomez Faustino). Talk to me in **Spanish**. Code, comments, commits and UI text stay in **English**.
- Every time you change code, **list each changed/created file individually** (path + what changed). Don't give me only a zip or a summary.
- Work in small steps. After each step the project must **build** (`./gradlew assembleDebug`) before moving on.
- Don't add libraries or features outside the v1 scope below without asking me first.

## Learning mode (important)
I want to LEARN while we build, not just get the code.
- Work step by step: before changing anything, explain what you will do and why, and wait for my OK.
- Split each build-order step into small parts. One small part per turn.
- When you introduce a new concept (Room entity, DAO, Flow, StateFlow, ViewModel, Navigation, KSP, etc.), explain it simply in 3-5 lines, in Spanish, with how it fits in this app.
- Sometimes let me write small pieces myself (a function, a DAO query, a composable): give me the goal and hints, then review my code.
- After each part, summarize what we did, which files changed, and what I should be able to explain in my demo.
- If I make a mistake, explain why it's wrong before fixing it.

## The app
Android app (Kotlin + Jetpack Compose) for SDGKU MDI1 Capstone. A **personalized study planner**:
students create a study plan per subject with their exam date and topics, the app spreads the topics
across the days left until the exam ("Today" view), students practice each topic with multiple-choice
quizzes, and the app tracks progress per subject and a daily study streak (Duolingo-like motivation).

**Problem:** students study without a plan, cram the night before, and don't know which topics they really understand.

## Professor's requirements (must all be met)
- Kotlin, Jetpack Compose, **Navigation Compose**
- **Room**: at least one `@Entity` with **5+ fields**, at least one `@Dao`, Flow queries to observe lists
- **Full CRUD**: Create (forms), Read (lists + detail), Update (edit screens), Delete (swipe or button)
- **At least 5 unique screens**
- State: **ViewModel**, **StateFlow / MutableStateFlow**, **collectAsStateWithLifecycle**, `remember` / `rememberSaveable`
- Form **validation**: required fields, valid ranges, no empty submissions
- Polished **Material 3** UI: custom color theme, clear navigation, icons, readable type, good spacing
- No backend/auth/servers required. A network API is optional (we use one as an extra).
- Deliverables: zipped Android Studio project, 2–5 min demo video (screens, CRUD, flow, Room), documentation.
- Demo must show the Room entity, DAO and database, CRUD, and challenges/solutions.

## v1 scope (deliver in ~2 weeks)
In v1:
- CRUD study plans (subject, exam date, topics)
- Automatic day-by-day schedule + "Today" section on Home
- Notes per topic
- CRUD quiz questions per topic (manual)
- Quiz (multiple choice, instant feedback) + Results screen
- Progress per subject + daily study streak

Extras only if time allows (in this order): generate questions from topic notes with Gemini API (Retrofit),
timed challenge mode, simple progress chart, settings with DataStore.

Future (do NOT build now, mention as "future improvements"): import notes from PDF, reminders/notifications.

## Screens and navigation
1. **Home** — greeting, streak card, "Today" topics, study plans, FAB "New plan"
2. **Create / Edit Plan** (form) — subject, exam date (must be future), topics (at least 1)
3. **Plan Detail** — topics by day, notes per topic, progress, edit/delete plan
4. **Add / Edit Question** (form) — question, 4 options, correct answer; swipe to delete
5. **Quiz** — one question at a time, instant feedback, progress (3 of 10)
6. **Results** — score, topic progress updated, streak updated

Flow: Home → Create Plan · Home → Plan Detail · Plan Detail → Edit Plan · Plan Detail → Add/Edit Question ·
Plan Detail → Quiz · Quiz → Results · Results → Plan Detail / Home.
Pass only IDs between screens. Use type-safe routes (`@Serializable`).

## Architecture
MVVM + Repository: Screen → ViewModel → Repository → Room (later → API).

```
data/
  local/  AppDatabase.kt, entity/, dao/, Converters.kt
  repository/  StudyRepository (interface) + StudyRepositoryImpl
domain/  GenerateScheduleUseCase.kt, CalculateStreakUseCase.kt   (pure Kotlin, unit-testable)
ui/
  navigation/  Routes.kt, AppNavHost.kt
  theme/       Color.kt, Type.kt, Theme.kt
  components/  reusable cards, buttons, text fields with errors
  screens/     home/, planform/, plandetail/, questionform/, quiz/, results/
               (each: XScreen.kt + XViewModel.kt + XUiState.kt)
di/AppContainer.kt   (manual DI; no Hilt in v1)
```

Rules:
- One `StateFlow<XUiState>` per ViewModel; screens collect with `collectAsStateWithLifecycle()`.
- Validation lives in the ViewModel (form state holds values + per-field errors; Save enabled only when valid).
- Schedule and streak logic go in use cases (pure Kotlin) so they can be unit tested.
- Room: `exportSchema = true`, `version = 1`, foreign keys with `CASCADE`, indices on foreign keys.

## Data model (Room)
- `StudyPlanEntity`: id, subject, examDate (Long), colorHex, createdAt
- `TopicEntity`: id, planId (FK), name, notes, scheduledDate (Long), isDone, bestScore
- `QuestionEntity`: id, topicId (FK), text, options (List<String> via TypeConverter), correctIndex, source ("MANUAL" | "AI")
- `QuizAttemptEntity`: id, topicId, score, total, takenAt  (used for streak + future charts)
- One plan → many topics → many questions.

## Visual style (Figma)
Wireframe-kit look: white background, blue-gray cards without borders (#EEF1F6), radius 12,
near-black text (#1F1F24), secondary text (#8A8D96), outline icons, black pill buttons for primary actions.
Figma (Home v1): https://www.figma.com/design/7MjpaftIE4x0XRXPyBJZJI?node-id=3-73
Flow diagram (Lucidchart): https://lucid.app/lucidchart/5987de53-f4f1-4d23-9925-1a7c373cf42d/edit

## Build order
1. Project setup: dependencies (Room + KSP, Navigation Compose, kotlinx-serialization, lifecycle-runtime-compose), theme, nav with empty screens
2. Room (4 entities, DAOs, database) + repository + AppContainer
3. Home + Create/Edit Plan (validation) + schedule generation
4. Plan Detail + Add/Edit Question (CRUD) — after this step all mandatory requirements are met
5. Quiz + Results (save attempt, update progress)
6. Streak, notes per topic, UI polish
7. Extras if time allows (Gemini question generation — API key in local.properties via BuildConfig, never committed)

## Commands
- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew test`
- Install on device/emulator: `./gradlew installDebug`