package com.htkg.htkgbackend.service.impl;


import com.htkg.htkgbackend.config.CallbackUrlConfig;
//import com.htkg.htkgbackend.mapper.Test1Mapper;
import com.htkg.htkgbackend.config.DataSourceProperties;
import com.htkg.htkgbackend.config.TrackreqConfig;
import com.htkg.htkgbackend.pojo.req.SatelliteTaskReq;
import com.htkg.htkgbackend.pojo.req.TrackErrorReq;
import com.htkg.htkgbackend.pojo.res.InfoResult;
import com.htkg.htkgbackend.pojo.res.Result;
import com.htkg.htkgbackend.pojo.vo.PageResult;
import com.htkg.htkgbackend.pojo.vo.TrackErrorDetail;
import com.htkg.htkgbackend.pojo.vo.TrackErrorMain;
import com.htkg.htkgbackend.service.ITest1CalculateService;
import com.htkg.htkgbackend.test.TrackErrorAnalysis;
import com.htkg.htkgbackend.util.FilePathValidator;
import com.htkg.htkgbackend.util.HttpRequestUtil;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

@Service
public class Test1CalculateServiceImpl implements ITest1CalculateService {
    //    @Autowired
//    Test1Mapper test1Service;
    @Autowired
    CallbackUrlConfig callbackUrlConfig;

    @Autowired
    TrackreqConfig trackreqConfig;

    @Autowired
    private DataSource dataSource;

    @Value("${base.path}")
    private String basePath;

    private static final ExecutorService executor = Executors.newCachedThreadPool();


