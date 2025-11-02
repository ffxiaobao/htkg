package com.htkg.htkgbackend.pojo.vo;

import lombok.Data;

import java.util.List;

/**
 * VO类，用于表示CSV处理的整体结果。
 * 该类聚合了校准数据、辐射数据和统计数据。
 */
@Data
public class CsvProcessResultVO {
    /**
     * 校准数据点的列表。
     */
    private List<CalibrationDataVO> calibrationData;

    /**
     * 处理后的辐射数据点的列表。
     */
    private List<RadiationDataVO> radiationData;

    /**
     * 从校准数据计算得到的统计数据。
     */
    private StatsDataVO statsData;
}