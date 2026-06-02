package com.agency.model;

public class Tourist {
    private int id;
    private String name;
    private String secondname;
    private String patronymic;
    private Short size;

    public Tourist() {}

    public Tourist(int id, String name, String secondname, String patronymic, Short size) {
        this.id = id;
        this.name = name;
        this.secondname = secondname;
        this.patronymic = patronymic;
        this.size = size;
    }

    public Tourist(String name, String secondname, String patronymic, Short size) {
        this(0, name, secondname, patronymic, size);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSecondname() { return secondname; }
    public void setSecondname(String secondname) { this.secondname = secondname; }
    public String getPatronymic() { return patronymic; }
    public void setPatronymic(String patronymic) { this.patronymic = patronymic; }
    public Short getSize() { return size; }
    public void setSize(Short size) { this.size = size; }

    public String getFullName() {
        return secondname + " " + name + (patronymic != null ? " " + patronymic : "");
    }

    @Override
    public String toString() {
        return String.format("Турист{id=%d, ФИО='%s', размер=%s}", id, getFullName(), size);
    }
}
