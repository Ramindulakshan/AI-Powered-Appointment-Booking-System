# Appointment Booking Mobile

Flutter customer application. All Flutter commands must run through FVM.

```sh
fvm install 3.44.6
fvm flutter pub get
fvm flutter run --dart-define=API_BASE_URL=http://localhost:8080/api/v1
fvm flutter test
fvm flutter analyze
```

On Android emulator use `http://10.0.2.2:8080/api/v1`. The app requires a reachable
backend and does not substitute demo booking or authentication data.
