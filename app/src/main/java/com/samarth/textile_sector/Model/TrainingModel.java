package com.samarth.textile_sector.Model;

public class TrainingModel {
    String sr_no;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    String id;

    public String getSr_no() {
        return sr_no;
    }

    public void setSr_no(String sr_no) {
        this.sr_no = sr_no;
    }

    public String getTraining_center_name() {
        return training_center_name;
    }

    public void setTraining_center_name(String training_center_name) {
        this.training_center_name = training_center_name;
    }

    public String getTraining_center_address() {
        return training_center_address;
    }

    public void setTraining_center_address(String training_center_address) {
        this.training_center_address = training_center_address;
    }

    String training_center_name;
    String training_center_address;

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    boolean checked;

    public boolean isChecked() {
        return checked;
    }
}
