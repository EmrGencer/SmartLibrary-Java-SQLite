import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.List;

// --- 1. MODEL KATMANI (Entities) ---

// Kalıtım (Inheritance) Örneği: Tüm tablolarda ortak olan ID alanını buraya alıyoruz.
abstract class BaseEntity {
    protected int id;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}

class Book extends BaseEntity {
    private String title;
    private String author;
    private int year;

    // Constructor (Yapıcı Metot)
    public Book(int id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    // Book eklerken id henüz belli olmayabilir (Auto Increment), bu yüzden id'siz constructor
    public Book(String title, String author, int year) {
        this.title = title;
        this.author = author;
        this.year = year;
    }

    // Getter Metotları
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getYear() { return year; }

    @Override
    public String toString() {
        return "Kitap [ID=" + id + ", Başlık=" + title + ", Yazar=" + author + ", Yıl=" + year + "]";
    }
}

class Student extends BaseEntity {
    private String name;
    private String department;

    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public Student(String name, String department) {
        this.name = name;
        this.department = department;
    }

    public String getName() { return name; }
    public String getDepartment() { return department; }

    @Override
    public String toString() {
        return "Öğrenci [ID=" + id + ", Ad=" + name + ", Bölüm=" + department + "]";
    }
}

class Loan extends BaseEntity {
    private int bookId;
    private int studentId;
    private String dateBorrowed;
    private String dateReturned;

    public Loan(int id, int bookId, int studentId, String dateBorrowed, String dateReturned) {
        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.dateBorrowed = dateBorrowed;
        this.dateReturned = dateReturned;
    }

    public Loan(int bookId, int studentId, String dateBorrowed) {
        this.bookId = bookId;
        this.studentId = studentId;
        this.dateBorrowed = dateBorrowed;
        this.dateReturned = null;
    }

    public int getBookId() { return bookId; }
    public int getStudentId() { return studentId; }
    public String getDateBorrowed() { return dateBorrowed; }
    public String getDateReturned() { return dateReturned; }

    @Override
    public String toString() {
        return "İşlem [ID=" + id + ", KitapID=" + bookId + ", ÖğrenciID=" + studentId + 
               ", Alış=" + dateBorrowed + ", Teslim=" + (dateReturned == null ? "Teslim Edilmedi" : dateReturned) + "]";
    }
}

// --- 2. VERİ TABANI KATMANI (Database Handler) ---

class Database {
    // Veri tabanı dosyası proje klasöründe oluşturulacak
    private static final String URL = "jdbc:sqlite:smartlibrary.db";

    public static Connection connect() {
        Connection conn = null;
        try {
            // SQLite JDBC bağlantısı
            conn = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("Veri tabanı bağlantı hatası: " + e.getMessage());
        }
        return conn;
    }

    public static void initialize() {
        // Tabloları oluşturma
        String sqlBooks = "CREATE TABLE IF NOT EXISTS books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "year INTEGER)";

        String sqlStudents = "CREATE TABLE IF NOT EXISTS students (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "department TEXT)";

        String sqlLoans = "CREATE TABLE IF NOT EXISTS loans (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bookId INTEGER, " +
                "studentId INTEGER, " +
                "dateBorrowed TEXT, " +
                "dateReturned TEXT)";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sqlBooks);
            stmt.execute(sqlStudents);
            stmt.execute(sqlLoans);
            // System.out.println("Veri tabanı ve tablolar kontrol edildi/oluşturuldu.");

        } catch (SQLException e) {
            System.out.println("Tablo oluşturma hatası: " + e.getMessage());
        }
    }
}

// --- 3. REPOSITORY KATMANI (Veri Erişim Nesneleri) ---

class BookRepository {
    // JDBC CRUD İşlemi: Create (Ekleme)
    public void add(Book book) {
        String sql = "INSERT INTO books(title, author, year) VALUES(?,?,?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // PreparedStatement kullanımı (Güvenlik ve Performans için)
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setInt(3, book.getYear());
            pstmt.executeUpdate();
            System.out.println("-> Kitap başarıyla eklendi.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // JDBC CRUD İşlemi: Read (Okuma) - Koleksiyon Dönüşü (ArrayList)
    public List<Book> getAll() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return books;
    }
}

class StudentRepository {
    public void add(Student student) {
        String sql = "INSERT INTO students(name, department) VALUES(?,?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.executeUpdate();
            System.out.println("-> Öğrenci başarıyla eklendi.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Student> getAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return students;
    }
}

class LoanRepository {
    
    // Kitabın şu an ödünçte olup olmadığını kontrol et
    public boolean isBookBorrowed(int bookId) {
        String sql = "SELECT count(*) FROM loans WHERE bookId = ? AND dateReturned IS NULL";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()) {
                return rs.getInt(1) > 0; // 0'dan büyükse kitap dışarıdadır
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public void add(Loan loan) {
        // Basit kontrol: Kitap zaten başkasında mı?
        if(isBookBorrowed(loan.getBookId())) {
            System.out.println("HATA: Bu kitap şu an başkasında ödünçte!");
            return;
        }

        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed) VALUES(?,?,?)";
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getStudentId());
            pstmt.setString(3, loan.getDateBorrowed());
            pstmt.executeUpdate();
            System.out.println("-> Kitap ödünç verildi.");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Kitap İade İşlemi (Update)
    public void returnBook(int bookId, String returnDate) {
        // Sadece teslim edilmemiş (dateReturned IS NULL) kaydı güncelle
        String sql = "UPDATE loans SET dateReturned = ? WHERE bookId = ? AND dateReturned IS NULL";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, returnDate);
            pstmt.setInt(2, bookId);
            
