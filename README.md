# SmartCare Patient Billing System

A Java Swing application for SmartCare Private Clinic in Francistown. It replaces the clinic's manual paper-based billing workflow with a GUI-based system that captures patient details, calculates bills accurately, saves historical records, and searches records by patient ID.

## Features

- Captures patient name, ID, age, and gender.
- Allows one consultation type per visit:
  - General Checkup: BWP 300
  - Specialist Visit: BWP 500
  - Emergency Visit: BWP 1000
- Allows optional laboratory tests:
  - Blood Test: BWP 150
  - X-Ray: BWP 150
  - COVID Test: BWP 150
- Calculates subtotal, 14% VAT, and final total.
- Appends every transaction to `clinic_records.txt`.
- Searches saved billing records by patient ID.
- Includes an optional console menu version for keyboard-driven rubric demonstrations.

## Project Structure

```text
src/smartcare/        Java source files
test/                Self-contained Java test runner
docs/report.md       Brief assignment report with testing notes
clinic_records.txt   Created at runtime when records are saved
```

## How to Compile

```bash
mkdir -p out
javac -d out src/smartcare/*.java test/SmartCareTest.java
```

## How to Run the GUI

```bash
java -cp out smartcare.App
```

## How to Run the Console Menu

```bash
java -cp out smartcare.ConsoleMenuApp
```

## How to Run Tests

```bash
java -cp out SmartCareTest
```

## Notes for Students

Create your own patient inputs during demonstrations. Do not share generated `clinic_records.txt` files, because the assignment requires students to use their own datasets.
