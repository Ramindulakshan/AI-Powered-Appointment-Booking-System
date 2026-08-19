# Local Setup (No Docker)

Install Java 21, MongoDB Community Edition or Atlas, Node.js 22+, npm, and FVM.
The backend includes Maven Wrapper, so global Maven is optional.

```bash
java -version
mongod --version
node --version
fvm --version
cd mobile
fvm install
fvm flutter doctor
```

Copy the documented configuration variables into your local secret store or the
ignored `backend/.env` file. Spring Boot loads that file automatically when it
is started from `backend/` (the root script changes to that directory). Never
commit it.

The MongoDB URI is a connection address; it does not start the database server.
Start `mongod` first and verify that port 27017 is listening:

```bash
mongod --dbpath ./mongodb-data --bind_ip 127.0.0.1 --port 27017
nc -vz 127.0.0.1 27017
```

Then start each client:

```bash
export BOOTSTRAP_ADMIN_EMAIL=admin@example.com
export BOOTSTRAP_ADMIN_PASSWORD='choose-a-long-local-password'
./scripts/run-backend.sh
./scripts/run-admin.sh
./scripts/run-mobile.sh
```

Every Flutter/Dart project command must use `fvm flutter` or `fvm dart`. Android
emulators normally reach the host through `10.0.2.2`; iOS simulators and web use
`127.0.0.1`.
