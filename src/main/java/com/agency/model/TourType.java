package com.agency.model;

import java.time.Duration;

public class TourType {
    private String name;
    private short difficult;
    private String equipmentType;
    private String specialization;
    private Duration duration;
    private Short maxNumOfTourists;

    public TourType() {}

    public TourType(String name, short difficult, String equipmentType,
                    String specialization, Duration duration, Short maxNumOfTourists) {
        this.name = name;
        this.difficult = difficult;
        this.equipmentType = equipmentType;
        this.specialization = specialization;
        this.duration = duration;
        this.maxNumOfTourists = maxNumOfTourists;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public short getDifficult() { return difficult; }
    public void setDifficult(short difficult) { this.difficult = difficult; }
    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) { this.equipmentType = equipmentType; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public Duration getDuration() { return duration; }
    public void setDuration(Duration duration) { this.duration = duration; }
    public Short getMaxNumOfTourists() { return maxNumOfTourists; }
    public void setMaxNumOfTourists(Short maxNumOfTourists) { this.maxNumOfTourists = maxNumOfTourists; }

    /** Возвращает длительность в виде «N дн. HH:mm» для отображения */
    public String getDurationFormatted() {
        if (duration == null) return "—";
        long totalHours = duration.toHours();
        long days = totalHours / 24;
        long hours = totalHours % 24;
        long minutes = duration.toMinutesPart();
        if (hours == 0 && minutes == 0) return days + " дн.";
        return String.format("%d дн. %02d:%02d", days, hours, minutes);
    }

    @Override
    public String toString() {
        return String.format("ТипТура{name='%s', difficult=%d, duration=%s, maxTourists=%s}",
                name, difficult, getDurationFormatted(), maxNumOfTourists);
    }
}
