package com.parts.management.controller;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.ClientAnchor.AnchorType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import com.parts.management.model.CustomerGoods;
import com.parts.management.model.Product;
import com.parts.management.repository.CustomerRepository;
import com.parts.management.service.CustomerGoodsService;

import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
public class CustomerGoodsController {

    @Autowired
    private CustomerGoodsService customerGoodsService;

    @GetMapping("/goods")
    public String showGoodsPage(
            @RequestParam(required = false) String name,
            Model model) {

        List<CustomerGoods> goodsList;
        if (name != null && !name.isEmpty()) {
            name = name.trim();
            goodsList = customerGoodsService.getcustomer(name);

            double totalSum = goodsList.stream()
                    .mapToDouble(CustomerGoods::getTotal)
                    .sum();
            model.addAttribute("totalSum", totalSum);

            List<CustomerGoods> result = new ArrayList<>();

            int counter = 0;

            for (CustomerGoods item : goodsList) {
                result.add(item);
                counter++;

                if (counter % 5 == 0) {

                    double partTotal = result.stream()
                            .mapToDouble(CustomerGoods::getTotal)
                            .sum();
                    result.add(new CustomerGoods("", "*  مجموع  *", "", "", 0, 0, 0,
                            "*   " + String.valueOf(partTotal) + "   *", item.getDate()));
                }
            }
            int size = goodsList.size();
            if (size != 0) {
                result.add(new CustomerGoods("", "*  مجموع  *", "", "", 0, 0, 0,
                        "*   " + String.valueOf(totalSum) + "   *",
                        goodsList.get(size - 1).getDate()));
            }
            goodsList = result;
            model.addAttribute("name", name);

        } else {
            goodsList = customerGoodsService.getAllGoods();
            double totalSum = goodsList.stream()
                    .mapToDouble(CustomerGoods::getTotal)
                    .sum();
            model.addAttribute("totalSum", totalSum);

        }

        model.addAttribute("goodsList", goodsList);

        return "goods";
    }

    // @GetMapping("/exportcustomerreport")
    // public void exportCustomerReportt(HttpServletResponse response,
    // @RequestParam(required = false) String name)
    // throws IOException {

    // System.out.println("Customer Name: " + name);

    // // ✨ تجهيز الاسم
    // String customerName = name != null ? name.trim() : "";

    // // ✨ جلب البيانات
    // List<CustomerGoods> goodsList;
    // if (!customerName.isEmpty()) {
    // goodsList = customerGoodsService.getcustomer(customerName);
    // } else {
    // goodsList = customerGoodsService.getAllGoods();
    // }

    // // ✨ لو الاسم فاضي
    // if (customerName.isBlank()) {
    // customerName = "customer_report";
    // }

    // // ✨ تنظيف الاسم من الأحرف الممنوعة في اسم ملف
    // String cleanName = customerName
    // .replaceAll("[\\\\/:*?\"<>|]", "")
    // .replaceAll("\\s+", " ")
    // .trim();

    // if (cleanName.isBlank()) {
    // cleanName = "customer_report";
    // }

    // // ✨ إضافة تاريخ للملف (اختياري بس أنصح فيه)
    // String date = LocalDate.now().toString();
    // String safeFileName = cleanName + "_" + date + ".csv";

    // // ✨ ترميز UTF-8
    // String encodedFileName = URLEncoder.encode(safeFileName,
    // StandardCharsets.UTF_8)
    // .replaceAll("\\+", "%20");

    // // ✨ ضبط الهيدر بشكل احترافي
    // response.setContentType("text/csv; charset=UTF-8");
    // response.setHeader("Content-Disposition",
    // "attachment; filename=\"customer_report.csv\"; filename*=UTF-8''" +
    // encodedFileName);

    // // ✨ Writer مع BOM عشان Excel يقرأ عربي صح
    // PrintWriter writer = new PrintWriter(
    // new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));

    // writer.print("\uFEFF");

    // // ✨ عنوان التقرير
    // writer.println("شركة الراجح قطع غيار الشاحنات");

    // // ✨ اسم العميل
    // writer.println("السيد: " + cleanName);

    // // ✨ سطر فاصل
    // writer.println("");

