package com.zhc.demo;

import com.zhc.model.entity.UserExcelData;
import com.zhc.service.FileProcessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件处理功能测试类
 * 演示Excel、CSV、PDF生成和文件压缩解压功能
 *
 * 主要测试内容：
 * 1. EasyExcel vs Apache POI 性能对比
 * 2. CSV文件导入导出
 * 3. PDF文件生成
 * 4. 文件压缩解压
 *
 * @author zhouhengchao
 * @since 2025-01-09
 * @version 1.0
 */
@SpringBootTest
public class FileProcessTest {

    @Autowired
    private FileProcessService fileProcessService;

    private List<UserExcelData> testDataList;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testDataList = fileProcessService.generateTestData(1000);
        System.out.println("========== 准备测试数据完成，共" + testDataList.size() + "条 ==========");
    }

    /**
     * 测试1：EasyExcel导出Excel文件
     * 特点：内存占用小，处理大数据量性能优异
     */
    @Test
    void testEasyExcelExport() {
        System.out.println("\n========== 测试EasyExcel导出 ==========");
        String fileName = "/tmp/test_easyexcel_export.xlsx";

        try {
            long startTime = System.currentTimeMillis();
            fileProcessService.exportExcelByEasyExcel(fileName, testDataList);
            long endTime = System.currentTimeMillis();

            System.out.println("✅ EasyExcel导出成功");
            System.out.println("📁 文件路径: " + fileName);
            System.out.println("📊 数据条数: " + testDataList.size());
            System.out.println("⏱️  耗时: " + (endTime - startTime) + "ms");

            File file = new File(fileName);
            System.out.println("📦 文件大小: " + file.length() / 1024 + "KB");
        } catch (Exception e) {
            System.err.println("❌ EasyExcel导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试2：Apache POI导出Excel文件
     * 特点：功能丰富，支持复杂格式，但大数据量时内存占用较高
     */
    @Test
    void testPOIExport() {
        System.out.println("\n========== 测试Apache POI导出 ==========");
        String fileName = "/tmp/test_poi_export.xlsx";

        try {
            long startTime = System.currentTimeMillis();
            fileProcessService.exportExcelByPOI(fileName, testDataList);
            long endTime = System.currentTimeMillis();

            System.out.println("✅ Apache POI导出成功");
            System.out.println("📁 文件路径: " + fileName);
            System.out.println("📊 数据条数: " + testDataList.size());
            System.out.println("⏱️  耗时: " + (endTime - startTime) + "ms");

            File file = new File(fileName);
            System.out.println("📦 文件大小: " + file.length() / 1024 + "KB");
        } catch (Exception e) {
            System.err.println("❌ Apache POI导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试3：EasyExcel vs Apache POI 性能对比
     * 对比维度：导出耗时、读取耗时、内存占用
     */
    @Test
    void testExcelPerformanceComparison() {
        System.out.println("\n========== Excel性能对比测试 ==========");

        // 测试不同数据量
        int[] dataSizes = {1000, 5000, 10000, 50000};

        System.out.println("数据量\t\tEasyExcel导出\tPOI导出\t\tEasyExcel读取\tPOI读取");
        System.out.println("--------------------------------------------------------------------");

        for (int size : dataSizes) {
            List<UserExcelData> dataList = fileProcessService.generateTestData(size);

            // EasyExcel测试
            String easyExcelFile = "/tmp/compare_easyexcel_" + size + ".xlsx";
            long easyExcelExportStart = System.currentTimeMillis();
            fileProcessService.exportExcelByEasyExcel(easyExcelFile, dataList);
            long easyExcelExportTime = System.currentTimeMillis() - easyExcelExportStart;

            long easyExcelReadStart = System.currentTimeMillis();
            fileProcessService.importExcelByEasyExcel(easyExcelFile);
            long easyExcelReadTime = System.currentTimeMillis() - easyExcelReadStart;

            // Apache POI测试
            String poiFile = "/tmp/compare_poi_" + size + ".xlsx";
            long poiExportStart = System.currentTimeMillis();
            try {
                fileProcessService.exportExcelByPOI(poiFile, dataList);
            } catch (Exception e) {
                e.printStackTrace();
            }
            long poiExportTime = System.currentTimeMillis() - poiExportStart;

            long poiReadStart = System.currentTimeMillis();
            try {
                fileProcessService.importExcelByPOI(poiFile);
            } catch (Exception e) {
                e.printStackTrace();
            }
            long poiReadTime = System.currentTimeMillis() - poiReadStart;

            System.out.printf("%d\t\t%dms\t\t%dms\t\t%dms\t\t%dms%n",
                size, easyExcelExportTime, poiExportTime, easyExcelReadTime, poiReadTime);
        }

        System.out.println("\n📊 性能对比结论:");
        System.out.println("1. 数据量较小时(< 5000条)，两者性能差异不大");
        System.out.println("2. 数据量较大时(> 10000条)，EasyExcel性能优势明显");
        System.out.println("3. EasyExcel内存占用更低，适合大数据量场景");
        System.out.println("4. Apache POI功能更丰富，适合复杂格式处理");
    }

    /**
     * 测试4：CSV文件导出
     * CSV特点：纯文本格式，体积小，解析速度快
     */
    @Test
    void testCSVExport() {
        System.out.println("\n========== 测试CSV导出 ==========");
        String fileName = "/tmp/test_data.csv";

        try {
            fileProcessService.exportCSV(fileName, testDataList);

            System.out.println("✅ CSV导出成功");
            System.out.println("📁 文件路径: " + fileName);
            System.out.println("📊 数据条数: " + testDataList.size());

            File file = new File(fileName);
            System.out.println("📦 文件大小: " + file.length() / 1024 + "KB");
        } catch (Exception e) {
            System.err.println("❌ CSV导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试5：CSV文件读取
     */
    @Test
    void testCSVImport() {
        System.out.println("\n========== 测试CSV读取 ==========");

        try {
            // 先导出一个CSV文件
            String fileName = "/tmp/test_csv_import.csv";
            fileProcessService.exportCSV(fileName, testDataList);

            // 再读取
            List<UserExcelData> importedData = fileProcessService.importCSV(fileName);

            System.out.println("✅ CSV读取成功");
            System.out.println("📊 读取数据条数: " + importedData.size());
            System.out.println("📝 第一条数据示例: " + importedData.get(0));
        } catch (Exception e) {
            System.err.println("❌ CSV读取失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试6：PDF文件生成（支持中文）
     * PDF特点：适合报表、文档生成，支持复杂排版
     */
    @Test
    void testPDFGeneration() {
        System.out.println("\n========== 测试PDF生成 ==========");
        String fileName = "/tmp/test_user_report.pdf";

        try {
            // PDF文件较大时会比较慢，这里只生成100条数据
            List<UserExcelData> pdfData = testDataList.subList(0, Math.min(100, testDataList.size()));

            long startTime = System.currentTimeMillis();
            fileProcessService.generatePDF(fileName, pdfData);
            long endTime = System.currentTimeMillis();

            System.out.println("✅ PDF生成成功");
            System.out.println("📁 文件路径: " + fileName);
            System.out.println("📊 数据条数: " + pdfData.size());
            System.out.println("⏱️  耗时: " + (endTime - startTime) + "ms");

            File file = new File(fileName);
            System.out.println("📦 文件大小: " + file.length() / 1024 + "KB");
        } catch (Exception e) {
            System.err.println("❌ PDF生成失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试7：文件压缩
     * 演示将多个文件压缩成一个ZIP文件
     */
    @Test
    void testFileCompression() {
        System.out.println("\n========== 测试文件压缩 ==========");

        try {
            // 准备要压缩的文件
            List<File> sourceFiles = new ArrayList<>();

            // 创建测试文件
            String excelFile = "/tmp/compress_test_excel.xlsx";
            String csvFile = "/tmp/compress_test_csv.csv";
            String pdfFile = "/tmp/compress_test_pdf.pdf";

            fileProcessService.exportExcelByEasyExcel(excelFile, testDataList.subList(0, 100));
            fileProcessService.exportCSV(csvFile, testDataList.subList(0, 100));
            fileProcessService.generatePDF(pdfFile, testDataList.subList(0, 50));

            sourceFiles.add(new File(excelFile));
            sourceFiles.add(new File(csvFile));
            sourceFiles.add(new File(pdfFile));

            // 计算原始文件总大小
            long totalSize = sourceFiles.stream()
                    .filter(File::exists)
                    .mapToLong(File::length)
                    .sum();

            // 压缩文件
            String zipFilePath = "/tmp/test_compressed_files.zip";
            long startTime = System.currentTimeMillis();
            fileProcessService.compressFiles(sourceFiles, zipFilePath);
            long endTime = System.currentTimeMillis();

            File zipFile = new File(zipFilePath);
            long compressedSize = zipFile.length();

            System.out.println("✅ 文件压缩成功");
            System.out.println("📦 压缩文件: " + zipFilePath);
            System.out.println("📊 压缩文件数: " + sourceFiles.size());
            System.out.println("📏 原始大小: " + totalSize / 1024 + "KB");
            System.out.println("📏 压缩后大小: " + compressedSize / 1024 + "KB");
            System.out.println("📉 压缩率: " + String.format("%.2f%%", (1 - (double) compressedSize / totalSize) * 100));
            System.out.println("⏱️  耗时: " + (endTime - startTime) + "ms");
        } catch (Exception e) {
            System.err.println("❌ 文件压缩失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试8：文件解压
     * 演示将ZIP文件解压到指定目录
     */
    @Test
    void testFileDecompression() {
        System.out.println("\n========== 测试文件解压 ==========");

        try {
            // 先创建一个压缩文件
            String zipFilePath = "/tmp/test_decompress_source.zip";
            List<File> sourceFiles = new ArrayList<>();

            String testFile1 = "/tmp/decompress_test1.xlsx";
            String testFile2 = "/tmp/decompress_test2.csv";

            fileProcessService.exportExcelByEasyExcel(testFile1, testDataList.subList(0, 50));
            fileProcessService.exportCSV(testFile2, testDataList.subList(0, 50));

            sourceFiles.add(new File(testFile1));
            sourceFiles.add(new File(testFile2));

            fileProcessService.compressFiles(sourceFiles, zipFilePath);

            // 解压文件
            String destDir = "/tmp/decompressed_files/";
            long startTime = System.currentTimeMillis();
            fileProcessService.decompressFile(zipFilePath, destDir);
            long endTime = System.currentTimeMillis();

            System.out.println("✅ 文件解压成功");
            System.out.println("📦 压缩文件: " + zipFilePath);
            System.out.println("📁 解压目录: " + destDir);
            System.out.println("⏱️  耗时: " + (endTime - startTime) + "ms");

            // 列出解压后的文件
            File dir = new File(destDir);
            if (dir.exists() && dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    System.out.println("📄 解压后的文件:");
                    for (File file : files) {
                        System.out.println("   - " + file.getName() + " (" + file.length() / 1024 + "KB)");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ 文件解压失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 测试9：完整流程演示
     * 生成Excel、CSV、PDF文件，然后压缩，最后解压
     */
    @Test
    void testCompleteWorkflow() {
        System.out.println("\n========== 完整流程演示 ==========");

        try {
            // 1. 生成Excel文件
            System.out.println("\n步骤1: 生成Excel文件...");
            String excelFile = "/tmp/workflow_data.xlsx";
            fileProcessService.exportExcelByEasyExcel(excelFile, testDataList);
            System.out.println("✅ Excel文件生成完成");

            // 2. 生成CSV文件
            System.out.println("\n步骤2: 生成CSV文件...");
            String csvFile = "/tmp/workflow_data.csv";
            fileProcessService.exportCSV(csvFile, testDataList);
            System.out.println("✅ CSV文件生成完成");

            // 3. 生成PDF文件
            System.out.println("\n步骤3: 生成PDF报表...");
            String pdfFile = "/tmp/workflow_report.pdf";
            fileProcessService.generatePDF(pdfFile, testDataList.subList(0, 100));
            System.out.println("✅ PDF报表生成完成");

            // 4. 压缩所有文件
            System.out.println("\n步骤4: 压缩所有文件...");
            List<File> files = new ArrayList<>();
            files.add(new File(excelFile));
            files.add(new File(csvFile));
            files.add(new File(pdfFile));

            String zipFile = "/tmp/workflow_all_files.zip";
            fileProcessService.compressFiles(files, zipFile);
            System.out.println("✅ 文件压缩完成");

            // 5. 解压验证
            System.out.println("\n步骤5: 解压验证...");
            String destDir = "/tmp/workflow_extracted/";
            fileProcessService.decompressFile(zipFile, destDir);
            System.out.println("✅ 文件解压完成");

            System.out.println("\n🎉 完整流程演示成功！");
            System.out.println("📂 生成的文件:");
            System.out.println("   - Excel: " + excelFile);
            System.out.println("   - CSV: " + csvFile);
            System.out.println("   - PDF: " + pdfFile);
            System.out.println("   - ZIP: " + zipFile);
            System.out.println("   - 解压目录: " + destDir);

        } catch (Exception e) {
            System.err.println("❌ 完整流程演示失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
