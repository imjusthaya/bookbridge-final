<!-- Improved compatibility of back to top link: See: https://github.com/othneildrew/Best-README-Template/pull/73 -->
<a id="readme-top"></a>
<!--
*** Based on the Best-README-Template: https://github.com/othneildrew/Best-README-Template
-->



<!-- PROJECT SHIELDS -->
[![Contributors][contributors-shield]][contributors-url]
[![Forks][forks-shield]][forks-url]
[![Stargazers][stars-shield]][stars-url]
[![Issues][issues-shield]][issues-url]
[![License][license-shield]][license-url]



<!-- PROJECT LOGO -->
<br />
<div align="center">
  <a href="https://github.com/github_username/repo_name">
    <img src="images/logo.png" alt="Logo" width="80" height="80">
  </a>

  <h3 align="center">BookBridge</h3>

  <p align="center">
    A Java Swing desktop application for library circulation, reservations and reporting.
    <br />
    <a href="https://github.com/github_username/repo_name"><strong>Explore the docs »</strong></a>
    <br />
    <br />
    <a href="https://github.com/github_username/repo_name">View Source</a>
    &middot;
    <a href="https://github.com/github_username/repo_name/issues/new?labels=bug">Report Bug</a>
    &middot;
    <a href="https://github.com/github_username/repo_name/issues/new?labels=enhancement">Request Feature</a>
  </p>
</div>



<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#testing">Testing</a></li>
    <li><a href="#project-structure">Project Structure</a></li>
    <li><a href="#troubleshooting">Troubleshooting</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <li><a href="#contact">Contact</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>



<!-- ABOUT THE PROJECT -->
## About The Project

