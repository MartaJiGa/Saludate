package com.svalero.saludate.ui;

import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;

public class HealthEntryUI {

    //region Properties

    private String id;
    private String idUser;
    private HealthItem healthItem;
    private String stringValue;
    private Integer intValue;
    private Double decimalValue;
    private String imageValue; // Firebase Storage URL
    private String dateValue;
    private Boolean booleanValue;
    private String dateString;

    //endregion

    //region Constructor

    public HealthEntryUI() {}

    //endregion

    //region Methods

    public HealthEntry toHealthEntry() {
        HealthEntry entry = new HealthEntry();
        entry.setId(this.id);
        entry.setIdUser(this.idUser);
        entry.setDateString(this.dateString);

        if (this.healthItem != null)
            entry.setIdHealthItem(this.healthItem.getId());

        entry.setStringValue(this.stringValue);
        entry.setIntValue(this.intValue);
        entry.setDecimalValue(this.decimalValue);
        entry.setImageValue(this.imageValue);
        entry.setDateValue(this.dateValue);
        entry.setBooleanValue(this.booleanValue);

        return entry;
    }

    //endregion

    //region Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public HealthItem getHealthItem() {
        return healthItem;
    }

    public void setHealthItem(HealthItem healthItem) {
        this.healthItem = healthItem;
    }

    public String getStringValue() {
        return stringValue;
    }

    public void setStringValue(String stringValue) {
        this.stringValue = stringValue;
    }

    public Integer getIntValue() {
        return intValue;
    }

    public void setIntValue(Integer intValue) {
        this.intValue = intValue;
    }

    public Double getDecimalValue() {
        return decimalValue;
    }

    public void setDecimalValue(Double decimalValue) {
        this.decimalValue = decimalValue;
    }

    public String getImageValue() {
        return imageValue;
    }

    public void setImageValue(String imageValue) {
        this.imageValue = imageValue;
    }

    public String getDateValue() {
        return dateValue;
    }

    public void setDateValue(String dateValue) {
        this.dateValue = dateValue;
    }

    public Boolean getBooleanValue() {
        return booleanValue;
    }

    public void setBooleanValue(Boolean booleanValue) {
        this.booleanValue = booleanValue;
    }

    public String getDateString() { return dateString; }

    public void setDateString(String dateString) { this.dateString = dateString; }

    //endregion
}
