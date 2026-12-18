# Movie Management Full-Stack System (Jakarta EE + MySQL + Android)

A complete full-stack movie catalog management system consisting of a **MySQL** database, a **Jakarta EE 10 (JAX-RS)** RESTful backend service, and a native **Android** mobile client built with **Kotlin & Jetpack Compose**.

## Project Structure
- `database/moviedb_setup.sql` — MySQL database schema (`moviedb`) and seed data.
- `movie-rest-service/` — Java 17 / Jakarta EE 10 REST API (Maven WAR for GlassFish 7) with DAO pattern, JDBC MySQL integration, and CORS filter.
- `MovieAndroidApp/` — Native Android client built with Kotlin, Jetpack Compose (Material 3), MVVM, Coroutines, and Retrofit 2.

## REST API Endpoints (`/api/movies`)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/movies` | Add a new movie |
| `GET` | `/api/movies` | List all movies |
| `GET` | `/api/movies/{id}` | Find a movie by ID |
| `PUT` | `/api/movies/{id}` | Update a movie |
| `DELETE` | `/api/movies/{id}` | Delete a movie and return remaining records |

## Setup
1. **Database**: Execute `database/moviedb_setup.sql` on your MySQL server.
2. **Backend**:
   - Copy `movie-rest-service/src/main/resources/db.properties.example` to `db.properties` and set your MySQL credentials (or configure `DB_URL`, `DB_USER`, `DB_PASSWORD` environment variables).
   - Build with `mvn clean package` and deploy `target/movie-rest-service.war` to GlassFish 7.
3. **Android App**: Open `MovieAndroidApp/` in Android Studio, verify the API base URL, and run on an emulator or device.
