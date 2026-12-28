# Programming in Java

Core Java and object-oriented programming, worked out through one project: an appointment and queue system for a community health centre.

| | |
|---|---|
| Name | AMAL RAJ R |
| Register number | 192365040 |
| Course | CSA09 Programming in Java |
| Work | Assignment 1, CO1 |
| Java version | Developed on OpenJDK 21, compiles for Java 11 and above |
| Libraries | Java standard library only |

**Assignment document:** [PDF](Assignment1_Report_192365040.pdf) | [Word](Assignment1_Report_192365040.docx)

## Java concepts and where they are used

| Java concept | Where to look |
|---|---|
| Data types, `BigDecimal`, `LocalDateTime`, `enum` | [Q2 DataRepresentation.java](Q2_Data_Representation/DataRepresentation.java) |
| Jagged arrays | [Q2 DataRepresentation.java](Q2_Data_Representation/DataRepresentation.java) |
| `if`, `switch`, `for`, `break`, `continue`, `return` | [Q3 SlotAndQueue.java](Q3_Decision_Iteration/SlotAndQueue.java) |
| Classes, objects, constructor overloading, `this`, `super` | [Q4 ClassesDemo.java](Q4_Classes_Constructors/ClassesDemo.java) |
| `static` members, references, garbage collection | [Q5 StaticDemo.java](Q5_Static_LifeCycle/StaticDemo.java) |
| Inheritance and constructor order | [Q6 HierarchyDemo.java](Q6_Inheritance/HierarchyDemo.java) |
| Overriding, overloading, polymorphism, `equals`, `hashCode` | [Q7 PolymorphismDemo.java](Q7_Polymorphism/PolymorphismDemo.java) |
| Abstract classes, interfaces, `default` and `static` interface methods | [Q8 InterfacesDemo.java](Q8_Abstraction_Interfaces/InterfacesDemo.java) |
| Packages, access modifiers, encapsulation | [Q9 source](Q9_Encapsulation_Packages/src/healthcentre) |
| Exceptions, collections, the complete application | [Q10 source](Q10_Integrated_System/src/healthcentre) |

## Java in this project

**Encapsulation.** The field is private and the only way to change it is a method that checks the value first.

```java
public final void setAge(int age) {
    this.age = Validate.range(age, 0, 120, "Age");
}
```

**Inheritance and overriding.** A booked patient keeps the general rule and adds 10 points to it.

```java
public class AppointmentPatient extends Patient {
    @Override public int calculatePriority() { return super.calculatePriority() + BOOKING_POINTS; }
}
```

**Polymorphism.** One loop works for every kind of patient. Java picks the right `calculateFee` while the program runs.

```java
Patient[] today = {
    new WalkInPatient("P101", 34),
    new AppointmentPatient("P102", 67),
    new EmergencyPatient("P103", 70)
};
for (Patient p : today) {
    System.out.println(p + ": fee " + p.calculateFee(base)
            + ", fee with lab charge " + p.calculateFee(base, lab));
}
```

**Interfaces.** A new fee rule is a new class. The billing code that chooses a rule does not change.

```java
public interface FeePolicy {
    String getName();
    boolean appliesTo(Patient patient);
    BigDecimal feeFor(BigDecimal consultationFee);
}
```

**Two Java traps, shown by the Q2 program**

| Trap | Result | Fix |
|---|---|---|
| Adding 250.10 a thousand times with `double` | 250100.00000000402 | `BigDecimal` gives 250100.00 |
| `20270104 * 1000 + 7` stored in an `int` | -1204732473 | `long` gives 20270104007 |

## Package structure (Q9 and Q10)

```
healthcentre
├── model      Patient, Doctor, Appointment, Token, Bill
├── service    booking, queue, billing, fee policies, daily summary
└── app        HealthCentreApp (main), CommandRunner
```

`app` uses `service` and `model`, `service` uses `model`, and `model` uses neither.

## Compile and run

Install JDK 11 or above and check it with `java -version`.

**Q2 to Q8:** go into the folder, compile, and run the class that has `main`.

```
cd Q2_Data_Representation
javac -d out *.java
java -cp out DataRepresentation
```

Main classes: Q2 `DataRepresentation`, Q3 `SlotAndQueue`, Q4 `ClassesDemo`, Q5 `StaticDemo`, Q6 `HierarchyDemo`, Q7 `PolymorphismDemo`, Q8 `InterfacesDemo`.

**Q10, the complete application:**

```
cd Q10_Integrated_System
javac -d out src/healthcentre/model/*.java src/healthcentre/service/*.java src/healthcentre/app/*.java test/healthcentre/test/*.java
java -cp out healthcentre.app.HealthCentreApp 2027-01-04 TBM input/day1.txt
java -cp out healthcentre.app.HealthCentreApp 2027-01-04 TBM input/day2_extension.txt
java -cp out healthcentre.test.CoreTest
java -cp out healthcentre.test.ExtensionTest
```

Q9 is compiled in the same way and has `input/day1.txt` and `CoreTest`. The files in `input/` show every command the application accepts. Leave out the file name to type commands at the keyboard.

## Result for each question

| Question | Result |
|---|---|
| [Q1](Q1_Problem_Analysis/analysis.md) Problem analysis | 5 entities, 6 business rules, 5 assumptions |
| Q2 Data types and arrays | 2 of 8 input rows accepted, 6 rejected with a reason |
| Q3 Decisions and loops | 8 slot cases run, 8 patients called in priority order |
| Q4 Classes and constructors | 6 invalid states rejected |
| Q5 Static members | One static counter mixes two branches, one counter object per branch fixes it |
| Q6 Inheritance | The parent constructor runs before the child constructor |
| Q7 Polymorphism | The fee depends on the object, not on the variable type |
| Q8 Interfaces | `Patient` implements two interfaces |
| Q9 Packages and encapsulation | 45 of 45 tests pass |
| Q10 Integrated system | The same 45 tests and 24 new ones pass |

All patients, doctors, phone numbers and fees are made up for testing.
