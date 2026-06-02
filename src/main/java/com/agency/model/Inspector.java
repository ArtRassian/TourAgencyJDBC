package com.agency.model;

import java.time.LocalDate;

public class Inspector {
    private int id;
    private String specialization;
    private LocalDate expirationDate;
    private String fcs;

    public Inspector() {}

    public Inspector(int id, String specialization, LocalDate expirationDate, String fcs) {
        this.id = id;
        this.specialization = specialization;
        this.expirationDate = expirationDate;
        this.fcs = fcs;
    }

    public Inspector(String specialization, LocalDate expirationDate, String fcs) {
        this(0, specialization, expirationDate, fcs);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
    public String getFcs() { return fcs; }
    public void setFcs(String fcs) { this.fcs = fcs; }

    @Override
    public String toString() {
        return String.format("Инспектор{id=%d, ФИО='%s', специализация='%s', действует до=%s}",
                id, fcs, specialization, expirationDate);
    }
}
