# BookBridge

Status: repository preparation. Add and verify the existing TSA2 application under app/.
No final application, schema or database connection is implemented by this preparation pack.

## Team

- Haya: Java, UI/UX, running SQL, JDBC integration, build and database checks.
- Maxine: BookBridge tests, documentation, traceability, diagrams and evidence.
- Amitie: write and revise database/schema.sql. Haya executes and tests it.

## Locations

| Path | Purpose |
| --- | --- |
| app/ | Verified working NetBeans application; source and build files go here |
| database/ | Amitie's schema.sql and the agreed schema handoff notes |
| config/ | Placeholder connection example; real db.properties remains local |
| docs/PROGRESS.md | Current project state, versions, next action and open issues |
| docs/NEW_CHAT_CONTEXT.md | Starting context for the separate project conversation |
| docs/requirements/BookBridge_Integrated_Final_Project.pdf | Original project brief; apply the no-defense clarification |
| docs/milestones/ | Genuine TSA milestone evidence as work is completed |

## Build and run

Exact instructions are pending verification of Haya's working project.
Open app/ as an existing NetBeans project, select its actual JDK and use Clean and Build.
Current TSA2 main class from the uploaded source: `bookbridge_tsa2.BookBridge_TSA2`.
Current TSA2 test-runner class: `bookbridge_tsa2.TSA2TestRunner`.
Run only after the source has been added and compilation succeeds.

## Database

Use the instructor-approved relational database and matching JDBC driver.
The engine and connection details have not yet been supplied. Record them in PROGRESS.md.
config/db.example.properties is a proposed template; the existing Java source does not
automatically load it. Haya will implement and document that configuration when adding JDBC.

## Final deliverables

Runnable source/build package, schema.sql, optional seed data, README PDF/DOCX,
15+ documented final tests, traceability matrix, UML/architecture and data-flow diagrams,
TSA1–TSA4 evidence, clean-build proof and restart-persistence proof.
The professor confirmed there is no defense. Retain any separately required written
reflection unless the professor also removes that requirement.

Initial completion: Nov 21, 2026. Plan B: Nov 23. Submission: Nov 24.
These preparation files do not count as completed project tests or milestone evidence.
