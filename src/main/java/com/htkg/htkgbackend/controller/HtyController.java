package com.htkg.htkgbackend.controller;

//import com.google.gson.Gson;
import com.alibaba.druid.util.StringUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.htkg.htkgbackend.pojo.req.*;
import com.htkg.htkgbackend.pojo.res.InfoResult;
import com.htkg.htkgbackend.pojo.res.Res;
import com.htkg.htkgbackend.pojo.res.Result;
import com.htkg.htkgbackend.pojo.vo.PageResult;
import com.htkg.htkgbackend.pojo.vo.TrackErrorDetail;
import com.htkg.htkgbackend.pojo.vo.TrackErrorMain;
import com.htkg.htkgbackend.service.ITest1CalculateService;
import com.htkg.htkgbackend.test.TrackErrorAnalysis;
import com.htkg.htkgbackend.util.FileUploadSecurityUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hty/v1/api")
@CrossOrigin(origins = "*", allowedHeaders = "*") // 允许所有来源和头部
public class HtyController {
    @Autowired
    ITest1CalculateService test1CalculateService;


    @PostMapping("/calibrate")
    public InfoResult calibrate(@Validated @RequestBody SatelliteTaskReq req) {
        return test1CalculateService.calibrate(req);
    }

    @PostMapping("/calibrateCallback")
    public void calibrateCallback(@Validated @RequestBody SatelliteTaskReq req) {
        JSONObject fieldObject = JSONObject.fromObject(req);
        System.out.println(fieldObject.toString());
    }
    @PostMapping(value = "/trackError", consumes = "multipart/form-data")
    public Result calibrate(@Validated @ModelAttribute TrackErrorReq req) {
        return test1CalculateService.trackError(req);
    }
    // 查询主表列表接口
    @PostMapping("/trackErrorMainList")
    public Res getTrackErrorMainList(@RequestBody TrackErrorMainReq req) {
        // 使用 PageHelper 实现分页（需引入相关依赖）
        PageHelper.startPage(req.getPage(), req.getPageSize());
        PageResult<TrackErrorMain> list = test1CalculateService.getTrackErrorMainList(req.getModel(),req.getPage(),req.getPageSize());
        PageInfo<TrackErrorMain> pageInfo = new PageInfo<>(list.getList());
        return Res.success(list);
    }

    // 查询详情接口
    @PostMapping("/trackErrorDetail")
    public Res getTrackErrorDetail(@RequestBody TrackErrorDetailReq req) {
        List<TrackErrorDetail> list = test1CalculateService.getTrackErrorDetail(req.getMainId());
        return Res.success(list);
    }