[![BookBridge Screen Shot][product-screenshot]](https://github.com/github_username/repo_name)

BookBridge lets library staff manage books and members, lend and return books, run a reservation queue, and see a circulation report. It keeps its data in a MariaDB database, so records stay after the program is closed.

Main features:
* Add and edit books, with search, an "on shelf only" filter and sorting
* Register student, faculty and guest members, each with their own loan limit and daily late fee
* Lend and return books with automatic late fees, and a limit of 3 active loans per member
* A first-in-first-out reservation queue that issues a loan when a book is returned, and cancelling of reservations
* A circulation report of active, overdue and returned loans, waiting reservations and late fees

| | |
| --- | --- |
| Version | 1.4.0 [confirm; the changelog's latest entry is 1.2.2] |
| Course and section | Java Programming, TN23 – BSCSSE |
| Team | Haya, Maxine, Bea, Amitie [add surnames] |
| Date | November 24, 2026 |

Add two screenshots to the `images` folder: `screenshot.png` (light mode) and, if you like, a dark mode one.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



### Built With

* [![Java][Java.com]][Java-url]
* [![Swing][Swing.com]][Swing-url]
* [![NetBeans][NetBeans.com]][NetBeans-url]
* [![MariaDB][MariaDB.com]][MariaDB-url]
* [![XAMPP][XAMPP.com]][XAMPP-url]
* [![Git][Git.com]][Git-url]

The database driver is mariadb-java-client 3.5.11 (JDBC). The project is built with Apache NetBeans 31 (Ant) and JDK 26 [confirm the version you build with].

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- GETTING STARTED -->
## Getting Started

These steps set the project up on a new Windows laptop. Allow about an hour the first time.

### Prerequisites

* JDK 26 [confirm] to build and run
* Apache NetBeans 31 to open and build the project
* XAMPP [version] with MariaDB 10.4, which provides MySQL and phpMyAdmin
* GitHub Desktop [version], only to download the project (a ZIP download also works)
* mariadb-java-client 3.5.11 [Included in the project's lib folder / added as a library: confirm which]

### Installation

1. Start the database. Open the XAMPP Control Panel and press Start beside Apache and beside MySQL. Both names turn green.
2. Clone the repo, or download the ZIP from GitHub and unzip it
   ```sh
   git clone https://github.com/github_username/repo_name.git
   ```
3. In NetBeans choose File, then Open Project, and select the `app` folder inside the project. It should open without red error marks.
4. Create the database user. Open `http://localhost/phpmyadmin`, click the SQL tab, paste this with a password of your own, and press Go
   ```sql
   CREATE USER IF NOT EXISTS 'bbcc_app'@'localhost' IDENTIFIED BY 'YOUR_OWN_PASSWORD';
   GRANT SELECT, INSERT, UPDATE, DELETE ON bookbridge_db.* TO 'bbcc_app'@'localhost';
   GRANT SELECT, INSERT, UPDATE, DELETE ON campusconnect_db.* TO 'bbcc_app'@'localhost';
   FLUSH PRIVILEGES;
   ```
5. In the `app` folder, next to `nbproject` and `src`, create a text file named exactly `db.properties`. This file is private and is never uploaded to Git.
   ```properties
   db.host=localhost
   db.port=3306
   db.user=bbcc_app
   db.password=YOUR_OWN_PASSWORD
   db.name=bookbridge_db
   ```
6. Create the tables and the sample data. In phpMyAdmin open the Import tab with no database selected, choose `schema.sql` and press Import. Then click `bookbridge_db` on the left, open Import again, choose `seed_data.sql` and press Import. Run the sample data once, on empty tables.
7. Check the connection. In NetBeans right-click `DbCheck` in Source Packages and choose Run File. The Output window must end with `DbCheck: PASS`.
8. Right-click the project and choose Clean and Build, then Run. The window title shows the database name. If it says TEMPORARY memory, the database was not reached and nothing will be saved.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- USAGE EXAMPLES -->
## Usage

| Screen | What you can do | Example |
| --- | --- | --- |
| Dashboard | See totals and what needs attention | Open it first to see active loans and waiting reservations |
| Books | Add a book, change copies, search and sort | Add ISBN 978-0015, "Effective Java", 3 copies; search "Java" with On shelf only checked |
| Members | Add a student, faculty or guest member | Add guest G-001 Teresita Castillo |
| Circulation | Request a loan, return a book, serve the reservation queue, cancel a reservation | Student S-003 requests ISBN 978-0003 for 14 days and is approved; a 19-day request is denied |
| Report | See active, overdue and returned loans, waiting reservations and late fees | A student returning a book 3 days late is charged PHP 15 (3 x PHP 5) |

Loan rules: a student may borrow for up to 14 days (late fee PHP 5 per day), faculty up to 30 days (PHP 2 per day) and guests up to 7 days (PHP 10 per day). A member can hold at most 3 active loans [confirm with the course sheet]. When no copy is free, the request becomes a reservation, and the first person waiting gets the book when it is returned.

Sample data: after `seed_data.sql` is imported, BookBridge has 15 members, 14 books, 22 loans and 6 reservations. All names are made up. Do not press the "Load sample data" button in the app on a database that already has records; it will refuse.

Number boxes: if you type 0, a negative number or text in the Copies box, a warning appears and nothing is saved.

Light and dark mode: press the button in the top bar. The program remembers your choice.

If the database stops: the program shows a message telling you to start MySQL in XAMPP, and nothing is changed. After MySQL is started again, repeat the action; no restart is needed.

_For the version history, see [CHANGELOG.md](CHANGELOG.md)_

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- TESTING -->
## Testing

Right-click a test class in Source Packages, choose Run File, and read the Output window.

| Test class | What it checks | Needs the database? | Result on [date] |
| --- | --- | --- | --- |
| ServiceTestRunner | Business rules on in-memory data | No | [N passed, N failed] (27 recorded earlier) |
| TSA2TestRunner | The TSA2 behaviors, still working after the redesign | No | [N passed, N failed] (7 recorded earlier) |
| DbTestRunner | The same rules against the real database, using temporary records that are removed afterwards | Yes | [N passed, N failed] (12 recorded earlier) |

The 25 documented tests (BB-T01 to BB-T25) are in `BB_Final_Test_Report`, and each points to its screenshot by evidence number. `BB_Traceability_Matrix` links every requirement to its code and tests.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- PROJECT STRUCTURE -->
## Project Structure

The program has four layers. Screens never contain SQL; only the repository layer talks to the database.

```text
app/
  src/bookbridge/
    ui/           screens, theme, icons
    service/      business rules and transactions (LibraryService)
    repository/   storage: interface, in-memory version, JDBC version, DbConfig
    model/        data classes
    exception/    error types with readable messages
    tests/        ServiceTestRunner, TSA2TestRunner, DbTestRunner
  src/tools/DbCheck.java    connection check
  db.properties             your private settings (not in Git)
database/
  schema.sql                creates the database and tables
  seed_data.sql             optional sample data
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- TROUBLESHOOTING -->
## Troubleshooting

| What you see | Why | What to do |
| --- | --- | --- |
| The settings file db.properties was not found | The file is missing or in the wrong folder | Create it in the `app` folder, next to `nbproject` and `src` |
| db.properties must contain db.user and db.name, or No database selected | `db.name` or `db.user` is empty | Fill in every line of `db.properties` and run again |
| The database cannot be reached | MySQL is stopped | Start MySQL in the XAMPP Control Panel until it is green, then repeat the action |
| The database refused the login | Wrong user or password | Check `db.user` and `db.password`; they must match the user you created in phpMyAdmin |
| The database does not exist yet, or A table is missing | `schema.sql` was not imported | Import `schema.sql` in phpMyAdmin, then `seed_data.sql` |
| Window title says TEMPORARY memory | The database could not be reached when the program started | Fix the cause above and restart the program; data entered in this mode is lost |
| Duplicate entry when importing `seed_data.sql` | The sample data is already there | Import `schema.sql` again to empty the tables, then `seed_data.sql` |
| The footer or other text does not change after editing | NetBeans kept an old compiled copy | Right-click the project and choose Clean and Build |

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- ROADMAP -->
## Roadmap

- [x] Layered redesign (ui, service, repository, model, exception)
- [x] MariaDB storage through JDBC, with restart survival and recovery when the database stops
- [x] Light and dark mode
- [x] Sample data (`seed_data.sql`)
- [x] Input check on the Copies box
- [ ] [One future improvement, based on evidence: what to improve and which test, screenshot or problem showed the need, with its E-number]
- [ ] [Next feature or fix]

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTRIBUTING -->
## Contributing

This is a course project, so it is not open for outside contributions. The team members and their roles are:

| Member | Role |
| --- | --- |
| Haya | Java code, database setup, JDBC, Git, builds, data specification |
| Maxine | BookBridge documents and tests |
| Bea | CampusConnect documents and tests |
| Amitie | SQL schema scripts |

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- LICENSE -->
## License

[Academic project submitted for the course named above; not released for reuse. Or write the license your instructor allows.]

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTACT -->
## Contact

[Name, section and school email of the team contact]

Project Link: [https://github.com/github_username/repo_name](https://github.com/github_username/repo_name)

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

* [Instructor's name], for the project brief and guidance
* Amitie, for the first version of the SQL schema scripts
* [Best-README-Template](https://github.com/othneildrew/Best-README-Template) by othneildrew, for the README layout
* [Img Shields](https://shields.io)
* AI assistance: [state which parts of the code, documents and diagrams were prepared with AI help, as listed in the AI-use log]. Every member can explain and reproduce the submitted work.

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- MARKDOWN LINKS & IMAGES -->
[contributors-shield]: https://img.shields.io/github/contributors/github_username/repo_name.svg?style=for-the-badge
[contributors-url]: https://github.com/github_username/repo_name/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/github_username/repo_name.svg?style=for-the-badge
[forks-url]: https://github.com/github_username/repo_name/network/members
[stars-shield]: https://img.shields.io/github/stars/github_username/repo_name.svg?style=for-the-badge
[stars-url]: https://github.com/github_username/repo_name/stargazers
[issues-shield]: https://img.shields.io/github/issues/github_username/repo_name.svg?style=for-the-badge
[issues-url]: https://github.com/github_username/repo_name/issues
[license-shield]: https://img.shields.io/github/license/github_username/repo_name.svg?style=for-the-badge
[license-url]: https://github.com/github_username/repo_name/blob/main/LICENSE.txt
[product-screenshot]: images/screenshot.png
[Java.com]: https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white
[Java-url]: https://www.java.com
[Swing.com]: https://img.shields.io/badge/Swing-4A4A55?style=for-the-badge&logo=openjdk&logoColor=white
[Swing-url]: https://docs.oracle.com/javase/tutorial/uiswing/
[NetBeans.com]: https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white
[NetBeans-url]: https://netbeans.apache.org
[MariaDB.com]: https://img.shields.io/badge/MariaDB-003545?style=for-the-badge&logo=mariadb&logoColor=white
[MariaDB-url]: https://mariadb.org
[XAMPP.com]: https://img.shields.io/badge/XAMPP-FB7A24?style=for-the-badge&logo=xampp&logoColor=white
[XAMPP-url]: https://www.apachefriends.org
[Git.com]: https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white
[Git-url]: https://git-scm.com
