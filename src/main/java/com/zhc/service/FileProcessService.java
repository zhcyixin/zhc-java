package com.zhc.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.zhc.model.entity.UserExcelData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 文件处理服务类
 * 包含Excel、CSV、PDF、压缩解压等文件处理功能
 *
 * @author zhouhengchao
 * @since 2025-01-09
 * @version 1.0
 */
@Slf4j
@Service
public class FileProcessService {

    /**
     * 使用EasyExcel导出Excel文件
     *
     * @param filePath 文件路径
     * @param dataList 数据列表
     */
    public void exportExcelByEasyExcel(String filePath, List<UserExcelData> dataList) {
        long startTime = System.currentTimeMillis();
        EasyExcel.write(filePath, UserExcelData.class).sheet("用户数据").doWrite(dataList);
        long endTime = System.currentTimeMillis();
        log.info("EasyExcel导出完成，耗时: {} ms", endTime - startTime);
    }

    /**
     * 使用EasyExcel读取Excel文件
     *
     * @param filePath 文件路径
     * @return 数据列表
     */
    public List<UserExcelData> importExcelByEasyExcel(String filePath) {
        long startTime = System.currentTimeMillis();
        List<UserExcelData> dataList = EasyExcel.read(filePath, UserExcelData.class, null)
                .sheet()
                .doReadSync();
        long endTime = System.currentTimeMillis();
        log.info("EasyExcel读取完成，共{}条数据，耗时: {} ms", dataList.size(), endTime - startTime);
        return dataList;
    }

    /**
     * 使用Apache POI导出Excel文件
     *
     * @param filePath 文件路径
     * @param dataList 数据列表
     * @throws IOException IO异常
     */
    public void exportExcelByPOI(String filePath, List<UserExcelData> dataList) throws IOException {
        long startTime = System.currentTimeMillis();

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fileOut = new FileOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("用户数据");

            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"用户ID", "用户名", "邮箱", "年龄", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // 填充数据
            for (int i = 0; i < dataList.size(); i++) {
                Row row = sheet.createRow(i + 1);
                UserExcelData data = dataList.get(i);
                row.createCell(0).setCellValue(data.getUserId());
                row.createCell(1).setCellValue(data.getUsername());
                row.createCell(2).setCellValue(data.getEmail());
                row.createCell(3).setCellValue(data.getAge());
                row.createCell(4).setCellValue(data.getCreateTime());
            }

            workbook.write(fileOut);
        }