    // // ✨ هيدر الجدول
    // writer.println("التاريخ,ملاحظات,المجموع,السعر,الكمية,المستلم,الصنف");
    // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd
    // HH:mm");

    // for (CustomerGoods g : goodsList) {

    // String dateValue = g.getDate() != null
    // ? g.getDate().format(formatter)
    // : "";

    // String line = String.format("%s,%s,%s,%s,%s,%s,%s",
    // dateValue,
    // safe(g.getNote()),
    // g.getTotal(),
    // g.getSalePrice(),
    // g.getQuantity(),
    // safe(g.getReceiverName()),
    // safe(g.getProductName()));

    // writer.println(line);
    // }

    // writer.flush();
    // writer.close();
    // }

    // // ✨ دالة مساعدة لتنظيف القيم داخل CSV
    // private String safe(String value) {
    // if (value == null)
    // return "";
    // return value.replace(",", " "); // يمنع كسر الأعمدة
    // }

    @GetMapping("/exportcustomerreport")
    public void exportCustomerReport(HttpServletResponse response,
            @RequestParam(required = false) String name)
            throws IOException {

        String customerName = name != null ? name.trim() : "";

        List<CustomerGoods> goodsList;
        if (!customerName.isEmpty()) {
            goodsList = customerGoodsService.getcustomer(customerName);
        } else {
            goodsList = customerGoodsService.getAllGoods();
            customerName = "allcustomer_report";
        }

        if (customerName.isBlank()) {
            customerName = "all_customer_report";
        }

        String cleanName = customerName
                .replaceAll("[\\\\/:*?\"<>|]", "")
                .trim();

        if (cleanName.isBlank()) {
            cleanName = "customer_report";
        }

        String fileName = cleanName + "_" + LocalDateTime.now() + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName,
                StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" +
                encodedFileName);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Report");

        // الشيت من اليمين لليسار
        sheet.setRightToLeft(true);

