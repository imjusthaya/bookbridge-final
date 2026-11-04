# BookBridge SQL handoff

Owner of SQL writing/revisions: Amitie.
Owner of execution, database tests and Java/JDBC: Haya.
Documentation owner: Maxine.

The required output is database/schema.sql for the approved database engine.
No schema.sql is supplied in this pack because the engine and final data model are
not yet agreed. An empty placeholder would not be a usable schema.

## Confirm before drafting

- [ ] Database engine and version.
- [ ] New database/schema name and permissions needed to create it.
- [ ] Table names, columns, types and required/optional values.
- [ ] Primary keys, unique constraints, foreign keys and identifier generation.
- [ ] Allowed status values and rules required by final workflows.
- [ ] Which application-calculated values should be stored versus derived.

## Observed starting information

| Existing TSA2 model | Observed information |
| --- | --- |
| LibraryBook | ISBN, title, availability |
| Member | Member ID, name, membership subtype |
| LoanRecord | Loan number, member and book references, requested days, late days, outcome, reservation reference, estimated late charge |
| Reservation | Reservation number, member reference, book reference |

Before finalizing SQL, Haya must agree the data needed for issue/return, dates, current
status, reservation ordering/cancellation and final reports. The table above describes
existing Java source; it is not an approved relational schema. Decide which values
should be stored and which should be derived. Agree identifier generation and relationships.


## Handoff procedure

1. Haya gives Amitie the confirmed field/relationship list and database engine.
2. Amitie writes SQL with brief comments and a clear execution order.
3. Amitie commits or sends the editable schema.sql file to Haya.
4. Haya runs it in a fresh test database and checks the structure.
5. Haya implements the Java connection and save/read operations.
6. If the schema needs a correction, Haya sends the exact error/needed field change.
7. Amitie revises SQL; Haya reapplies the change appropriately and repeats the checks.

Haya handles database installation, SQL execution, connection configuration and testing.
Amitie's assignment does not include those tasks or writing the application JDBC classes.
Never run a destructive reset on records you need to preserve.

Handoff deadline: Nov 15, 2026. Plan B: Nov 16, 2026.
