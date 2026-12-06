# HotelHub

HotelHub is an in-memory hotel booking application for Java 17 or later. The console has receptionist, housekeeping and manager menus.

## Run on Windows

From the project root, run these PowerShell commands.

```powershell
.\run.ps1
.\run.ps1 -Acceptance
.\run.ps1 -Date 2026-03-10
```

The first command builds and starts the menus. The second runs the 24 cases from Appendix A and reports expected and actual results. The third fixes the application date so you can demonstrate arrival, cancellation and no-show rules. Without a fixed date, the application uses the system clock.

You can also build with the JDK alone.

```bash
mkdir -p .build/classes
find src/main/java -name '*.java' -print > .build/sources.txt
javac --release 17 -encoding UTF-8 -d .build/classes @.build/sources.txt
java -cp .build/classes hotelhub.ui.Main
```

## Configuration

The app reads `rooms.txt` and `hotelhub.properties` from the project root. The initial provider is `payfast` or `globalpay`. The manager can change the active provider or choose Standard or Ramadan pricing from the console. Values shipped for the two payment SDKs are demo credentials. Email and SMS are simulated in the console.

The monthly report uses reservations' room-nights that overlap the selected month. Pending holds count in occupancy. For revenue, the implementation follows Part B's reporting convention and uses arrivals in the month for recognized bookings and the paid date for refunds. The manager can print and export the same report to a text file.

## Source layout

| Package | Responsibility |
|---|---|
| `model`, `inventory` | Booking and room types, validated values, and room loading |
| `pricing`, `payment` | Pricing and refund strategies, extras, and SDK adapters |
| `lifecycle`, `command` | Booking state rules and receptionist undo/redo |
| `notification`, `persistence` | Booking events, housekeeping tasks, audit, and storage |
| `application`, `ui` | Use cases, reports, console menus and acceptance scenarios |

[Part A legacy diagnosis](docs/HotelHub-Part-A-Legacy-Diagnosis.pdf) · [Part B class design](docs/HotelHub-Part-B-Class-Design.pdf) · [Editable UML](docs/uml/HotelHub.drawio)
