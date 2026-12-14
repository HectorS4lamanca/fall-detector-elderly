# Fall Detector for the Elderly (ElderlyCare Buddy)

A wrist-worn IoT fall detector for elderly people, with an Android app that alerts caretakers in real time.

**Gold Medal, INNOCOM 2023** · Diploma Integrated Project (DFT50114), Politeknik Tuanku Syed Sirajuddin · Team leader of a three-member team

## How it works

1. The wearable reads movement from an **MPU6050** accelerometer and gyroscope on a **WEMOS D1 Mini (ESP8266)**.
2. When a fall is detected, the device sounds a **buzzer** and writes the event to **Firebase Realtime Database**.
3. The **Android app** picks up the change and shows a fall alert to the caretaker and admin.

## Features

**Caretaker**
- Sign up, log in and reset password (new accounts wait for admin approval)
- Register patients and view, update or delete their details
- See device status and receive real-time fall alerts

**Admin**
- Approve caretaker registrations
- Manage fall detector devices and assign caretakers
- Receive fall alerts

## Tech stack

| Part | Technology |
|---|---|
| Mobile app | Java, Android Studio, Gradle (Kotlin DSL) |
| Backend | Firebase Realtime Database |
| Device | ESP8266 (WEMOS D1 Mini), MPU6050, active buzzer, Arduino IDE |
| Enclosure | 3D-printed wrist case with Velcro strap (hardware cost under RM180) |

## My role

- Led the team and planned the project
- Built the Android app and managed the Firebase backend
- Wrote the Arduino code that links the device to Firebase and the app
- Helped assemble and test the wearable

## Project structure

```
app/                                   Android app (Java)
device/fall_detector_esp8266/          ESP8266 device code (Arduino)
```

## Run it yourself

1. Create a Firebase project with a Realtime Database.
2. **Android app:** add your own `google-services.json` to `app/`, then open the project in Android Studio and run it.
3. **Device:** open `device/fall_detector_esp8266/fall_detector_esp8266.ino` in Arduino IDE, install the ESP8266 board package and the `FirebaseESP8266` library, then fill in your Wi-Fi and Firebase details at the top of the file.

> Keys and Wi-Fi details are not included in this repository.
