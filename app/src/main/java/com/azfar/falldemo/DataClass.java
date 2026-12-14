package com.azfar.falldemo;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DataClass implements Comparable<DataClass> {

    private String dataTitle;
    private String dataDesc;
    private String dataDate;
    private String dataTime;
    private String dataPlace;
    private String dataImage;
    private String dataDept;

    public DataClass(String dataDept) {
        this.dataDept = dataDept;
    }


    public String getDataDept() {
        return dataDept;
    }

    public void setDataDept(String dataDept) {
        this.dataDept = dataDept;
    }

    private String key;

    public DataClass() {

    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDataTitle() {
        return dataTitle;
    }

    public String getDataDesc() {
        return dataDesc;
    }

    public String getDataTime() {
        return dataTime;
    }

    public String getDataPlace() {
        return dataPlace;
    }

    public String getDataImage() {
        return dataImage;
    }

    public DataClass(String dataTitle, String dataDesc, String dataDate, String dataTime, String dataPlace, String dataDept, String dataImage) {
        this.dataTitle = dataTitle;
        this.dataDesc = dataDesc;
        this.dataDate = dataDate;
        this.dataTime = dataTime;
        this.dataPlace = dataPlace;
        this.dataDept = dataDept;
        this.dataImage = dataImage;

    }

    public String getDataDate() {
        return dataDate;
    }

    public void setDataDate(String dataDate) {
        this.dataDate = dataDate;
    }

    @Override
    public int compareTo(DataClass dataClass) {
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        try {
            Date thisDate = dateFormat.parse(this.getDataDate());
            Date otherDate = dateFormat.parse(dataClass.getDataDate());
            return thisDate.compareTo(otherDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
