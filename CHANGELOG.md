# BookBridge release notes

The newest version is first. The version also shows in the footer of the program. Evidence numbers (E-xxx) point to the screenshots in the evidence log.

## Coming next

Not released yet.

- **Footer:** show "Version 1.2.3" (set `APP_VERSION` in `ui/Theme.java`, then Clean and Build).
- [Add any other fixes from the team's final testing, with the test number.]

## BookBridge 1.2.3

24 November 2026

The light and dark mode switch moved to Settings, the rules window has a clearer layout, and there is now a user guide.

### Changes

- **Settings:** the Light mode / Dark mode button is no longer in the top bar. It is now under Settings (the gear at the bottom of the sidebar).
- **Help > Rules in effect:** now shown in cards with tables, numbered steps and colored outcomes, instead of plain text.

### New

- **Help > User guide:** step-by-step help for each screen, with a short "if something looks wrong" section. It stays open while you use the program.

## BookBridge 1.2.2

23 November 2026

Adding or editing a book now tells you when the number of copies is not valid.

### Fixes

- **Books > Add Book:** typing 0, a negative number or text in Copies used to be quietly changed to 1, and the book was saved. A warning now appears and nothing is saved.
- **Books > Update:** the same check now applies when you change the number of copies of an existing book.
- Found in the retest of BB-T09 by Maxine.

## BookBridge 1.2.1

19 November 2026

The dark mode background is now a neutral near-black.

### Changes

- **Dark mode:** the background is #171719, with matching neutral cards, lines, table stripes, header and footer.
- The green sidebar, selection colour and buttons stay the same.

## BookBridge 1.2.0

17 November 2026

Light and dark mode, an app icon and ready-made sample data.

### New

- **Light and dark mode:** a button in the top bar switches between them, and the program remembers your choice.
- **App icon:** shown on the window, the task bar and the sidebar, with a light and a dark version.
- **Sample data:** `seed_data.sql` adds 15 members, 14 books, 22 loans and 6 reservations, all with made-up names.

Evidence: E-027 to E-029, E-032, E-034.

## BookBridge 1.1.0

17 November 2026

BookBridge now keeps its data in a MariaDB database, so records are still there after you close the program.

### New

- **Database storage:** all data is saved through JDBC (`JdbcLibraryRepository`). The in-memory version stays for tests and as a temporary fallback.
- **Setup:** `DbConfig` reads your own `db.properties` file, which is never stored in Git. A cleaned `schema.sql` creates the database and tables with foreign keys and CHECK rules.
- **Safety:** SQL is parameterized, and loans, returns and the reservation queue run as transactions with affected-row checks.
- **Start-up check:** if the database cannot be reached, the window title says TEMPORARY memory.
- **Test tools:** `DbCheck` checks the connection, and `DbTestRunner` runs 12 tests against the real database.

### Fixes

- **Database stopped:** you now see a readable message, and the program recovers without a restart once the database is started again.

Evidence: E-016 to E-018, E-025.

## BookBridge 1.0.0

9 November 2026

BookBridge was redesigned into layers with new screens.

### New

- **Layers:** model, exception, repository, service and ui.
- **Screens:** Dashboard, Books, Members, Circulation and Report.

### Changes

- All data is kept in memory, so it is lost when the program closes.
- 60 source files. ServiceTestRunner passes 27 tests and TSA2TestRunner passes 7.

Evidence: E-013 to E-015.

## BookBridge 0.3.0

6 November 2026

The TSA2 build grew to 38 source files. ServiceTestRunner passes 27 tests and TSA2TestRunner passes 7.

Evidence: E-007 to E-009.

## BookBridge 0.2.0

5 November 2026

The TSA2 build with TSA2TestRunner (7 passed) and ServiceTestRunner.

Evidence: E-001 to E-003.

## BookBridge 0.1.0

[Date]

[TSA1 starting version: fill in from the TSA1 submission.]

[Add TSA3 and TSA4 changes here when they are assessed.]
