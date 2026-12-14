#include <Wire.h>
#include <ESP8266WiFi.h>
#include <FirebaseESP8266.h>

// Firebase configuration
#define FIREBASE_HOST "YOUR_PROJECT-default-rtdb.firebasedatabase.app"
#define FIREBASE_AUTH "YOUR_FIREBASE_DATABASE_SECRET"

// WiFi configuration
#define WIFI_SSID "YOUR_WIFI_NAME"
#define WIFI_PASSWORD "YOUR_WIFI_PASSWORD"

// Pin configuration
#define BUZZER_PIN 14

FirebaseData firebaseData;
const int MPU_addr = 0x68;
int16_t AcX, AcY, AcZ, Tmp, GyX, GyY, GyZ;
float ax = 0, ay = 0, az = 0, gx = 0, gy = 0, gz = 0;
boolean fall = false;
boolean trigger1 = false;
boolean trigger2 = false;
boolean trigger3 = false;
byte trigger1count = 0;
byte trigger2count = 0;
byte trigger3count = 0;
int angleChange = 0;

void setup() {
  Serial.begin(115200);
  Wire.begin();
  Wire.beginTransmission(MPU_addr);
  Wire.write(0x6B);
  Wire.write(0);
  Wire.endTransmission(true);
  pinMode(BUZZER_PIN, OUTPUT);
  digitalWrite(BUZZER_PIN, HIGH);
  Serial.println("Initialized MPU-6050");

  connectToWiFi();

  Firebase.begin(FIREBASE_HOST, FIREBASE_AUTH);
  Firebase.reconnectWiFi(true);
}

void loop() {
  mpu_read();
  ax = (AcX - 2050) / 16384.00;
  ay = (AcY - 77) / 16384.00;
  az = (AcZ - 1947) / 16384.00;
  gx = (GyX + 270) / 131.07;
  gy = (GyY - 351) / 131.07;
  gz = (GyZ + 136) / 131.07;

  float Raw_Amp = pow(pow(ax, 2) + pow(ay, 2) + pow(az, 2), 0.5);
  int Amp = Raw_Amp * 10;

  Serial.println(Amp);

  if (Amp <= 2 && !trigger2) {
    trigger1 = true;
    Serial.println("TRIGGER 1 ACTIVE");
    if (Firebase.setString(firebaseData, "/Trigger/Trigger_1", "TRIGGER 1 ACTIVE")) {
      Serial.println("TRIGGER 1 ACTIVE. Data sent to Firebase.");
    } 
    else {
      Serial.println("Failed to send data to Firebase.");
    }
  }

  if (trigger1) {
    trigger1count++;
    if (Amp >= 12) {
      trigger2 = true;
      Serial.println("TRIGGER 2 ACTIVE");
      trigger1 = false;
      trigger1count = 0;
      if (Firebase.setString(firebaseData, "/Trigger/Trigger_2", "TRIGGER 2 ACTIVE")) {
        Serial.println("TRIGGER 2 ACTIVE. Data sent to Firebase.");
      } 
      else {
        Serial.println("Failed to send data to Firebase.");
      }
    }
  }

  if (trigger2) {
    trigger2count++;
    angleChange = pow(pow(gx, 2) + pow(gy, 2) + pow(gz, 2), 0.5);
    Serial.println(angleChange);
    if (angleChange >= 30 && angleChange <= 400) {
      trigger3 = true;
      trigger2 = false;
      trigger2count = 0;
      Serial.println(angleChange);
      Serial.println("TRIGGER 3 ACTIVE");
      if (Firebase.setString(firebaseData, "/Trigger/Trigger_3", "TRIGGER 3 ACTIVE")) {
        Serial.println("TRIGGER 3 ACTIVE. Data sent to Firebase.");
      } 
      else {
        Serial.println("Failed to send data to Firebase.");
      }
    }
  }

  if (trigger3) {
    trigger3count++;
    if (trigger3count >= 10) {
      angleChange = pow(pow(gx, 2) + pow(gy, 2) + pow(gz, 2), 0.5);
      Serial.println(angleChange);

      if (angleChange >= 0 && angleChange <= 10) {
        fall = true;
        trigger3 = false;
        trigger3count = 0;
        Serial.println(angleChange);
      } 
      else {
        trigger3 = false;
        trigger3count = 0;
        Serial.println("TRIGGER 3 DEACTIVATED");

        if (Firebase.setString(firebaseData, "/Trigger/Trigger_3", "TRIGGER 3 DEACTIVATED")) {
          Serial.println("TRIGGER 3 DEACTIVATED. Data sent to Firebase.");
        } else {
          Serial.println("Failed to send data to Firebase.");
        }
      }
    }
  }

  if (fall) {
    if (Firebase.setString(firebaseData, "/kejatuhan", "Fall detected with impact!")) {
      Serial.println("Fall detected. Data sent to Firebase.");
      // You can add additional actions to take when a fall is detected here.
      digitalWrite(BUZZER_PIN, LOW);
      delay(2000);
      digitalWrite(BUZZER_PIN, HIGH);
      fall = false;
    } 
    else {
      Serial.println("Failed to send data to Firebase.");
    }
  }

  if (trigger2count >= 6) {
    trigger2 = false;
    trigger2count = 0;
    Serial.println("TRIGGER 2 DEACTIVATED");
    if (Firebase.setString(firebaseData, "/Trigger/Trigger_2", "TRIGGER 2 DEACTIVATED")) {
          Serial.println("TRIGGER 2 DEACTIVATED. Data sent to Firebase.");
        } else {
          Serial.println("Failed to send data to Firebase.");
  }

  if (trigger1count >= 6) {
    trigger1 = false;
    trigger1count = 0;
    Serial.println("TRIGGER 1 DEACTIVATED");
    if (Firebase.setString(firebaseData, "/Trigger/Trigger_1", "TRIGGER 1 DEACTIVATED")) {
          Serial.println("TRIGGER 1 DEACTIVATED. Data sent to Firebase.");
        } else {
          Serial.println("Failed to send data to Firebase.");
  }
  }

  delay(100);
}
}
void mpu_read() {
  Wire.beginTransmission(MPU_addr);
  Wire.write(0x3B);
  Wire.endTransmission(false);
  Wire.requestFrom(MPU_addr, 14, true);
  AcX = Wire.read() << 8 | Wire.read();
  AcY = Wire.read() << 8 | Wire.read();
  AcZ = Wire.read() << 8 | Wire.read();
  Tmp = Wire.read() << 8 | Wire.read();
  GyX = Wire.read() << 8 | Wire.read();
  GyY = Wire.read() << 8 | Wire.read();
  GyZ = Wire.read() << 8 | Wire.read();
  delay(700);
}

void connectToWiFi() {
  Serial.print("Connecting to Wi-Fi");
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(500);
  }

  Serial.println("\nConnected to Wi-Fi");
  Serial.print("IP Address: ");
  Serial.println(WiFi.localIP());
}