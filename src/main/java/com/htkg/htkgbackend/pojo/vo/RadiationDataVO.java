package com.htkg.htkgbackend.pojo.vo;

import lombok.Data;

/**
 * VO类，用于表示处理后的辐射源数据。
 * 该类用于存储从校准数据处理后得到的辐射相关数据。
 * 当前结构与CalibrationDataVO类似，但可根据处理逻辑扩展。
 */
@Data
public class RadiationDataVO {
    /**
     * 辐射数据点的名称或标识符。
     */
    private String name;

    /**
     * 辐射数据点对应的值。
     */
    private double value;
}