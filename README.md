# BFHL API – Chitkara Qualifier (Java / Spring Boot)

## Quick Start

```bash
# 1. Clone / unzip the project
cd bfhl

# 2. Edit your details in:
#    src/main/resources/application.properties
#    Set: app.user.full-name, app.user.dob, app.user.email, app.user.roll-number

# 3. Build
mvn clean package -DskipTests

# 4. Run
java -jar target/bfhl-1.0.0.jar

# 5. Test (local)
curl -X POST http://localhost:8080/bfhl \
     -H "Content-Type: application/json" \
     -d '{"data":["a","1","334","4","R","$"]}'
```

## Run Tests

```bash
mvn test
```

## Deploy to Render (free tier)

1. Push this project to a GitHub repository.
2. Go to https://render.com → New → Web Service.
3. Connect your repo.
4. Set **Build Command**: `mvn clean package -DskipTests`
5. Set **Start Command**: `java -jar target/bfhl-1.0.0.jar`
6. Add Environment Variables (or edit `application.properties` before pushing):
   - `APP_USER_FULL_NAME` → your name (lowercase, underscored)
   - `APP_USER_DOB`       → ddmmyyyy
   - `APP_USER_EMAIL`     → your email
   - `APP_USER_ROLL_NUMBER` → your roll number

## Deploy to Railway

```bash
# Install Railway CLI
npm i -g @railway/cli
railway login
railway init
railway up
```

## API

| Method | Route  | Description         |
|--------|--------|---------------------|
| POST   | /bfhl  | Process data array  |

### Sample Request

```json
{
  "data": ["a", "1", "334", "4", "R", "$"]
}
```

### Sample Response

```json
{
  "is_success": true,
  "user_id": "john_doe_17091999",
  "email": "john@xyz.com",
  "roll_number": "ABCD123",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

## Project Structure

```
bfhl/
├── pom.xml
├── Procfile                          ← Railway / Render start command
├── README.md
└── src/
    ├── main/
    │   ├── java/com/bfhl/
    │   │   ├── BfhlApplication.java           ← Entry point
    │   │   ├── config/
    │   │   │   └── WebConfig.java             ← CORS config
    │   │   ├── controller/
    │   │   │   └── BfhlController.java        ← POST /bfhl
    │   │   ├── dto/
    │   │   │   ├── BfhlRequest.java           ← Request DTO
    │   │   │   ├── BfhlResponse.java          ← Response DTO
    │   │   │   └── ErrorResponse.java         ← Error DTO
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   └── service/
    │   │       ├── BfhlService.java           ← Interface
    │   │       └── BfhlServiceImpl.java       ← Implementation
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/bfhl/
            ├── BfhlServiceImplTest.java       ← Unit tests
            └── BfhlControllerIntegrationTest.java ← Integration tests
```
