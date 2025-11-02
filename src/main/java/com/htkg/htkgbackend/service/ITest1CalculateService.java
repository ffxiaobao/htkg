package com.htkg.htkgbackend.service;

import com.htkg.htkgbackend.pojo.req.SatelliteTaskReq;
import com.htkg.htkgbackend.pojo.req.TrackErrorReq;
import com.htkg.htkgbackend.pojo.res.InfoResult;
import com.htkg.htkgbackend.pojo.res.Result;
import com.htkg.htkgbackend.pojo.vo.PageResult;
import com.htkg.htkgbackend.pojo.vo.TrackErrorDetail;
import com.htkg.htkgbackend.pojo.vo.TrackErrorMain;

import java.util.List;

public interface ITest1CalculateService {


    InfoResult calibrate(SatelliteTaskReq req);

    Result trackError(TrackErrorReq req);

    // 查询主表列表（带分页）
    PageResult<TrackErrorMain> getTrackErrorMainList(String model, int page, int pageSize);
    // 查询详情表
    List<TrackErrorDetail> getTrackErrorDetail(int mainId);
}

