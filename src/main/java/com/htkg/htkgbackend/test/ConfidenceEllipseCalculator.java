package com.htkg.htkgbackend.test;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.math3.distribution.ChiSquaredDistribution;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;
import org.apache.commons.math3.stat.correlation.Covariance;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class EllipseParameters {
    private final double majorAxis;    // 长半轴
    private final double minorAxis;    // 短半轴
    private final double angleDegrees; // 方向角度（度数）
    private final boolean isValid;     // 数据有效性标志

    public EllipseParameters(double majorAxis, double minorAxis,
                             double angleDegrees, boolean isValid) {
        this.majorAxis = majorAxis;
        this.minorAxis = minorAxis;
        this.angleDegrees = angleDegrees;
        this.isValid = isValid;
    }

    // Getters
    public double getMajorAxis() { return majorAxis; }
    public double getMinorAxis() { return minorAxis; }
    public double getAngleDegrees() { return angleDegrees; }
    public boolean isValid() { return isValid; }
}

public class ConfidenceEllipseCalculator {

    /**
     * 计算置信椭圆参数
     * @param points 数据点集合 (至少需要3个点)
     * @param confidenceLevel 置信水平 (0.95或0.99)
     * @return 椭圆参数对象
     */
    public static EllipseParameters calculateEllipse(List<double[]> points, double confidenceLevel) {
        // 参数校验
        if (points.size() < 3) {
            return new EllipseParameters(0, 0, 0, false);
        }

        // 转换为二维数组
        double[][] data = points.toArray(new double[0][0]);

        // 计算协方差矩阵
        Covariance covariance = new Covariance(data);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        // 特征值分解
        EigenDecomposition eigen = new EigenDecomposition(covMatrix);
        double[] eigenvalues = {
                Math.abs(eigen.getRealEigenvalue(0)), // 确保正定
                Math.abs(eigen.getRealEigenvalue(1))
        };

        // 获取特征向量矩阵
        RealMatrix eigenvectors = eigen.getV();

        // 计算卡方临界值（二维自由度为2）
        ChiSquaredDistribution chiSq = new ChiSquaredDistribution(2);
        double chiSqValue = chiSq.inverseCumulativeProbability(confidenceLevel);
        double sqrtChiSq = Math.sqrt(chiSqValue);

        // 确定主次轴索引
        int majorIndex = eigenvalues[0] > eigenvalues[1] ? 0 : 1;
        int minorIndex = 1 - majorIndex;

        // 计算轴长
        double majorAxis = sqrtChiSq * Math.sqrt(eigenvalues[majorIndex]);
        double minorAxis = sqrtChiSq * Math.sqrt(eigenvalues[minorIndex]);

        // 计算方向角度（弧度转度数）
        RealVector majorVector = eigenvectors.getColumnVector(majorIndex);
        double angleRadians = Math.atan2(majorVector.getEntry(1), majorVector.getEntry(0));
        double angleDegrees = Math.toDegrees(angleRadians);

        return new EllipseParameters(majorAxis, minorAxis, angleDegrees, true);
    }
}

class Main {
    public static void main(String[] args) {
        // 定义文件路径
//        String desktopPath = System.getProperty("user.home") + "/Desktop/htkgFiles/";
//        String errorFilePath = desktopPath + "error_data.csv";
//
//        try {
//            // 读取 CSV 文件中的数据
//            List<double[]> points = readErrorData(errorFilePath);
//
//            // 计算 99% 置信椭圆参数
//            EllipseParameters ellipse99 = ConfidenceEllipseCalculator.calculateEllipse(points, 0.99);
//            System.out.println("99%置信椭圆参数:");
//            printEllipseParams(ellipse99);
//        } catch (IOException e) {
//            System.err.println("Error reading CSV file: " + e.getMessage());
//        }
    }

    /**
     * 从 CSV 文件读取 errorx 和 errory 数据
     * @param filePath CSV 文件路径
     * @return 包含 [errorx, errory] 的数据点列表
     * @throws IOException 如果文件读取失败
     */
    private static List<double[]> readErrorData(String filePath) throws IOException {
        List<double[]> points = new ArrayList<>();
        try (FileReader reader = new FileReader(filePath);
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            for (CSVRecord record : parser) {
                double errorX = Double.parseDouble(record.get("errorx"));
                double errorY = Double.parseDouble(record.get("errory"));
                points.add(new double[]{errorX, errorY});
            }
        }
        return points;
    }

    /**
     * 打印椭圆参数
     * @param params 椭圆参数对象
     */
    private static void printEllipseParams(EllipseParameters params) {
        System.out.printf(
                "长半轴: %.2f\n" +
                        "短半轴: %.2f\n" +
                        "方向角度: %.1f°\n" +
                        "有效性: %s\n",
                params.getMajorAxis(),
                params.getMinorAxis(),
                params.getAngleDegrees(),
                params.isValid() ? "有效" : "无效"
        );
    }
}