            int affectedRows = pstmt.executeUpdate();
            if(affectedRows > 0) {
                System.out.println("-> Kitap başarıyla teslim alındı.");
            } else {
                System.out.println("-> Hata: Bu kitap şu an ödünçte görünmüyor veya ID yanlış.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Loan> getAll() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM loans";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                loans.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return loans;
    }
}

// --- 4. ANA UYGULAMA (Main Class) ---

public class SmartLibrary {

    // Kompozisyon Örneği: Ana uygulama repository'leri içinde barındırır.
    private static BookRepository bookRepo = new BookRepository();
    private static StudentRepository studentRepo = new StudentRepository();
    private static LoanRepository loanRepo = new LoanRepository();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Uygulama başladığında tabloları oluştur
        Database.initialize();
        
        System.out.println("=== SmartLibrary Yönetim Sistemi Başlatıldı ===");

        while (true) {
            System.out.println("\n--- MENÜ ---");
            System.out.println("1. Kitap Ekle");
            System.out.println("2. Kitapları Listele");
            System.out.println("3. Öğrenci Ekle");
            System.out.println("4. Öğrencileri Listele");
            System.out.println("5. Kitap Ödünç Ver");
            System.out.println("6. Ödünç Listesini Görüntüle");
            System.out.println("7. Kitap Geri Teslim Al");
            System.out.println("0. Çıkış");
            System.out.print("Seçiminiz: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                choice = -1; 
            }

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    listBooks();
                    break;
                case 3:
                    addStudent();
                    break;
                case 4:
                    listStudents();
                    break;
                case 5:
                    borrowBook();
                    break;
                case 6:
                    listLoans();
                    break;
                case 7:
                    returnBook();
                    break;
                case 0:
                    System.out.println("Sistemden çıkılıyor...");
                    return;
                default:
                    System.out.println("Geçersiz seçim, tekrar deneyin.");
            }
        }
    }

    private static void addBook() {
        System.out.print("Kitap Başlığı: ");
        String title = scanner.nextLine();
        System.out.print("Yazar: ");
        String author = scanner.nextLine();
        System.out.print("Yıl: ");
        int year = Integer.parseInt(scanner.nextLine());

        Book newBook = new Book(title, author, year);
        bookRepo.add(newBook);
    }

    private static void listBooks() {
        List<Book> books = bookRepo.getAll();
        if(books.isEmpty()) {
            System.out.println("Kayıtlı kitap yok.");
        } else {
            System.out.println("\n--- KİTAP LİSTESİ ---");
            for (Book b : books) {
                System.out.println(b);
            }
        }
    }

    private static void addStudent() {
        System.out.print("Öğrenci Adı: ");
        String name = scanner.nextLine();
        System.out.print("Bölüm: ");
        String dept = scanner.nextLine();

        Student newStudent = new Student(name, dept);
        studentRepo.add(newStudent);
    }

    private static void listStudents() {
        List<Student> students = studentRepo.getAll();
        if(students.isEmpty()) {
            System.out.println("Kayıtlı öğrenci yok.");
        } else {
            System.out.println("\n--- ÖĞRENCİ LİSTESİ ---");
            for (String s : students.stream().map(Object::toString).toList()) { // Stream API alternatifi veya foreach
                System.out.println(s);
            }
        }
    }

    private static void borrowBook() {
        listBooks(); // Kullanıcı ID görsün diye
        System.out.print("\nÖdünç verilecek Kitap ID: ");
        int bookId = Integer.parseInt(scanner.nextLine());

        listStudents(); // Kullanıcı ID görsün diye
        System.out.print("Ödünç alacak Öğrenci ID: ");
        int studentId = Integer.parseInt(scanner.nextLine());

        System.out.print("Tarih (GG.AA.YYYY): ");
        String date = scanner.nextLine();

        Loan loan = new Loan(bookId, studentId, date);
        loanRepo.add(loan);
    }

    private static void listLoans() {
        List<Loan> loans = loanRepo.getAll();
        if(loans.isEmpty()) {
            System.out.println("Herhangi bir işlem kaydı yok.");
        } else {
            System.out.println("\n--- ÖDÜNÇ LİSTESİ ---");
            for (Loan l : loans) {
                System.out.println(l);
            }
        }
    }

    private static void returnBook() {
        System.out.print("İade edilecek Kitap ID: ");
        int bookId = Integer.parseInt(scanner.nextLine());
        
        System.out.print("İade Tarihi (GG.AA.YYYY): ");
        String date = scanner.nextLine();

        loanRepo.returnBook(bookId, date);
    }
}