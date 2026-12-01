# HerTrail — Android Hiking App

HerTrail is an Android application for planning hikes around Almaty, Kazakhstan. The app is designed mainly for women who enjoy hiking and want a simple way to explore trails, organize their trips, and keep track of their preparation.

## Features

### Explore Trails
- View hiking trails around Almaty
- Search trails by name or location
- Filter trails by difficulty (Easy, Moderate, Hard)
- View trail details, including distance and duration
- Add, edit, and delete trails

### My Hikes
- Create personal hiking plans
- Choose a trail and planned date
- Add notes to a hike
- Edit or delete existing plans
- View the details of each planned hike

### Hiking Preparation
This is the main additional feature for HW3.

Each hiking plan has a preparation checklist with four items:
- Water
- Food
- First aid kit
- Offline map

The app tracks how many items are completed. A hike starts with the status Planned and can only be marked Ready when all four items are checked.

After that, the user can mark the hike as Completed.

If an item is unchecked while the hike is Ready, the status returns to Planned. Completed hikes are kept in the history.

### Progress
The Progress screen shows:
- Number of planned hikes
- Number of ready hikes
- Number of completed hikes
- Total distance of completed hikes
- History of completed hikes

## Technologies Used

- Kotlin
- Jetpack Compose
- Material 3
- MVVM architecture
- Room Database
- Navigation Compose
- ViewModel
- StateFlow
- Kotlin Coroutines

## Project Structure

The project is divided into several parts:

- **data** — Room entities, DAO, and database
- **repository** — handles access to stored data
- **viewmodel** — manages UI state and application logic
- **ui/screens** — Compose screens and reusable components
- **ui/theme** — application colors and theme
- **MainActivity.kt** — application entry point and navigation

## How It Works

The app uses MVVM architecture to separate the UI from application logic.

User actions are handled through the ViewModel. The Repository communicates with Room, and the database stores hiking trails, plans, checklist progress, and statuses.

Room provides Flow-based data updates, which are exposed through StateFlow in the ViewModel. Compose observes the state using `collectAsStateWithLifecycle()`.

This allows changes made on one screen to appear on other screens without manually refreshing the data.

The database also keeps the information after the application is closed and reopened.

## How to Run

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Wait for Gradle Sync to finish.
4. Start an Android emulator or connect an Android device.
5. Select the `app` configuration.
6. Click Run.

The app includes sample hiking trails, so it can be tested without creating any initial data.

## Testing the Application

To test the main HW3 functionality:

1. Open Explore Trails and select a trail.
2. Create a hiking plan for that trail.
3. Open My Hikes and select the new plan.
4. Complete the preparation checklist.
5. Mark the hike as Ready.
6. Mark the hike as Completed.
7. Open Progress to check the updated statistics.
8. Close and reopen the app to verify that the data is saved.

Trails and hiking plans can also be created, edited, and deleted to test CRUD operations.

## Screenshots

### 1. Preparation Checklist
![Preparation Checklist](screenshots/01-checklist.png)

### 2. Ready Hike
![Ready Hike](screenshots/02-ready.png)

### 3. Completed Hike and Progress
![Hiking Progress](screenshots/03-history.png)

## HW3 Requirements

For this assignment, I implemented:

- MVVM architecture with ViewModel and Repository
- Room database with Entity and DAO classes
- Full CRUD operations
- Navigation between list, detail, and form screens
- LazyColumn lists with stable item keys
- Form validation and delete confirmation dialogs
- StateFlow and lifecycle-aware state collection
- Persistent data storage
- A preparation workflow with status transitions
- Progress tracking and completed hike history

The application is currently focused on offline hiking planning. Online group hikes and live weather are not part of this version.

## HW4: Weather REST API

I added a seven-day weather forecast for Almaty to HerTrail using Retrofit and Open-Meteo. The response is mapped into Kotlin data classes and passed through a Repository and ViewModel. I use coroutines for asynchronous requests and StateFlow for Loading, Success, and Error states. The Weather screen displays daily forecasts with LazyColumn and provides Refresh and Retry buttons. No API key is required for this example.

API: https://open-meteo.com/en/docs

## Screenshots

![weather](screenshots/weather.png)

![refresh](screenshots/refresh.png)

![Weather without internet](screenshots/noconnection.png)
