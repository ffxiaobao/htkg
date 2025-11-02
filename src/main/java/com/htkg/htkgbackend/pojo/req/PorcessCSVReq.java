package com.htkg.htkgbackend.pojo.req;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class PorcessCSVReq {
    //型号
    private String stationName;
    //雷达定标
    private String radarCalibration;
    //辐射源管理参数
    private String sourceManagement;
    //定标数据文件
    private MultipartFile calibrationDataFile;
    //辐射源数据文件
    private MultipartFile sourceDataFile;
}
