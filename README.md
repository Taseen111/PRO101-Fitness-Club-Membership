# PRO101 Assessment 3 — Fitness Club Membership Management System

Java Swing desktop application for member registration, validation, membership fee calculation and record management.

## Files
- `FitnessClubApp.java` — main Java Swing application.
- `FitnessClubAppTest.java` — automated fee-calculation tests.
- `PRO101_Assessment_3_Report.docx` — assessment report.

## Compile and run
```bash
javac FitnessClubApp.java FitnessClubAppTest.java
java FitnessClubApp
```

## Run automated tests
```bash
java -Djava.awt.headless=true FitnessClubAppTest
```

## Demonstration assumptions
- Basic: $35/month; Standard: $55/month; Premium: $75/month.
- Optional personal training: $25/month.
- Optional one-off joining fee: $30.
- Age range: 16–100; membership duration: 1–36 months.

These prices and validation limits are illustrative assumptions, not official fitness-club pricing. Member records are held in memory and are not persisted after the application closes.
