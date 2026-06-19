package com.svalero.saludate.domain;

import java.io.Serializable;

public class HealthItem implements Serializable {

    //region Properties
    private String id;
    private String name;
    private String description;
    private int dataTypeCode;
    private boolean isReminderEnabled;
    private int regularityNotification;
    private int unitOfTimeNotificationCode;
    private String idUser;

    //endregion

    //region Constructor
    public HealthItem() {}
    //endregion

    //region Override

    @Override
    public String toString() {
        return name;
    }

    //endregion

    //region Getters and Setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getDataTypeCode() { return dataTypeCode; }
    public void setDataTypeCode(int dataTypeCode) { this.dataTypeCode = dataTypeCode; }

    public boolean isReminderEnabled() {
        return isReminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        isReminderEnabled = reminderEnabled;
    }

    public int getRegularityNotification() { return regularityNotification; }
    public void setRegularityNotification(int regularityNotification) { this.regularityNotification = regularityNotification; }

    public int getUnitOfTimeNotificationCode() { return unitOfTimeNotificationCode; }
    public void setUnitOfTimeNotificationCode(int unitOfTimeNotificationCode) { this.unitOfTimeNotificationCode = unitOfTimeNotificationCode; }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    //endregion

}