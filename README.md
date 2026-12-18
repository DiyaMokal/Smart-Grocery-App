# 🛒 Smart Grocery Store App

A Java-based Android application designed to make grocery shopping easier by combining product discovery, user authentication, and nearby grocery store exploration in one place.

The application integrates Firebase services, REST APIs, and Google Maps to provide users with a convenient grocery shopping experience.

## 📱 Application Screenshots

### 1. Create Account
Allows new users to register and create an account.

### 2. Login
Provides secure user authentication using Firebase Authentication.

### 3. Home / Main UI
The main interface of the application, designed to provide access to grocery-related features.

### 4. Nearby Grocery Stores
Uses Google Maps and Places API to help users discover grocery stores around their location.

| Create Account | Login |
|:---:|:---:|
| ![Create Account](docs/Create_Account.png) | ![Login](docs/Login.png) |

| Home Screen | Maps Screen |
|:---:|:---:|
| ![Home Screen](docs/UI.png) | ![Maps Screen](docs/Map.png) |

## ✨ Features

- **User Authentication:** Register and log in using Firebase Authentication.
- **Role-Based Access:** User profiles and roles are stored in Cloud Firestore, with admin access assigned separately.
- **Grocery Product Search:** Search for grocery products and retrieve product information using the Open Food Facts API.
- **Product Information:** Display available product details such as name, brand, and other relevant information.
- **REST API Integration:** Connects with a FastAPI backend to retrieve product data.
- **Nearby Grocery Stores:** Uses Google Maps and Places API to display nearby grocery stores.
- **Android UI:** Built with Java and XML layouts.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | UI design and layouts |
| Android Studio | Development environment |
| Firebase Authentication | User registration and login |
| Cloud Firestore | User profile and role management |
| FastAPI | Backend REST API |
| Open Food Facts API | Grocery product information |
| Google Maps SDK | Map integration |
| Google Places API | Nearby grocery store discovery |
| Volley | HTTP requests and API communication |

## 🏗️ Application Architecture

The application follows a client-server approach:

1. **Android Application:** Provides the user interface and handles user interactions.
2. **Firebase:** Manages authentication and stores user profile information.
3. **FastAPI Backend:** Exposes REST endpoints for retrieving grocery products.
4. **Open Food Facts:** Supplies product information.
5. **Google Maps & Places:** Provides location-based grocery store discovery.

## ⚙️ Installation and Setup

### Prerequisites

- Android Studio
- Android SDK
- Java Development Kit
- Firebase account
- Google Maps Platform API key
- Python environment for running the FastAPI backend

### 1. Clone the Repository

```bash
git clone https://github.com/DiyaMokal/Smart-Grocery-App.git
```

Open the project in Android Studio.

### 2. Configure Firebase

1. Create a project in Firebase Console.
2. Register your Android application using its package name.
3. Enable Firebase Authentication.
4. Enable Cloud Firestore.
5. Add your `google-services.json` file to the `app/` directory.

### 3. Configure Google Maps

Generate a Google Maps API key from Google Cloud Console and configure it in the project.

Enable the required Maps SDK and Places API services.

Do not commit unrestricted API keys. Apply appropriate API restrictions.

### 4. Run the FastAPI Backend

Start the backend server and ensure the product endpoint is accessible.

For Android Emulator:

```text
http://10.0.2.2:8000/products
```

The address `10.0.2.2` allows the Android emulator to access the host machine's localhost.

### 5. Run the Application

- Connect an Android device or start an emulator.
- Sync the Gradle project.
- Build and run the application.

## 📂 Project Structure

```text
SmartGrocery/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/smartgrocery/
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   ├── mipmap/
│           │   └── values/
│           └── AndroidManifest.xml
│
├── gradle/
├── Screenshots/
│   ├── create_account.png
│   ├── login.png
│   ├── home_screen.png
│   └── maps_screen.png
│
├── build.gradle
├── settings.gradle
├── gradle.properties
├── .gitignore
└── README.md
```

*The structure is representative; actual folders depend on the project configuration.*

## 🔮 Future Improvements

- Add cart management and checkout functionality.
- Implement grocery ordering and order tracking.
- Introduce personalized product recommendations.
- Add product categorization and filtering.
- Improve location-based store discovery.
- Integrate payment functionality.

## 👩‍💻 Author

**Diya Santosh Mokal**

Developed as an Android application project to explore mobile app development, backend integration, Firebase services, and location-based functionality.

---

⭐ If you find this project interesting, feel free to explore the repository!
