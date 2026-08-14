package com.samarth.textile_sector.Model;

public class GrievanceStatusModel {
    String id;
    String name;
    String category;

    public String getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(String responseDate) {
        this.responseDate = responseDate;
    }

    String responseDate;

    public String getGroComment() {
        return groComment;
    }

    public void setGroComment(String groComment) {
        this.groComment = groComment;
    }

    String groComment;

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    String response;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getGrievance() {
        return grievance;
    }

    public void setGrievance(String grievance) {
        this.grievance = grievance;
    }

    public String getRievance_no() {
        return rievance_no;
    }

    public void setRievance_no(String rievance_no) {
        this.rievance_no = rievance_no;
    }

    String phone;
    String email;
    String subject;
    String grievance;
    String rievance_no;

    public String getStatus() {
        return status;
    }

    String status;

    public void setStatus(String status) {
        this.status = status;
    }
}
