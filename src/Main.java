package test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.util.Scanner;
import java.io.PrintWriter;
import java.io.OutputStreamWriter;
import java.io.FileOutputStream;
import java.io.UnsupportedEncodingException;
import java.io.IOException;

public class Main {
    protected static Scanner scan = new Scanner(System.in);
    protected static String mysqlURL = "jdbc:mysql://localhost:3306/test4"; // Адрес подключения к MySQL
    protected static String str1 = "";
    protected static String str2 = "";
    static {
        System.out.println("Введите название таблицы из вашей базы данных: ");
    }
    protected static String tablename = scan.nextLine();

    protected static Connection conn;
    static {
        try {
            conn = DriverManager.getConnection(mysqlURL, "root", "Lenovo5");
            System.out.println("Подключение прошло успешно!");

            // создаём таблицу автоматически
            Statement stmt = conn.createStatement();
            stmt.execute("DROP TABLE IF EXISTS string_operations");
            stmt.execute("CREATE TABLE string_operations (" + "id INT AUTO_INCREMENT PRIMARY KEY, " + "operation_type VARCHAR(50), " + "original_string VARCHAR(1000), " + "substring1 VARCHAR(500), " + "substring2 VARCHAR(500), " + "result VARCHAR(1000), " + "info VARCHAR(200), " + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" + ")");
            stmt.close();
        }
        catch (SQLException e) {
            System.out.println("Не удалось подключиться к базе данных.");
        }
    }

