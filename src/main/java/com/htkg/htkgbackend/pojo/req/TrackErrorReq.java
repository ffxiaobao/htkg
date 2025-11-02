package com.htkg.htkgbackend.pojo.req;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class TrackErrorReq {

    private String stationName;//型号
    private String startTime;//开始时间
    private String endTime;//结束时间
    private double zpmin;          // 载频最小值
    private double obsValue1;      // 载频最大值
    private double freq1;          // 重频最小值
    private double freq2;          // 重频最大值
    private double obsValue2;      // 脉宽最小值
    private double mkMax1;         // 脉宽最大值
    private double param2;         // 经度最小值
    private double jdMax;          // 经度最大值
    private double wdMin;          // 纬度最小值
    private double param5;         // 纬度最大值
    private double carrierCountA;  // 星下点距离最小值
    private double carrierCountB;  // 星下点距离最大值
    private double cepLongitude;   // CEP精度
    private MultipartFile truthFile; //真值数据文件
    private MultipartFile detectionFile; //侦测数据文件
}
