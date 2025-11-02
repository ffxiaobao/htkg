package com.htkg.htkgbackend.pojo.vo;

import lombok.Data;

@Data
public class TrackErrorDetail {
    private int mainId;
    private String mtime;
    private double mDetectionLon;
    private double mDetectionLat;
    private double mGroundDis;
    private double mTruthLon;
    private double mTruthLat;
    private double errorLon;
    private double errorLat;
    private double errorX;
    private double errorY;
    private double errorDis;
}