# Java Function Library

Java Function Library is a small terminal application that demonstrates a generic CRUD layer built with Java and JDBC. The project uses reflection to map Java objects to SQL tables, so the same DAO logic can be reused for multiple models.

At the moment, the sample domain object is `Users`, but the structure is designed to be extended to other entities that follow the same naming and field conventions.

## Features

- Generic save, update, delete, find, findById, and findAll operations
- Reflection-based mapping between model fields and database columns
- PostgreSQL database connection helper
- Simple console entry point with no graphical interface

## Project Structure

```text
Main.java
dao/
	GenericDao.java
models/
	Users.java
services/
	UsersServices.java
utils/
	DBConnection.java
	GeneralisationUtils.java
lib/
	postgresql-42.7.11.jar
script-base/
	001-init.sql
	002-seeder.sql
run.sh
```

## Requirements

- Java 21 or newer
- PostgreSQL running locally on port `5432`
- A database named `frameworktest`
- PostgreSQL credentials matching the values in `utils/DBConnection.java`

## Database Setup

The provided SQL scripts create and seed the database.

Run the initialization script first:

```bash
psql -U postgres -f script-base/001-init.sql
```

Then load the seed data:

```bash
psql -U postgres -d frameworktest -f script-base/002-seeder.sql
```

The `users` table is expected to have this shape:

```sql
CREATE TABLE users (
		id SERIAL PRIMARY KEY,
		name VARCHAR(100) NOT NULL,
		email VARCHAR(100) NOT NULL UNIQUE
);
```

## Configuration

Update `utils/DBConnection.java` if your PostgreSQL instance uses different connection settings.

```java
String database = "frameworktest";
String URL = "jdbc:postgresql://localhost:5432/" + database;
String USER = "postgres";
String PASSWORD = "postgres";
```

## Build and Run

You can compile and run the project using the provided script:

```bash
./run.sh
```

If you prefer to run the commands manually:

```bash
javac -d ./bin -cp "lib/*:." Main.java */*.java
java -cp "./bin:lib/*" Main
```

## Example Usage

The `Main` class currently creates a sample `Users` object and calls `UsersServices.findAll()`.

Typical service calls look like this:

```java
Users user = new Users(null, "Jack", "jack@example.com");
UsersServices.save(user);
Users found = UsersServices.findById(1);
UsersServices.update(user);
UsersServices.delete(user);
List<Users> users = UsersServices.findAll();
```

## How It Works

- `services/UsersServices.java` exposes a simple service layer for the `Users` model.
- `dao/GenericDao.java` implements the generic CRUD logic.
- `utils/GeneralisationUtils.java` provides helper methods used to derive column names and map fields.
- `utils/DBConnection.java` creates the PostgreSQL connection.

## Notes

- The project uses reflection, so model classes should expose a no-argument constructor, fields named like their database columns, and standard getters/setters.
- The DAO currently expects the table name to be the model name with a lowercase first letter, for example `Users` maps to `users`.
- `id` is treated as an auto-generated primary key when saving new rows.

## Next Step

To extend the library, add a new model class and a matching service wrapper that reuses `GenericDao` in the same way as `UsersServices`.
