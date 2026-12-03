# ICS 321 Gym Management Application

Team: Hammad Albalawi 202340110 and Saeed Ibrahim Alorayj 202338250

## What this project is

The project connects the Gym Management Application from zyBooks Activity 10.2.1 to a MySQL database. The application has six pages: Classes, Members, Trainers, Enrollments, Memberships and Payments. Without a database it shows mock data. With the option `--mysql` it reads and writes the database `zybooksdb`.

## Pages and buttons

| Page | Button |
|---|---|
| Classes | View registered members |
| Members | View subscription history |
| Trainers | View assigned classes |
| Enrollments | Enroll member, Cancel selected enrollment |
| Memberships | none |
| Payments | none |

## Files

| File | What it does |
|---|---|
| `GymManagementApp.java` | The JavaFX user interface. Provided, not changed. |
| `GymData.java` | The interface between the user interface and the data. Provided. |
| `MockGymData.java` | The mock data used without the database. Provided. |
| `DatabaseConnection.java` | Opens the connection to `zybooksdb` as `root` without a password. |
| `MySqlGymData.java` | Sends each request to `ClassesData` or `MembershipData`. |
| `ClassesData.java` | Queries of the classes side. Written by Hammad. |
| `MembershipData.java` | Queries of the membership side. Written by Saeed. |
| `sql/SaeedPart.sql` | Tables and sample data for Member, Plan, Subscription and Payment. |
| `sql/HammadPart.sql` | Tables and sample data for Trainer, Class and Enrollment. |
| `diagrams` | The ER diagrams. |
| `docs` | Design notes and screenshots. |
| `gym.css` | The style of the user interface. |

## What you need

- MySQL Server 8 with the user `root` and an empty password
- Java 17 or newer
- JavaFX 21 or newer
- The MySQL Connector/J jar file

## Step 1. Create the database and the tables

Run the two scripts in this order, because Enrollment refers to Member.

```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS zybooksdb;"
mysql -u root zybooksdb < sql/SaeedPart.sql
mysql -u root zybooksdb < sql/HammadPart.sql
```

On Windows PowerShell the symbol `<` does not work. Use `cmd` instead:

```powershell
cmd /c "mysql -u root zybooksdb < sql\SaeedPart.sql"
cmd /c "mysql -u root zybooksdb < sql\HammadPart.sql"
```

The scripts drop and create their own tables, so you can run them again at any time to get the sample data back. Use them only on a local test database.

## Step 2. Compile and run

Replace the two paths with the folders on your computer.

Linux and macOS:

```bash
FX=/path/to/javafx/lib
CJ=/path/to/mysql-connector-j.jar
javac --module-path $FX --add-modules javafx.controls -d out *.java
cp gym.css out/
java --module-path $FX --add-modules javafx.controls -cp "out:$CJ" GymManagementApp --mysql
```

Windows PowerShell:

```powershell
$FX = "C:\path\to\javafx-sdk\lib"
$CJ = "C:\path\to\mysql-connector-j.jar"
javac --module-path $FX --add-modules javafx.controls -d out *.java
Copy-Item gym.css out\
java --enable-native-access=javafx.graphics --module-path $FX --add-modules javafx.controls -cp "out;$CJ" GymManagementApp --mysql
```

## Run without the database

Leave out the option `--mysql` and the connector. The application then shows mock data.

## Tested versions

- Membership side: Windows, MySQL 8.4.13, JDK 25, JavaFX 24.0.1
- Classes side: Linux, MySQL 8.0.46, JDK 21, JavaFX 21
- Both sides together: Linux, MySQL 8.0.46, JDK 21, JavaFX 21. All six pages load and the buttons work.
