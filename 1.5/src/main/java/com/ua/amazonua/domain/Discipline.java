package com.ua.amazonua.domain;

/** Доменна модель навчальної дисципліни без залежностей від Spring. */
public class Discipline {
    private Long id;
    private String title;
    private String lecturer;
    private int semester;
    private int credits;
    private String department;
    private String format;

    public Discipline() { }

    public Discipline(Long id, String title, String lecturer, int semester, int credits,
                      String department, String format) {
        this.id = id;
        this.title = title;
        this.lecturer = lecturer;
        this.semester = semester;
        this.credits = credits;
        this.department = department;
        this.format = format;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getLecturer() { return lecturer; }
    public void setLecturer(String lecturer) { this.lecturer = lecturer; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
}
