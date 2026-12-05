# HireSphere

Job & internship portal (HTML/CSS frontend + Java backend + MySQL).

## Requirements
- JDK 17 or newer (`java -version` and `javac -version` must work)
- MySQL running on localhost:3306

## Database settings
Default: user `root`, password `akshuu`, database `hiresphere`.
To change, edit `frontend/backend/src/DBConnection.java`
(or set env variables DB_USER / DB_PASSWORD / DB_NAME / DB_HOST / DB_PORT).
The database and the `students` table are created automatically.

## Run
1. Test DB connection (optional): `test-connection.bat` (Windows) or `./test-connection.sh`
2. Start the project: `run.bat` (Windows) or `./run.sh`
3. Open **http://localhost:8081** in the browser

Pages: Sign Up -> `signup.html`, Login -> `login.html`, after login -> `student-dashboard.html`.
