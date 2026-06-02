package com.agency.model;

public class DocType {
    private String tour;
    private String doc;
    private Short difficult;

    public DocType() {}

    public DocType(String tour, String doc, Short difficult) {
        this.tour = tour;
        this.doc = doc;
        this.difficult = difficult;
    }

    public String getTour() { return tour; }
    public void setTour(String tour) { this.tour = tour; }
    public String getDoc() { return doc; }
    public void setDoc(String doc) { this.doc = doc; }
    public Short getDifficult() { return difficult; }
    public void setDifficult(Short difficult) { this.difficult = difficult; }

    @Override
    public String toString() {
        return String.format("ТипДокумента{тур='%s', документ='%s', сложность=%s}",
                tour, doc, difficult);
    }
}
