# AbsoluteCinema

A simple modular native Android application for discovering popular movies, currently playing cinema
releases, filtering by genres, and viewing movie details and scrolling through reviews. Built using
**Clean Architecture**, **MVVM pattern**, and **Modern Android Development (MAD)** practices, using
data from The Movie Database (TMDB) API.

---

## 🏛 Architecture & Project Structure

AbsoluteCinema follows **Clean Architecture** principles and is organized into three distinct
modules to enforce separation of concerns, scalability, and testability.

```mermaid
graph TD
    subgraph Presentation Layer
        APP[":app (View / ViewModel / Koin UI Module)"]
    end
    subgraph Domain Layer
        DOMAIN[":domain (Domain Models / Repositories)"]
    end
    subgraph Data Layer
        DATA[":data (Retrofit / DTOs / Repository Impl / Network Adapter)"]
    end

    APP --> DOMAIN
    APP --> DATA
    DATA --> DOMAIN
```

### Module Breakdown

#### 1. `:app` (Presentation Layer)

- **UI & Views**: Activities and Fragments.
- **State Management**: ViewModels using `StateFlow` and `UiState` sealed classes to handle loading,
  success, error, and empty states reactively.
- **Adapters**: Jetpack Paging 3 adapters and RecyclerView adapters.
- **Dependency Injection**: Defines `AppModule.kt` for UI-layer DI setup.
- **Navigation**: Jetpack Navigation Component with SafeArgs along with normal Intents between
  Activities.

#### 2. `:domain` (Domain Layer)

- **Business Models**: Clean Kotlin data classes.
- **Repository Contracts**: Abstract interfaces (`MovieRepository`, `MovieDetailRepository`)
  defining data fetching operations.
- **Pagination & Result Wrapper**: `GenericPagingSource` for clean Paging 3 integration and
  `DomainResult` for standardized domain states.
- **Dependency Injection**: Defines `DomainModule.kt` (empty module).

#### 3. `:data` (Data Layer)

- **Networking**: Retrofit 2 interface (`MovieApi`) and `ApiClient`.
- **Custom Call Adapter**: `NetworkResponseCallAdapter` mapping HTTP responses into
  `NetworkResultWrapper` and `ErrorResponse`.
- **Authentication**: `AuthInterceptor` injecting TMDB Bearer Token into HTTP headers.
- **Repository Implementations**: Implements `:domain` interfaces (`MovieRepositoryImpl`,
  `MovieDetailRepositoryImpl`).
- **Mappers**: Data-to-Domain mappers (`MovieMapper`, `MovieDetailMapper`) converting network DTOs
  into domain models.
- **Network Inspection**: Chucker interceptor integrated for debug builds.
- **Dependency Injection**: Defines `DataModule.kt`.

---

## 🛠 Tech Stack & Dependencies

- **Language**: Kotlin 2.x
- **Architecture**: Clean Architecture, MVVM, Multi-Module
- **Dependency Injection**: [Koin](https://insert-koin.io/)
- **Asynchronous / Coroutines**: Kotlin Coroutines & `Flow` (and its extensions)
- **Pagination**: Jetpack Paging 3
- **Networking**:
    - [Retrofit 2](https://square.github.io/retrofit/) + Gson Converter
    - [OkHttp 3](https://square.github.io/okhttp/) + Logging Interceptor
    - [Chucker](https://github.com/ChuckerTeam/chucker) (Network inspection for Debug builds)
- **UI & Layout**: AndroidX ViewBinding, Material Components, Navigation Component
- **Image Loading**: [Glide](https://github.com/bumptech/glide)
- **Logging**: [Timber](https://github.com/JakeWharton/timber)

---

## 🚀 Step-by-Step Instructions to Replicate

Follow these steps to set up and run the project on your local machine:

### Prerequisites

- **Android Studio**: Ladybug (2024.2.1) or newer recommended (built on Android Studio
  Quail/Rabbit).
- **JDK**: Java 17.
- **Android SDK**: `minSdk 29`, `compileSdk 37`, `targetSdk 37`.
- **TMDB API Key**: A valid API Read Access Token from TMDB API.

---

### Step 1: Clone the Repository

```bash
git clone https://github.com/your-username/AbsoluteCinema.git
cd AbsoluteCinema
```

---

### Step 2: Obtain TMDB API Read Access Token

1. Sign up or log into your account at [The Movie Database (TMDB)](https://www.themoviedb.org/).
2. Navigate to **Account Settings** -> **API
   ** -> [Create API Key / Access Token](https://www.themoviedb.org/settings/api).
3. Copy your **API Read Access Token**.

---

### Step 3: Configure `local.properties`

In the root directory of the cloned project, create or open the `local.properties` file and add
`BASE_URL` and `API_KEY`:

```properties
# AbsoluteCinema Configuration
BASE_URL=https://api.themoviedb.org/3/
API_KEY=YOUR_TMDB_API_READ_ACCESS_TOKEN_HERE
```

> [!IMPORTANT]  
> Replace `YOUR_TMDB_API_READ_ACCESS_TOKEN_HERE` with your actual TMDB API Read Access Token. Make
> sure `BASE_URL` ends with a trailing slash (`/`).

---

### Step 4: Sync & Build Project

You can build the application using Android Studio.

1. Open Android Studio and select **Open**.
2. Select the `AbsoluteCinema` project directory.
3. Perform a **Gradle Sync** (`File -> Sync Project with Gradle Files`).

---

### Step 5: Run the Application

Connect an Android device (Android 10 / API 29+) or start an Android Emulator, then run the app by
clicking the **Run** button in Android Studio.
