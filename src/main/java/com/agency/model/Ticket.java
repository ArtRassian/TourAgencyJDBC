package com.agency.model;

public class Ticket {
    private int idTourist;
    private int idTour;

    public Ticket() {}

    public Ticket(int idTourist, int idTour) {
        this.idTourist = idTourist;
        this.idTour = idTour;
    }

    public int getIdTourist() { return idTourist; }
    public void setIdTourist(int idTourist) { this.idTourist = idTourist; }
    public int getIdTour() { return idTour; }
    public void setIdTour(int idTour) { this.idTour = idTour; }

    @Override
    public String toString() {
        return String.format("Билет{турист_id=%d, тур_id=%d}", idTourist, idTour);
    }
}
