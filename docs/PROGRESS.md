# BookBridge progress

Last reviewed: November 4, 2026. Update after each work session.

## Current state

Console intake for five loan requests; member subclasses, loan outcomes, reservations and a summary are present in the supplied TSA2 source. This is not yet the final persistent Swing application.

TSA3 and TSA4: not implemented yet. Final UI and JDBC integration: pending.
NetBeans 31 and Temurin OpenJDK 26.0.2 are confirmed from screenshots. Both java -version
and javac -version work from Command Prompt after the Windows Path setup. Haya reports
both repositories are published. These project copies have not yet been built or run in this pack.

## Environment to fill in

| Item | Value |
| --- | --- |
| NetBeans version | Apache NetBeans IDE 31 |
| Installed JDK / javac version | Eclipse Temurin OpenJDK 26.0.2; javac 26.0.2 |
| JDK installation | `D:\Apache NetBeans\jdk` |
| Command-line Java check | PASS: java -version and javac -version; screenshot supplied |
| Project Java platform and source/release target | PENDING |
| Existing build system | PENDING verification of local project |
| Database engine/version | PENDING course database name |
| SQL client | PENDING |
| JDBC driver/version | PENDING |
| Repository name | bookbridge-final (planned name; confirm against GitHub Desktop) |
| Publication status | Published, as reported by Haya on Nov 4; remote not independently inspected |
| Repository URL | PENDING: copy from GitHub |
| Collaborator access | PENDING confirmation |
| Branch / current commit | PENDING |
| Local app folder | PENDING |
| Baseline clean-build result | NOT RUN |
| Existing TSA2 test-runner result | NOT RUN |
| Database client / JDBC connection result | NOT RUN |

Never put actual passwords or access tokens in this file.

## Immediate next actions

1. Copy these preparation files into the existing repository; commit and push them.
2. Record the actual repository URL and local folder.
3. Verify the existing TSA2 project, copy its contents into app/, then build/run that copy.
4. Record the existing test-runner output and confirm collaborator access.
5. Confirm the approved database engine, SQL client and data requirements before Amitie finalizes schema.sql.

## Baseline issue to resolve

The uploaded TSA2 ZIP has build.xml referencing nbproject/build-impl.xml, but the nbproject directory is missing. A local working NetBeans copy may contain the missing metadata.

## Upcoming dates

| Work | Initial plan | Plan B |
| --- | --- | --- |
| Service/collection logic | Nov 9–11 | Nov 10–12 |
| SQL handoff from Amitie | Nov 15 | Nov 16 |
| Swing and JDBC integration | Nov 16–17 | Nov 17–18 |
| Completed-workflow tests | Nov 17–18 | Nov 18–19 |
| Final documents/build checks | Nov 20 | Nov 22 |
| Group completion | Nov 21 | Nov 23 |
| Submission | Nov 24 | Nov 24 |

## Session log

| Date | Work completed | Commit/file | Verification result | Next step |
| --- | --- | --- | --- | --- |
| Nov 4 | Preparation notes created; uploaded source structure inspected | This preparation pack | No Java build or database test performed | Verify the local working project |
| Nov 4 | NetBeans/JDK identified; Windows Path fixed; both repositories reported published | Setup screenshots and Haya's publication confirmation | Java and javac both report 26.0.2; application build and database still pending | Import preparation files and verify the TSA2 baseline |

## Open issues

Record actual errors, reproduction steps and required decisions here.
