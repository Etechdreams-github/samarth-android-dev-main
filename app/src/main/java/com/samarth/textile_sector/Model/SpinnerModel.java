package com.samarth.textile_sector.Model;

/**
 * Created by pratik on 12/30/2017.
 */

public class SpinnerModel {
    private String progress_id;

    public String getSpinnerID() {
        return progress_id;
    }

    public void setSpinnerID(String progress_id) {
        this.progress_id = progress_id;
    }

    public String getSpinnerName() {
        return progress_title;
    }

    public void setSpinnerName(String progress_title) {
        this.progress_title = progress_title;
    }

    public String getProgress_value() {
        return progress_value;
    }

    public void setProgress_value(String progress_value) {
        this.progress_value = progress_value;
    }

    private String progress_title;
    private String progress_value;

    public String getProgress_value_change() {
        return progress_value_change;
    }

    public void setProgress_value_change(String progress_value_change) {
        this.progress_value_change = progress_value_change;
    }

    private String progress_value_change;

    public void setSpinnerAddress(String spinnerAddress) {
        this.spinnerAddress = spinnerAddress;
    }

    private String spinnerAddress;


    public String getSpinnerAddress() {
        return spinnerAddress;
    }
}
