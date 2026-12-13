package com.studentid.model;

/**
 * Student — Encapsulates all student data fields.
 * Follows JavaBean conventions with full getters/setters.
 */
public class Student {

    // ── Fields ────────────────────────────────────────────────────────────────
    private String studentId;
    private String name;
    private String course;
    private String year;
    private String dob;       // stored as "yyyy-MM-dd"
    private String phone;
    private String address;
    private String photoPath; // absolute path on disk (may be null)

    // ── Constructors ──────────────────────────────────────────────────────────

    public Student() {}

    public Student(String studentId, String name, String course, String year,
                   String dob, String phone, String address, String photoPath) {
        this.studentId = studentId;
        this.name      = name;
        this.course    = course;
        this.year      = year;
        this.dob       = dob;
        this.phone     = phone;
        this.address   = address;
        this.photoPath = photoPath;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getStudentId()             { return studentId; }
    public void   setStudentId(String id)    { this.studentId = id; }

    public String getName()                  { return name; }
    public void   setName(String name)       { this.name = name; }

    public String getCourse()                { return course; }
    public void   setCourse(String course)   { this.course = course; }

    public String getYear()                  { return year; }
    public void   setYear(String year)       { this.year = year; }

    public String getDob()                   { return dob; }
    public void   setDob(String dob)         { this.dob = dob; }

    public String getPhone()                 { return phone; }
    public void   setPhone(String phone)     { this.phone = phone; }

    public String getAddress()               { return address; }
    public void   setAddress(String addr)    { this.address = addr; }

    public String getPhotoPath()             { return photoPath; }
    public void   setPhotoPath(String path)  { this.photoPath = path; }

    // ── Utility ───────────────────────────────────────────────────────────────

    /** Returns true if this student has a photo on disk. */
    public boolean hasPhoto() {
        return photoPath != null && !photoPath.isBlank()
                && new java.io.File(photoPath).exists();
    }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name=" + name
                + ", course=" + course + ", year=" + year + "}";
    }
}