    @Override
    public InfoResult calibrate(SatelliteTaskReq req) {
        InfoResult infoResult = new InfoResult();
        infoResult.setStatus(1);
        infoResult.setReason("数据错误");
        //JB8A JB18  JB21  JB22  JB24  LD3
        if (!req.getSatelliteID().isEmpty()) {
            if (!req.getSatelliteID().equals("JB8A") && !req.getSatelliteID().equals("JB18") && !req.getSatelliteID().equals("JB21") && !req.getSatelliteID().equals("JB22") && !req.getSatelliteID().equals("JB24") && !req.getSatelliteID().equals("LD3")) {
                return infoResult;
            }
            infoResult.setStatus(0);
            infoResult.setReason("接收成功");
        }
        // 插入任务记录
        int taskRecordId = insertTaskRecord(req);
        if (taskRecordId == -1) {
            infoResult.setStatus(1);
            infoResult.setReason("任务记录插入失败");
            return infoResult;
        }

        // 异步执行后续逻辑
        executor.submit(() -> {
            try {
                computeNextCode(req, taskRecordId);
                updateTaskRecord(taskRecordId, 1, ""); // 成功
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return infoResult; // 立即返回结果

    }

    private int insertTaskRecord(SatelliteTaskReq req) {
        String sql = "INSERT INTO DZ.task_record (task_id, satellite_id, sensor_id, status, msg_content) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, req.getTaskID());
            pstmt.setString(2, req.getSatelliteID());
            pstmt.setString(3, req.getSensorID());
            pstmt.setInt(4, 0); // 初始状态为进行中
            pstmt.setString(5, "处理中");
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return -1;
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) return generatedKeys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void updateTaskRecord(int taskRecordId, int status, String msgContent) {
        String sql = "UPDATE DZ.task_record SET status = ?, msg_content = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, status);
            pstmt.setString(2, msgContent);
            pstmt.setInt(3, taskRecordId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

//    @Override
//    public void list() {
//QueryWrapper queryWrapper=new QueryWrapper<>();
//      List<Test1Po> list=  test1Service.selectList(queryWrapper);
//        System.out.println(list.size());
//
//    }

    private void computeNextCode(SatelliteTaskReq req, int taskRecordId) throws Exception {
        try {
            System.out.println("正在计算");
            Thread.sleep(5000);

            // 设置卫星特定参数
            switch (req.getSatelliteID()) {
                case "JB8A":
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ(1);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ(1);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX(34);

                    break;
                case "JB18":
                case "LD3":
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ(4);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ(3);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX(27);

                    break;
                case "JB21":
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ(30);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ(10);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX(137);

                    break;
                case "JB22":
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ(1);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ(0);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX(87);

                    break;
                case "JB24":
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ(5);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ(4);
                    req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX(35);

                    break;
            }

            // 构造 TrackErrorReq
            TrackErrorReq trackReq = new TrackErrorReq();
            trackReq.setStationName(req.getSatelliteID()); // 型号
            // 时间戳（纳秒）转字符串格式
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            trackReq.setStartTime(sdf.format(new Date(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getSCZHSJ() / 1000000))); // 开始时间
            trackReq.setEndTime(sdf.format(new Date(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getZXZHSJ() / 1000000))); // 结束时间

            // 修改：将基本数据类型改为包装类，并使用 Objects.isNull() 判断
            trackReq.setZpmin(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getRFXXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getRFXXZ()); // 载频最小值
            trackReq.setObsValue1(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getRFSXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getRFSXZ()); // 载频最大值
            trackReq.setFreq1(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPRIXXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPRIXXZ()); // 重频最小值
            trackReq.setFreq2(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPRISXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPRISXZ()); // 重频最大值
            trackReq.setObsValue2(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPWXXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPWXXZ()); // 脉宽最小值
            trackReq.setMkMax1(Objects.isNull(req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPWSXZ()) ? 0 : req.getJsonBody().getMsgBody().getZCMBXX().getMBKZXX().getLDFSYSZCS().getPWSXZ()); // 脉宽最大值

            // 其他参数设为空或默认值
            trackReq.setParam2(0); // 经度最小值 (未提供最小值，设为0)
            // trackReq.setJdMax(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().getMBJD() * 0.000001); // 经度最大值，应用系数 0.000001
            trackReq.setJdMax(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().getMBJD() ); // 经度最大值，应用系数 0.000001
            trackReq.setWdMin(0); // 纬度最小值 (未提供最小值，设为0)
            //trackReq.setParam5(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().getMBWD() * 0.000001); // 纬度最大值，应用系数 0.000001
            trackReq.setParam5(req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().getMBWD() ); // 纬度最大值，应用系数 0.000001
            // TODO 参数没传，待定一个固定值
            trackReq.setCarrierCountA(trackreqConfig.getCarrierCountA()); // 星下点距离最小值
            trackReq.setCarrierCountB(trackreqConfig.getCarrierCountB()); // 星下点距离最大值
            trackReq.setCepLongitude(trackreqConfig.getCepLongitude()); // CEP精度
            /**
             * 漏洞修复：文件路经过滤漏洞
             */
            boolean validPath = FilePathValidator.isValidPath(basePath+"data.txt");
            if(!validPath){
                return;
            }
            // 固定文件路径
//        String basePath = System.getProperty("user.home") + "/Desktop/htkgFiles/";
            File truthFile = new File(basePath + "data.txt");

            //最新文件名
            File detectionFile = getNowFileName(req.getSatelliteID(), basePath);
            //  File detectionFile = new File(basePath + fileName);

            // 调用 TrackErrorAnalysis.analyze
            Result analysisResult = TrackErrorAnalysis.analyze(truthFile, detectionFile, trackReq);

            // 从返回结果中提取“去除野值后的数据”的“99% 椭圆三参数”
            String[] dataArray = (String[]) analysisResult.getData();
            String filteredData = dataArray[1]; // “去除野值后的数据”
            String ellipse99Line = filteredData.split("\n")[8]; // 第9行是“99% 椭圆三参数”
            String[] ellipseParams = ellipse99Line.split(", ");
            double semiMajorAxis = Double.parseDouble(ellipseParams[0].split("=")[1].replace("km", "")); // 长半轴 (km)
            double semiMinorAxis = Double.parseDouble(ellipseParams[1].split("=")[1].replace("km", "")); // 短半轴 (km)
            double orientation = Double.parseDouble(ellipseParams[2].split("=")[1].replace("°", "")); // 方向角 (度)

            // 单位转换并设置到 SatelliteTaskReq
            req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYCZ((int) (semiMajorAxis * 1000 / 0.1)); // 长半轴: km -> m (x1000), 系数 0.1
            req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYDZ((int) (semiMinorAxis * 1000 / 0.1)); // 短半轴: km -> m (x1000), 系数 0.1
            req.getJsonBody().getMsgBody().getZCMBXX().getMYYDZT().getMBDW().setWCTYFX((int) (orientation / 0.01)); // 方向角: 度, 系数 0.01

            // 将结果回传
            //hxx
            req.getJsonBody().getMsgBody().getZCMBXX().getMBJBXX().setZXD(99);
            req.getJsonBody().getMsgBody().getZCMBXX().getMBJBXX().setZXDQZ(Double.parseDouble(analysisResult.getPercentage().replace("%","")));
            //hxx
            JSONObject fieldObject = JSONObject.fromObject(req);
            //fieldObject.put("analysisResult", analysisResult.getData());
            String reqBodyReqJson = fieldObject.toString();
            System.out.println(reqBodyReqJson);
            String res = HttpRequestUtil.sendPostRequest(callbackUrlConfig.getCallbackUrl(), reqBodyReqJson);
        } catch (Exception e) {
           e.printStackTrace();
        }

    }

    @Override
    public Result trackError(TrackErrorReq req) {
        MultipartFile truthFile = req.getTruthFile();
        MultipartFile detectionFile = req.getDetectionFile();
        try {
            File truthTempFile = File.createTempFile("truth", ".txt");
            File detectionTempFile = File.createTempFile("detection", ".csv");
            truthFile.transferTo(truthTempFile);
            detectionFile.transferTo(detectionTempFile);
            return TrackErrorAnalysis.analyze(truthTempFile, detectionTempFile, req);
        } catch (IOException e) {
            Result result = new Result();
            result.setCode(500);
            result.setMsg("File processing error: " + e.getMessage());
            return result;
        }
    }

    @Override
    public PageResult<TrackErrorMain> getTrackErrorMainList(String model, int page, int pageSize) {
        List<TrackErrorMain> list = new ArrayList<>();
        int total = 0;

        try (Connection conn = dataSource.getConnection()) {
            // 构建分页查询 SQL
            StringBuilder sql = new StringBuilder("SELECT * FROM DZ.track_error_main");
            if (model != null && !model.isEmpty()) {
                sql.append(" WHERE model = ?");
            }
            sql.append(" ORDER BY create_time DESC LIMIT ? OFFSET ?"); // 修改：添加按创建时间倒序排列

            // 构建总数查询 SQL
            StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM DZ.track_error_main");
            if (model != null && !model.isEmpty()) {
                countSql.append(" WHERE model = ?");
            }

            // 执行分页查询
            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                int paramIndex = 1;
                if (model != null && !model.isEmpty()) {
                    pstmt.setString(paramIndex++, model);
                }
                pstmt.setInt(paramIndex++, pageSize);
                pstmt.setInt(paramIndex++, (page - 1) * pageSize);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        TrackErrorMain main = new TrackErrorMain();
                        main.setId(rs.getLong("id"));
                        main.setModel(rs.getString("model"));
                        main.setGroundDistanceStart(rs.getDouble("ground_distance_start"));
                        main.setGroundDistanceEnd(rs.getDouble("ground_distance_end"));
                        main.setCepPrecision(rs.getDouble("cep_precision"));
                        main.setOriginalFulfillRate(rs.getDouble("original_fulfill_rate"));
                        main.setOriginalMeanErrorLon(rs.getDouble("original_mean_error_lon"));
                        main.setOriginalMeanErrorLat(rs.getDouble("original_mean_error_lat"));
                        main.setOriginalMeanErrorDis(rs.getDouble("original_mean_error_dis"));
                        main.setOriginalCepRadius(rs.getDouble("original_cep_radius"));
                        main.setOriginalEllipse95SemiMajor(rs.getDouble("original_ellipse95_semi_major"));
                        main.setOriginalEllipse95SemiMinor(rs.getDouble("original_ellipse95_semi_minor"));
                        main.setOriginalEllipse95Orientation(rs.getDouble("original_ellipse95_orientation"));
                        main.setOriginalEllipse99SemiMajor(rs.getDouble("original_ellipse99_semi_major"));
                        main.setOriginalEllipse99SemiMinor(rs.getDouble("original_ellipse99_semi_minor"));
                        main.setOriginalEllipse99Orientation(rs.getDouble("original_ellipse99_orientation"));
                        main.setOriginalSampleCount(rs.getLong("original_sample_count"));
                        main.setFilteredFulfillRate(rs.getDouble("filtered_fulfill_rate"));
                        main.setFilteredMeanErrorLon(rs.getDouble("filtered_mean_error_lon"));
                        main.setFilteredMeanErrorLat(rs.getDouble("filtered_mean_error_lat"));
                        main.setFilteredMeanErrorDis(rs.getDouble("filtered_mean_error_dis"));
                        main.setFilteredCepRadius(rs.getDouble("filtered_cep_radius"));
                        main.setFilteredEllipse95SemiMajor(rs.getDouble("filtered_ellipse95_semi_major"));
                        main.setFilteredEllipse95SemiMinor(rs.getDouble("filtered_ellipse95_semi_minor"));
                        main.setFilteredEllipse95Orientation(rs.getDouble("filtered_ellipse95_orientation"));
                        main.setFilteredEllipse99SemiMajor(rs.getDouble("filtered_ellipse99_semi_major"));
                        main.setFilteredEllipse99SemiMinor(rs.getDouble("filtered_ellipse99_semi_minor"));
                        main.setFilteredEllipse99Orientation(rs.getDouble("filtered_ellipse99_orientation"));
                        main.setFilteredSampleCount(rs.getLong("filtered_sample_count"));
                        main.setErrorZxd(Math.round(rs.getDouble("error_zxd") * 100.0) / 100.0);
                        list.add(main);
                    }
                }
            }

            // 执行总数查询
            try (PreparedStatement pstmt = conn.prepareStatement(countSql.toString())) {
                if (model != null && !model.isEmpty()) {
                    pstmt.setString(1, model);
                }
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // 实际项目中应妥善处理异常
        }

        // 封装返回结果
        PageResult<TrackErrorMain> pageResult = new PageResult<>();
        pageResult.setList(list);
        pageResult.setTotal(total);
        pageResult.setPage(page);
        pageResult.setPageSize(pageSize);
        return pageResult;
    }

    @Override
    public List<TrackErrorDetail> getTrackErrorDetail(int mainId) {
        List<TrackErrorDetail> list = new ArrayList<>();

        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT * FROM DZ.track_error_detail WHERE main_id = ? ORDER BY mtime DESC"; // 修改：添加按创建时间倒序排列
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, mainId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        TrackErrorDetail detail = new TrackErrorDetail();
                        detail.setMainId(rs.getInt("main_id"));
                        detail.setMtime(rs.getString("mtime"));
                        detail.setMDetectionLon(rs.getDouble("m_detection_lon"));
                        detail.setMDetectionLat(rs.getDouble("m_detection_lat"));
                        detail.setMGroundDis(rs.getDouble("m_ground_dis"));
                        detail.setMTruthLon(rs.getDouble("m_truth_lon"));
                        detail.setMTruthLat(rs.getDouble("m_truth_lat"));
                        detail.setErrorLon(rs.getDouble("error_lon"));
                        detail.setErrorLat(rs.getDouble("error_lat"));
                        detail.setErrorX(rs.getDouble("error_x"));
                        detail.setErrorY(rs.getDouble("error_y"));
                        detail.setErrorDis(rs.getDouble("error_dis"));
                        list.add(detail);
                    }
                }
            }
        } catch (SQLException e) {
            // 异常处理
            e.printStackTrace();
        }

        return list;
    }

    public File getNowFileName(String stationName, String basePath) {
        try {
            String fileNamePattern = stationName + ".*\\.csv";
            Path dir = Paths.get(basePath);
            Pattern pattern = Pattern.compile(fileNamePattern);

            // 使用Files.list遍历目录，过滤符合模式的文件，并按修改时间排序
            Optional<Path> latestFilePath = Files.list(dir)
                    .filter(path -> pattern.matcher(path.getFileName().toString()).matches())
                    .filter(Files::isRegularFile)
                    .max(Comparator.comparingLong(path -> {
                        try {
                            return Files.readAttributes(path, BasicFileAttributes.class)
                                    .lastModifiedTime().toMillis();
                        } catch (Exception e) {
                            return 0L;
                        }
                    }));

            return latestFilePath.map(Path::toFile).orElse(null);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
