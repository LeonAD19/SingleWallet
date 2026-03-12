# JWT Unit Tests

Unit tests for the JWT security layer. Tests are written with **JUnit 5** and **Mockito**.

---

## Test Files

| File | What it tests |
|---|---|
| `JwtFilterTest.java` | HTTP filter logic — validates Bearer tokens on incoming requests |
| `JwtServiceTest.java` | JWT token generation and validation logic |
| `SecurityConfigTest.java` | BCrypt password encoder bean behavior |

---

## Prerequisites

- Java 17+
- Run all commands from the **project root** (`4398_Group6/`)

---

## Running the Tests

### Run all 3 JWT tests together

**Bash (Git Bash):**
```bash
./mvnw test -Dtest="JwtFilterTest,JwtServiceTest,SecurityConfigTest"
```

**CMD (Windows Command Prompt):**
```cmd
mvnw.cmd test -Dtest="JwtFilterTest,JwtServiceTest,SecurityConfigTest"
```

---

### Run each test individually

**JwtFilterTest**
```bash
./mvnw test -Dtest=JwtFilterTest
```
```cmd
mvnw.cmd test -Dtest=JwtFilterTest
```

**JwtServiceTest**
```bash
./mvnw test -Dtest=JwtServiceTest
```
```cmd
mvnw.cmd test -Dtest=JwtServiceTest
```

**SecurityConfigTest**
```bash
./mvnw test -Dtest=SecurityConfigTest
```
```cmd
mvnw.cmd test -Dtest=SecurityConfigTest
```

---

### Run all tests in the config package

**Bash:**
```bash
./mvnw test -Dtest="com.GroupSix.SingleWallet.config.*"
```

**CMD:**
```cmd
mvnw.cmd test -Dtest="com.GroupSix.SingleWallet.config.*"
```

---

## Viewing Results

Reports are generated after each run in:

```
target/surefire-reports/
```

Relevant files:
- `com.GroupSix.SingleWallet.config.JwtFilterTest.txt`
- `com.GroupSix.SingleWallet.config.JwtServiceTest.txt`
- `com.GroupSix.SingleWallet.config.SecurityConfigTest.txt`

---

## Notes

- No running server needed — these are pure unit tests using Mockito mocks.
- No database connection required.
