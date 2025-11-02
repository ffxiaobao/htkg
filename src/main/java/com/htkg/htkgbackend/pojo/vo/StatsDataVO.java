package com.htkg.htkgbackend.pojo.vo;

import lombok.Data;

/**
 * VO类，用于表示从校准数据计算得到的统计数据。
 */
@Data
public class StatsDataVO {
    /**
     * 经度误差的平均值。
     */
    private double lonErrorMean;

    /**
     * 经度误差的最小值。
     */
    private double lonErrorMin;

    /**
     * 经度误差的最大值。
     */
    private double lonErrorMax;

    /**
     * 纬度误差的平均值。
     */
    private double latErrorMean;

    /**
     * 纬度误差的最小值。
     */
    private double latErrorMin;

    /**
     * 纬度误差的最大值。
     */
    private double latErrorMax;

    /**
     * 距离误差的平均值。
     */
    private double disErrorMean;

    /**
     * 距离误差的最小值。
     */
    private double disErrorMin;

    /**
     * 距离误差的最大值。
     */
    private double disErrorMax;
}