    /**
     * 处理上传的CSV文件
     * @param req CSV文件
     * @return 包含定标数据、辐射源数据和统计数据的响应
     */
    @PostMapping(value = "/processCsv", consumes = "multipart/form-data")
    public Res<Map<String, Object>> processCsv(@Validated @ModelAttribute PorcessCSVReq req) {
        try {
            // 解析CSV文件
            List<String> headers = new ArrayList<>();
            List<Map<String, String>> rawData = new ArrayList<>();
            parseCsv(req.getCalibrationDataFile(), headers, rawData);

            int headerLength = headers.size();
            if ("JB8A".equals(req.getStationName())) {
                // 校验下excel表头字段个数如果不是40，则提示错误
                if (headerLength != 40) {
                    return Res.error(500, "文件格式错误：不是JB8A数据文件");
                }
            } else if ("JB18".equals(req.getStationName())) {
                // 校验下excel表头字段个数如果不是35，则提示错误
                if (headerLength != 35) {
                    return Res.error(500, "文件格式错误：该文件不是对应型号JB18的数据文件");
                }
            } else if ("JB21".equals(req.getStationName())) {
                // JB21类型的文件有两种格式
                // 校验下excel表头字段个数如果不是30或37，则提示错误
                if (headerLength != 30 && headerLength != 37) { // 修复源代码中的逻辑错误
                    return Res.error(500, "文件格式错误：该文件不是JB21的数据文件");
                }
            } else if ("JB22".equals(req.getStationName())) {
                // 校验下excel表头字段个数如果不是41，则提示错误
                if (headerLength != 41) {
                    return Res.error(500, "文件格式错误：该文件不是JB22的数据文件");
                }
            } else if ("JB24".equals(req.getStationName()) || "LD3".equals(req.getStationName())) {
                // 校验下excel表头字段个数如果不是34，则提示错误
                if (headerLength != 34) {
                    return Res.error(500, "文件格式错误：该文件不是"+req.getStationName()+"的数据文件");
                }
            }

            // 构造定标数据
            JSONObject calibrationData = new JSONObject();
            calibrationData.put("headers", headers);
            calibrationData.put("data", rawData);

            // 构造辐射源数据（预留逻辑处理）
            headers = new ArrayList<>();
            List<Map<String, String>> truthData = new ArrayList<>();
            parseCsv(req.getSourceDataFile(), headers, truthData);
            List<Map<String, String>> radiationData = processRadiationData(truthData);
            JSONObject radiationJson = new JSONObject();
            radiationJson.put("headers", headers);
            radiationJson.put("data", radiationData);

            // 构造统计数据
            JSONArray statsData = calculateStatistics(rawData, radiationData, req);


            // 构造响应
            Map<String, Object> response = new HashMap<>();
            response.put("calibrationData", calibrationData);
            response.put("radiationData", radiationJson);
            response.put("statsData", statsData);

            return Res.success(response);
        } catch (IOException e) {
            return Res.error(500, "文件处理失败: " + e.getMessage());
        }
    }

