package com.samarth.textile_sector.Model;

import java.util.ArrayList;

/**
 * Created by pratik on 12/30/2017.
 */

public class CourseSpinnerModel {
    private String id;
    private String sectorID;
    private String courseName;
    private String theoryHr;
    private String labHr;
    private String hors;
    private String tcid,image;

    public String getLabRoom() {
        return labRoom;
    }

    public String getClassRoom() {
        return classRoom;
    }

    public String getNoOfBactch() {
        return noOfBactch;
    }

    public String getNSQF() {
        return NSQF;
    }

    private String labRoom;
    private String classRoom;
    private String noOfBactch;
    private String NSQF;
    private String decision;

    public String getVerifyClass_Room() {
        return verifyClass_Room;
    }

    public String getVerifyLabs() {
        return verifyLabs;
    }

    public String getVerifyBatch_Proposed() {
        return verifyBatch_Proposed;
    }

    public String getVerifyNSQF_Level() {
        return verifyNSQF_Level;
    }

    public String getVerifyTotal_hours() {
        return verifyTotal_hours;
    }

    public String getVerifyPractical_Hour() {
        return verifyPractical_Hour;
    }

    public String getVerifyThe_Hours() {
        return verifyThe_Hours;
    }

    public void setVerifyCourse_Code(String verifyCourse_Code) {
        this.verifyCourse_Code = verifyCourse_Code;
    }

    private String verifyCourse_Code;

    public String getImage_Verify() {
        return image_Verify;
    }

    public String getImageType() {
        return imageType;
    }

    private String imageType,image_Verify;
    private String verifyClass_Room;
    private String verifyLabs;
    private String verifyBatch_Proposed;
    private String verifyNSQF_Level;
    private String verifyTotal_hours;
    private String verifyPractical_Hour;
    private String verifyThe_Hours;

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    private String courseId;

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    private String roomId;

    public ArrayList<CourseSpinnerModel> getPrefilled_Image() {
        return prefilled_Image;
    }

    public ArrayList<CourseSpinnerModel> getVerified_Image() {
        return verified_Image;
    }

    private ArrayList<CourseSpinnerModel> prefilled_Image,verified_Image;

    public String getImage_path() {
        return image_path;
    }

    private String image_path;

    public String getDecision() {
        return decision;
    }

    public String getRemarks() {
        return remarks;
    }

    private String remarks;

    public String getTcid() {
        return tcid;
    }

    public void setTcid(String tcid) {
        this.tcid = tcid;
    }




    public CourseSpinnerModel() {

    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSectorID() {
        return sectorID;
    }

    public void setSectorID(String sectorID) {
        this.sectorID = sectorID;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTheoryHr() {
        return theoryHr;
    }

    public void setTheoryHr(String theoryHr) {
        this.theoryHr = theoryHr;
    }

    public String getLabHr() {
        return labHr;
    }

    public void setLabHr(String labHr) {
        this.labHr = labHr;
    }

    public String getHors() {
        return hors;
    }

    public void setHors(String hors) {
        this.hors = hors;
    }


    public void setLabRoom(String labRoom) {
        this.labRoom = labRoom;
    }

    public void setClassRoom(String classRoom) {
        this.classRoom = classRoom;
    }

    public void setNoOfBactch(String noOfBactch) {
        this.noOfBactch = noOfBactch;
    }

    public void setNSQF(String NSQF) {
        this.NSQF = NSQF;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public void setVerifyThe_Hours(String verifyThe_Hours) {
        this.verifyThe_Hours = verifyThe_Hours;
    }

    public void setVerifyPractical_Hour(String verifyPractical_Hour) {
        this.verifyPractical_Hour = verifyPractical_Hour;
    }

    public void setVerifyTotal_hours(String verifyTotal_hours) {
        this.verifyTotal_hours = verifyTotal_hours;
    }

    public void setVerifyNSQF_Level(String verifyNSQF_Level) {
        this.verifyNSQF_Level = verifyNSQF_Level;
    }

    public void setVerifyBatch_Proposed(String verifyBatch_Proposed) {
        this.verifyBatch_Proposed = verifyBatch_Proposed;
    }

    public void setVerifyLabs(String verifyLabs) {
        this.verifyLabs = verifyLabs;
    }

    public void setVerifyClass_Room(String verifyClass_Room) {
        this.verifyClass_Room = verifyClass_Room;
    }

    public String getVerifyCourse_Code() {
        return verifyCourse_Code;
    }

    public void setImage_Verify(String image_Verify) {
        this.image_Verify = image_Verify;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public void setImage_path(String image_path) {
        this.image_path = image_path;
    }

    public void setPrefilled_Image(ArrayList<CourseSpinnerModel> prefilled_Image) {
        this.prefilled_Image = prefilled_Image;
    }

    public void setVerified_Image(ArrayList<CourseSpinnerModel> verified_Image) {
        this.verified_Image = verified_Image;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getRoomId() {
        return roomId;
    }
}
