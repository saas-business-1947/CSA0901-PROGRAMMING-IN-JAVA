# Community Health-Centre Appointment and Queue Management System

| | |
|---|---|
| Name | AMAL RAJ R |
| Register number | 192365040 |
| Course | CSA09 Programming in Java |
| Work | Assignment 1, CO1 |
| Java version | Developed on OpenJDK 21. Compiles for Java 11 and above. No external libraries |

## Assignment document

- [Assignment1_Report_192365040.docx](Assignment1_Report_192365040.docx) (Word)
- [Assignment1_Report_192365040.pdf](Assignment1_Report_192365040.pdf) (opens in the browser)

## Folders and results

| Folder | Contents | Result |
|---|---|---|
| `Q1_Problem_Analysis` | Classes, business rules, assumptions | 5 entities, 6 rules, 5 assumptions |
| `Q2_Data_Representation` | Data types, jagged arrays, validation | 2 of 8 rows accepted. `double` total is wrong, `int` token overflows |
| `Q3_Decision_Iteration` | Pseudocode and its Java version | 8 slot cases, 8 patients called in the right order |
| `Q4_Classes_Constructors` | Patient, Doctor, Appointment, Bill | 6 invalid states rejected |
| `Q5_Static_LifeCycle` | Static members, garbage collection | One static counter mixes two branches. One object per branch fixes it |
| `Q6_Inheritance` | Patient hierarchy and UML | The parent constructor runs first |
| `Q7_Polymorphism` | Overriding, overloading, `equals`, `hashCode` | Fee depends on the object, not on the variable type |
| `Q8_Abstraction_Interfaces` | One abstract class, three interfaces | Patient implements two interfaces |
| `Q9_Encapsulation_Packages` | model, service and app packages | 45 of 45 tests pass |
| `Q10_Integrated_System` | Q9 plus tele-consultation and subsidised fee | The same 45 tests and 24 new ones pass |

## How to run

**Q2 to Q8.** Go into the folder, compile, and run the class that has `main`:

```
cd Q2_Data_Representation
javac -d out *.java
java -cp out DataRepresentation
```

| Folder | Main class |
|---|---|
| Q2 | `DataRepresentation` |
| Q3 | `SlotAndQueue` |
| Q4 | `ClassesDemo` |
| Q5 | `StaticDemo` |
| Q6 | `HierarchyDemo` |
| Q7 | `PolymorphismDemo` |
| Q8 | `InterfacesDemo` |

The expected output is in `output.txt` in each folder.

**Q9 and Q10.** These commands work on Windows, Linux and macOS:

```
cd Q10_Integrated_System
javac -d out src/healthcentre/model/*.java src/healthcentre/service/*.java src/healthcentre/app/*.java test/healthcentre/test/*.java
java -cp out healthcentre.app.HealthCentreApp 2027-01-04 TBM input/day1.txt
java -cp out healthcentre.app.HealthCentreApp 2027-01-04 TBM input/day2_extension.txt
java -cp out healthcentre.test.CoreTest
java -cp out healthcentre.test.ExtensionTest
```

Leave out the file name to type commands at the keyboard. An empty line ends the program.
On Linux or macOS, `./run.sh` does all of this and also compares Q10 with Q9.

## Commands

| Command | Example |
|---|---|
| Add a doctor | `DOCTOR,D01,Dr. Anitha,General,250.00,09:00,12:00,15` |
| Register a patient | `PATIENT,WALKIN,P101,Meena Sundaram,34,9000000001` |
| | `PATIENT,APPOINTMENT,P102,Kasim Rahman,67,9000000002` |
| | `PATIENT,EMERGENCY,P104,Ravi Shankar,52,9000000004,3` |
| Book a time, or the next free slot | `BOOK,P102,D01,2027-01-04T09:30` or `BOOKNEXT,...` |
| Cancel a booking | `CANCEL,1` |
| Give a token | `TOKEN,P101,D01` (walk-in, emergency) or `CHECKIN,1` (booking number) |
| Call the next patient, or remove one | `NEXT,D01` or `LEAVE,2` |
| Bill a token and take a payment | `BILL,1` and `PAY,1,250.00` |
| Tele-consultation (Q10) | `BOOKTELE,P201,D01,2027-01-04T09:00,https://meet.example/p201`, `TELEDONE,1`, `BILLTELE,1` |
| Subsidy card (Q10) | `SUBSIDY,P202,SUB100202` |
| Daily summary | `SUMMARY` |

All patients, doctors, phone numbers and fees are made up for testing.