    /**
     * 解析CSV文件
     * @param file CSV文件
     * @param headers 存储表头
     * @param data 存储数据
     * @throws IOException 文件读取异常
     */
    private void parseCsv(MultipartFile file, List<String> headers, List<Map<String, String>> data) throws IOException {

        FileUploadSecurityUtil.SecurityResult csv = FileUploadSecurityUtil.validateFileUpload(file, "csv");
        if (csv!=null && csv.isSuccess() == null) {
            throw new IOException(csv.getMessage());
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), "GBK"))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",", -1); // 保留空值
                if (firstLine) {
                    // 读取表头
                    for (String header : values) {
                        headers.add(header.trim());
                    }
                    firstLine = false;
                } else {
                    // 读取数据行
                    Map<String, String> row = new HashMap<>();
                    for (int i = 0; i < headers.size() && i < values.length; i++) {
                        row.put(headers.get(i), values[i].trim());
                    }
                    data.add(row);
                }
            }
        }
    }

    /**
     * 处理辐射源数据（预留逻辑）
     * @param rawData 原始数据
     * @return 处理后的辐射源数据
     */
    private List<Map<String, String>> processRadiationData(List<Map<String, String>> rawData) {
        // 预留逻辑处理，当前直接返回原始数据
        // TODO: 实现具体的辐射源数据处理逻辑
        return new ArrayList<>(rawData);
    }
    // 计算两点间距离（简化为经纬度差的近似距离）
    private static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371.0; // 地球半径（公里）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
    /**
     * 计算统计数据（经度误差、纬度误差、距离误差）
     *
     * @param rawData       原始数据
     * @param radiationData
     * @param req
     * @return 统计数据
     */
    private JSONArray calculateStatistics(List<Map<String, String>> rawData, List<Map<String, String>> radiationData, PorcessCSVReq req) {
        /*for (TrackErrorAnalysis.DetectionData detectionData : rawData) {
            radiationData.get(0);
            trackError.errorLon = truthData.mLon - detectionData.mLon;
            trackError.errorLat = truthData.mLat - detectionData.mLat;
            double disXY = calculateDistance(truthData.mLat, truthData.mLon, truthData.mLat + 1, truthData.mLon);
//            trackError.errorX = trackError.errorLon * Math.cos(Math.toRadians(trackError.errorLat)) * disXY;
            trackError.errorY = trackError.errorLat * disXY;
//            trackError.errorDis = Math.sqrt(Math.pow(trackError.errorX, 2) + Math.pow(trackError.errorY, 2));
            trackError.errorDis = Math.sqrt(Math.pow(trackError.errorLon * Math.cos(Math.toRadians(detectionData.mLat)) * disXY, 2) + Math.pow(trackError.errorY, 2));
//            System.out.println("errorDis-----------------------="+trackError.errorDis);
//            System.out.println("errorDisNew-----------------------="+Math.sqrt(Math.pow(trackError.errorLon * Math.cos(Math.toRadians(detectionData.mLat)) * disXY, 2) + Math.pow(trackError.errorY, 2)));
            trackErrorList.add(trackError);
        }*/
        Map<String, String> radiationDataMap = radiationData.get(0);
        JSONArray statsArray = new JSONArray();
        rawData.forEach(e -> {
            if ("JB8A".equals(req.getStationName())) {
                System.out.println(radiationDataMap);
                String jingdu = radiationDataMap.get("定位经度");
                String weidu = radiationDataMap.get("定位纬度");
                String jingdu_truth_data = e.get("定位经度");
                String weidu_truth_data = e.get("定位纬度");
                System.out.println("jingdu"+jingdu_truth_data);
                System.out.println("weidu"+weidu_truth_data);
                Double errorLon =Double.parseDouble(jingdu) - Double.parseDouble(jingdu_truth_data);
                Double errorLat =Double.parseDouble(weidu) - Double.parseDouble(weidu_truth_data);
                double disXY = calculateDistance(Double.parseDouble(weidu), Double.parseDouble(jingdu),
                        Double.parseDouble(weidu) + 1, Double.parseDouble(jingdu));
                Double errorY = errorLat * disXY;
                Double errorDis = Math.sqrt(Math.pow(errorLon * Math.cos(Math.toRadians(Double.parseDouble(weidu_truth_data))) * disXY, 2) + Math.pow(errorY, 2));

                JSONObject errorObj = new JSONObject();
                errorObj.put("lonError", errorLon);
                errorObj.put("latError", errorLat);
                errorObj.put("disError", errorDis);

                statsArray.add(errorObj);
            } else if ("JB18".equals(req.getStationName())) {
                System.out.println(radiationDataMap);
                String jingdu = radiationDataMap.get("雷达经度/deg");
                String weidu = radiationDataMap.get("雷达纬度/deg");
                String jingdu_truth_data = e.get("雷达经度/deg");
                String weidu_truth_data = e.get("雷达纬度/deg");
                Double errorLon =Double.parseDouble(jingdu) - Double.parseDouble(jingdu_truth_data);
                Double errorLat =Double.parseDouble(weidu) - Double.parseDouble(weidu_truth_data);
                double disXY = calculateDistance(Double.parseDouble(radiationDataMap.get("雷达纬度/deg")), Double.parseDouble(jingdu),
                        Double.parseDouble(radiationDataMap.get("雷达纬度/deg")) + 1, Double.parseDouble(jingdu));
                Double errorY = errorLat * disXY;
                Double errorDis = Math.sqrt(Math.pow(errorLon * Math.cos(Math.toRadians(Double.parseDouble(weidu_truth_data))) * disXY, 2) + Math.pow(errorY, 2));

                JSONObject errorObj = new JSONObject();
                errorObj.put("lonError", errorLon);
                errorObj.put("latError", errorLat);
                errorObj.put("disError", errorDis);

                statsArray.add(errorObj);
            } else if ("JB21".equals(req.getStationName())) {
                String jingdu = radiationDataMap.get("经度");
                String weidu = radiationDataMap.get("纬度");
                String jingdu_truth_data = e.get("经度");
                String weidu_truth_data = e.get("纬度");
                if (StringUtils.isEmpty(jingdu)) {
                    jingdu = radiationDataMap.get("经度(°)");
                    weidu = radiationDataMap.get("纬度(°)");
                    jingdu_truth_data = e.get("经度(°)");
                    weidu_truth_data = e.get("纬度(°)");
                }

                Double errorLon =Double.parseDouble(jingdu) - Double.parseDouble(jingdu_truth_data);
                Double errorLat =Double.parseDouble(weidu) - Double.parseDouble(weidu_truth_data);
                double disXY = calculateDistance(Double.parseDouble(weidu), Double.parseDouble(jingdu),
                        Double.parseDouble(weidu) + 1, Double.parseDouble(jingdu));
                Double errorY = errorLat * disXY;
                Double errorDis = Math.sqrt(Math.pow(errorLon * Math.cos(Math.toRadians(Double.parseDouble(weidu_truth_data))) * disXY, 2) + Math.pow(errorY, 2));

                JSONObject errorObj = new JSONObject();
                errorObj.put("lonError", errorLon);
                errorObj.put("latError", errorLat);
                errorObj.put("disError", errorDis);

                statsArray.add(errorObj);
            } else if ("JB22".equals(req.getStationName())) {
                String jingdu = radiationDataMap.get("经度(°)");
                String weidu = radiationDataMap.get("纬度(°)");
                String jingdu_truth_data = e.get("经度(°)");
                String weidu_truth_data = e.get("纬度(°)");

                Double errorLon =Double.parseDouble(jingdu) - Double.parseDouble(jingdu_truth_data);
                Double errorLat =Double.parseDouble(weidu) - Double.parseDouble(weidu_truth_data);
                double disXY = calculateDistance(Double.parseDouble(weidu), Double.parseDouble(jingdu),
                        Double.parseDouble(weidu) + 1, Double.parseDouble(jingdu));
                Double errorY = errorLat * disXY;
                Double errorDis = Math.sqrt(Math.pow(errorLon * Math.cos(Math.toRadians(Double.parseDouble(weidu_truth_data))) * disXY, 2) + Math.pow(errorY, 2));

                JSONObject errorObj = new JSONObject();
                errorObj.put("lonError", errorLon);
                errorObj.put("latError", errorLat);
                errorObj.put("disError", errorDis);

                statsArray.add(errorObj);
            } else if ("JB24".equals(req.getStationName()) || "LD3".equals(req.getStationName())) {
                String jingdu = radiationDataMap.get("目标经度");
                String weidu = radiationDataMap.get("目标纬度");
                String jingdu_truth_data = e.get("目标经度");
                String weidu_truth_data = e.get("目标纬度");
                Double errorLon =Double.parseDouble(jingdu) - Double.parseDouble(jingdu_truth_data);
                Double errorLat =Double.parseDouble(weidu) - Double.parseDouble(weidu_truth_data);
                double disXY = calculateDistance(Double.parseDouble(weidu), Double.parseDouble(jingdu),
                        Double.parseDouble(weidu) + 1, Double.parseDouble(jingdu));
                Double errorY = errorLat * disXY;
                Double errorDis = Math.sqrt(Math.pow(errorLon * Math.cos(Math.toRadians(Double.parseDouble(weidu_truth_data))) * disXY, 2) + Math.pow(errorY, 2));

                JSONObject errorObj = new JSONObject();
                errorObj.put("lonError", errorLon);
                errorObj.put("latError", errorLat);
                errorObj.put("disError", errorDis);

                statsArray.add(errorObj);
            }

        });

        return statsArray;
    }

    /**
     * 计算单列统计数据（平均值、最小值、最大值）
     * @param values 数据列表
     * @return 统计结果
     */
    private JSONObject calculateStats(List<Double> values) {
        JSONObject stats = new JSONObject();
        if (values.isEmpty()) {
            stats.put("平均值", 0);
            stats.put("最小值", 0);
            stats.put("最大值", 0);
            return stats;
        }

        double sum = 0;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;

        for (Double value : values) {
            sum += value;
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        stats.put("平均值", sum / values.size());
        stats.put("最小值", min);
        stats.put("最大值", max);
        return stats;
    }
}
