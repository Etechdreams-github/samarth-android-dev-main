package com.samarth.textile_sector.Model;

/**
 * @author anfer
 */
public class ThreeReport {

    private String trainingCenterName;
    private String location;
    private String courseName;
    private String mcPrpposed;
    private String mcAvalable;
    private String totalTrainingHour;
    private String trainingHourPerday;
    private String theoreticalTraining;
    private String practicalTraining;
    private String remarks;
    private String id;

    public String getSrnumber() {
        return srnumber;
    }

    public void setSrnumber(String srnumber) {
        this.srnumber = srnumber;
    }

    private String srnumber;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ThreeReport() {

    }

    public String getTrainingCenterName() {
        return trainingCenterName;
    }

    public void setTrainingCenterName(String trainingCenterName) {
        this.trainingCenterName = trainingCenterName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getMcPrpposed() {
        return mcPrpposed;
    }

    public void setMcPrpposed(String mcPrpposed) {
        this.mcPrpposed = mcPrpposed;
    }

    public String getMcAvalable() {
        return mcAvalable;
    }

    public void setMcAvalable(String mcAvalable) {
        this.mcAvalable = mcAvalable;
    }

    public String getTotalTrainingHour() {
        return totalTrainingHour;
    }

    public void setTotalTrainingHour(String totalTrainingHour) {
        this.totalTrainingHour = totalTrainingHour;
    }

    public String getTrainingHourPerday() {
        return trainingHourPerday;
    }

    public void setTrainingHourPerday(String trainingHourPerday) {
        this.trainingHourPerday = trainingHourPerday;
    }

    public String getTheoreticalTraining() {
        return theoreticalTraining;
    }

    public void setTheoreticalTraining(String theoreticalTraining) {
        this.theoreticalTraining = theoreticalTraining;
    }

    public String getPracticalTraining() {
        return practicalTraining;
    }

    public void setPracticalTraining(String practicalTraining) {
        this.practicalTraining = practicalTraining;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }



    public ThreeReport(String trainingCenterName, String location, String courseName, String mcPrpposed, String mcAvalable, String totalTrainingHour, String trainingHourPerday, String theoreticalTraining, String practicalTraining, String remarks) {
        this.trainingCenterName = trainingCenterName;
        this.location = location;
        this.courseName = courseName;
        this.mcPrpposed = mcPrpposed;
        this.mcAvalable = mcAvalable;
        this.totalTrainingHour = totalTrainingHour;
        this.trainingHourPerday = trainingHourPerday;
        this.theoreticalTraining = theoreticalTraining;
        this.practicalTraining = practicalTraining;
        this.remarks = remarks;
    }







    






}
