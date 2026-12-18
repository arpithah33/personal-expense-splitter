# Personal Expense Splitter

A beginner-friendly Java CLI application built with Maven, tested with JUnit 5, automated with CircleCI (and Travis CI), and containerized with Docker.

## Features

- Enter participant names for a group expense
- Enter the total expense amount and who paid
- Split the expense equally among all participants
- Calculate how much each participant owes
- Generate a clear summary and settlement report (who pays whom)
- Validate inputs (negative/zero amounts, empty names, duplicate names, invalid participant counts, and unknown payer)

## Tech Stack

- **Language:** Java 17
- **Build Tool:** Maven
- **Testing:** JUnit 5 (`junit-jupiter`)
- **CI/CD:** CircleCI (`.circleci/config.yml`) & Travis CI (`.travis.yml`)
- **Containerization:** Docker (`Dockerfile`)

## Project Structure

```text
personal-expense-splitter/
├── .circleci/
│   └── config.yml
├── .dockerignore
├── .gitignore
├── .travis.yml
├── Dockerfile
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── expensesplitter/
    │               ├── ExpenseCalculator.java
    │               ├── ExpenseSplitterApp.java
    │               └── Settlement.java
    └── test/
        └── java/
            └── com/
                └── expensesplitter/
                    └── ExpenseCalculatorTest.java
```

## Local Setup & Execution

1. **Run unit tests:**
   ```bash
   mvn clean test
   ```

2. **Package the JAR:**
   ```bash
   mvn clean package
   ```

3. **Run the application locally:**
   ```bash
   java -jar target/personal-expense-splitter-1.0.0.jar
   ```

## Docker Execution

1. **Build the Docker image:**
   ```bash
   docker build -t personal-expense-splitter .
   ```

2. **Run the interactive CLI container:**
   ```bash
   docker run -it --rm personal-expense-splitter
   ```

## CircleCI Setup

1. Push this repository (including `.circleci/config.yml`) to GitHub.
2. Open [CircleCI](https://app.circleci.com/), sign in with GitHub, and follow `arpithah33/personal-expense-splitter`.
3. Every push to `main` automatically runs `mvn clean test -B`, packages the JAR, and publishes JUnit test results and the `.jar` artifact.
