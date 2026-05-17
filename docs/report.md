# SmartCare Patient Billing System Report

## 1. Introduction

SmartCare Private Clinic currently uses a paper ledger and calculator to prepare patient bills. This creates risks such as calculation errors, slow record searching, damaged files, and no digital backup. The SmartCare Patient Billing System is a Java GUI application that computerizes the billing process and stores records digitally.

## 2. Purpose of the Application

The purpose of the system is to help reception staff capture patient visit information, select consultation and laboratory services, calculate accurate totals, save billing records, and retrieve old bills quickly by patient ID.

## 3. Classes Used and Main Methods

| Class / Interface | Purpose | Important Methods |
| --- | --- | --- |
| `Billable` | Interface for billable services. | `getDescription()`, `getCost()` |
| `Consultation` | Abstract superclass for consultation services. | `getDescription()`, `getCost()` |
| `GeneralCheckup`, `SpecialistVisit`, `EmergencyVisit` | Consultation subclasses showing inheritance and polymorphism. | Constructors set different prices. |
| `LabTest` | Enum for laboratory tests that all cost BWP 150. | `getDescription()`, `getCost()` |
| `Patient` | Encapsulates patient ID, name, age, and gender. | Getters and validation in constructor. |
| `BillingRecord` | Represents one transaction and calculates subtotal, VAT, and final total. | `getSubtotal()`, `getVat()`, `getTotal()`, `toReceipt()`, `toFileLine()`, `fromFileLine()` |
| `PatientRegistry` | Stores up to 20 current-session records in an array. | `addRecord()`, `getAllRecords()`, `searchByPatientIdOrName()`, `filterByGender()`, `countByConsultation()` |
| `RecordRepository` | Saves and searches `clinic_records.txt`. | `save()`, `findByPatientId()`, `loadAll()` |
| `PatientBillingSystemGUI` | Swing graphical user interface. | `main()`, form builders, calculate/save/search handlers |
| `ConsoleMenuApp` | Optional keyboard menu implementation. | `run()`, menu actions for adding, searching, filtering, and counting records |
| `SmartCareTest` | Self-contained test runner. | Tests billing calculations, file append/search, and registry features. |

## 4. OOP Principles Applied

- **Encapsulation:** Patient and billing data are private and accessed through getters.
- **Abstraction:** `Billable` defines the common behaviour of chargeable services.
- **Inheritance:** `GeneralCheckup`, `SpecialistVisit`, and `EmergencyVisit` inherit from `Consultation`.
- **Polymorphism:** Billing code can work with any `Consultation` subclass through the superclass/interface methods.
- **Modularisation:** GUI, console menu, domain model, file storage, and tests are separated into different classes.

## 5. Status Report: What Works

1. Patient information can be entered and validated.
2. Only one consultation type can be selected in the GUI because radio buttons are grouped.
3. Multiple lab tests can be selected and each adds BWP 150.
4. The bill automatically calculates subtotal, 14% VAT, and final total.
5. Records are appended to `clinic_records.txt` instead of overwriting old transactions.
6. Saved records can be searched by patient ID.
7. The console menu can display all records, filter by gender, show amounts owed, list lab tests, and count consultation types.

## 6. Status Report: What Does Not Work / Limitations

1. The program stores data in a text file, not a secured database.
2. There is no login system for receptionist or administrator access control.
3. It does not print official receipts directly to a printer.
4. It does not support editing or deleting incorrect saved records.
5. The current-session array is limited to 20 records, as required by the marking template.
6. The GUI does not display advanced analytics such as daily revenue charts.

## 7. Test Cases and Sample Outcomes

| Test Case | Sample Input | Expected Outcome |
| --- | --- | --- |
| 1. General checkup without lab tests | P001, General Checkup, no tests | Subtotal BWP 300, VAT BWP 42, total BWP 342 |
| 2. Specialist with two lab tests | P002, Specialist Visit, Blood Test, X-Ray | Subtotal BWP 800, VAT BWP 112, total BWP 912 |
| 3. Emergency with COVID test | P003, Emergency Visit, COVID Test | Subtotal BWP 1150, VAT BWP 161, total BWP 1311 |
| 4. Save two visits for the same patient | P100 saved twice | `clinic_records.txt` contains two lines and search returns both |
| 5. Search current records by name | Search `Amantle` | Matching patient record is displayed |
| 6. Filter by gender | Select MALE | Only male patient records are displayed |
| 7. Count consultation type | General Checkup | Total number of general checkup records is displayed |
| 8. Invalid age | Age `abc` | Error message requests a whole number |

## 8. Challenges

- Designing the system to satisfy both the GUI requirement and the console-menu marking rubric.
- Keeping billing calculations accurate while still making the classes easy to explain during a presentation.
- Storing historical records in a simple text file while allowing reliable search by patient ID.

## 9. Future Improvements

1. Replace the text file with a database such as SQLite or MySQL.
2. Add user accounts and role-based access control.
3. Add receipt printing and PDF export.
4. Add record editing with audit history.
5. Add backup and restore tools.
6. Add reports for daily revenue, common lab tests, and consultation statistics.
7. Add appointment scheduling.
8. Add medical aid / insurance capture.
9. Add input masks for patient IDs and phone numbers.
10. Add a dashboard for clinic management.

## 10. Conclusion

The SmartCare Patient Billing System improves billing accuracy, record retrieval, and digital storage for the clinic. It demonstrates object-oriented programming through separate classes, inheritance, interfaces, encapsulation, and modular design while meeting the required billing, saving, and searching functions.
