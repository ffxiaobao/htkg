package com.htkg.htkgbackend.test;

import java.io.*;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.htkg.htkgbackend.config.DataSourceProperties;
import com.htkg.htkgbackend.pojo.req.TrackErrorReq;
import com.htkg.htkgbackend.pojo.res.Result;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.math3.distribution.ChiSquaredDistribution;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;

// 主类：TrackErrorAnalysis
public class TrackErrorAnalysis {

    private static String startTime;
    private static String endTime;
    private static double minCarrierFreq;
    private static double maxCarrierFreq;
    private static double minPulseRepetition;
    private static double maxPulseRepetition;
    private static double minPulseWidth;
    private static double maxPulseWidth;
    private static double minLongitude;
    private static double maxLongitude;
    private static double minLatitude;
    private static double maxLatitude;
    private static double minGroundDistance;
    private static double maxGroundDistance;
    private static double cepPrecision;

    public static void setFilterParams(TrackErrorReq req) {
        startTime = req.getStartTime();
        endTime = req.getEndTime();
        minCarrierFreq = req.getZpmin();
        maxCarrierFreq = req.getObsValue1();
        minPulseRepetition = req.getFreq1();
        maxPulseRepetition = req.getFreq2();
        minPulseWidth = req.getObsValue2();
        maxPulseWidth = req.getMkMax1();
        minLongitude = req.getParam2();
        maxLongitude = req.getJdMax();
        minLatitude = req.getWdMin();
        maxLatitude = req.getParam5();
        minGroundDistance = req.getCarrierCountA();
        if (req.getStationName().equals("JB8A")) {
            maxGroundDistance = req.getCarrierCountB() * 1000;
        } else {
            maxGroundDistance = req.getCarrierCountB();
        }
        cepPrecision = req.getCepLongitude();
    }

    // TruthData 类定义
    static class TruthData {
        double mTime; // Unix 时间戳（秒）
        double mLat;
        double mLon;
        double mHeight;
        double mSpeed;
        double mHeading;
        String mBatchNo;
    }

    // DetectionData 类定义
    public static class DetectionData {
        String mTime; // 日期时间字符串，如 "2025-04-01 19:33:46"
        double mLon;
        double mLat;
        double mGroundDis;
        double mrfMean;
        double mpriMean;
        double mpwMean;
        String taskId;
    }

    // TrackError 类定义
    static class TrackError {
        String mTime;
        double mDetectionLon;
        double mDetectionLat;
        double mGroundDis;
        double mTruthLon;
        double mTruthLat;
        double errorLon;
        double errorLat;
        double errorX;
        double errorY;
        double errorDis;
    }

    // 主方法
    public static void main(String[] args) {
        /*String desktopPath = System.getProperty("user.home") + "/Desktop/htkgFiles/";
        String truthFilePath = desktopPath + "data.txt";
        String detectionFilePath = desktopPath + "detection_data.csv";
        String model = "JB8A"; // 示例型号

        // 1. 读取真相数据
        List<TruthData> truthDataList = readTruthData(truthFilePath);

        // 2. 读取检测数据
        List<DetectionData> detectionDataList = readDetectionData(detectionFilePath, model);

        // 3. 预处理数据
        List<TrackError> trackErrorList = preprocessData(truthDataList, detectionDataList);

        // 4. 统计分析
        //analyzeErrors(trackErrorList);

        // 5. 去除野值
        List<TrackError> filteredTrackErrorList = removeOutliers(trackErrorList);

        // 6. 对过滤后的数据重新分析
        //analyzeErrors(filteredTrackErrorList);

        // 7. 保存到数据库
//        saveToDatabase(trackErrorList, false); // 原始数据
//        saveToDatabase(filteredTrackErrorList, true); // 过滤后的数据

        // 8. 从数据库加载数据并进行高级分析
//        List<TrackError> originalData = loadFromDatabase(false);
//        List<TrackError> filteredData = loadFromDatabase(true);

        // 星下点距离范围
        double[] groundDis = {0.00, 1500.00};
        if (model == "JB8A") {
            groundDis = new double[]{0.00, 2500000.00};
        }
        // CEP 精度目标
        double precisionCep = 2.0;
        *//*advancedAnalyzeTrackError(trackErrorList, groundDis, precisionCep, "原始数据");
        advancedAnalyzeTrackError(filteredTrackErrorList, groundDis, precisionCep, "去除野值后的数据");*//*
        analyzeTrackError(trackErrorList, groundDis, precisionCep, "原始数据", model);
        analyzeTrackError(filteredTrackErrorList, groundDis, precisionCep, "去除野值后的数据", model);*/
    }