        // ستايل عنوان كبير
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);

        // سطر الشركة
        Row companyRow = sheet.createRow(0);
        Cell companyCell = companyRow.createCell(0);
        companyCell.setCellValue("محلات الراجح لقطع غيار الشاحنات");
        companyCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

        // سطر اسم العميل
        Row customerRow = sheet.createRow(1);
        Cell customerCell = customerRow.createCell(0);
        customerCell.setCellValue("السيد: " + cleanName);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));

        // سطر فاضي
        sheet.createRow(2);

        // هيدر الجدول
        String[] headers = { "الصنف", "المستلم", "الكمية", "السعر", "المجموع",
                "ملاحظات", "التاريخ" };
        Row headerRow = sheet.createRow(3);

        // ستايل الهيدر (غامق + خلفية فاتحة + حدود)
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.RIGHT);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // ستايل الخلايا العادية مع حدود
        CellStyle borderedStyle = workbook.createCellStyle();
        borderedStyle.setBorderTop(BorderStyle.THIN);
        borderedStyle.setBorderBottom(BorderStyle.THIN);
        borderedStyle.setBorderLeft(BorderStyle.THIN);
        borderedStyle.setBorderRight(BorderStyle.THIN);
        borderedStyle.setAlignment(HorizontalAlignment.RIGHT);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // بيانات
        int rowNum = 4;
        double totalSum = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (CustomerGoods g : goodsList) {

            Row row = sheet.createRow(rowNum++);

            Cell c0 = row.createCell(0);
            c0.setCellValue(safe(g.getProductName()));
            c0.setCellStyle(borderedStyle);

            Cell c1 = row.createCell(1);
            c1.setCellValue(safe(g.getReceiverName()));
            c1.setCellStyle(borderedStyle);

            Cell c2 = row.createCell(2);
            c2.setCellValue(g.getQuantity());
            c2.setCellStyle(borderedStyle);

            Cell c3 = row.createCell(3);
            c3.setCellValue(g.getSalePrice());
            c3.setCellStyle(borderedStyle);

            Cell c4 = row.createCell(4);
            c4.setCellValue(g.getTotal());
            c4.setCellStyle(borderedStyle);

            Cell c5 = row.createCell(5);
            c5.setCellValue(safe(g.getNote()));
            c5.setCellStyle(borderedStyle);

            Cell c6 = row.createCell(6);
            c6.setCellValue(g.getDate() != null ? g.getDate().format(formatter) : "");
            c6.setCellStyle(borderedStyle);

            totalSum += g.getTotal();
        }

        // سطر الإجمالي غامق
        Row totalRow = sheet.createRow(rowNum);
        Cell totalLabel = totalRow.createCell(3);
        totalLabel.setCellValue("المجموع:");
        CellStyle totalStyle = workbook.createCellStyle();
        Font totalFont = workbook.createFont();
        totalFont.setBold(true);
        totalStyle.setFont(totalFont);
        totalStyle.setBorderTop(BorderStyle.THIN);
        totalStyle.setBorderBottom(BorderStyle.THIN);
        totalStyle.setBorderLeft(BorderStyle.THIN);
        totalStyle.setBorderRight(BorderStyle.THIN);
        totalStyle.setAlignment(HorizontalAlignment.RIGHT);
        totalLabel.setCellStyle(totalStyle);

        Cell totalValue = totalRow.createCell(4);
        totalValue.setCellValue(totalSum);
        totalValue.setCellStyle(totalStyle);

        // ضبط عرض الأعمدة تلقائي
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    // @GetMapping("/exportcustomerreport") --------------- بحال لوغو ومش شغال
    // public void exportCustomerReport(HttpServletResponse response,
    // @RequestParam(required = false) String name) throws IOException {

    // // ------------------ اسم العميل ------------------
    // String customerName = name != null ? name.trim() : "";

    // // احصل على البيانات
    // List<CustomerGoods> goodsList;
    // if (!customerName.isEmpty()) {
    // goodsList = customerGoodsService.getcustomer(customerName);
    // } else {
    // goodsList = customerGoodsService.getAllGoods();
    // customerName = "allcustomer_report";
    // }

    // if (customerName.isBlank())
    // customerName = "all_customer_report";

    // String cleanName = customerName.replaceAll("[\\\\/:*?\"<>|]", "").trim();
    // if (cleanName.isBlank())
    // cleanName = "customer_report";

    // // ------------------ اسم الملف مع ترميز UTF-8 ------------------
    // String fileName = cleanName + "_" + LocalDate.now() + ".xlsx";
    // String encodedFileName = URLEncoder.encode(fileName,
    // StandardCharsets.UTF_8).replaceAll("\\+", "%20");

    // response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    // response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" +
    // encodedFileName);

    // // ------------------ Workbook و Sheet ------------------
    // Workbook workbook = new XSSFWorkbook();
    // Sheet sheet = workbook.createSheet("Report");
    // sheet.setRightToLeft(true); // جدول من اليمين لليسار

    // // ------------------ إضافة صورة الشعار ------------------
    // try (InputStream is = new
    // FileInputStream("management\\src\\main\\resources\\static\\MYNEWLOGO.png")) {
    // byte[] bytes = IOUtils.toByteArray(is);
    // int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
    // CreationHelper helper = workbook.getCreationHelper();
    // Drawing<?> drawing = sheet.createDrawingPatriarch();
    // ClientAnchor anchor = helper.createClientAnchor();
    // anchor.setCol1(0);
    // anchor.setRow1(0);
    // anchor.setCol2(6);
    // anchor.setRow2(1);
    // anchor.setAnchorType(AnchorType.MOVE_AND_RESIZE);
    // Picture pict = drawing.createPicture(anchor, pictureIdx);
    // pict.resize();
    // }

    // // ------------------ سطر الشركة ------------------
    // CellStyle titleStyle = workbook.createCellStyle();
    // Font titleFont = workbook.createFont();
    // titleFont.setBold(true);
    // titleFont.setFontHeightInPoints((short) 16);
    // titleStyle.setFont(titleFont);
    // titleStyle.setAlignment(HorizontalAlignment.CENTER);

    // Row companyRow = sheet.createRow(2);
    // Cell companyCell = companyRow.createCell(0);
    // companyCell.setCellValue("محلات الراجح لقطع غيار الشاحنات");
    // companyCell.setCellStyle(titleStyle);
    // sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 6));

    // // ------------------ سطر العميل ------------------
    // Row customerRow = sheet.createRow(3);
    // Cell customerCell = customerRow.createCell(0);
    // customerCell.setCellValue("السيد: " + cleanName);
    // customerCell.setCellStyle(titleStyle);
    // sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 6));

    // // ------------------ سطر فارغ ------------------
    // sheet.createRow(4);

    // // ------------------ هيدر الجدول ------------------
    // String[] headers = { "الصنف", "المستلم", "الكمية", "السعر", "المجموع",
    // "ملاحظات", "التاريخ" };
    // Row headerRow = sheet.createRow(5);
    // CellStyle headerStyle = workbook.createCellStyle();
    // Font headerFont = workbook.createFont();
    // headerFont.setBold(true);
    // headerStyle.setFont(headerFont);
    // headerStyle.setBorderTop(BorderStyle.THIN);
    // headerStyle.setBorderBottom(BorderStyle.THIN);
    // headerStyle.setBorderLeft(BorderStyle.THIN);
    // headerStyle.setBorderRight(BorderStyle.THIN);
    // headerStyle.setAlignment(HorizontalAlignment.CENTER);

    // for (int i = 0; i < headers.length; i++) {
    // Cell cell = headerRow.createCell(i);
    // cell.setCellValue(headers[i]);
    // cell.setCellStyle(headerStyle);
    // }

    // // ------------------ بيانات ------------------
    // int rowNum = 6;
    // double totalSum = 0;
    // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // CellStyle cellStyle = workbook.createCellStyle();
    // cellStyle.setBorderTop(BorderStyle.THIN);
    // cellStyle.setBorderBottom(BorderStyle.THIN);
    // cellStyle.setBorderLeft(BorderStyle.THIN);
    // cellStyle.setBorderRight(BorderStyle.THIN);

    // for (CustomerGoods g : goodsList) {
    // Row row = sheet.createRow(rowNum++);

    // Cell c0 = row.createCell(0);
    // c0.setCellValue(safe(g.getProductName()));
    // c0.setCellStyle(cellStyle);

    // Cell c1 = row.createCell(1);
    // c1.setCellValue(safe(g.getReceiverName()));
    // c1.setCellStyle(cellStyle);

    // Cell c2 = row.createCell(2);
    // c2.setCellValue(g.getQuantity());
    // c2.setCellStyle(cellStyle);

    // Cell c3 = row.createCell(3);
    // c3.setCellValue(g.getSalePrice());
    // c3.setCellStyle(cellStyle);

    // Cell c4 = row.createCell(4);
    // c4.setCellValue(g.getTotal());
    // c4.setCellStyle(cellStyle);

    // Cell c5 = row.createCell(5);
    // c5.setCellValue(safe(g.getNote()));
    // c5.setCellStyle(cellStyle);

    // Cell c6 = row.createCell(6);
    // c6.setCellValue(g.getDate() != null ? g.getDate().format(formatter) : "");
    // c6.setCellStyle(cellStyle);

    // totalSum += g.getTotal();
    // }

    // // ------------------ سطر الإجمالي ------------------
    // Row totalRow = sheet.createRow(rowNum);
    // CellStyle boldStyle = workbook.createCellStyle();
    // Font boldFont = workbook.createFont();
    // boldFont.setBold(true);
    // boldStyle.setFont(boldFont);
    // boldStyle.setBorderTop(BorderStyle.THIN);
    // boldStyle.setBorderBottom(BorderStyle.THIN);
    // boldStyle.setBorderLeft(BorderStyle.THIN);
    // boldStyle.setBorderRight(BorderStyle.THIN);

    // Cell totalLabelCell = totalRow.createCell(3);
    // totalLabelCell.setCellValue("المجموع:");
    // totalLabelCell.setCellStyle(boldStyle);

    // Cell totalValueCell = totalRow.createCell(4);
    // totalValueCell.setCellValue(totalSum);
    // totalValueCell.setCellStyle(boldStyle);

    // // ------------------ ضبط عرض الأعمدة ------------------
    // for (int i = 0; i < headers.length; i++) {
    // sheet.autoSizeColumn(i);
    // }

    // workbook.write(response.getOutputStream());
    // workbook.close();
    // }

    // private String safe(String value) {
    // return value == null ? "" : value;
    // }

}
