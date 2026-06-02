package com.agency.model;

public class Equipment {
    private int id;
    private String type;
    private Short size;
    private Short damageProcent;

    public Equipment() {}

    public Equipment(int id, String type, Short size, Short damageProcent) {
        this.id = id;
        this.type = type;
        this.size = size;
        this.damageProcent = damageProcent;
    }

    public Equipment(String type, Short size, Short damageProcent) {
        this(0, type, size, damageProcent);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Short getSize() { return size; }
    public void setSize(Short size) { this.size = size; }
    public Short getDamageProcent() { return damageProcent; }
    public void setDamageProcent(Short damageProcent) { this.damageProcent = damageProcent; }

    @Override
    public String toString() {
        return String.format("Снаряжение{id=%d, тип='%s', размер=%s, износ=%s%%}",
                id, type, size, damageProcent);
    }
}
