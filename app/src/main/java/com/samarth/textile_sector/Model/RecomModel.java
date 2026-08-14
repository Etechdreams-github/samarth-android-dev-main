package com.samarth.textile_sector.Model;

/**
 * Created by pratik on 12/30/2017.
 */

public class RecomModel {
    private String id;
    private String sector;
    private String course;
    private String noofmachine;
    private String seats;

    private String sector_verify;
    private String course_verify;
    private String machine_verify;
    private String seats_verify;

    public String getSector_verify_change() {
        return sector_verify_change;
    }

    public void setSector_verify_change(String sector_verify_change) {
        this.sector_verify_change = sector_verify_change;
    }

    public String getCourse_verify_change() {
        return course_verify_change;
    }

    public void setCourse_verify_change(String course_verify_change) {
        this.course_verify_change = course_verify_change;
    }

    public String getMachine_verify_change() {
        return machine_verify_change;
    }

    public void setMachine_verify_change(String machine_verify_change) {
        this.machine_verify_change = machine_verify_change;
    }

    public String getSeats_verify_change() {
        return seats_verify_change;
    }

    public void setSeats_verify_change(String seats_verify_change) {
        this.seats_verify_change = seats_verify_change;
    }

    private String sector_verify_change;
    private String course_verify_change;
    private String machine_verify_change;
    private String seats_verify_change;
    private String remarks;
    private String courseId;

    public String getRemarks() {
        return remarks;
    }
    public String getCourseId() {
        return courseId;
    }


    public String getSector_verify() {
        return sector_verify;
    }

    public void setSector_verify(String sector_verify) {
        this.sector_verify = sector_verify;
    }

    public String getCourse_verify() {
        return course_verify;
    }

    public void setCourse_verify(String course_verify) {
        this.course_verify = course_verify;
    }

    public String getMachine_verify() {
        return machine_verify;
    }

    public void setMachine_verify(String machine_verify) {
        this.machine_verify = machine_verify;
    }

    public String getSeats_verify() {
        return seats_verify;
    }

    public void setSeats_verify(String seats_verify) {
        this.seats_verify = seats_verify;
    }


    public RecomModel() {
        this.id = id;
        this.sector = sector;
        this.course = course;
        this.noofmachine = noofmachine;
        this.seats = seats;
    }


    public String getId() {
        return id;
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

    public String getNoofmachine() {
        return noofmachine;
    }

    public void setNoofmachine(String noofmachine) {
        this.noofmachine = noofmachine;
    }

    public String getSeats() {
        return seats;
    }

    public void setSeats(String seats) {
        this.seats = seats;
    }


    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