        long endTime = System.currentTimeMillis();
        log.info("Apache POI导出完成，耗时: {} ms", endTime - startTime);
    }

    /**
     * 使用Apache POI读取Excel文件
     *
     * @param filePath 文件路径
     * @return 数据列表
     * @throws IOException IO异常
     */
    public List<UserExcelData> importExcelByPOI(String filePath) throws IOException {
        long startTime = System.currentTimeMillis();
        List<UserExcelData> dataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            // 跳过表头，从第二行开始读取
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    UserExcelData data = new UserExcelData();
                    data.setUserId((long) row.getCell(0).getNumericCellValue());
                    data.setUsername(row.getCell(1).getStringCellValue());
                    data.setEmail(row.getCell(2).getStringCellValue());
                    data.setAge((int) row.getCell(3).getNumericCellValue());
                    data.setCreateTime(row.getCell(4).getDateCellValue());
                    dataList.add(data);
                }
            }
        }

        long endTime = System.currentTimeMillis();
        log.info("Apache POI读取完成，共{}条数据，耗时: {} ms", dataList.size(), endTime - startTime);
        return dataList;
    }

    /**
     * 导出CSV文件
     *
     * @param filePath 文件路径
     * @param dataList 数据列表
     * @throws IOException IO异常
     */
    public void exportCSV(String filePath, List<UserExcelData> dataList) throws IOException {
        try (Writer writer = new FileWriter(filePath, StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .withHeader("用户ID", "用户名", "邮箱", "年龄", "创建时间"))) {

            for (UserExcelData data : dataList) {
                csvPrinter.printRecord(
                        data.getUserId(),
                        data.getUsername(),
                        data.getEmail(),
                        data.getAge(),
                        data.getCreateTime()
                );
            }
            csvPrinter.flush();
        }
        log.info("CSV导出完成，共{}条数据", dataList.size());
    }

    /**
     * 读取CSV文件
     *
     * @param filePath 文件路径
     * @return 数据列表
     * @throws IOException IO异常
     */
    public List<UserExcelData> importCSV(String filePath) throws IOException {
        List<UserExcelData> dataList = new ArrayList<>();

        try (Reader reader = new FileReader(filePath, StandardCharsets.UTF_8);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .withFirstRecordAsHeader()
                     .withIgnoreHeaderCase()
                     .withTrim())) {

            for (CSVRecord record : csvParser) {
                UserExcelData data = new UserExcelData();
                data.setUserId(Long.parseLong(record.get(0)));
                data.setUsername(record.get(1));
                data.setEmail(record.get(2));
                data.setAge(Integer.parseInt(record.get(3)));
                // CSV中的日期需要特殊处理，这里简化处理
                data.setCreateTime(new Date());
                dataList.add(data);
            }
        }

        log.info("CSV读取完成，共{}条数据", dataList.size());
        return dataList;
    }

    /**
     * 生成PDF文件（支持中文）
     *
     * @param filePath 文件路径
     * @param dataList 数据列表
     * @throws Exception 异常
     */
    public void generatePDF(String filePath, List<UserExcelData> dataList) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // 设置中文字体
        BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
        Font titleFont = new Font(bfChinese, 18, Font.BOLD);
        Font contentFont = new Font(bfChinese, 12, Font.NORMAL);

        // 添加标题
        Paragraph title = new Paragraph("用户数据报表", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // 创建表格（5列）
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        // 表头
        String[] headers = {"用户ID", "用户名", "邮箱", "年龄", "创建时间"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, contentFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(cell);
        }

        // 填充数据
        for (UserExcelData data : dataList) {
            table.addCell(new Phrase(String.valueOf(data.getUserId()), contentFont));
            table.addCell(new Phrase(data.getUsername(), contentFont));
            table.addCell(new Phrase(data.getEmail(), contentFont));
            table.addCell(new Phrase(String.valueOf(data.getAge()), contentFont));
            table.addCell(new Phrase(data.getCreateTime().toString(), contentFont));
        }

        document.add(table);
        document.close();

        log.info("PDF生成完成，共{}条数据", dataList.size());
    }

    /**
     * 压缩文件
     *
     * @param sourceFiles 源文件列表
     * @param zipFilePath 压缩文件路径
     * @throws IOException IO异常
     */
    public void compressFiles(List<File> sourceFiles, String zipFilePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipArchiveOutputStream zipOut = new ZipArchiveOutputStream(fos)) {

            for (File file : sourceFiles) {
                if (file.exists() && file.isFile()) {
                    try (FileInputStream fis = new FileInputStream(file)) {
                        ZipArchiveEntry zipEntry = new ZipArchiveEntry(file.getName());
                        zipOut.putArchiveEntry(zipEntry);

                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = fis.read(buffer)) >= 0) {
                            zipOut.write(buffer, 0, length);
                        }

                        zipOut.closeArchiveEntry();
                    }
                }
            }
        }
        log.info("文件压缩完成，压缩了{}个文件", sourceFiles.size());
    }

    /**
     * 解压文件
     *
     * @param zipFilePath 压缩文件路径
     * @param destDir 目标目录
     * @throws IOException IO异常
     */
    public void decompressFile(String zipFilePath, String destDir) throws IOException {
        File destDirectory = new File(destDir);
        if (!destDirectory.exists()) {
            destDirectory.mkdirs();
        }

        try (FileInputStream fis = new FileInputStream(zipFilePath);
             ZipArchiveInputStream zis = new ZipArchiveInputStream(fis)) {

            ZipArchiveEntry entry;
            int fileCount = 0;

            while ((entry = zis.getNextZipEntry()) != null) {
                File file = new File(destDir, entry.getName());

                if (entry.isDirectory()) {
                    file.mkdirs();
                } else {
                    File parent = file.getParentFile();
                    if (!parent.exists()) {
                        parent.mkdirs();
                    }

                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, length);
                        }
                    }
                    fileCount++;
                }
            }
            log.info("文件解压完成，解压了{}个文件", fileCount);
        }
    }

    /**
     * 生成测试数据
     *
     * @param count 数据条数
     * @return 数据列表
     */
    public List<UserExcelData> generateTestData(int count) {
        List<UserExcelData> dataList = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            UserExcelData data = new UserExcelData(
                    (long) i,
                    "user" + i,
                    "user" + i + "@example.com",
                    20 + (i % 50),
                    new Date()
            );
            dataList.add(data);
        }
        return dataList;
    }
}
