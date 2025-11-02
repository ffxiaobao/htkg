package com.htkg.htkgbackend.pojo.vo;


import lombok.Data;

/**
 * VO类，用于表示从CSV文件中提取的校准数据。
 * 该类存储从上传的CSV文件中解析出的原始数据点。
 */
@Data
public class CalibrationDataVO {
    /**
     * 数据点的名称或标识符。
     * 时间戳、传感器ID等。
     */
    private String name;

    /**
     * 数据点对应的值。
     * 测量值、读数或任何数值。
     */
    private double value;
}