    public static void main(String[] args) {
        int choice = 0;

        while (choice != 7) {
            System.out.println("\n===== МЕНЮ =====");
            System.out.println("1. Вывести все таблицы из MySQL");
            System.out.println("2. Создать таблицу в MySQL");
            System.out.println("3. Ввести две строки");
            System.out.println("4. Подстрока по индексам");
            System.out.println("5. Перевод в верхний и нижний регистр");
            System.out.println("6. Поиск подстроки и проверка окончания");
            System.out.println("7. Сохранить все данные (Excel)");
            System.out.println("8. Выход");
            System.out.print("Выберите пункт меню: ");

            choice = scan.nextInt();
            scan.nextLine(); // очистка буфера

            if (choice == 1) {
                showAllTables();
            }
            else if (choice == 2) {
                createCustomTable();
            }
            else if (choice == 3) {
                inputStrings();
            }
            else if (choice == 4) {
                substringByIndexes();
            }
            else if (choice == 5) {
                changeCase();
            }
            else if (choice == 6) {
                searchSubstring();
            }
            else if (choice == 7) {
                saveToExcel();
            }
            else if (choice == 8) {
                System.out.println("Программа завершена!");
            }
            else {
                System.out.println("Неверный пункт меню!");
            }
        }

        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.out.println("Ошибка закрытия соединения");
        }
        scan.close();
    }

    // вывести все таблицы
    public static void showAllTables() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            System.out.println("\nТаблицы в базе данных:");
            while (rs.next()) {
                System.out.println("- " + rs.getString(1));
            }
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // создать таблицу
    public static void createCustomTable() {
        System.out.print("Введите имя новой таблицы: ");
        String tableName = scan.nextLine();

        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS " + tableName + " (id INT PRIMARY KEY, name VARCHAR(50))");
            System.out.println("Таблица '" + tableName + "' создана!");
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Ошибка создания таблицы: " + e.getMessage());
        }
    }

    // ввести две строки
    public static void inputStrings() {
        System.out.println("\n===== ВВОД СТРОК =====");
        System.out.println("Введите первую строку (не менее 50 символов):");
        str1 = scan.nextLine();

        System.out.println("Введите вторую строку (не менее 50 символов):");
        str2 = scan.nextLine();

        System.out.println("\nВы ввели:");
        System.out.println("Строка 1: " + str1);
        System.out.println("Строка 2: " + str2);
        System.out.println("Длина строки 1: " + str1.length() + " символов");
        System.out.println("Длина строки 2: " + str2.length() + " символов");

        // проверяем длину
        if (str1.length() < 50 || str2.length() < 50) {
            System.out.println(" Предупреждение: строки должны быть не менее 50 символов!");
        }

        // сохраняем в базу
        try {
            String sql = "INSERT INTO string_operations (operation_type, original_string, result, info) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "Ввод строк");
            pstmt.setString(2, str1 + "\n" + str2);
            pstmt.setString(3, "введено");
            pstmt.setString(4, "две строки по " + str1.length() + " и " + str2.length() + " символов");
            pstmt.execute();
            pstmt.close();
            System.out.println(" Строки сохранены в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // подстрока по индексам
    public static void substringByIndexes() {
        if (str1.isEmpty()) {
            System.out.println(" Сначала введите строки (пункт 3)!");
            return;
        }

        System.out.println("\n===== ПОДСТРОКА ПО ИНДЕКСАМ =====");
        System.out.println("Строка: " + str1);
        System.out.println("Длина строки: " + str1.length());

        System.out.print("\nВведите начальный индекс (от 0 до " + (str1.length()-1) + "): ");
        int start = scan.nextInt();

        System.out.print("Введите конечный индекс (от " + (start+1) + " до " + str1.length() + "): ");
        int end = scan.nextInt();
        scan.nextLine();

        // проверяем индексы
        if (start < 0 || end > str1.length() || start >= end) {
            System.out.println(" Ошибка: некорректные индексы!");
            return;
        }

        String substring = str1.substring(start, end);

        System.out.println("\nРезультат:");
        System.out.println("Подстрока с " + start + " по " + end + " индекс: " + substring);

        // сохраняем в базу
        try {
            String sql = "INSERT INTO string_operations (operation_type, original_string, substring1, result, info) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "Подстрока");
            pstmt.setString(2, str1);
            pstmt.setString(3, "индексы: " + start + "-" + end);
            pstmt.setString(4, substring);
            pstmt.setString(4, substring);
            pstmt.setString(5, "извлечена подстрока");
            pstmt.execute();
            pstmt.close();
            System.out.println(" Результат сохранен в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // перевод в верхний и нижний регистр
    public static void changeCase() {
        if (str1.isEmpty()) {
            System.out.println(" Сначала введите строки (пункт 3)!");
            return;
        }

        System.out.println("\n===== РЕГИСТР СТРОК =====");

        String upper1 = str1.toUpperCase();
        String lower1 = str1.toLowerCase();

        String upper2 = str2.toUpperCase();
        String lower2 = str2.toLowerCase();

        System.out.println("Строка 1:");
        System.out.println("  В верхнем регистре: " + upper1);
        System.out.println("  В нижнем регистре: " + lower1);

        System.out.println("\nСтрока 2:");
        System.out.println("  В верхнем регистре: " + upper2);
        System.out.println("  В нижнем регистре: " + lower2);

        // сохраняем в базу
        try {
            String sql = "INSERT INTO string_operations (operation_type, original_string, result, info) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "Смена регистра");
            pstmt.setString(2, str1 + "\n" + str2);
            pstmt.setString(3, upper1 + "\n" + lower1 + "\n" + upper2 + "\n" + lower2);
            pstmt.setString(4, "перевод регистра");
            pstmt.execute();
            pstmt.close();
            System.out.println(" Результат сохранен в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // поиск подстроки и проверка окончания
    public static void searchSubstring() {
        if (str1.isEmpty()) {
            System.out.println(" Сначала введите строки (пункт 3)!");
            return;
        }

        System.out.println("\n===== ПОИСК ПОДСТРОКИ =====");
        System.out.println("Строка для поиска: " + str1);
        System.out.print("Введите подстроку для поиска: ");
        String searchStr = scan.nextLine();

        int index = str1.indexOf(searchStr);

        System.out.println("\nРезультаты поиска:");
        if (index != -1) {
            System.out.println(" Подстрока найдена на позиции: " + index);
        } else {
            System.out.println("Подстрока НЕ найдена");
        }

        boolean endsWith = str1.endsWith(searchStr);
        System.out.println("Строка заканчивается на '" + searchStr + "': " + endsWith);

        boolean startsWith = str1.startsWith(searchStr);
        System.out.println("Строка начинается с '" + searchStr + "': " + startsWith);

        try {
            String sql = "INSERT INTO string_operations (operation_type, original_string, substring1, result, info) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "Поиск и окончание");
            pstmt.setString(2, str1);
            pstmt.setString(3, searchStr);
            pstmt.setString(4, "позиция: " + index + ", endsWith: " + endsWith);
            pstmt.setString(5, "поиск подстроки");
            pstmt.execute();
            pstmt.close();
            System.out.println("Результат сохранен в базу данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    // сохранить в Excel
    public static void saveToExcel() {
        String filename = "string_operations_results.csv";

        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM string_operations");

            // ✅ Используем PrintWriter с Windows-1251 для русских букв
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(filename),
                            "Windows-1251"
                    )
            );

            writer.write("ID;Тип операции;Оригинал;Подстрока1;Подстрока2;Результат;Инфо;Время\n");

            int count = 0;
            while (rs.next()) {
                int id = rs.getInt("id");
                String opType = rs.getString("operation_type");
                String orig = rs.getString("original_string");
                String sub1 = rs.getString("substring1");
                String sub2 = rs.getString("substring2");
                String result = rs.getString("result");
                String info = rs.getString("info");
                String time = rs.getString("created_at");

                // очищаем данные для CSV
                if (orig != null) orig = orig.replace("\n", " ").replace(";", ",");
                if (sub1 != null) sub1 = sub1.replace("\n", " ").replace(";", ",");
                if (sub2 != null) sub2 = sub2.replace("\n", " ").replace(";", ",");
                if (result != null) result = result.replace("\n", " ").replace(";", ",");

                writer.write(id + ";" + opType + ";" +
                        (orig != null ? orig : "") + ";" +
                        (sub1 != null ? sub1 : "") + ";" +
                        (sub2 != null ? sub2 : "") + ";" +
                        (result != null ? result : "") + ";" +
                        (info != null ? info : "") + ";" +
                        (time != null ? time : "") + "\n");
                count++;
            }

            writer.close();
            rs.close();
            stmt.close();

            System.out.println("\nДанные сохранены в файл: " + filename);
            System.out.println(" Всего записей: " + count);

            // вывод на экран (НОВЫЙ запрос!)
            System.out.println("\n===== ВСЕ РЕЗУЛЬТАТЫ ИЗ БАЗЫ =====");
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery("SELECT * FROM string_operations");
            while (rs2.next()) {
                String res = rs2.getString("result");
                if (res != null && res.length() > 50) {
                    res = res.substring(0, 50) + "...";
                }
                System.out.println("[" + rs2.getInt("id") + "] " +
                        rs2.getString("operation_type") + " → " + res);
            }
            rs2.close();
            stmt2.close();

        } catch (SQLException e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
        } catch (UnsupportedEncodingException e) {
            System.out.println("Ошибка кодировки: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Ошибка файла: " + e.getMessage());
        }
    }
}