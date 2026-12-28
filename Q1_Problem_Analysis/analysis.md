# Q1: Problem analysis

## Inputs and outputs

| Input | Output |
|---|---|
| Patient details: ID, name, age, phone, category, severity for emergencies | Confirmation of registration, or the reason it was refused |
| Doctor details: ID, name, specialisation, fee, working hours, slot length | List of slots the doctor can offer |
| Booking request: patient, doctor, date and time | Appointment number, next free slot, or "no slot available" |
| Arrival at the desk | Token such as TBM-004 |
| Call for the next patient | Token to be seen next, by priority |
| Payment | Bill with amount, amount due and payment status |
| End of day | Daily summary of patients, appointments, tokens and money |

## Classes

| Class | Main attributes | Responsibility | Reason |
|---|---|---|---|
| Patient (abstract) | ID, name, age, phone | Holds identity and gives a priority | Every category shares these fields and checks |
| WalkInPatient, AppointmentPatient, EmergencyPatient | severity (emergency only) | Category-specific priority and booking rule | Priority and booking rules differ by category |
| Doctor | ID, name, specialisation, fee, slot times | Knows the slots and the fee | Fee and hours belong to the doctor, not to a booking |
| Appointment | number, patient, doctor, start, status | Ties one patient to one doctor and time | Without it a slot could not be cancelled or traced to a patient |
| Token | branch, number, patient, doctor, status | Represents one place in the queue | Exists for walk-ins too, so it cannot be part of Appointment |
| Bill | number, visit, amount, paid | Tracks what is owed and paid | Payment continues after the consultation has ended |
| FeePolicy | policy name, rate | Works out the fee | Fee rules will change, so they stay outside Bill and Patient |
| Service classes | lists of the objects above | Booking, queue, billing, summary | These rules need to look at many objects at once |

## Business rules

1. Token numbers start at 1 each day in each branch, rise by 1 and are never reused, even when a patient leaves.
2. A doctor has at most one appointment at a time. A patient cannot hold two appointments that overlap, even with different doctors.
3. Calling order: emergency (100 + 10 × severity), then senior citizen (+20), then booked patient (+10), then other walk-ins (0). On equal priority the lower token goes first.
4. A booked patient gets a token only on arrival, and only on the day of the appointment.
5. Seniors (60 and above) get 20% off. Emergency patients pay the fee plus Rs. 200, with no senior discount.
6. A visit is billed once, after the consultation. A payment cannot be more than the amount due.

## Assumptions

1. Token uniqueness: a token is identified by branch, date and number. The program is started once for each working day, so the counter begins again at 1.
2. Appointment conflicts: two appointments conflict if their times overlap by any amount. One may begin at the minute the previous one ends.
3. Emergency handling: an emergency patient is called next but does not interrupt a consultation already in progress.
4. A registration covers one visit. A patient whose category changes is registered again.
5. The centre closes from 13:00 to 14:00. The points, percentages and fees are values chosen for this assignment, not figures from a real centre.
