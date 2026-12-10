# PRO101 – Fitness Club Membership Management System

## Files
- `FitnessClubApp.java` – Java Swing GUI application.
- `FitnessClubAppTest.java` – automated fee-calculation tests.
- `PRO101_Assessment_1_Word.docx` – assessment report template and evidence checklist (complete the placeholders before submission).

## Fee assumptions — confirm with your lecturer
The supplied brief did not specify monthly plan prices. This version uses demonstration rates:
- Basic: $30/month
- Standard: $45/month
- Premium: $60/month
- Optional personal training: +$25/month

These are assumptions, not confirmed official club prices. The joining-fee option is not included in this version. Member records are stored in memory and are cleared when the application closes.

## Compile and run (PowerShell)
```powershell
javac FitnessClubApp.java FitnessClubAppTest.java
java FitnessClubApp
```

## Run automated tests
```powershell
java FitnessClubAppTest
```

The test class checks plan calculations, personal-training charges, the 36-month upper boundary, zero duration rejection and an unknown plan.

## Assessment evidence to complete
1. Add screenshots of the running GUI and actual test output to your report.
2. Add screenshots of the GitHub repository and commit history.
3. Insert your real repository URL in the report.
4. Complete the reflection using your own genuine development experience.
5. Confirm the membership rates and any other assumptions with your lecturer before submission.
