import java.io.*;
import java.util.*;


class Employee {
    private int id;
    private String name;
    private int age;
    private String department;
    private double salary;

    public Employee(int id, String name, int age, String department, double salary) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.department = department;
        this.salary = salary;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getDepartment() { return department; }
    public double getSalary() { return salary; }

    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setDepartment(String department) { this.department = department; }
    public void setSalary(double salary) { this.salary = salary; }

    public String toCSV() {
        // ID,Name,Age,Department,Salary
        return id + "," + escapeCsv(name) + "," + age + "," + escapeCsv(department) + "," + salary;
    }

    public static Employee fromCSV(String line) {
        // naive CSV parse for our simple data (commas not expected inside fields)
        String[] parts = splitCsvLine(line);
        if (parts.length < 5) return null;
        try {
            int id = Integer.parseInt(parts[0]);
            String name = unescapeCsv(parts[1]);
            int age = Integer.parseInt(parts[2]);
            String dept = unescapeCsv(parts[3]);
            double sal = Double.parseDouble(parts[4]);
            return new Employee(id, name, age, dept, sal);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }

    private static String unescapeCsv(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length()-1).replace("\"\"", "\"");
        }
        return s;
    }

    // very small CSV splitter that respects quoted values
    private static String[] splitCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i=0;i<line.length();i++){
            char c = line.charAt(i);
            if (c == '\"') {
                // toggle or handle double quote inside quotes
                if (inQuotes && i+1 < line.length() && line.charAt(i+1) == '\"') {
                    cur.append('\"'); // escaped quote
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    @Override
    public String toString() {
        return String.format("ID:%d | Name:%s | Age:%d | Dept:%s | Salary:%.2f",
                id, name, age, department, salary);
    }
}

class EmployeeManager {
    private List<Employee> employees = new ArrayList<>();
    private File dataFile;

    public EmployeeManager(String filePath) {
        this.dataFile = new File(filePath);
        loadFromFile();
    }

    public void loadFromFile() {
        employees.clear();
        if (!dataFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Employee e = Employee.fromCSV(line);
                if (e != null) employees.add(e);
            }
        } catch (IOException e) {
            System.err.println("Error reading data file: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dataFile))) {
            for (Employee e : employees) {
                bw.write(e.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving data file: " + e.getMessage());
        }
    }

    public List<Employee> listAll() {
        return new ArrayList<>(employees);
    }

    public Employee findById(int id) {
        for (Employee e : employees) if (e.getId() == id) return e;
        return null;
    }

    public void add(Employee e) {
        employees.add(e);
        saveToFile();
    }

    public boolean update(int id, String name, Integer age, String dept, Double salary) {
        Employee e = findById(id);
        if (e == null) return false;
        if (name != null) e.setName(name);
        if (age != null) e.setAge(age);
        if (dept != null) e.setDepartment(dept);
        if (salary != null) e.setSalary(salary);
        saveToFile();
        return true;
    }

    public boolean delete(int id) {
        Iterator<Employee> it = employees.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public int nextId() {
        int max = 0;
        for (Employee e : employees) if (e.getId() > max) max = e.getId();
        return max + 1;
    }
}

public class epm {
    private static final Scanner sc = new Scanner(System.in);
    private static EmployeeManager manager;

    public static void main(String[] args) {
        // Data file will be in current directory; you can change path if you want
        String dataFile = "employees.csv";
        manager = new EmployeeManager(dataFile);
        System.out.println("=== Employee Profile Management ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": addEmployee(); break;
                case "2": listEmployees(); break;
                case "3": updateEmployee(); break;
                case "4": deleteEmployee(); break;
                case "5": searchEmployee(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option. Try again."); break;
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add employee");
        System.out.println("2. List all employees");
        System.out.println("3. Update employee");
        System.out.println("4. Delete employee");
        System.out.println("5. Search employee by ID");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addEmployee() {
        int id = manager.nextId();
        System.out.println("Creating new employee (ID will be " + id + ")");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        int age = readInt("Age: ");
        System.out.print("Department: ");
        String dept = sc.nextLine().trim();
        double salary = readDouble("Salary: ");
        Employee e = new Employee(id, name, age, dept, salary);
        manager.add(e);
        System.out.println("Employee added: " + e);
    }

    private static void listEmployees() {
        List<Employee> list = manager.listAll();
        if (list.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("Employees:");
        for (Employee e : list) {
            System.out.println(e);
        }
    }

    private static void updateEmployee() {
        int id = readInt("Enter employee ID to update: ");
        Employee e = manager.findById(id);
        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println("Current: " + e);
        System.out.print("New name (leave empty to keep): ");
        String name = sc.nextLine().trim();
        Integer age = readIntOrNull("New age (leave empty to keep): ");
        System.out.print("New department (leave empty to keep): ");
        String dept = sc.nextLine().trim();
        Double salary = readDoubleOrNull("New salary (leave empty to keep): ");

        boolean ok = manager.update(id,
                name.isEmpty() ? null : name,
                age,
                dept.isEmpty() ? null : dept,
                salary);
        if (ok) System.out.println("Updated: " + manager.findById(id));
        else System.out.println("Update failed.");
    }

    private static void deleteEmployee() {
        int id = readInt("Enter employee ID to delete: ");
        Employee e = manager.findById(id);
        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.print("Are you sure you want to delete " + e.getName() + " (y/n)? ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (confirm.equals("y") || confirm.equals("yes")) {
            if (manager.delete(id)) System.out.println("Deleted.");
            else System.out.println("Delete failed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void searchEmployee() {
        int id = readInt("Enter employee ID to search: ");
        Employee e = manager.findById(id);
        if (e == null) System.out.println("Employee not found.");
        else System.out.println(e);
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static Integer readIntOrNull(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return null;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number, keeping previous.");
            return null;
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static Double readDoubleOrNull(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return null;
        try {
            return Double.parseDouble(line);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number, keeping previous.");
            return null;
        }
    }
}