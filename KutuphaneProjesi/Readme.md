# 📚 SmartLibrary - Kütüphane Yönetim Sistemi

Bu proje, Java Programlama dili kullanılarak geliştirilmiş, **Nesne Yönelimli Programlama (OOP)** prensiplerine dayalı ve **SQLite** veritabanı entegrasyonuna sahip bir masaüstü konsol uygulamasıdır.

Üniversite senaryosu baz alınarak; kitap takibi, öğrenci yönetimi ve ödünç alma/teslim etme süreçlerini yönetmek amacıyla tasarlanmıştır.

## 🚀 Proje Özellikleri

* **OOP Prensipleri:** Kalıtım (Inheritance), Kapsülleme (Encapsulation) ve Kompozisyon (Composition) yapıları aktif olarak kullanılmıştır.
* **Veritabanı Yönetimi:** Veriler `SQLite` veritabanında saklanır. Uygulama açıldığında veritabanı ve tablolar otomatik oluşturulur.
* **JDBC & CRUD:** Java Database Connectivity (JDBC) ile veri ekleme, okuma, güncelleme işlemleri yapılır.
* **Repository Deseni:** Veritabanı işlemleri, ana koddan ayrılarak ilgili sınıflarda (BookRepository, StudentRepository vb.) yönetilmiştir.
* **Güvenlik:** SQL Injection saldırılarına karşı `PreparedStatement` kullanılmıştır.

## 🛠️ Kullanılan Teknolojiler

* **Dil:** Java (JDK 17+)
* **Veritabanı:** SQLite
* **Kütüphane:** SQLite JDBC Driver
* **IDE:** VS Code / IntelliJ IDEA / Eclipse

## 📂 Sınıf Yapısı (Class Structure)

Proje aşağıdaki temel sınıflardan oluşur:

1.  **BaseEntity:** `Book`, `Student` ve `Loan` sınıflarının miras aldığı, ortak ID alanını tutan soyut (abstract) sınıf.
2.  **Book & Student:** Temel veri modelleri.
3.  **Loan:** Kitap ödünç alma işlemini temsil eden ve ilişkiyi tutan sınıf.
4.  **Database:** SQLite bağlantısını kuran ve tabloları oluşturan yardımcı sınıf.
5.  **Repository Sınıfları:** Her varlık (entity) için CRUD işlemlerini yöneten sınıflar.

## 💻 Kurulum ve Çalıştırma

Projeyi kendi bilgisayarınızda çalıştırmak için şu adımları izleyin:

1.  Bu projeyi bilgisayarınıza klonlayın veya indirin.
2.  Projeyi favori IDE'nizde (VS Code, IntelliJ vb.) açın.
3.  **ÖNEMLİ:** Projenin çalışması için `sqlite-jdbc` sürücüsünün (JAR dosyası) kütüphanelere eklenmesi gerekmektedir.
    * *VS Code için:* "Java Projects" > "Referenced Libraries" kısmından JAR dosyasını ekleyin.
4.  `SmartLibrary.java` dosyasını çalıştırın.
5.  Veritabanı dosyası (`smartlibrary.db`) proje dizininde otomatik oluşturulacaktır.

## 📋 Kullanım Menüsü

Uygulama çalıştığında konsol üzerinden şu işlemler yapılabilir:
1.  Kitap Ekleme / Listeleme
2.  Öğrenci Ekleme / Listeleme
3.  Kitap Ödünç Verme (Stok kontrolü yapılır)
4.  Ödünç Listesini Görüntüleme
5.  Kitap İade Alma

---
Developed by [Emre Gencer Şahin]