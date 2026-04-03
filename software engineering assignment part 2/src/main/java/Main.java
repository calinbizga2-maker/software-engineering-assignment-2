import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    static String dbPath = "jdbc:sqlite:booktracker.db";

    public static void main(String[] args) throws Exception{
        createTables();
        loadData();
        Scanner scanner = new Scanner(System.in);

        int choice = 0;

        while (true) {
            System.out.println("Booktracker menu: ");
            System.out.println("1. Add a user");
            System.out.println("2. Show reading habits of a user");
            System.out.println("3. Change the title of a book");
            System.out.println("4. Delete a reading habit record");
            System.out.println("5. Show mean age of users");
            System.out.println("6. Show number of users that read a specific book");
            System.out.println("7. Show total pages read by all users");
            System.out.println("8. Show number of users that read more than one book");
            System.out.println("9. Add Name column to User table");
            System.out.println("10. Set name for a user");
            System.out.println("0. Exit");
            System.out.print("\nYour choice: ");
        
        
            choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 0) {
                System.out.println("Exiting.");
                break;
            }

            else if (choice == 1) {
                System.out.println("Enter user ID: ");
                int userID = scanner.nextInt();
                scanner.nextLine();
                System.out.println("Enter age: ");
                int age = scanner.nextInt();
                scanner.nextLine();
                System.out.println("Enter gender: ");
                String gender = scanner.nextLine();
                addUser(userID, age, gender);
            }

            else if (choice == 2) {
                System.out.print("Enter user ID: ");
                int userID = scanner.nextInt();
                scanner.nextLine();
                showReadingHabits(userID);
            }

            else if (choice == 3) {
                System.out.print("Enter current book title: ");
                String oldTitle = scanner.nextLine();
                System.out.print("Enter new book title: ");
                String newTitle = scanner.nextLine();
                changeBookTitle(oldTitle, newTitle);
            }

            else if (choice == 4) {
                System.out.print("Enter habit ID to delete: ");
                int habitID = scanner.nextInt();
                scanner.nextLine();
                deleteReadingHabit(habitID);
            }

            else if (choice == 5) {
                showMeanAge();
            }

            else if (choice == 6) {
                System.out.print("Enter book title: ");
                String book = scanner.nextLine();
                showUsersForBook(book);
            }

            else if (choice == 7) {
                showTotalPages();
            }
            
            else if (choice == 8) {
                showUsersMoreThanOneBook();
            }

            else if (choice == 9) {
                addNameColumn();
            }

            else if (choice == 10) {
                System.out.print("Enter user ID: ");
                int userID = scanner.nextInt();
                scanner.nextLine();
                System.out.print("Enter name: ");
                String name = scanner.nextLine();
                setUserName(userID, name);
            }
        }
        scanner.close();
    }

    static void createTables() throws Exception{

        Connection connection = DriverManager.getConnection(dbPath);
        Statement statement = connection.createStatement();

        statement.execute(
            "CREATE TABLE IF NOT EXISTS User (" +
            "userID INTEGER PRIMARY KEY, " + 
            "age INTEGER, " + 
            "gender TEXT)"
        );

        statement.execute(
            "CREATE TABLE IF NOT EXISTS ReadingHabit (" +
            "habitID INTEGER PRIMARY KEY, " +
            "book TEXT, " +
            "pagesRead INTEGER, " +
            "submissionMoment DATETIME, " +
            "user INTEGER, " +
            "FOREIGN KEY (user) REFERENCES User(userID))"
        );

        statement.close();
        connection.close();
    }

    static void addUser(int userID, int age, String gender) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);
    
        // check if the user already exists
        String checkSql = "SELECT userID FROM User WHERE userID = ?";
        var checkStatement = connection.prepareStatement(checkSql);
        checkStatement.setInt(1, userID);
        var result = checkStatement.executeQuery();
    
        if (result.next()) {
            System.out.println("User with ID " + userID + " already exists!\n");

            checkStatement.close();
            connection.close();
            return;
        }
    
        checkStatement.close();
    
        String sql = "INSERT INTO User (userID, age, gender) VALUES (?, ?, ?)";
        var statement = connection.prepareStatement(sql);
        statement.setInt(1, userID);
        statement.setInt(2, age);
        statement.setString(3, gender);
        statement.execute();
    
        System.out.println("User added successfully!\n");
        statement.close();
        connection.close();
    }

    static void showReadingHabits(int userID) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "SELECT * FROM ReadingHabit WHERE user = ?";
        var statement = connection.prepareStatement(sql);

        statement.setInt(1,userID);

        var result = statement.executeQuery();

        System.out.println("\nReading habits for user " + userID + ".");

        boolean foundHabits = false;

        while (result.next()) {
            foundHabits = true;
            System.out.println("Habit ID: " + result.getInt("habitID"));
            System.out.println("Book: " + result.getString("book"));
            System.out.println("Pages read: " + result.getInt("pagesRead"));
            System.out.println("Submitted: " + result.getString("submissionMoment") + "\n");
        }

        if (!foundHabits) {
            System.out.println("No reading habits found for user " + userID + ".\n");
        }

        statement.close();
        connection.close();
    }

    static void changeBookTitle(String oldTitle, String NewTitle) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "UPDATE ReadingHabit SET book = ? WHERE book = ?";
        var statement = connection.prepareStatement(sql);

        statement.setString(1, NewTitle);
        statement.setString(2, oldTitle);

        int rowsChanged = statement.executeUpdate();

        if (rowsChanged > 0) {
            System.out.println("Book title changed successfully!\n");
        } else {
            System.out.println("No book found with that title.\n");
        }

        statement.close();
        connection.close(); 
    }

    static void deleteReadingHabit(int habitID) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "DELETE FROM ReadingHabit WHERE habitID = ?";
        var statement = connection.prepareStatement(sql);

        statement.setInt(1, habitID);
        int deletedRows = statement.executeUpdate();

        if (deletedRows > 0) {
            System.out.println("Reading habit deleted successfully!\n");            
        }

        else {
            System.out.println("No reading habit found with that ID.\n");
        }

        statement.close();
        connection.close();
    }

    static void showMeanAge() throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "SELECT AVG(age) AS meanAge FROM User";
        var statement = connection.prepareStatement(sql);

        var results = statement.executeQuery();

        if (results.next()) {
            double meanAge = results.getDouble("meanAge");
            System.out.println("Mean age of users: " + meanAge + "\n");
        } 
        
        else {
            System.out.println("No users found.\n");
        }

        statement.close();
        connection.close();
    }

    static void showUsersForBook(String book) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "SELECT COUNT(DISTINCT user) as TotalUsers FROM ReadingHabit WHERE book = ?";
        
        var statement = connection.prepareStatement(sql);
        statement.setString(1, book);

        var results = statement.executeQuery();

        if (results.next()) {
            int totalUsers = results.getInt("TotalUsers");
            System.out.println("Number of users that read " + book + ": " + totalUsers + "\n");
        }

        statement.close();
        connection.close();
    }

    static void showTotalPages() throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "SELECT SUM(pagesRead) AS TotalPages from ReadingHabit";

        var statement = connection.prepareStatement(sql);
        var results = statement.executeQuery();

        if (results.next()) {
            int totalPages = results.getInt("TotalPages");
            System.out.println("Total pages read by all users: " + totalPages + "\n");
        } 
        else {
            System.out.println("No reading habits found.\n");
        }
        
        statement.close();
        connection.close();
    }

    static void showUsersMoreThanOneBook() throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);
        
        String sql = "SELECT COUNT(*) AS TotalUsers FROM (" + 
        "SELECT user FROM ReadingHabit GROUP BY user HAVING COUNT(DISTINCT book) > 1)";

        var statement = connection.prepareStatement(sql);
        var results = statement.executeQuery();

        if (results.next()) {
            int totalUsers = results.getInt("TotalUsers");
            System.out.println("Number of users that read more than one book: " + totalUsers + "\n");
        } 

        else {
            System.out.println("No users found.\n");
        }

        statement.close();
        connection.close();
    }

    static void addNameColumn() throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);
    
        try {
            String sql = "ALTER TABLE User ADD COLUMN Name TEXT";
            var statement = connection.prepareStatement(sql);
            statement.execute();
            System.out.println("Name column added to User table!\n");
            statement.close();
        } 
        
        catch (Exception e) {
            System.out.println("Name column already exists.\n");
        }
    
        connection.close();
    }

    static void loadData() throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);
        loadUsers(connection);
        loadReadingHabits(connection);

        connection.close();
    }

    static void loadUsers(Connection connection) throws Exception {
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("users.csv"));
        reader.readLine(); 
        String line;

        while ((line = reader.readLine()) != null) {
            String[] parts = line.split(",");
            int userID = Integer.parseInt(parts[0]);
            int age = Integer.parseInt(parts[1]);
            String gender = parts[2];

            String sql = "INSERT OR IGNORE INTO User (userID, age, gender) VALUES (?, ?, ?)";
            var statement = connection.prepareStatement(sql);
            statement.setInt(1, userID);
            statement.setInt(2, age);
            statement.setString(3, gender);
            statement.execute();
            statement.close();
        }
        
        reader.close();
    }

    static void loadReadingHabits(Connection connection) throws Exception {
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("reading_habits.csv"));
        reader.readLine(); 
        String line;

        while ((line = reader.readLine()) != null) {
            if (line.isBlank()) {
                continue;
            }

            int lastComma = line.lastIndexOf(',');
            String submissionMoment = line.substring(lastComma + 1).trim();
            String front = line.substring(0, lastComma);

            int c1 = front.indexOf(',');
            int c2 = front.indexOf(',', c1 + 1);
            int c3 = front.indexOf(',', c2 + 1);
            int habitID = Integer.parseInt(front.substring(0, c1).trim());
            int userID = Integer.parseInt(front.substring(c1 + 1, c2).trim());
            int pagesRead = Integer.parseInt(front.substring(c2 + 1, c3).trim());
            String book = front.substring(c3 + 1).trim();
            if (book.length() >= 2 && book.startsWith("\"") && book.endsWith("\"")) {
                book = book.substring(1, book.length() - 1).replace("\"\"", "\"");
            }

            String sql = "INSERT OR IGNORE INTO ReadingHabit (habitID, user, pagesRead, book, submissionMoment) VALUES (?, ?, ?, ?, ?)";
            var statement = connection.prepareStatement(sql);
            statement.setInt(1, habitID);
            statement.setInt(2, userID);
            statement.setInt(3, pagesRead);
            statement.setString(4, book);
            statement.setString(5, submissionMoment);
            statement.execute();
            statement.close();
        }

        reader.close();
    }

    private static void setUserName(int userID, String name) throws Exception {
        Connection connection = DriverManager.getConnection(dbPath);

        String sql = "SELECT userID FROM User WHERE userID = ?";
        var checkStatement = connection.prepareStatement(sql);
        checkStatement.setInt(1, userID);
        var result = checkStatement.executeQuery();

        if (!result.next()) {
            System.out.println("User with ID " + userID + " not found.\n");
            checkStatement.close();
            connection.close();
            return;
        }

        checkStatement.close();
        
        try {
            sql = "UPDATE User SET Name = ? WHERE userID = ?";
            var statement = connection.prepareStatement(sql);
            statement.setString(1, name);
            statement.setInt(2, userID);
            statement.executeUpdate();
            System.out.println("Name set successfully for user " + userID + "!\n");
            statement.close();
        } 
        catch (Exception e) {
            System.out.println("Name column does not exist yet. Please run option 9 first.\n");
        }
    
        connection.close();

    }

}