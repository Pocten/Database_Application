# Database_Application

Semester work for DBS (database systems): a JavaFX window over three tables (patients, psychiatrists, examinations).
Patients can be created, changed and deleted; examinations can be created and deleted; psychiatrists are read only.

## Run

Needs JDK 25 and Maven.

```bash
mvn compile exec:java
```

Without any settings the data is kept in an embedded database in `~/.psychiatric-hospital`, and three demo
psychiatrists are added on the first start.

### PostgreSQL instead

```bash
export DB_PASSWORD=choose-one
docker compose up -d
DB_URL=jdbc:postgresql://localhost:5432/hospital DB_USER=hospital mvn compile exec:java
```

## Tests

`mvn test` drives the real window through its buttons (on a server without a screen: `xvfb-run -a mvn test`).

## Input rules

- names: letters of any language, spaces, hyphens, apostrophes; a city may carry a number ("Praha 6")
- date `YYYY-MM-DD`, today or later; time `HH:MM`, 00:00 to 23:59
- the birth number is unique
- a field with a wrong value gets a red frame
