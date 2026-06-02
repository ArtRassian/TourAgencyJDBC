package com.agency.model;

public class SheringAct {
    private int idTour;
    private int idEquipment;

    public SheringAct() {}

    public SheringAct(int idTour, int idEquipment) {
        this.idTour = idTour;
        this.idEquipment = idEquipment;
    }

    public int getIdTour() { return idTour; }
    public void setIdTour(int idTour) { this.idTour = idTour; }
    public int getIdEquipment() { return idEquipment; }
    public void setIdEquipment(int idEquipment) { this.idEquipment = idEquipment; }

    @Override
    public String toString() {
        return String.format("АктПередачи{тур_id=%d, снаряжение_id=%d}", idTour, idEquipment);
    }
}
