package com.zhc.controller.file;

import com.zhc.model.entity.UserExcelData;
import com.zhc.service.FileProcessService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件处理Controller
 * 演示Excel、CSV、PDF、文件压缩解压等文件处理功能
 *
 * @author zhouhengchao
 * @since 2025-01-09
 * @version 1.0
 */
@Slf4j
@RestController
@RequestMapping("/v1/zhc/java/file")
@Api(tags = "文件处理示例")
public class FileProcessController {

    @Autowired
    private FileProcessService fileProcessService;

    /**
     * 使用EasyExcel导出Excel
     */
    @GetMapping("/excel/export/easyexcel")
    @ApiOperation("使用EasyExcel导出Excel")
    public Map<String, Object> exportExcelByEasyExcel(
            @ApiParam("数据条数") @RequestParam(defaultValue = "10000") int count) {
        Map<String, Object> result = new HashMap<>();
        try {
            String fileName = "/tmp/easyexcel_export.xlsx";
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);

            long startTime = System.currentTimeMillis();
            fileProcessService.exportExcelByEasyExcel(fileName, dataList);
            long endTime = System.currentTimeMillis();

            result.put("success", true);
            result.put("message", "EasyExcel导出成功");
            result.put("fileName", fileName);
            result.put("count", count);
            result.put("timeCost", endTime - startTime + "ms");
        } catch (Exception e) {
            log.error("EasyExcel导出失败", e);
            result.put("success", false);
            result.put("message", "导出失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 使用Apache POI导出Excel
     */
    @GetMapping("/excel/export/poi")
    @ApiOperation("使用Apache POI导出Excel")
    public Map<String, Object> exportExcelByPOI(
            @ApiParam("数据条数") @RequestParam(defaultValue = "10000") int count) {
        Map<String, Object> result = new HashMap<>();
        try {
            String fileName = "/tmp/poi_export.xlsx";
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);

            long startTime = System.currentTimeMillis();
            fileProcessService.exportExcelByPOI(fileName, dataList);
            long endTime = System.currentTimeMillis();

            result.put("success", true);
            result.put("message", "Apache POI导出成功");
            result.put("fileName", fileName);
            result.put("count", count);
            result.put("timeCost", endTime - startTime + "ms");
        } catch (Exception e) {
            log.error("Apache POI导出失败", e);
            result.put("success", false);
            result.put("message", "导出失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * Excel导入导出性能对比
     */
    @GetMapping("/excel/compare")
    @ApiOperation("EasyExcel vs POI 性能对比")
    public Map<String, Object> compareExcelPerformance(
            @ApiParam("数据条数") @RequestParam(defaultValue = "10000") int count) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);

            // EasyExcel性能测试
            String easyExcelFile = "/tmp/easyexcel_test.xlsx";
            long easyExcelStartTime = System.currentTimeMillis();
            fileProcessService.exportExcelByEasyExcel(easyExcelFile, dataList);
            long easyExcelExportTime = System.currentTimeMillis() - easyExcelStartTime;

            long easyExcelReadStartTime = System.currentTimeMillis();
            fileProcessService.importExcelByEasyExcel(easyExcelFile);
            long easyExcelReadTime = System.currentTimeMillis() - easyExcelReadStartTime;

            // Apache POI性能测试
            String poiFile = "/tmp/poi_test.xlsx";
            long poiStartTime = System.currentTimeMillis();
            fileProcessService.exportExcelByPOI(poiFile, dataList);
            long poiExportTime = System.currentTimeMillis() - poiStartTime;

            long poiReadStartTime = System.currentTimeMillis();
            fileProcessService.importExcelByPOI(poiFile);
            long poiReadTime = System.currentTimeMillis() - poiReadStartTime;

            // 对比结果
            Map<String, Object> easyExcelResult = new HashMap<>();
            easyExcelResult.put("exportTime", easyExcelExportTime + "ms");
            easyExcelResult.put("readTime", easyExcelReadTime + "ms");
            easyExcelResult.put("totalTime", (easyExcelExportTime + easyExcelReadTime) + "ms");

            Map<String, Object> poiResult = new HashMap<>();
            poiResult.put("exportTime", poiExportTime + "ms");
            poiResult.put("readTime", poiReadTime + "ms");
            poiResult.put("totalTime", (poiExportTime + poiReadTime) + "ms");

            result.put("success", true);
            result.put("dataCount", count);
            result.put("easyExcel", easyExcelResult);
            result.put("apachePOI", poiResult);
            result.put("conclusion", easyExcelExportTime < poiExportTime ?
                    "EasyExcel性能更优" : "Apache POI性能更优");
        } catch (Exception e) {
            log.error("性能对比失败", e);
            result.put("success", false);
            result.put("message", "对比失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 导出CSV文件
     */
    @GetMapping("/csv/export")
    @ApiOperation("导出CSV文件")
    public Map<String, Object> exportCSV(
            @ApiParam("数据条数") @RequestParam(defaultValue = "1000") int count) {
        Map<String, Object> result = new HashMap<>();
        try {
            String fileName = "/tmp/data_export.csv";
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);

            fileProcessService.exportCSV(fileName, dataList);

            result.put("success", true);
            result.put("message", "CSV导出成功");
            result.put("fileName", fileName);
            result.put("count", count);
        } catch (Exception e) {
            log.error("CSV导出失败", e);
            result.put("success", false);
            result.put("message", "导出失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 读取CSV文件
     */
    @GetMapping("/csv/import")
    @ApiOperation("读取CSV文件")
    public Map<String, Object> importCSV() {
        Map<String, Object> result = new HashMap<>();
        try {
            String fileName = "/tmp/data_export.csv";
            List<UserExcelData> dataList = fileProcessService.importCSV(fileName);

            result.put("success", true);
            result.put("message", "CSV读取成功");
            result.put("count", dataList.size());
            result.put("sampleData", dataList.size() > 0 ? dataList.get(0) : null);
        } catch (Exception e) {
            log.error("CSV读取失败", e);
            result.put("success", false);
            result.put("message", "读取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 生成PDF文件
     */
    @GetMapping("/pdf/generate")
    @ApiOperation("生成PDF文件")
    public Map<String, Object> generatePDF(
            @ApiParam("数据条数") @RequestParam(defaultValue = "100") int count) {
        Map<String, Object> result = new HashMap<>();
        try {
            String fileName = "/tmp/user_report.pdf";
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);

            fileProcessService.generatePDF(fileName, dataList);

            result.put("success", true);
            result.put("message", "PDF生成成功");
            result.put("fileName", fileName);
            result.put("count", count);
        } catch (Exception e) {
            log.error("PDF生成失败", e);
            result.put("success", false);
            result.put("message", "生成失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 压缩文件
     */
    @GetMapping("/compress")
    @ApiOperation("压缩文件")
    public Map<String, Object> compressFiles() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 准备要压缩的文件
            List<File> sourceFiles = new ArrayList<>();
            sourceFiles.add(new File("/tmp/easyexcel_export.xlsx"));
            sourceFiles.add(new File("/tmp/poi_export.xlsx"));
            sourceFiles.add(new File("/tmp/data_export.csv"));
            sourceFiles.add(new File("/tmp/user_report.pdf"));

            String zipFilePath = "/tmp/files_compressed.zip";
            fileProcessService.compressFiles(sourceFiles, zipFilePath);

            result.put("success", true);
            result.put("message", "文件压缩成功");
            result.put("zipFile", zipFilePath);
            result.put("fileCount", sourceFiles.size());
        } catch (Exception e) {
            log.error("文件压缩失败", e);
            result.put("success", false);
            result.put("message", "压缩失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 解压文件
     */
    @GetMapping("/decompress")
    @ApiOperation("解压文件")
    public Map<String, Object> decompressFile() {
        Map<String, Object> result = new HashMap<>();
        try {
            String zipFilePath = "/tmp/files_compressed.zip";
            String destDir = "/tmp/decompressed/";

            fileProcessService.decompressFile(zipFilePath, destDir);

            result.put("success", true);
            result.put("message", "文件解压成功");
            result.put("destDir", destDir);
        } catch (Exception e) {
            log.error("文件解压失败", e);
            result.put("success", false);
            result.put("message", "解压失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 完整流程演示：生成多种格式文件并压缩
     */
    @GetMapping("/demo/all")
    @ApiOperation("完整演示：生成Excel、CSV、PDF并压缩")
    public Map<String, Object> demoAll(
            @ApiParam("数据条数") @RequestParam(defaultValue = "1000") int count) {
        Map<String, Object> result = new HashMap<>();
        List<String> steps = new ArrayList<>();

        try {
            List<UserExcelData> dataList = fileProcessService.generateTestData(count);
            steps.add("1. 生成测试数据: " + count + "条");

            // 生成Excel
            String excelFile = "/tmp/demo_excel.xlsx";
            fileProcessService.exportExcelByEasyExcel(excelFile, dataList);
            steps.add("2. 生成Excel文件: " + excelFile);

            // 生成CSV
            String csvFile = "/tmp/demo_data.csv";
            fileProcessService.exportCSV(csvFile, dataList);
            steps.add("3. 生成CSV文件: " + csvFile);

            // 生成PDF
            String pdfFile = "/tmp/demo_report.pdf";
            fileProcessService.generatePDF(pdfFile, dataList.subList(0, Math.min(100, count)));
            steps.add("4. 生成PDF文件: " + pdfFile);

            // 压缩所有文件
            List<File> files = new ArrayList<>();
            files.add(new File(excelFile));
            files.add(new File(csvFile));
            files.add(new File(pdfFile));

            String zipFile = "/tmp/demo_all_files.zip";
            fileProcessService.compressFiles(files, zipFile);
            steps.add("5. 压缩所有文件: " + zipFile);

            result.put("success", true);
            result.put("message", "完整流程演示成功");
            result.put("steps", steps);
            result.put("zipFile", zipFile);
        } catch (Exception e) {
            log.error("完整流程演示失败", e);
            result.put("success", false);
            result.put("message", "演示失败: " + e.getMessage());
            result.put("steps", steps);
        }

        return result;
    }
}
