package com.samarth.textile_sector.Model;

/**
 * Created by pratik on 12/30/2017.
 */

public class CourseModel {
    private String id;
    private String couesecode;
    private String coursename;

    public CourseModel() {

    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCouesecode() {
        return couesecode;
    }

    public void setCouesecode(String couesecode) {
        this.couesecode = couesecode;
    }

    public String getCoursename() {
        return coursename;
    }

    public void setCoursename(String coursename) {
        this.coursename = coursename;
    }


    public CourseModel(String id, String couesecode, String coursename) {
        this.id = id;
        this.couesecode = couesecode;
        this.coursename = coursename;
    }


}
