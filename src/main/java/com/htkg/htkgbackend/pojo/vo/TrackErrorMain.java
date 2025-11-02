package com.htkg.htkgbackend.pojo.vo;

import lombok.Data;

import java.security.Timestamp;

@Data
public class TrackErrorMain {
    private Long id;
    private String model;
    private Double groundDistanceStart;
    private Double groundDistanceEnd;
    private Double cepPrecision;
    private Double originalFulfillRate;
    private Double originalMeanErrorLon;
    private Double originalMeanErrorLat;
    private Double originalMeanErrorDis;
    private Double originalCepRadius;
    private Double originalEllipse95SemiMajor;
    private Double originalEllipse95SemiMinor;
    private Double originalEllipse95Orientation;
    private Double originalEllipse99SemiMajor;
    private Double originalEllipse99SemiMinor;
    private Double originalEllipse99Orientation;
    private Long originalSampleCount;
    private Double filteredFulfillRate;
    private Double filteredMeanErrorLon;
    private Double filteredMeanErrorLat;
    private Double filteredMeanErrorDis;
    private Double filteredCepRadius;
    private Double filteredEllipse95SemiMajor;
    private Double filteredEllipse95SemiMinor;
    private Double filteredEllipse95Orientation;
    private Double filteredEllipse99SemiMajor;
    private Double filteredEllipse99SemiMinor;
    private Double filteredEllipse99Orientation;
    private Long filteredSampleCount;
    private Double errorZxd;
}