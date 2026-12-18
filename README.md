# Personal Expense Splitter

A beginner-friendly Java CLI application built with Maven, tested with JUnit 5, and configured with Travis CI for continuous integration.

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
- **CI/CD:** Travis CI (`.travis.yml`)

## Project Structure

```text
personal-expense-splitter/
├── .gitignore
├── .travis.yml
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

3. **Run the application:**
   ```bash
   java -jar target/personal-expense-splitter-1.0.0.jar
   ```

## GitHub & Travis CI Setup

1. Create a new repository on GitHub (e.g., `personal-expense-splitter`).
2. Push this project to GitHub:
   ```bash
   git add .
   git commit -m "Initial commit: Personal Expense Splitter with Travis CI"
   git branch -M main
   git remote add origin https://github.com/<your-username>/personal-expense-splitter.git
   git push -u origin main
   ```
3. Sign in to [Travis CI](https://app.travis-ci.com/) with your GitHub account.
4. Enable the `personal-expense-splitter` repository in Travis CI.
5. Every `git push` to GitHub will trigger Travis CI to run `mvn clean test -B`.
Continuous Integration configured using Travis CI.
Testing Travis CI automatic build trigger.

