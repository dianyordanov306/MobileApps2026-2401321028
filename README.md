# Calisthenics Tracker

**Автор:** Диан Йорданов | **ФН:** 2401321028 | **Имейл:** stu2401321028@uni-plovdiv.bg

Android приложение (100% Kotlin) за следене на калистеникс упражнения, серии и прогрес по скилове. Проектът е разработен за университетска защита по „Мобилни приложения“.

- Package: `com.mobileapps.calisthenicstracker`
- Min SDK 24, Target SDK 35
- Архитектура: MVVM + Repository, локална база данни Room, Material 3 (Light/Dark)

## 1. Идея на приложението

Калистеникс тренировките се състоят от базови упражнения (Push-ups, Pull-ups, Dips) и по-сложни скилове (Muscle-up, Handstand, L-sit, Pistol Squat). Приложението позволява на потребителя да поддържа личен списък от упражнения, да отбелязва завършените серии, да следи нивото си по всеки скил и да вижда общия си прогрес на един екран. Дневният прогрес или отделно упражнение могат да се споделят като текстов отчет.

## 2. Как работи

При първото стартиране Room създава базата `calisthenics_tracker.db` и зарежда шест примерни упражнения. `ExerciseDao` връща данните като `Flow`, `ExerciseRepository` ги предава на `ExerciseViewModel`, а той ги комбинира с избрания филтър по категория в `StateFlow` състояние. `MainActivity` събира състоянието и подава списъка към `RecyclerView` (`ListAdapter` с `DiffUtil`), като показва и общия прогрес. Чрез бутона „+“ потребителят добавя упражнение през диалог с валидация. В екрана с детайли може да добавя серии, да маркира упражнението като завършено, да го редактира или да го изтрие след потвърждение. Всяка промяна се записва в Room и списъкът се обновява автоматично. Менюто „Share“ изпраща текстов отчет чрез `Intent.ACTION_SEND`.

## 3. Архитектура

Приложението следва **MVVM + Repository**. UI слоят не работи директно с базата, а само с `ViewModel`.

```mermaid
flowchart LR
    UI["UI слой<br/>MainActivity, DetailActivity,<br/>ExerciseAdapter, ExerciseFormDialog"]
    VM["ViewModel слой<br/>ExerciseViewModel<br/>(StateFlow + валидация)"]
    REPO["Repository слой<br/>ExerciseRepository"]
    DAO["data/local<br/>ExerciseDao, AppDatabase (Room)"]
    UI -- "действия на потребителя" --> VM
    VM -- "uiState (StateFlow)" --> UI
    VM --> REPO
    REPO --> DAO
    DAO -- "Flow" --> REPO
```

| Пакет | Отговорност |
|---|---|
| `data/local` | Room: `CalisthenicsExerciseEntity`, `ExerciseDao`, `AppDatabase`, `Converters`, `SeedData` |
| `data/model` | `ExerciseCategory`, `ExerciseInput`, `ExerciseValidator`, `WorkoutProgress` (чиста бизнес логика) |
| `data/repository` | `ExerciseRepository` – единствена точка за достъп до данните |
| `viewmodel` | `ExerciseViewModel`, `ExerciseViewModelFactory`, `ExerciseListState` |
| `ui/main`, `ui/detail`, `ui/common` | Екрани, адаптер, диалог за форма |
| `share` | `WorkoutReportFormatter`, `ShareHelper` (Share Intent) |

## 4. Потребителски поток (User Flow)

1. Потребителят отваря приложението и вижда общия прогрес и списъка с упражнения.
2. Избира категория (All / Push / Pull / Legs / Core / Skill) от чиповете за филтриране.
3. Натиска „+“, попълва формата (име, категория, цел, серии, ниво, бележки) и запазва.
4. Натиска упражнение от списъка и отваря екрана с детайли.
5. В детайлите добавя серия (`+ Set`), маркира упражнението като завършено, редактира го или го изтрива след потвърждение.
6. От иконата за споделяне изпраща отчета през избрано приложение (съобщения, имейл и др.).

## 5. Стъпки за стартиране и генериране на `/apk/app-release.apk`

**Изисквания:** Android Studio (най-нова стабилна версия) с JDK 17, Android SDK 35.

**Стартиране**
1. `git clone <repository-url>` и отваряне на папката в Android Studio.
2. Изчакване на Gradle Sync.
3. Избор на емулатор или устройство (API 24+) и натискане на **Run ▶**.

**Генериране на release APK**
```bash
./gradlew assembleRelease
mkdir -p apk
cp app/build/outputs/apk/release/app-release.apk apk/app-release.apk
```
(или Android Studio → *Build → Build APK(s)*). Release билдът е подписан с debug ключа, зададен в `app/build.gradle.kts`, и може да се инсталира директно. Размерът на APK е далеч под 60 MB.

**Тестове**
```bash
./gradlew testDebugUnitTest          # unit тестове (JUnit4, Mockito, Coroutines Test)
./gradlew connectedDebugAndroidTest  # Espresso UI тест (нужен е емулатор/устройство)
```
GitHub Actions (`.github/workflows/android.yml`) автоматично изгражда проекта, пуска lint и тестовете при всеки push и pull request.

## 6. Тестови данни / акаунти

Приложението **не изисква регистрация или акаунт**. При първо стартиране автоматично се зареждат следните упражнения:

| Упражнение | Категория | Цел | Завършени серии | Ниво |
|---|---|---|---|---|
| Push-ups | Push | 15 повторения | 3/5 | 2 |
| Pull-ups | Pull | 8 повторения | 2/5 | 2 |
| Dips | Push | 10 повторения | 1/5 | 2 |
| Pistol Squat | Legs | 5 повторения | 0/5 | 1 |
| L-sit | Core | 20 секунди | 4/5 | 2 |
| Handstand | Skill | 30 секунди | 1/5 | 1 |

За чисти тестови данни: *Settings → Apps → Calisthenics Tracker → Storage → Clear data*.
