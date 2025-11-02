package com.htkg.htkgbackend.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "trackreq")
public class TrackreqConfig {

    private double carrierCountA;
    private double  carrierCountB;
    private double  cepLongitude;

    public double getCarrierCountA() {
        return carrierCountA;
    }

    public void setCarrierCountA(double carrierCountA) {
        this.carrierCountA = carrierCountA;
    }

    public double getCarrierCountB() {
        return carrierCountB;
    }

    public void setCarrierCountB(double carrierCountB) {
        this.carrierCountB = carrierCountB;
    }

    public double getCepLongitude() {
        return cepLongitude;
    }

    public void setCepLongitude(double cepLongitude) {
        this.cepLongitude = cepLongitude;
    }
}
