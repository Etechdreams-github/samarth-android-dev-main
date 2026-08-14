package com.samarth.textile_sector.Model;

import java.io.Serializable;

public class Infrastructure implements Serializable {

    private String infrastructure_name;
    public String caption;
    int schemeId;


    public void setCourse_Id(String course_Id) {
        this.course_Id = course_Id;
    }

    private String course_Id;

    public void setRoom_Id(String room_Id) {
        this.room_Id = room_Id;
    }

    private String room_Id;




    public String getTotal_count() {
        return total_count;
    }

    public void setTotal_count(String total_count) {
        this.total_count = total_count;
    }

    private String total_count;

    public String getInfrastructure_name() {
        return infrastructure_name;
    }

    public void setInfrastructure_name(String infrastructure_name) {
        this.infrastructure_name = infrastructure_name;
    }

    public String getTotal_ClassRoom() {
        return Total_ClassRoom;
    }

    public void setTotal_ClassRoom(String total_ClassRoom) {
        Total_ClassRoom = total_ClassRoom;
    }

    public String getTotal_Labs() {
        return Total_Labs;
    }

    public void setTotal_Labs(String total_Labs) {
        Total_Labs = total_Labs;
    }

    private String Total_ClassRoom;
    private String Total_Labs;
    private String center_Name;

    public void setCenter_Name(String center_Name) {
        this.center_Name = center_Name;
    }

    public void setState_Name(String state_Name) {
        this.state_Name = state_Name;
    }

    public void setDistrict_name(String district_name) {
        this.district_name = district_name;
    }

    private String state_Name;
    private String district_name;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private String id;

    public String getTrainingDone() {
        return trainingDone;
    }

    private String trainingDone;

    public String getTrainingExperience() {
        return trainingExperience;
    }

    private String trainingExperience;

    public void setIAInfrastructure_name(String IAInfrastructure_name) {
        this.IAInfrastructure_name = IAInfrastructure_name;
    }

    private String IAInfrastructure_name;

    public void setProposalDate(String proposalDate) {
        this.proposalDate = proposalDate;
    }

    private String proposalDate;

    public void setProposalNumber(String proposalNumber) {
        this.proposalNumber = proposalNumber;
    }

    private String proposalNumber;

    public void setAddress(String address) {
        this.address = address;
    }

    private String address;

    public void setStatus(String status) {
        this.status = status;
    }

    private String status;

    public String getTrainingImage() {
        return trainingImage;
    }

    private String trainingImage;

    public void setClassRoomName(String classRoomName) {
        this.classRoomName = classRoomName;
    }

    public void setCourse_Name(String course_Name) {
        this.course_Name = course_Name;
    }

    public void setVerifiedStatus(String verifiedStatus) {
        this.verifiedStatus = verifiedStatus;
    }

    private String classRoomName;
    private String course_Name;
    private String verifiedStatus;

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public void setMachineNameVerify(String machineNameVerify) {
        this.machineNameVerify = machineNameVerify;
    }

    private String machineName;
    private String machineNameVerify;

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    private String machineId;

    public String getCenter_Name() {
        return center_Name;
    }

    public String getState_Name() {
        return state_Name;
    }

    public String getDistrict_name() {
        return district_name;
    }

    public void setTrainingDone(String trainingDone) {
        this.trainingDone = trainingDone;
    }

    public void setTrainingExperience(String trainingExperience) {
        this.trainingExperience = trainingExperience;
    }

    public String getProposalDate() {
        return proposalDate;
    }

    public String getProposalNumber() {
        return proposalNumber;
    }

    public String getAddress() {
        return address;
    }

    public String getStatus() {
        return status;
    }

    public void setTrainingImage(String trainingImage) {
        this.trainingImage = trainingImage;
    }

    public String getIAInfrastructure_name() {
        return IAInfrastructure_name;
    }

    public String getClassRoomName() {
        return classRoomName;
    }

    public String getCourse_Name() {
        return course_Name;
    }

    public String getVerifiedStatus() {
        return verifiedStatus;
    }

    public String getCourse_Id() {
        return course_Id;
    }

    public String getRoom_Id() {
        return room_Id;
    }

    public boolean remarks;

    public void setRemarks(boolean remarks) {
        this.remarks = remarks;
    }
    public boolean getRemarks() {
        return remarks;
    }

    public String getMachineName() {
        return machineName;
    }

    public String getMachineNameVerify() {
        return machineNameVerify;
    }

    public String getMachineId() {
        return machineId;
    }

    public int getSchemeId() {
        return schemeId;
    }

    public void setSchemeId(int schemeId) {
        this.schemeId = schemeId;
    }

    private String typeOfCenter;
    private String coordinatorName, coordinatorMobile, coordinatorEmail;

    public String getTypeOfCenter() {
        return typeOfCenter;
    }

    public void setTypeOfCenter(String typeOfCenter) {
        this.typeOfCenter = typeOfCenter;
    }

    public String getCoordinatorName() {
        return coordinatorName;
    }

    public void setCoordinatorName(String coordinatorName) {
        this.coordinatorName = coordinatorName;
    }

    public String getCoordinatorMobile() {
        return coordinatorMobile;
    }

    public void setCoordinatorMobile(String coordinatorMobile) {
        this.coordinatorMobile = coordinatorMobile;
    }

    public String getCoordinatorEmail() {
        return coordinatorEmail;
    }

    public void setCoordinatorEmail(String coordinatorEmail) {
        this.coordinatorEmail = coordinatorEmail;
    }
}
