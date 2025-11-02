package com.htkg.htkgbackend.pojo.req;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SatelliteTaskReq {

    @JsonProperty("taskID")
    private int taskID; // 消息序号，由服务请求方确定，服务响应方回复时复制对应的taskID

    @JsonProperty("satelliteID")
    private String satelliteID; // 卫星ID

    @JsonProperty("sensorID")
    private String sensorID; // 传感器ID

    @JsonProperty("jsonBody")
    private JsonBody jsonBody = new JsonBody(); // json体，由服务请求方发送，服务响应方响应则是回填相应属相后的json

    // Getters and Setters
    public int getTaskID() {
        return taskID;
    }

    public void setTaskID(int taskID) {
        this.taskID = taskID;
    }

    public String getSatelliteID() {
        return satelliteID;
    }

    public void setSatelliteID(String satelliteID) {
        this.satelliteID = satelliteID;
    }

    public String getSensorID() {
        return sensorID;
    }

    public void setSensorID(String sensorID) {
        this.sensorID = sensorID;
    }

    public JsonBody getJsonBody() {
        return jsonBody;
    }

    public void setJsonBody(JsonBody jsonBody) {
        this.jsonBody = jsonBody;
    }

    // 静态内部类：JsonBody
    public static class JsonBody {
        @JsonProperty("ext")
        private String ext = ""; // 28所的消息ID (uuid)

        @JsonProperty("msgBody")
        private MsgBody msgBody = new MsgBody(); // 消息体

        // Getters and Setters
        public String getExt() {
            return ext;
        }

        public void setExt(String ext) {
            this.ext = ext;
        }

        public MsgBody getMsgBody() {
            return msgBody;
        }

        public void setMsgBody(MsgBody msgBody) {
            this.msgBody = msgBody;
        }
    }

    // 静态内部类：MsgBody
    public static class MsgBody {
        @JsonProperty("XXJHDX")
        private XXJHDX XXJHDX = new XXJHDX(); // 消息交互对象

        @JsonProperty("CGQGZCS")
        private CGQGZCS CGQGZCS = new CGQGZCS(); // 传感器工作参数

        @JsonProperty("ZCMBXX")
        private ZCMBXX ZCMBXX = new ZCMBXX(); // 侦测目标信息

        @JsonProperty("ZHSJ")
        private long ZHSJ; // 俘获时间，单位:纳秒 (long) - 取消注释并使用long

        // Getters and Setters
        public XXJHDX getXXJHDX() {
            return XXJHDX;
        }

        public void setXXJHDX(XXJHDX XXJHDX) {
            this.XXJHDX = XXJHDX;
        }

        public CGQGZCS getCGQGZCS() {
            return CGQGZCS;
        }

        public void setCGQGZCS(CGQGZCS CGQGZCS) {
            this.CGQGZCS = CGQGZCS;
        }

        public ZCMBXX getZCMBXX() {
            return ZCMBXX;
        }

        public void setZCMBXX(ZCMBXX ZCMBXX) {
            this.ZCMBXX = ZCMBXX;
        }

        public long getZHSJ() {
            return ZHSJ;
        }

        public void setZHSJ(long ZHSJ) {
            this.ZHSJ = ZHSJ;
        }
    }

    // 静态内部类：XXJHDX
    public static class XXJHDX {
        @JsonProperty("TXJDBSM")
        private String TXJDBSM = ""; // 设备系统标识码 (char) - 假设为字符串，保持String

        @JsonProperty("CGQBSM")
        private int CGQBSM; // 传感器标识码 (word) - 从long改为int

        // Getters and Setters
        public String getTXJDBSM() {
            return TXJDBSM;
        }

        public void setTXJDBSM(String TXJDBSM) {
            this.TXJDBSM = TXJDBSM;
        }

        public int getCGQBSM() {
            return CGQBSM;
        }

        public void setCGQBSM(int CGQBSM) {
            this.CGQBSM = CGQBSM;
        }
    }

    // 静态内部类：CGQGZCS
    public static class CGQGZCS {
        @JsonProperty("CGQMC")
        private short CGQMC = 0; // 传感器名称 (ubyte) - 从Integer改为short

        // Getters and Setters
        public short getCGQMC() {
            return CGQMC;
        }

        public void setCGQMC(short CGQMC) {
            this.CGQMC = CGQMC;
        }
    }

    // 静态内部类：ZCMBXX
    public static class ZCMBXX {
        @JsonProperty("MBJBXX")
        private MBJBXX MBJBXX = new MBJBXX(); // 目标基本信息

        @JsonProperty("MYYDZT")
        private MYYDZT MYYDZT = new MYYDZT(); // 目标运动状态

        @JsonProperty("MBKZXX")
        private MBKZXX MBKZXX = new MBKZXX(); // 目标扩展信息

        // Getters and Setters
        public MBJBXX getMBJBXX() {
            return MBJBXX;
        }

        public void setMBJBXX(MBJBXX MBJBXX) {
            this.MBJBXX = MBJBXX;
        }

        public MYYDZT getMYYDZT() {
            return MYYDZT;
        }

        public void setMYYDZT(MYYDZT MYYDZT) {
            this.MYYDZT = MYYDZT;
        }

        public MBKZXX getMBKZXX() {
            return MBKZXX;
        }

        public void setMBKZXX(MBKZXX MBKZXX) {
            this.MBKZXX = MBKZXX;
        }
    }

    // 静态内部类：MBJBXX
    public static class MBJBXX {
        @JsonProperty("ZXD")
        private int ZXD = 99; // 目标置信度 (uword) - 从String改为int

        @JsonProperty("ZXDQZ")
        private Double ZXDQZ; // 置信度取值 (ubyte) - 从Integer改为short

        // Getters and Setters
        public int getZXD() {
            return ZXD;
        }

        public void setZXD(int ZXD) {
            this.ZXD = ZXD;
        }

        public Double getZXDQZ() {
            return ZXDQZ;
        }

        public void setZXDQZ(Double ZXDQZ) {
            this.ZXDQZ = ZXDQZ;
        }
    }

    // 静态内部类：MYYDZT
    public static class MYYDZT {
        @JsonProperty("SCZHSJ")
        private long SCZHSJ; // 页面开始时间 - 保持long

        @JsonProperty("ZXZHSJ")
        private long ZXZHSJ; // 最新侦获时间，单位:纳秒 (long) - 保持long

        @JsonProperty("MBDW")
        private MBDW MBDW = new MBDW(); // 目标定位

        // Getters and Setters
        public long getZXZHSJ() {
            return ZXZHSJ;
        }

        public void setZXZHSJ(long ZXZHSJ) {
            this.ZXZHSJ = ZXZHSJ;
        }

        public long getSCZHSJ() {
            return SCZHSJ;
        }

        public void setSCZHSJ(long SCZHSJ) {
            this.SCZHSJ = SCZHSJ;
        }

        public MBDW getMBDW() {
            return MBDW;
        }

        public void setMBDW(MBDW MBDW) {
            this.MBDW = MBDW;
        }
    }

    // 静态内部类：MBDW
    public static class MBDW {
        @JsonProperty("MBJD")
        private int MBJD; // 目标经度，系数:0.000001 (word) - 从long改为int

        @JsonProperty("MBWD")
        private int MBWD; // 目标纬度，系数:0.000001 (word) - 从long改为int

        @JsonProperty("MBGD")
        private int MBGD; // 目标高度，系数:1 (word) - 从long改为int

        @JsonProperty("WCTYCZ")
        private int WCTYCZ; // 误差椭圆长轴，系数:0.1，单位:m (word) - 从long改为int

        @JsonProperty("WCTYDZ")
        private int WCTYDZ; // 误差椭圆短轴，系数:0.1，单位:m (word) - 从long改为int

        @JsonProperty("WCTYFX")
        private int WCTYFX; // 误差椭圆方向，系数:0.01，单位:度 (word) - 从long改为int

        // Getters and Setters
        public int getMBJD() {
            return MBJD;
        }

        public void setMBJD(int MBJD) {
            this.MBJD = MBJD;
        }

        public int getMBWD() {
            return MBWD;
        }

        public void setMBWD(int MBWD) {
            this.MBWD = MBWD;
        }

        public int getMBGD() {
            return MBGD;
        }

        public void setMBGD(int MBGD) {
            this.MBGD = MBGD;
        }

        public int getWCTYCZ() {
            return WCTYCZ;
        }

        public void setWCTYCZ(int WCTYCZ) {
            this.WCTYCZ = WCTYCZ;
        }

        public int getWCTYDZ() {
            return WCTYDZ;
        }

        public void setWCTYDZ(int WCTYDZ) {
            this.WCTYDZ = WCTYDZ;
        }

        public int getWCTYFX() {
            return WCTYFX;
        }

        public void setWCTYFX(int WCTYFX) {
            this.WCTYFX = WCTYFX;
        }
    }

    // 静态内部类：MBKZXX
    public static class MBKZXX {
        @JsonProperty("LDFSYSZCS")
        private LDFSYSZCS LDFSYSZCS = new LDFSYSZCS(); // 雷达辐射源实侦参数

        // Getters and Setters
        public LDFSYSZCS getLDFSYSZCS() {
            return LDFSYSZCS;
        }

        public void setLDFSYSZCS(LDFSYSZCS LDFSYSZCS) {
            this.LDFSYSZCS = LDFSYSZCS;
        }
    }

    // 静态内部类：LDFSYSZCS
    public static class LDFSYSZCS {
        @JsonProperty("RFLX")
        private short RFLX; // 射频类型 (ubyte) - 从Integer改为short

        @JsonProperty("RFZXZ")
        private int RFZXZ; // 射频最新值 (uword) - 保持Integer改为int

        @JsonProperty("RFSXZ")
        private int RFSXZ; // 射频上限值 (uword) - 保持Integer改为int

        @JsonProperty("RFXXZ")
        private int RFXXZ; // 射频下限值 (uword) - 保持Integer改为int

        @JsonProperty("PRILX")
        private int PRILX; // 重复周期类型，系数:0.1 (uword) - 保持Integer改为int

        @JsonProperty("PRIZXZ")
        private int PRIZXZ; // 重复周期最新值 (uword) - 保持Integer改为int

        @JsonProperty("PRISXZ")
        private int PRISXZ; // 重复周期上限值 (uword) - 保持Integer改为int

        @JsonProperty("PRIXXZ")
        private int PRIXXZ; // 重复周期下限值 (uword) - 保持Integer改为int

        @JsonProperty("PWLX")
        private byte PWLX; // 脉宽类型 (byte) - 从Integer改为byte

        @JsonProperty("PWZXZ")
        private int PWZXZ; // 脉宽最新值 (uword) - 保持Integer改为int

        @JsonProperty("PWSXZ")
        private int PWSXZ; // 脉宽上限值 (uword) - 保持Integer改为int

        @JsonProperty("PWXXZ")
        private int PWXXZ; // 脉宽下限值 (uword) - 保持Integer改为int

        @JsonProperty("PAFD")
        private int PAFD; // 脉冲幅度最新值 (ushort) - 保持Integer改为int

        @JsonProperty("PASXZ")
        private int PASXZ; // 脉冲幅度上限值 (ushort) - 保持Integer改为int

        @JsonProperty("PAXXZ")
        private int PAXXZ; // 脉冲幅度下限值 (ushort) - 保持Integer改为int

        @JsonProperty("SMZQSXZ")
        private int SMZQSXZ; // 扫描周期上限值 (ushort) - 保持Integer改为int

        @JsonProperty("SMZQXXZ")
        private int SMZQXXZ; // 扫描周期下限值 (ushort) - 保持Integer改为int

        @JsonProperty("SMLX")
        private short SMLX; // 扫描类型 (ubyte) - 从Integer改为short

        @JsonProperty("JHFS")
        private short JHFS; // 极化方式 (ubyte) - 从Integer改为short

        @JsonProperty("TZLX")
        private short TZLX; // 调制方式 (ubyte) - 从Integer改为short

        @JsonProperty("TZKD")
        private short TZKD; // 调制宽度 (ubyte) - 从Integer改为short

        @JsonProperty("GZMS")
        private short GZMS; // 工作模式 (ubyte) - 从Integer改为short

        @JsonProperty("FSYXH")
        private String FSYXH; // 辐射源型号 (char) - 假设为字符串，保持String

        @JsonProperty("JD")
        private int JD; // 经度，系数:0.000001 (word) - 从long改为int

        @JsonProperty("WD")
        private int WD; // 纬度，系数:0.000001 (word) - 从long改为int

        @JsonProperty("GD")
        private int GD; // 高度，系数:1 (word) - 保持Integer改为int

        @JsonProperty("MBFW")
        private int MBFW; // 目标方位，系数:0.0001 (word) - 保持Integer改为int

        @JsonProperty("MBFY")
        private int MBFY; // 目标俯仰，系数:0.01 (short) - 保持Integer改为int

        public short getRFLX() {
            return RFLX;
        }

        public void setRFLX(short RFLX) {
            this.RFLX = RFLX;
        }

        public int getRFZXZ() {
            return RFZXZ;
        }

        public void setRFZXZ(int RFZXZ) {
            this.RFZXZ = RFZXZ;
        }

        public int getRFSXZ() {
            return RFSXZ;
        }

        public void setRFSXZ(int RFSXZ) {
            this.RFSXZ = RFSXZ;
        }

        public int getRFXXZ() {
            return RFXXZ;
        }

        public void setRFXXZ(int RFXXZ) {
            this.RFXXZ = RFXXZ;
        }

        public int getPRILX() {
            return PRILX;
        }

        public void setPRILX(int PRILX) {
            this.PRILX = PRILX;
        }

        public int getPRIZXZ() {
            return PRIZXZ;
        }

        public void setPRIZXZ(int PRIZXZ) {
            this.PRIZXZ = PRIZXZ;
        }

        public int getPRISXZ() {
            return PRISXZ;
        }

        public void setPRISXZ(int PRISXZ) {
            this.PRISXZ = PRISXZ;
        }

        public int getPRIXXZ() {
            return PRIXXZ;
        }

        public void setPRIXXZ(int PRIXXZ) {
            this.PRIXXZ = PRIXXZ;
        }

        public byte getPWLX() {
            return PWLX;
        }

        public void setPWLX(byte PWLX) {
            this.PWLX = PWLX;
        }

        public int getPWZXZ() {
            return PWZXZ;
        }

        public void setPWZXZ(int PWZXZ) {
            this.PWZXZ = PWZXZ;
        }

        public int getPWSXZ() {
            return PWSXZ;
        }

        public void setPWSXZ(int PWSXZ) {
            this.PWSXZ = PWSXZ;
        }

        public int getPWXXZ() {
            return PWXXZ;
        }

        public void setPWXXZ(int PWXXZ) {
            this.PWXXZ = PWXXZ;
        }

        public int getPAFD() {
            return PAFD;
        }

        public void setPAFD(int PAFD) {
            this.PAFD = PAFD;
        }

        public int getPASXZ() {
            return PASXZ;
        }

        public void setPASXZ(int PASXZ) {
            this.PASXZ = PASXZ;
        }

        public int getPAXXZ() {
            return PAXXZ;
        }

        public void setPAXXZ(int PAXXZ) {
            this.PAXXZ = PAXXZ;
        }

        public int getSMZQSXZ() {
            return SMZQSXZ;
        }

        public void setSMZQSXZ(int SMZQSXZ) {
            this.SMZQSXZ = SMZQSXZ;
        }

        public int getSMZQXXZ() {
            return SMZQXXZ;
        }

        public void setSMZQXXZ(int SMZQXXZ) {
            this.SMZQXXZ = SMZQXXZ;
        }

        public short getSMLX() {
            return SMLX;
        }

        public void setSMLX(short SMLX) {
            this.SMLX = SMLX;
        }

        public short getJHFS() {
            return JHFS;
        }

        public void setJHFS(short JHFS) {
            this.JHFS = JHFS;
        }

        public short getTZLX() {
            return TZLX;
        }

        public void setTZLX(short TZLX) {
            this.TZLX = TZLX;
        }

        public short getTZKD() {
            return TZKD;
        }

        public void setTZKD(short TZKD) {
            this.TZKD = TZKD;
        }

        public short getGZMS() {
            return GZMS;
        }

        public void setGZMS(short GZMS) {
            this.GZMS = GZMS;
        }

        public String getFSYXH() {
            return FSYXH;
        }

        public void setFSYXH(String FSYXH) {
            this.FSYXH = FSYXH;
        }

        public int getJD() {
            return JD;
        }

        public void setJD(int JD) {
            this.JD = JD;
        }

        public int getWD() {
            return WD;
        }

        public void setWD(int WD) {
            this.WD = WD;
        }

        public int getGD() {
            return GD;
        }

        public void setGD(int GD) {
            this.GD = GD;
        }

        public int getMBFW() {
            return MBFW;
        }

        public void setMBFW(int MBFW) {
            this.MBFW = MBFW;
        }

        public int getMBFY() {
            return MBFY;
        }

        public void setMBFY(int MBFY) {
            this.MBFY = MBFY;
        }
    }
}