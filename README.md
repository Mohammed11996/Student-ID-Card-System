# 🪪 Student ID Card Generation System

A complete Java Swing desktop application for managing student records and generating professional identity cards.

---

## 📋 Features

| Feature | Description |
|---|---|
| **Login System** | Admin authentication via MySQL |
| **Student CRUD** | Add, Edit, Delete, View students |
| **Photo Upload** | JFileChooser with live preview |
| **3 ID Card Templates** | Navy Classic, Green Modern, Purple Elegant |
| **QR Code** | ZXing-generated QR on every card |
| **Search** | Search by ID, Name, or Course |
| **Print** | Java Printing API with card-size support |
| **Export PNG** | High-resolution 1020×638 PNG |
| **Export PDF** | iText A4 landscape PDF |

---

## 🛠️ Tech Stack

- **Java 11+** with **Swing** GUI
- **JDBC** + **MySQL 8.x**
- **ZXing 3.5.2** — QR code generation
- **iText 5.5.13** — PDF export
- **Maven** — dependency management

---

## ⚙️ Setup Instructions

### 1. Database Setup

1. Open **MySQL Workbench** (or any MySQL client)
2. Run the schema file:
   ```sql
   SOURCE /path/to/StudentIDCardSystem/schema.sql;
   ```
3. This creates the database, tables, and inserts sample data.

**Default admin credentials:**
- Username: `admin`
- Password: `admin123`

---

### 2. Configure Database Connection

Edit `src/main/java/com/studentid/db/DBConnection.java`:

```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/student_id_system...";
private static final String DB_USER     = "root";       // ← your MySQL username
private static final String DB_PASSWORD = "root";       // ← your MySQL password
```

---

### 3. Build with Maven

```bash
cd StudentIDCardSystem
mvn clean package
```

This creates: `target/StudentIDCardSystem.jar`

---

### 4. Run the Application

```bash
java -jar target/StudentIDCardSystem.jar
```

Or from IDE:
- Set **Main class** to `com.studentid.Main`
- Add MySQL, ZXing, and iText jars to classpath (Maven handles this automatically)

---

## 📁 Project Structure

```
StudentIDCardSystem/
├── pom.xml                          ← Maven build file
├── schema.sql                       ← MySQL database schema
├── README.md
└── src/main/java/com/studentid/
    ├── Main.java                    ← Entry point
    ├── db/
    │   └── DBConnection.java        ← MySQL singleton connection
    ├── model/
    │   └── Student.java             ← Student entity (POJO)
    ├── ui/
    │   ├── UIConstants.java         ← Shared colors, fonts, helpers
    │   ├── Login.java               ← Animated login screen
    │   ├── Dashboard.java           ← Main navigation hub
    │   ├── StudentForm.java         ← Add / Edit / Delete students
    │   ├── SearchStudent.java       ← JTable search & actions
    │   ├── IDCardGenerator.java     ← 3 templates + QR + Print + Export
    │   └── PrintManager.java        ← Java Printing API wrapper
    └── util/
        └── QRCodeGenerator.java     ← ZXing QR code utility
```

---

## 🗄️ Database Tables

### `students`
| Column | Type | Description |
|---|---|---|
| `student_id` | VARCHAR(20) PK | Auto-generated (STU1001…) |
| `name` | VARCHAR(100) | Full name |
| `course` | VARCHAR(100) | Course/Branch |
| `year` | VARCHAR(30) | Year & Semester |
| `dob` | DATE | Date of Birth |
| `phone` | VARCHAR(15) | Phone (10 digits) |
| `address` | TEXT | Full address |
| `photo_path` | VARCHAR(500) | Absolute path to photo |

### `admins`
| Column | Type | Description |
|---|---|---|
| `id` | INT PK | Auto-increment |
| `username` | VARCHAR(50) | Login username |
| `password` | VARCHAR(255) | Login password |

---

## 🖥️ Screen Flow

```
Login Screen
    │
    └──► Dashboard (stats + quick actions)
              │
              ├──► Add Student (StudentForm)
              ├──► Search Students (SearchStudent JTable)
              │         └──► View ID Card (IDCardGenerator)
              │                   ├──► Template 1/2/3
              │                   ├──► Print
              │                   ├──► Export PNG
              │                   └──► Export PDF
              └──► Edit/Delete Student
```

---

## 🎨 ID Card Templates

| Template | Colors | Style |
|---|---|---|
| **Template 1** | Navy Blue + Amber | Classic horizontal layout |
| **Template 2** | Forest Green gradient | Modern vertical strip |
| **Template 3** | Deep Purple + Gold | Elegant dark theme |

---

## 🔐 Default Login

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

> ⚠️ Change these credentials in production.

---

## 📦 Dependencies (pom.xml)

```xml
mysql-connector-java     8.0.33
zxing core               3.5.2
zxing javase             3.5.2
itextpdf                 5.5.13.3
```

---

## 🐛 Troubleshooting

| Problem | Solution |
|---|---|
| "Database connection failed" | Check MySQL is running; verify DB_USER/DB_PASSWORD in DBConnection.java |
| "QR code shows placeholder" | Ensure ZXing jars are in classpath (mvn package handles this) |
| "PDF export failed" | Ensure iText jar is present; check file write permissions |
| "Photo not showing on card" | Use absolute file paths; ensure the image file still exists |

---

*Student ID Card Generation System — v1.0*