    // 读取真相数据（TXT）
    public static List<TruthData> readTruthData(File truthFile) {
        List<TruthData> truthDataList = new ArrayList<>();
        ExecutorService executorService = Executors.newFixedThreadPool(10); // 创建一个包含两个线程的线程池

        try {
            // 提交文件读取任务
            Future<String> fileContentFuture = executorService.submit(() -> {
                StringBuilder contentBuilder = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new FileReader(truthFile))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        contentBuilder.append(line).append("\n");
                    }
                }
                return contentBuilder.toString();
            });

            // 提交数据解析任务
            Future<List<TruthData>> parseDataFuture = executorService.submit(() -> {
                List<TruthData> dataList = new ArrayList<>();
                String fileContent = fileContentFuture.get(); // 获取文件内容
                String[] lines = fileContent.split("\n");
                boolean isFirstLine = true;
                for (String line : lines) {
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue;
                    }
                    String[] parts = line.split(",");
                    TruthData data = new TruthData();
                    data.mTime = Double.parseDouble(parts[0]) / 1000.0;
                    data.mLat = Double.parseDouble(parts[1]);
                    data.mLon = Double.parseDouble(parts[2]);
                    data.mHeight = Double.parseDouble(parts[3]);
                    data.mSpeed = Double.parseDouble(parts[4]);
                    data.mHeading = Double.parseDouble(parts[5]);
                    data.mBatchNo = parts[6];
                    dataList.add(data);
                }
                return dataList;
            });

            // 获取解析后的数据
            truthDataList = parseDataFuture.get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown(); // 关闭线程池
        }

        return truthDataList;
    }

    // 读取检测数据（CSV）
    private static List<DetectionData> readDetectionData(File detectionFile, String 型号) {
        List<DetectionData> detectionDataList = new ArrayList<>();
        try (FileReader reader = new FileReader(detectionFile);
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT)) {
            // 获取所有 CSV 记录
            List<CSVRecord> records = parser.getRecords();
            if (records.isEmpty()) {
                System.out.println("CSV 文件为空");
                return detectionDataList;
            }
            // 第一行为表头，用于校验列数
            CSVRecord header = records.get(0);
            int headerLength = header.size();

            // 根据不同型号判断excel文件格式是否正确
            if ("JB8A".equals(型号)) {
                // 校验下excel表头字段个数如果不是40，则提示错误
                if (headerLength != 40) {
                    System.out.println("文件格式错误：不是JB8A数据文件");
                    return detectionDataList; // 返回空列表
                } else {
                    for (int i = 1; i < records.size(); i++) {
                        CSVRecord row = records.get(i);
                        DetectionData data = new DetectionData();
                        data.mTime = row.get(1).toString();      // 时间列
                        data.mLon = Double.parseDouble(row.get(17));      // 经度列
                        data.mLat = Double.parseDouble(row.get(18));      // 纬度列
                        data.mGroundDis = Double.parseDouble(row.get(38)); // 星下点距离列（单位：米）
                        data.mrfMean = Double.parseDouble(row.get(22));   // 载频
                        data.mpriMean = Double.parseDouble(row.get(23));  // 重频
                        data.mpwMean = Double.parseDouble(row.get(24));   // 脉宽
                        data.taskId = row.get(39).toString();    // 任务号
                        //detectionDataList.add(data);
                        // 应用筛选条件
                        boolean a = isDataValid(data);
                        System.out.println("校验结果：" + a + ",值：经度：" + data.mLon + ",纬度：" + data.mLat + "，星下点：" + data.mGroundDis
                                + ",载频：" + data.mrfMean + ",重频：" + data.mpriMean + ",脉宽：" + data.mpwMean + ",任务号：" + data.taskId);
                        if (isDataValid(data)) {
                            detectionDataList.add(data);
                        } else {
                            continue;
                        }
                    }
                }
            } else if ("JB18".equals(型号)) {
                // 校验下excel表头字段个数如果不是35，则提示错误
                if (headerLength != 35) {
                    System.out.println("文件格式错误：该文件不是对应型号JB18的数据文件");
                    return detectionDataList;
                } else {
                    for (int i = 1; i < records.size(); i++) {
                        CSVRecord row = records.get(i);
                        DetectionData data = new DetectionData();
                        data.mTime = row.get(5).toString();      // 时间列
                        data.mLon = Double.parseDouble(row.get(9));      // 经度列
                        data.mLat = Double.parseDouble(row.get(10));      // 纬度列
                        data.mGroundDis = Double.parseDouble(row.get(34)); // 星下点距离列（单位：米）
                        data.mrfMean = Double.parseDouble(row.get(21));   // 载频
                        data.mpriMean = Double.parseDouble(row.get(22));  // 重频
                        data.mpwMean = Double.parseDouble(row.get(23));   // 脉宽

                        // 应用筛选条件
                        if (isDataValid(data)) {
                            detectionDataList.add(data);
                        } else {
                            continue;
                        }
                    }
                }
            } else if ("JB21".equals(型号)) {
                // JB21类型的文件有两种格式
                // 校验下excel表头字段个数如果不是30或37，则提示错误
                if (headerLength != 30 && headerLength != 37) { // 修复源代码中的逻辑错误
                    System.out.println("文件格式错误：该文件不是JB21的数据文件");
                    return detectionDataList;
                } else {
                    for (int i = 1; i < records.size(); i++) {
                        CSVRecord row = records.get(i);
                        DetectionData data = new DetectionData();
                        if (headerLength == 30) { // 旧格式
                            data.mTime = row.get(4).toString();        // 时间列
                            data.mLon = Double.parseDouble(row.get(6));         // 经度列
                            data.mLat = Double.parseDouble(row.get(7));         // 纬度列
                            data.mGroundDis = Double.parseDouble(row.get(9));   // 星下点距离列，单位为千米
                            data.mrfMean = Double.parseDouble(row.get(12));     // 载频
                            data.mpriMean = Double.parseDouble(row.get(17));    // 重频
                            data.mpwMean = Double.parseDouble(row.get(22));     // 脉宽
                            data.taskId = row.get(0).toString();       // 任务号
                        } else if (headerLength == 37) { // 新格式
                            data.mTime = row.get(1).toString();        // 时间列
                            data.mLon = Double.parseDouble(row.get(6));         // 经度列
                            data.mLat = Double.parseDouble(row.get(7));         // 纬度列
                            data.mGroundDis = Double.parseDouble(row.get(8));   // 星下点距离列，单位为千米
                            data.mrfMean = Double.parseDouble(row.get(15));     // 载频
                            data.mpriMean = Double.parseDouble(row.get(25));    // 重频
                            data.mpwMean = Double.parseDouble(row.get(20));     // 脉宽
                            data.taskId = row.get(0).toString();       // 任务号
                        }

                        if (isDataValid(data)) {
                            detectionDataList.add(data);
                        } else {
                            continue;
                        }
                    }
                }
            } else if ("JB22".equals(型号)) {
                // 校验下excel表头字段个数如果不是41，则提示错误
                if (headerLength != 41) {
                    System.out.println("文件格式错误：该文件不是JB22的数据文件");
                    return detectionDataList;
                } else {
                    for (int i = 1; i < records.size(); i++) {
                        CSVRecord row = records.get(i);
                        DetectionData data = new DetectionData();
                        data.mTime = row.get(1).toString();            // 时间列
                        data.mLon = Double.parseDouble(row.get(4));             // 经度列
                        data.mLat = Double.parseDouble(row.get(5));             // 纬度列
                        data.mGroundDis = Double.parseDouble(row.get(7));       // 星下点距离列，单位为千米
                        data.mrfMean = Double.parseDouble(row.get(12));         // 载频
                        data.mpriMean = Double.parseDouble(row.get(22));        // 重频
                        data.mpwMean = Double.parseDouble(row.get(17));         // 脉宽
                        data.taskId = row.get(0).toString();           // 任务号

                        if (isDataValid(data)) {
                            detectionDataList.add(data);
                        } else {
                            continue;
                        }
                    }
                }
            } else if ("JB24".equals(型号) || "LD3".equals(型号)) {
                // 校验下excel表头字段个数如果不是34，则提示错误
                if (headerLength != 34) {
                    System.out.println("文件格式错误：该文件不是"+型号+"的数据文件");
                    return detectionDataList;
                } else {
                    for (int i = 1; i < records.size(); i++) {
                        CSVRecord row = records.get(i);
                        DetectionData data = new DetectionData();
                        data.mTime = row.get(1).toString();            // 时间列
                        data.mLon = Double.parseDouble(row.get(3));             // 经度列
                        data.mLat = Double.parseDouble(row.get(4));             // 纬度列
                        data.mGroundDis = Double.parseDouble(row.get(33));      // 星下点距离列，单位为千米
                        data.mrfMean = Double.parseDouble(row.get(8));          // 载频
                        data.mpriMean = Double.parseDouble(row.get(13));        // 重频
                        data.mpwMean = Double.parseDouble(row.get(18));         // 脉宽
                        data.taskId = row.get(0).toString();           // 任务号

                        // 根据页面的数据筛选条件进行数据过滤
                        if (isDataValid(data)) {
                            detectionDataList.add(data);
                        } else {
                            continue;
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return detectionDataList;
    }

    // 示例筛选条件（根据实际需求调整）
    private static String 页面起始时间 = "2024-10-01 07:54:27";
    private static String 页面结束时间 = "2024-12-31 07:54:27";
    private static double 页面载频最小值 = 3000;
    private static double 页面载频最大值 = 3600;
    private static double 页面重频最小值 = 1000;
    private static double 页面重频最大值 = 3000.0;
    private static double 页面脉宽最小值 = 10.0;
    private static double 页面脉宽最大值 = 20.0;
    private static double 页面经度最小值 = 0;
    private static double 页面经度最大值 = 180.0;
    private static double 页面纬度最小值 = 0;
    private static double 页面纬度最大值 = 90.0;

    /**
     * 验证数据是否符合筛选条件
     *
     * @param data 检测数据对象
     * @return 是否有效
     */
    private static boolean isDataValid(DetectionData data) {
        /*return !((data.mTime.compareTo(页面起始时间) < 0 || data.mTime.compareTo(页面结束时间) > 0
                || data.mrfMean < 页面载频最小值 || data.mrfMean > 页面载频最大值
                || data.mpriMean < 页面重频最小值 || data.mpriMean > 页面重频最大值
                || data.mpwMean < 页面脉宽最小值 || data.mpwMean > 页面脉宽最大值
                || data.mLon < 页面经度最小值 || data.mLon > 页面经度最大值
                || data.mLat < 页面纬度最小值 || data.mLat > 页面纬度最大值));*/
        try {
            SimpleDateFormat[] formats = new SimpleDateFormat[]{
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"),
                    new SimpleDateFormat("yyyy/MM/dd HH:mm")
            };

            // 解析数据时间和起止时间
            Date dataTime = parseDate(data.mTime, formats);
            Date startDate = parseDate(startTime, formats);
            Date endDate = parseDate(endTime, formats);
            return (dataTime.before(endDate) && dataTime.after(startDate)) &&
                    data.mrfMean >= minCarrierFreq &&
                    data.mrfMean <= maxCarrierFreq &&
                    data.mpriMean >= minPulseRepetition &&
                    data.mpriMean <= maxPulseRepetition &&
                    data.mpwMean >= minPulseWidth &&
                    data.mpwMean <= maxPulseWidth &&
                    data.mLon >= minLongitude &&
                    data.mLon <= maxLongitude &&
                    data.mLat >= minLatitude &&
                    data.mLat <= maxLatitude;
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

    }

    private static Date parseDate(String timeStr, SimpleDateFormat[] formats) throws ParseException {
        for (SimpleDateFormat format : formats) {
            try {
                return format.parse(timeStr);
            } catch (ParseException ignore) {
            }
        }
        throw new ParseException("Unparseable date: " + timeStr, 0);
    }

    // 预处理数据
    private static List<TrackError> preprocessData(List<TruthData> truthDataList, List<DetectionData> detectionDataList) {
        List<TrackError> trackErrorList = new ArrayList<>();
        // 对侦测数据按时间排序
        // 使用 SimpleDateFormat 将时间字符串解析为 Date 对象
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 对 detectionDataList 按时间戳排序
        detectionDataList.sort((d1, d2) -> {
            try {
                // 将时间字符串解析为 Date 对象，并比较其时间戳
                return sdf.parse(d1.mTime).compareTo(sdf.parse(d2.mTime));
            } catch (ParseException e) {
                e.printStackTrace();
                return 0; // 如果解析失败，返回 0 表示相等
            }
        });
        for (DetectionData detectionData : detectionDataList) {
            double detectionTime = parseTimeToDouble(detectionData.mTime);
            if (detectionTime < 0) continue; // 跳过无效时间数据
            TruthData truthData = findTruthDataByTime(truthDataList, detectionTime);
            if (truthData == null) continue;
            TrackError trackError = new TrackError();
            trackError.mTime = detectionData.mTime;
            trackError.mDetectionLon = detectionData.mLon;
            trackError.mDetectionLat = detectionData.mLat;
            trackError.mGroundDis = detectionData.mGroundDis;
            trackError.mTruthLon = truthData.mLon;
            trackError.mTruthLat = truthData.mLat;
            trackError.errorLon = truthData.mLon - detectionData.mLon;
            trackError.errorLat = truthData.mLat - detectionData.mLat;
            double disXY = calculateDistance(truthData.mLat, truthData.mLon, truthData.mLat + 1, truthData.mLon);
            trackError.errorX = trackError.errorLon * Math.cos(Math.toRadians(trackError.errorLat)) * disXY;
            trackError.errorY = trackError.errorLat * disXY;
//            trackError.errorDis = Math.sqrt(Math.pow(trackError.errorX, 2) + Math.pow(trackError.errorY, 2));
            trackError.errorDis = Math.sqrt(Math.pow(trackError.errorLon * Math.cos(Math.toRadians(detectionData.mLat)) * disXY, 2) + Math.pow(trackError.errorY, 2));
//            System.out.println("errorDis-----------------------="+trackError.errorDis);
//            System.out.println("errorDisNew-----------------------="+Math.sqrt(Math.pow(trackError.errorLon * Math.cos(Math.toRadians(detectionData.mLat)) * disXY, 2) + Math.pow(trackError.errorY, 2)));
            trackErrorList.add(trackError);
        }
        return trackErrorList;
    }

    // 将 String 时间转换为 double（Unix 时间戳，秒）并将秒数归零
    private static double parseTimeToDouble(String timeStr) {
        SimpleDateFormat[] formats = new SimpleDateFormat[]{
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"),
                new SimpleDateFormat("yyyy/MM/dd HH:mm")
        };

        try {
            Date date = parseDate(timeStr, formats);
            return date.getTime() / 1000.0; // 转换为Unix时间戳（秒）
        } catch (ParseException e) {
            System.err.println("时间解析失败: " + timeStr);
            return -1; // 返回无效值
        }
    }

    // 根据时间查找匹配的 TruthData
    private static TruthData findTruthDataByTime(List<TruthData> truthDataList, double detectionTime) {
        for (TruthData truthData : truthDataList) {
            // 允许±5秒的时间匹配窗口
            if (Math.abs(truthData.mTime - detectionTime) <= 5) {
                return truthData;
            }
        }
        return null;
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
     * 计算两个地理坐标点之间的椭球体距离（Vincenty 公式）
     *
     * @param lat1 点1纬度（十进制度）
     * @param lon1 点1经度（十进制度）
     * @param lat2 点2纬度（十进制度）
     * @param lon2 点2经度（十进制度）
     * @return 距离（公里）
     */
    // WGS84 椭球体参数
    private static final double SEMI_MAJOR_AXIS = 6378137.0; // 长半轴（米）
    private static final double FLATTENING = 1 / 298.257223563; // 扁率
    /*public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将十进制度转换为弧度
        double phi1 = Math.toRadians(lat1);
        double lambda1 = Math.toRadians(lon1);
        double phi2 = Math.toRadians(lat2);
        double lambda2 = Math.toRadians(lon2);

        // 计算经度差
        double L = lambda2 - lambda1;

        // 计算辅助参数 U1 和 U2
        double tanU1 = (1 - FLATTENING) * Math.tan(phi1);
        double cosU1 = 1 / Math.sqrt(1 + tanU1 * tanU1);
        double sinU1 = tanU1 * cosU1;
        double tanU2 = (1 - FLATTENING) * Math.tan(phi2);
        double cosU2 = 1 / Math.sqrt(1 + tanU2 * tanU2);
        double sinU2 = tanU2 * cosU2;

        // 迭代计算 lambda
        double lambda = L;
        double lambdaPrev;
        int maxIterations = 100;
        double sinSigma, cosSigma, sigma, sinAlpha, cosSqAlpha, cos2SigmaM;
        double C;

        do {
            // 计算中间变量
            sinSigma = Math.sqrt(
                    Math.pow(cosU2 * Math.sin(lambda), 2) +
                            Math.pow(cosU1 * sinU2 - sinU1 * cosU2 * Math.cos(lambda), 2)
            );
            cosSigma = sinU1 * sinU2 + cosU1 * cosU2 * Math.cos(lambda);
            sigma = Math.atan2(sinSigma, cosSigma);
            sinAlpha = cosU1 * cosU2 * Math.sin(lambda) / sinSigma;
            cosSqAlpha = 1 - sinAlpha * sinAlpha;
            cos2SigmaM = cosSigma - 2 * sinU1 * sinU2 / cosSqAlpha;

            // 避免除零错误（当两点重合或对跖时）
            if (Double.isNaN(cos2SigmaM)) cos2SigmaM = 0;

            // 计算 deltaLambda
            C = FLATTENING / 16 * cosSqAlpha * (4 + FLATTENING * (4 - 3 * cosSqAlpha));
            lambdaPrev = lambda;
            lambda = L + (1 - C) * FLATTENING * sinAlpha *
                    (sigma + C * sinSigma * (cos2SigmaM + C * cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM)));
        } while (Math.abs(lambda - lambdaPrev) > 1e-12 && --maxIterations > 0);

        if (maxIterations == 0) {
            throw new RuntimeException("Vincenty公式未收敛");
        }

        // 计算椭球体参数
        double uSq = cosSqAlpha * (SEMI_MAJOR_AXIS * SEMI_MAJOR_AXIS - (SEMI_MAJOR_AXIS * (1 - FLATTENING)) * (SEMI_MAJOR_AXIS * (1 - FLATTENING))) / (SEMI_MAJOR_AXIS * (1 - FLATTENING)) * (SEMI_MAJOR_AXIS * (1 - FLATTENING));
        double A = 1 + uSq / 16384 * (4096 + uSq * (-768 + uSq * (320 - 175 * uSq)));
        double B = uSq / 1024 * (256 + uSq * (-128 + uSq * (74 - 47 * uSq)));
        double deltaSigma = B * sinSigma * (cos2SigmaM + B / 4 * (cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM) - B / 6 * cos2SigmaM * (-3 + 4 * sinSigma * sinSigma) * (-3 + 4 * cos2SigmaM * cos2SigmaM)));

        // 计算最终距离（米）
        double distance = (SEMI_MAJOR_AXIS * (1 - FLATTENING)) * A * (sigma - deltaSigma);

        return distance / 1000; // 转换为公里
    }*/

    // 统计分析误差
    private static void analyzeErrors(List<TrackError> trackErrorList) {
        double sumErrorDis = 0;
        for (TrackError error : trackErrorList) {
            sumErrorDis += error.errorDis;
        }
        double avgErrorDis = sumErrorDis / trackErrorList.size();
        System.out.println("平均距离误差: " + avgErrorDis + " 千米");
    }

    // 去除野值（示例实现：基于距离误差的简单过滤）
    /*private static List<TrackError> removeOutliers(List<TrackError> trackErrorList) {
        List<TrackError> filteredList = new ArrayList<>();
        double sum = 0, sumSq = 0;
        for (TrackError error : trackErrorList) {
            sum += error.errorDis;
            sumSq += error.errorDis * error.errorDis;
        }
        double mean = sum / trackErrorList.size();
        double stdDev = Math.sqrt(sumSq / trackErrorList.size() - mean * mean);
        double threshold = mean + 3 * stdDev; // 3 倍标准差
        for (TrackError error : trackErrorList) {
            if (error.errorDis <= threshold) {
                filteredList.add(error);
            }
        }
        return filteredList;
    }*/

    // 去除野值
    private static List<TrackError> removeOutliers(List<TrackError> trackErrorList) {
        if (trackErrorList.isEmpty()) return trackErrorList;

        // 按误差距离排序
        trackErrorList.sort(Comparator.comparingDouble(t -> t.errorDis));

        // 计算 99% 分位点
        int index = (int) (trackErrorList.size() * 0.99);
        double threshold = trackErrorList.get(index).errorDis;

        // 过滤掉超过阈值的野值
        List<TrackError> filteredList = new ArrayList<>();
        for (TrackError trackError : trackErrorList) {
            if (trackError.errorDis <= threshold) {
                filteredList.add(trackError);
            }
        }

        return filteredList;
    }

    // 保存到数据库
//    private static void saveToDatabase(List<TrackError> trackErrorList, boolean isFiltered) {
//        String url = "jdbc:dm://localhost:5236"; // 达梦数据库连接 URL
//        String username = "username"; // 替换为实际用户名
//        String password = "password"; // 替换为实际密码
//        try (Connection conn = DriverManager.getConnection(url, username, password)) {
//            String sql = "INSERT INTO track_error (m_time, m_detection_lon, m_detection_lat, m_ground_dis, m_truth_lon, m_truth_lat, error_lon, error_lat, error_x, error_y, error_dis, is_filtered) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
//            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
//                for (TrackError trackError : trackErrorList) {
//                    pstmt.setString(1, trackError.mTime);
//                    pstmt.setDouble(2, trackError.mDetectionLon);
//                    pstmt.setDouble(3, trackError.mDetectionLat);
//                    pstmt.setDouble(4, trackError.mGroundDis);
//                    pstmt.setDouble(5, trackError.mTruthLon);
//                    pstmt.setDouble(6, trackError.mTruthLat);
//                    pstmt.setDouble(7, trackError.errorLon);
//                    pstmt.setDouble(8, trackError.errorLat);
//                    pstmt.setDouble(9, trackError.errorX);
//                    pstmt.setDouble(10, trackError.errorY);
//                    pstmt.setDouble(11, trackError.errorDis);
//                    pstmt.setBoolean(12, isFiltered);
//                    pstmt.addBatch();
//                }
//                pstmt.executeBatch();
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }

    // 从数据库加载数据
//    private static List<TrackError> loadFromDatabase(boolean isFiltered) {
//        List<TrackError> trackErrorList = new ArrayList<>();
//        String url = "jdbc:dm://localhost:5236";
//        String username = "username"; // 替换为实际用户名
//        String password = "password"; // 替换为实际密码
//        try (Connection conn = DriverManager.getConnection(url, username, password)) {
//            String sql = "SELECT * FROM track_error WHERE is_filtered = ?";
//            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
//                pstmt.setBoolean(1, isFiltered);
//                try (ResultSet rs = pstmt.executeQuery()) {
//                    while (rs.next()) {
//                        TrackError trackError = new TrackError();
//                        trackError.mTime = rs.getString("m_time");
//                        trackError.mDetectionLon = rs.getDouble("m_detection_lon");
//                        trackError.mDetectionLat = rs.getDouble("m_detection_lat");
//                        trackError.mGroundDis = rs.getDouble("m_ground_dis");
//                        trackError.mTruthLon = rs.getDouble("m_truth_lon");
//                        trackError.mTruthLat = rs.getDouble("m_truth_lat");
//                        trackError.errorLon = rs.getDouble("error_lon");
//                        trackError.errorLat = rs.getDouble("error_lat");
//                        trackError.errorX = rs.getDouble("error_x");
//                        trackError.errorY = rs.getDouble("error_y");
//                        trackError.errorDis = rs.getDouble("error_dis");
//                        trackErrorList.add(trackError);
//                    }
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return trackErrorList;
//    }

    // 高级统计分析（示例实现）
    private static void advancedAnalyzeTrackError(List<TrackError> trackErrorList, double[] groundDisRange, double precisionCep, String label) {
        int count = 0;
        double sumErrorDis = 0;
        for (TrackError error : trackErrorList) {
            if (error.mGroundDis >= groundDisRange[0] && error.mGroundDis <= groundDisRange[1]) {
                count++;
                sumErrorDis += error.errorDis;
            }
        }
        double avgErrorDis = count > 0 ? sumErrorDis / count : 0;
        System.out.println(label + " - 平均距离误差: " + avgErrorDis + " 米，数据点数: " + count);
    }

    private static AnalysisResult analyzeTrackError(List<TrackError> trackErrorList, String model) {
        ExecutorService executorService = Executors.newFixedThreadPool(10); // 创建一个包含四个线程的线程池

        // 过滤星下点距离范围内的数据
        Future<List<TrackError>> filterFuture = executorService.submit(() -> {
            List<TrackError> filteredList = new ArrayList<>();
            for (TrackError trackError : trackErrorList) {
                if (trackError.mGroundDis >= minGroundDistance && trackError.mGroundDis <= maxGroundDistance) {
                    // JB8A数据需要转换单位为千米
                    if ("JB8A".equals(model)) {
                        trackError.mGroundDis = trackError.mGroundDis / 1000.0; // 米转千米
                    }
                    filteredList.add(trackError);
                }
            }
            return filteredList;
        });

        try {
            List<TrackError> filteredList = filterFuture.get();

            // 提交均值计算任务
            Future<Double> meanErrorLonFuture = executorService.submit(() -> calculateMean(filteredList, t -> t.errorLon));
            Future<Double> meanErrorLatFuture = executorService.submit(() -> calculateMean(filteredList, t -> t.errorLat));
            Future<Double> meanErrorDisFuture = executorService.submit(() -> calculateMean(filteredList, t -> t.errorDis));

            // 提交标准差计算任务
            Future<Double> stdDevErrorXFuture = executorService.submit(() -> calculateStdDev(filteredList, t -> t.errorX));
            Future<Double> stdDevErrorYFuture = executorService.submit(() -> calculateStdDev(filteredList, t -> t.errorY));

            // 计算满足条件的数据点数量
            int fulfillCount = 0;
            for (TrackError trackError : filteredList) {
                if (trackError.errorDis <= cepPrecision) fulfillCount++;
            }
            double fulfillRate = filteredList.size() > 0 ? (double) fulfillCount / filteredList.size() : 0;

            // 获取计算结果
            double meanErrorLon = meanErrorLonFuture.get();
            double meanErrorLat = meanErrorLatFuture.get();
            double meanErrorDis = meanErrorDisFuture.get();
            double stdDevErrorX = stdDevErrorXFuture.get();
            double stdDevErrorY = stdDevErrorYFuture.get();

            // 计算 CEP 半径
            double cepRadius = 0.589 * (stdDevErrorX + stdDevErrorY);

            // 计算椭圆参数
            Future<EllipseParameters> ellipse95Future = executorService.submit(() -> calculateEllipseParameters(filteredList, 0.95));
            Future<EllipseParameters> ellipse99Future = executorService.submit(() -> calculateEllipseParameters(filteredList, 0.99));

            // 获取椭圆参数
            EllipseParameters ellipse95 = ellipse95Future.get();
            EllipseParameters ellipse99 = ellipse99Future.get();

            // 替换 NaN 为 0
            double semiMajorAxis95 = Double.isNaN(ellipse95.semiMajorAxis) ? 0 : ellipse95.semiMajorAxis;
            double semiMinorAxis95 = Double.isNaN(ellipse95.semiMinorAxis) ? 0 : ellipse95.semiMinorAxis;
            double orientationY95 = Double.isNaN(ellipse95.orientationY) ? 0 : ellipse95.orientationY;

            double semiMajorAxis99 = Double.isNaN(ellipse99.semiMajorAxis) ? 0 : ellipse99.semiMajorAxis;
            double semiMinorAxis99 = Double.isNaN(ellipse99.semiMinorAxis) ? 0 : ellipse99.semiMinorAxis;
            double orientationY99 = Double.isNaN(ellipse99.orientationY) ? 0 : ellipse99.orientationY;

            AnalysisResult result = new AnalysisResult();
            result.cepFulfillRate = String.format("%.2f", fulfillRate * 100);
            result.meanErrorLon = String.format("%.5f", meanErrorLon);
            result.meanErrorLat = String.format("%.5f", meanErrorLat);
            result.meanErrorDis = String.format("%.2f", meanErrorDis);
            result.cepRadius = String.format("%.2f", cepRadius);
            result.ellipse95Params = String.format("长半轴=%.2fkm, 短半轴=%.2fkm, 方向角=%.2f°",
                    semiMajorAxis95, semiMinorAxis95, orientationY95);
            result.ellipse99Params = String.format("长半轴=%.2fkm, 短半轴=%.2fkm, 方向角=%.2f°",
                    semiMajorAxis99, semiMinorAxis99, orientationY99);
            result.sampleCount = String.valueOf(filteredList.size());
            result.trackErrorList = filteredList;
            return result;
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown(); // 关闭线程池
        }

        return null; // 如果发生异常，返回 null
    }

    public static class AnalysisResult {
        public String cepFulfillRate;
        public String meanErrorLon;
        public String meanErrorLat;
        public String meanErrorDis;
        public String cepRadius;
        public String ellipse95Params;
        public String ellipse99Params;
        public String sampleCount;
        public List<TrackError> trackErrorList;

        public String toOutputString(String zxd, String dataType, String model) {
            String bold = "\033[0;1m";    // 加粗
            String reset = "\033[0m";     // 重置
            double groundDi = maxGroundDistance;
            // JB8A数据需要转换单位为千米，其他默认都是千米，无需转换
            if ("JB8A".equals(model)) groundDi = groundDi / 1000;
            return String.format(
                            "%s\n" +
                            "%s\n" +
                            "%s - 星下点距离范围: %.2fkm - %.2fkm, CEP 精度目标: %.2fkm, 满足率: %s%%\n" +
                            "%s\n" +
                            "%s - 经度误差均值: %s°\n" +
                            "%s - 纬度误差均值: %s°\n" +
                            "%s - 距离误差均值: %skm\n" +
                            "%s - CEP 半径: %skm\n" +
                            "%s - 95%% 椭圆三参数: %s\n" +
                            "%s - 99%% 椭圆三参数: %s\n" +
                            "%s - 样本数量: %s",
                    "目标属性信息:",
                    zxd,
                    dataType, minGroundDistance, groundDi, cepPrecision, cepFulfillRate,
                    "几何定位精度:",
                    dataType, meanErrorLon,
                    dataType, meanErrorLat,
                    dataType, meanErrorDis,
                    dataType, cepRadius,
                    dataType, ellipse95Params,
                    dataType, ellipse99Params,
                    dataType, sampleCount);
        }
    }

    public static Result analyze(File truthFile, File detectionFile, TrackErrorReq req) {
        setFilterParams(req);
        String model = req.getStationName();

        List<TruthData> truthDataList = readTruthData(truthFile);
        List<DetectionData> detectionDataList = readDetectionData(detectionFile, model);
        List<TrackError> trackErrorList = preprocessData(truthDataList, detectionDataList);
        List<TrackError> filteredTrackErrorList = removeOutliers(trackErrorList);

        AnalysisResult originalResult = analyzeTrackError(trackErrorList, model);
        AnalysisResult filteredResult = analyzeTrackError(filteredTrackErrorList, model);


        // 将 trackErrorList 转换为前端可用的格式（例如 JSON 字符串）
        StringBuilder trackErrorJson = new StringBuilder("[");
        for (int i = 0; i < filteredResult.trackErrorList.size(); i++) {
            TrackError te = filteredResult.trackErrorList.get(i);
            trackErrorJson.append(String.format(
                    "{\"mTime\":\"%s\",\"mDetectionLon\":%.5f,\"mDetectionLat\":%.5f,\"mGroundDis\":%.2f,\"mTruthLon\":%.5f,\"mTruthLat\":%.5f,\"errorLon\":%.5f,\"errorLat\":%.5f,\"errorX\":%.2f,\"errorY\":%.2f,\"errorDis\":%.2f}",
                    te.mTime, te.mDetectionLon, te.mDetectionLat, te.mGroundDis, te.mTruthLon, te.mTruthLat, te.errorLon, te.errorLat, te.errorX, te.errorY, te.errorDis
            ));
            if (i < filteredResult.trackErrorList.size() - 1) {
                trackErrorJson.append(",");
            }
        }
        trackErrorJson.append("]");

        Result result = new Result();
        result.setCode(200);
        result.setMsg("Success");
        double percentage = (Double.parseDouble(filteredResult.sampleCount) / Double.parseDouble(originalResult.sampleCount)) * 100;
        result.setData(new String[]{
                originalResult.toOutputString("目标识别置信度：100%","原始数据", model),
                filteredResult.toOutputString("目标识别置信度：" + String.format("%.2f", percentage) + "%", "去除野值后的数据", model),
                trackErrorJson.toString()
        });
        result.setPercentage(String.format("%.2f", percentage) +"%");
        // 保存到数据库
        int mainId = saveMainTable(model, req, originalResult, filteredResult, percentage); // 保存主表数据
        if (mainId != -1) { // 主表保存成功后保存明细表
            saveDetailTable(mainId, trackErrorList); // 保存明细表数据
        } else {
            System.err.println("保存主表数据失败；跳过明细表保存。");
        }
        return result;
    }

    /**
     * 保存汇总数据到主表并返回生成的ID
     *
     * @param model      型号
     * @param req        请求参数
     * @param original   原始数据分析结果
     * @param filtered   过滤后数据分析结果
     * @param percentage
     * @return 主表ID，失败时返回-1
     */
    private static int saveMainTable(String model, TrackErrorReq req, AnalysisResult original, AnalysisResult filtered, double percentage) {
        String url = DataSourceProperties.getStaticUrl();
        String username = DataSourceProperties.getStaticUsername();
        String password = DataSourceProperties.getStaticPassword();

        String sql = "INSERT INTO DZ.track_error_main (model, ground_distance_start, ground_distance_end, cep_precision, " +
                "original_fulfill_rate, original_mean_error_lon, original_mean_error_lat, original_mean_error_dis, " +
                "original_cep_radius, original_ellipse95_semi_major, original_ellipse95_semi_minor, original_ellipse95_orientation, " +
                "original_ellipse99_semi_major, original_ellipse99_semi_minor, original_ellipse99_orientation, original_sample_count, " +
                "filtered_fulfill_rate, filtered_mean_error_lon, filtered_mean_error_lat, filtered_mean_error_dis, " +
                "filtered_cep_radius, filtered_ellipse95_semi_major, filtered_ellipse95_semi_minor, filtered_ellipse95_orientation, " +
                "filtered_ellipse99_semi_major, filtered_ellipse99_semi_minor, filtered_ellipse99_orientation, filtered_sample_count, error_zxd) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, model);
            pstmt.setDouble(2, minGroundDistance);
            pstmt.setDouble(3, maxGroundDistance);
            pstmt.setDouble(4, cepPrecision);

            // 原始数据统计信息
            pstmt.setDouble(5, Double.parseDouble(original.cepFulfillRate));
            pstmt.setDouble(6, Double.parseDouble(original.meanErrorLon));
            pstmt.setDouble(7, Double.parseDouble(original.meanErrorLat));
            pstmt.setDouble(8, Double.parseDouble(original.meanErrorDis));
            pstmt.setDouble(9, Double.parseDouble(original.cepRadius));
            String[] ellipse95Original = original.ellipse95Params.split(", ");
            String[] ellipse99Original = original.ellipse99Params.split(", ");
            double originalEllipse95SemiMajor = Double.parseDouble(ellipse95Original[0].split("=")[1].replace("km", ""));
            double originalEllipse95SemiMinor = Double.parseDouble(ellipse95Original[1].split("=")[1].replace("km", ""));
            double originalEllipse95Orientation = Double.parseDouble(ellipse95Original[2].split("=")[1].replace("°", ""));
            double originalEllipse99SemiMajor = Double.parseDouble(ellipse99Original[0].split("=")[1].replace("km", ""));
            double originalEllipse99SemiMinor = Double.parseDouble(ellipse99Original[1].split("=")[1].replace("km", ""));
            double originalEllipse99Orientation = Double.parseDouble(ellipse99Original[2].split("=")[1].replace("°", ""));
            pstmt.setDouble(10, Double.isNaN(originalEllipse95SemiMajor) ? 0 : originalEllipse95SemiMajor);
            pstmt.setDouble(11, Double.isNaN(originalEllipse95SemiMinor) ? 0 : originalEllipse95SemiMinor);
            pstmt.setDouble(12, Double.isNaN(originalEllipse95Orientation) ? 0 : originalEllipse95Orientation);
            pstmt.setDouble(13, Double.isNaN(originalEllipse99SemiMajor) ? 0 : originalEllipse99SemiMajor);
            pstmt.setDouble(14, Double.isNaN(originalEllipse99SemiMinor) ? 0 : originalEllipse99SemiMinor);
            pstmt.setDouble(15, Double.isNaN(originalEllipse99Orientation) ? 0 : originalEllipse99Orientation);
            pstmt.setInt(16, Integer.parseInt(original.sampleCount));

            // 过滤后数据统计信息
            pstmt.setDouble(17, Double.parseDouble(filtered.cepFulfillRate));
            pstmt.setDouble(18, Double.parseDouble(filtered.meanErrorLon));
            pstmt.setDouble(19, Double.parseDouble(filtered.meanErrorLat));
            pstmt.setDouble(20, Double.parseDouble(filtered.meanErrorDis));
            pstmt.setDouble(21, Double.parseDouble(filtered.cepRadius));
            String[] ellipse95Filtered = filtered.ellipse95Params.split(", ");
            String[] ellipse99Filtered = filtered.ellipse99Params.split(", ");
            double filteredEllipse95SemiMajor = Double.parseDouble(ellipse95Filtered[0].split("=")[1].replace("km", ""));
            double filteredEllipse95SemiMinor = Double.parseDouble(ellipse95Filtered[1].split("=")[1].replace("km", ""));
            double filteredEllipse95Orientation = Double.parseDouble(ellipse95Filtered[2].split("=")[1].replace("°", ""));
            double filteredEllipse99SemiMajor = Double.parseDouble(ellipse99Filtered[0].split("=")[1].replace("km", ""));
            double filteredEllipse99SemiMinor = Double.parseDouble(ellipse99Filtered[1].split("=")[1].replace("km", ""));
            double filteredEllipse99Orientation = Double.parseDouble(ellipse99Filtered[2].split("=")[1].replace("°", ""));
            pstmt.setDouble(22, Double.isNaN(filteredEllipse95SemiMajor) ? 0 : filteredEllipse95SemiMajor);
            pstmt.setDouble(23, Double.isNaN(filteredEllipse95SemiMinor) ? 0 : filteredEllipse95SemiMinor);
            pstmt.setDouble(24, Double.isNaN(filteredEllipse95Orientation) ? 0 : filteredEllipse95Orientation);
            pstmt.setDouble(25, Double.isNaN(filteredEllipse99SemiMajor) ? 0 : filteredEllipse99SemiMajor);
            pstmt.setDouble(26, Double.isNaN(filteredEllipse99SemiMinor) ? 0 : filteredEllipse99SemiMinor);
            pstmt.setDouble(27, Double.isNaN(filteredEllipse99Orientation) ? 0 : filteredEllipse99Orientation);
            pstmt.setInt(28, Integer.parseInt(filtered.sampleCount));
            pstmt.setDouble(29, percentage);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("错误代码: " + e.getErrorCode());
            System.out.println("错误信息: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 保存明细数据到明细表
     *
     * @param mainId         主表ID
     * @param trackErrorList 轨迹误差列表
     */
    private static void saveDetailTable(int mainId, List<TrackError> trackErrorList) {
        String url = DataSourceProperties.getStaticUrl(); // 数据库连接URL，请根据实际调整
        String username = DataSourceProperties.getStaticUsername();
        String password = DataSourceProperties.getStaticPassword();

        String sql = "INSERT INTO DZ.track_error_detail (main_id, mtime, m_detection_lon, m_detection_lat, m_ground_dis, " +
                "m_truth_lon, m_truth_lat, error_lon, error_lat, error_x, error_y, error_dis) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (TrackError trackError : trackErrorList) { // 遍历每条轨迹记录
                pstmt.setInt(1, mainId); // 主表ID
                pstmt.setString(2, trackError.mTime); // 侦测时间
                pstmt.setDouble(3, trackError.mDetectionLon); // 侦测经度 (度)
                pstmt.setDouble(4, trackError.mDetectionLat); // 侦测纬度 (度)
                pstmt.setDouble(5, trackError.mGroundDis / 1000); // 星下点距离 (转换为km)
                pstmt.setDouble(6, trackError.mTruthLon); // 真值经度 (度)
                pstmt.setDouble(7, trackError.mTruthLat); // 真值纬度 (度)
                pstmt.setDouble(8, trackError.errorLon); // 经度误差 (度)
                pstmt.setDouble(9, trackError.errorLat); // 纬度误差 (度)
                pstmt.setDouble(10, trackError.errorX); // X方向误差 (km)
                pstmt.setDouble(11, trackError.errorY); // Y方向误差 (km)
                pstmt.setDouble(12, trackError.errorDis); // 距离误差 (km)
                pstmt.addBatch(); // 添加到批处理
            }
            pstmt.executeBatch(); // 批量执行插入
        } catch (SQLException e) {
            System.out.println("错误代码: " + e.getErrorCode());
            System.out.println("错误信息: " + e.getMessage());
            e.printStackTrace(); // 打印异常信息
        }
    }

    /**
     * 计算均值
     */
    private static double calculateMean(List<TrackError> trackErrorList, ErrorFieldExtractor extractor) {
        double sum = 0;
        for (TrackError trackError : trackErrorList) {
            sum += extractor.extract(trackError);
        }
        return trackErrorList.size() > 0 ? sum / trackErrorList.size() : 0;
    }

    // 误差字段提取接口
    interface ErrorFieldExtractor {
        double extract(TrackError trackError);
    }

    /**
     * 计算标准差
     */
    private static double calculateStdDev(List<TrackError> trackErrorList, ErrorFieldExtractor extractor) {
        double mean = calculateMean(trackErrorList, extractor);
        double sum = 0;
        for (TrackError trackError : trackErrorList) {
            sum += Math.pow(extractor.extract(trackError) - mean, 2);
        }
        return trackErrorList.size() > 0 ? Math.sqrt(sum / trackErrorList.size()) : 0;
    }

    // 误差椭圆参数
    static class EllipseParameters {
        double semiMajorAxis; // 长半轴
        double semiMinorAxis; // 短半轴
        double orientationY;  // 方向角（以Y轴为基准）
    }

    /**
     * 计算椭圆参数（长半轴、短半轴及方向角），coefficient参数用于确定置信区间（95%或99%）
     */
    private static EllipseParameters calculateEllipseParameters(List<TrackError> trackErrorList, double coefficient) {
        // 参数校验：数据点少于3个时返回默认值
        if (trackErrorList == null || trackErrorList.size() < 3) {
            return new EllipseParameters(); // 默认值：长半轴、短半轴和方向角为0
        }

        // 提取 errorX 和 errorY 数据
        double[][] data = trackErrorList.stream()
                .map(t -> new double[]{t.errorX, t.errorY})
                .toArray(double[][]::new);

        // 计算协方差矩阵
        Covariance covariance = new Covariance(data);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        // 特征值分解
        EigenDecomposition eigen = new EigenDecomposition(covMatrix);
        double[] eigenvalues = {
                Math.abs(eigen.getRealEigenvalue(0)), // 确保特征值为正
                Math.abs(eigen.getRealEigenvalue(1))
        };

        // 获取特征向量矩阵
        RealMatrix eigenvectors = eigen.getV();

        // 计算卡方临界值（自由度为2）
        ChiSquaredDistribution chiSq = new ChiSquaredDistribution(2);
        double chiSqValue = chiSq.inverseCumulativeProbability(coefficient);
        double sqrtChiSq = Math.sqrt(chiSqValue);

        // 确定主次轴索引
        int majorIndex = eigenvalues[0] > eigenvalues[1] ? 0 : 1;
        int minorIndex = 1 - majorIndex;

        // 计算轴长
        double majorAxis = sqrtChiSq * Math.sqrt(eigenvalues[majorIndex]);
        double minorAxis = sqrtChiSq * Math.sqrt(eigenvalues[minorIndex]);

        // 计算方向角度（弧度转度数）
        RealMatrix majorVector = eigenvectors.getColumnMatrix(majorIndex);
        double angleRadians = Math.atan2(majorVector.getEntry(1, 0), majorVector.getEntry(0, 0));
        double angleDegrees = Math.toDegrees(angleRadians);

        // 设置椭圆参数
        EllipseParameters ellipse = new EllipseParameters();
        ellipse.semiMajorAxis = majorAxis;
        ellipse.semiMinorAxis = minorAxis;
        ellipse.orientationY = angleDegrees;
        return ellipse;
    }
}