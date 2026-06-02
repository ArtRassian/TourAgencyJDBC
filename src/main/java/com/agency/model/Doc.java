package com.agency.model;

import java.time.LocalDate;

public class Doc {
    private String docType;
    private long num;
    private int idTourist;
    private LocalDate expirationDate;

    public Doc() {}

    public Doc(String docType, long num, int idTourist, LocalDate expirationDate) {
        this.docType = docType;
        this.num = num;
        this.idTourist = idTourist;
        this.expirationDate = expirationDate;
    }

    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }
    public long getNum() { return num; }
    public void setNum(long num) { this.num = num; }
    public int getIdTourist() { return idTourist; }
    public void setIdTourist(int idTourist) { this.idTourist = idTourist; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    @Override
    public String toString() {
        return String.format("Документ{тип='%s', №=%d, турист_id=%d, до=%s}",
                docType, num, idTourist, expirationDate);
    }
}
