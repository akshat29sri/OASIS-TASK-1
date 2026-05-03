# OASIS Task 1 - Online Reservation System

This is a Java Swing based online reservation system. It provides a simple desktop interface for booking and cancelling train reservations.

## Features

- Login screen with demo credentials
- Train selection with automatic train name display
- Passenger reservation form
- PNR generation
- Ticket cancellation using PNR
- Reservation details lookup
- Light and night mode toggle
- File-based reservation storage using `reservations.txt`

## Login Details

```text
Login ID: admin
Password: admin123
```

## Files

- `OnlineReservationSystem.java` - main Java source file
- `reservations.txt` - stores reservation records

## How to Run

Open a terminal in this folder and run:

```bash
javac OnlineReservationSystem.java
java OnlineReservationSystem
```

## Requirements

- Java JDK 8 or later
- Desktop environment that supports Java Swing
