Prerequisites

- Java JDK installed (javac and java on your PATH).

The files (included in the folder):
    lib\sqlite-jdbc-3.51.3.0.jar
    users.csv
    reading_habits.csv

The program is intended to be run from this same folder (project root).
The file "booktracker.db" is created automatically by the program.

HOW TO RUN:

//////////////////

1. Compile (WINDOWS)
Open a terminal in the project root, then:

    javac -cp lib\sqlite-jdbc-3.51.3.0.jar -d out src\main\java\Main.java
2. Run (WINDOWS)

    java -cp "out;lib\sqlite-jdbc-3.51.3.0.jar" Main

//////////////////

1. Compile (MAC OS)
Open a terminal in the project root, then:

    javac -cp lib/sqlite-jdbc-3.51.3.0.jar -d out src/main/java/Main.java
2. Run (MAC OS)

    java -cp "out:lib/sqlite-jdbc-3.51.3.0.jar" Main

/////////////////


What happens at startup:

1. Creates SQLite tables if they do not exist (database file: booktracker.db).
2. Loads data from users.csv and reading_habits.csv into the database.
   Existing rows in those tables are cleared first so the load does not hit
   duplicate primary keys.

Menu options:

0 - Exit.

1 - Add a user: enter user ID, age, and gender.

2  Show reading habits of a user: enter a user ID to list their reading
   habit rows (book, pages, date, etc.).

3 - Change the title of a book: enter the current title, then the new title.

4 - Delete a reading habit record: enter a habit ID to delete that row.

5 - Show mean age of users: prints the average age from the User table.

6 - Show number of users that read a specific book: enter the book title
   exactly as stored, since matching can be sensitive to spelling and punctuation.

7 - Show total pages read by all users.

8 - Show number of users that read more than one book

9 - Add Name column to User table: runs once to add a Name column.

10 - Set name for a user: set the Name field for an existing user ID. Run
     option 9 first so the Name column exists.
