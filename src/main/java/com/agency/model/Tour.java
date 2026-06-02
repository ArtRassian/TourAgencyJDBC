package com.agency.model;

import java.time.LocalDateTime;

public class Tour {
    private int id;
    private int inspectorId;
    private String tourName;
    private short difficult;
    private LocalDateTime startTime;

    public Tour() {}

    public Tour(int id, int inspectorId, String tourName, short difficult, LocalDateTime startTime) {
        this.id = id;
        this.inspectorId = inspectorId;
        this.tourName = tourName;
        this.difficult = difficult;
        this.startTime = startTime;
    }

    public Tour(int inspectorId, String tourName, short difficult, LocalDateTime startTime) {
        this(0, inspectorId, tourName, difficult, startTime);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getInspectorId() { return inspectorId; }
    public void setInspectorId(int inspectorId) { this.inspectorId = inspectorId; }
    public String getTourName() { return tourName; }
    public void setTourName(String tourName) { this.tourName = tourName; }
    public short getDifficult() { return difficult; }
    public void setDifficult(short difficult) { this.difficult = difficult; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    @Override
    public String toString() {
        return String.format("Тур{id=%d, название='%s', сложность=%d, начало=%s}",
                id, tourName, difficult, startTime);
    }
}
