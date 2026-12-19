# Personal Expense Splitter — Web Edition

A beginner-friendly Java 17 + Spring Boot web application that splits one group expense equally and shows who should pay whom. Currency is displayed in Indian Rupees (₹).

## Features
- Enter participant names separated by commas or new lines.
- Enter the total expense in INR and select the participant who paid.
- Calculate each person's equal share.
- Generate a settlement report showing who pays whom.
- Validate invalid amounts, blank names, duplicate names, invalid participant counts and unknown payers.
- Automated tests with JUnit 5 and Spring Boot Test.
- CircleCI pipeline builds the application and runs tests on each GitHub push.

## Requirements
- Java 17
- Maven 3.8+
- (Optional) Docker

## Run locally
```bash
mvn clean verify
mvn spring-boot:run
```
Open http://localhost:8080 in your browser.

## Build an executable JAR
```bash
mvn clean package
java -jar target/personal-expense-splitter-1.0.0.jar
```

## Example
Participants: Asha, Rahul, Kiran  
Total expense: ₹900  
Paid by: Asha  

Each person's share: ₹300  
- Rahul pays Asha: ₹300
- Kiran pays Asha: ₹300

## Run with Docker
```bash
docker build -t personal-expense-splitter .
docker run --rm -p 8080:8080 personal-expense-splitter
```
Then open http://localhost:8080.

## CI/CD
CircleCI configuration is in `.circleci/config.yml`. On each push to the connected GitHub repository, CircleCI checks out the code, runs `mvn clean verify`, stores test results and archives the executable JAR. A `.travis.yml` file is also included for environments where Travis CI is used.

## Project structure
```text
src/
  main/
    java/com/expensesplitter/
      ExpenseSplitterWebApplication.java
      ExpenseController.java
      ExpenseCalculator.java
      Settlement.java
    resources/
      templates/
        index.html
        result.html
      static/css/style.css
  test/java/com/expensesplitter/
    ExpenseCalculatorTest.java
    ExpenseControllerTest.java
pom.xml
.circleci/config.yml
.travis.yml
Dockerfile
README.md
```
