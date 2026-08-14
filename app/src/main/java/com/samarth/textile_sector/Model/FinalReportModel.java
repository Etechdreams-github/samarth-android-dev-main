package com.samarth.textile_sector.Model;

/**
 * Created by pratik on 12/30/2017.
 */

public class FinalReportModel {
    private String id;
    private String sector;
    private String course;
    private String capacity;
    private String seats;
    private String remarks;

    public FinalReportModel() {

    }

    public String getId() {
        return id;
    }
    public String getRemarks() {
        return remarks;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public String getSeats() {
        return seats;
    }

    public void setSeats(String seats) {
        this.seats = seats;
    }




    public FinalReportModel(String id, String sector, String course, String capacity, String seats) {
        this.id = id;
        this.sector = sector;
        this.course = course;
        this.capacity = capacity;
        this.seats = seats;
    }


    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
