package com.samarth.textile_sector.Model;

/**
 * @author anfer
 */
public class PastExperienceModel {

    private String sNo;
    private String year;
    private String workOder;
    private String course;
    private String scheme;
    private String durationTraining;
    private String trainedCandidate;
    private String numberPlacement;


    public String getsNo() {
        return sNo;
    }

    public void setsNo(String sNo) {
        this.sNo = sNo;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getWorkOder() {
        return workOder;
    }

    public void setWorkOder(String workOder) {
        this.workOder = workOder;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getScheme() {
        return scheme;
    }

    public void setScheme(String scheme) {
        this.scheme = scheme;
    }

    public String getDurationTraining() {
        return durationTraining;
    }

    public void setDurationTraining(String durationTraining) {
        this.durationTraining = durationTraining;
    }

    public String getTrainedCandidate() {
        return trainedCandidate;
    }

    public void setTrainedCandidate(String trainedCandidate) {
        this.trainedCandidate = trainedCandidate;
    }

    public String getNumberPlacement() {
        return numberPlacement;
    }

    public void setNumberPlacement(String numberPlacement) {
        this.numberPlacement = numberPlacement;
    }




    public PastExperienceModel(String sNo, String year, String workOder, String course, String scheme, String durationTraining, String trainedCandidate, String numberPlacement) {
        this.sNo = sNo;
        this.year = year;
        this.workOder = workOder;
        this.course = course;
        this.scheme = scheme;
        this.durationTraining = durationTraining;
        this.trainedCandidate = trainedCandidate;
        this.numberPlacement = numberPlacement;
    }





}
