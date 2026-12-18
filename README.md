# 🚆 Train Ticket Booking System

A console-based Train Ticket Booking System built in **Java** using **Gradle**, **Jackson** (for JSON-based local persistence), and **BCrypt** (for secure password hashing).

## ✨ Features

* **User Authentication:** Sign up and log in with BCrypt-hashed passwords.
* **Train Search:** Search available trains between a source and destination station based on station order and timings.
* **Interactive Seat Selection:** View a live 2D seat matrix (`0` = Available, `1` = Booked) and book specific seats by row and column.
* **Booking Management:** Fetch all booked tickets for the logged-in user, including train details, travel date, and assigned row/seat numbers.
* **Ticket Cancellation:** Cancel an existing booking by Ticket ID, automatically freeing the seat back to available (`0`) in the train database.

## 🛠️ Tech Stack

* **Language:** Java
* **Build Tool:** Gradle
* **JSON Serialization/Deserialization:** Jackson (`jackson-databind`)
* **Security:** jBCrypt (`BCrypt`)

## 📂 Project Structure

```text
├── src/main/java/org/example/
│   ├── App.java                     # Main CLI menu and application entry point
│   ├── Entities/
│   │   ├── User.java                # User model with booked tickets list
│   │   ├── Train.java               # Train model with 2D seat matrix & station schedules
│   │   └── Ticket.java              # Ticket model storing route, train, row, and seat
│   ├── Services/
│   │   ├── UserBookingService.java  # Handles auth, booking, fetching, and cancellations
│   │   └── TrainService.java        # Handles train search and seat matrix persistence
│   ├── Util/
│   │   └── UserServiceUtil.java     # BCrypt password hashing and verification utilities
│   └── localDb/
│       ├── users.json               # Local JSON storage for users and tickets
│       └── trains.json              # Local JSON storage for trains and seat availability
└── build.gradle
```

## 🚀 Getting Started

### Prerequisites
* **Java JDK 17** or higher
* **Gradle** (or use the included `./gradlew` wrapper)

### Installation & Running

1. **Clone the repository:**
   ```bash
   git clone https://github.com<YOUR_USERNAME>/<REPO_NAME>.git
   cd <REPO_NAME>
   ```

2. **Build the project:**
   ```bash
   ./gradlew build
   ```

3. **Run the application:**
   ```bash
   ./gradlew run
   ```
   *(Or run `App.java` directly from IntelliJ IDEA / Eclipse / VS Code.)*

## 🎮 Usage Guide

1. **Sign up (`1`)** or **Login (`2`)** with an existing account.
2. **Search trains (`4`)** by entering your source and destination stations (e.g., `banglore` to `delhi`), then select a train from the list.
3. **Book a seat (`5`)** by choosing an available row and seat index (`0`) from the displayed seat grid.
4. **Fetch bookings (`3`)** to view your active tickets and seat assignments.
5. **Cancel my booking (`6`)** by entering the Ticket ID you wish to cancel.

## 📝 Future Improvements

* Add support for multi-word station names and input validation for non-numeric menu inputs.
* Migrate local JSON storage (`users.json`, `trains.json`) to a relational database (PostgreSQL / MySQL) with Spring Boot REST APIs.
