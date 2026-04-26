package com.parts.management.controller;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;

import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import com.parts.management.model.CustomerGoods;
import com.parts.management.service.CustomerGoodsService;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CustomerGoodsController {

    @Autowired
    private CustomerGoodsService customerGoodsService;

    @GetMapping("/goods")
    public String showGoodsPage(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            Model model) {

        name = (name != null) ? name.trim() : "";

        LocalDateTime[] dates = resolveDates(name, fromDate, toDate);
        LocalDateTime from = dates[0];
        LocalDateTime to = dates[1];
        int previousBalance = 0;
        int negativeTotal = 0;
        int PositiveTotalOnPeriod = 0;
        List<CustomerGoods> goodsList;

        if (!name.isEmpty()) {
            goodsList = customerGoodsService.getCustomerGoods(name, from, to);
            previousBalance = customerGoodsService.getCustomerPreviousBalance(name, from);
            negativeTotal = customerGoodsService.getCustomerNegativeTotal(name, from, to);
            goodsList = addGroupedTotals(goodsList);
            model.addAttribute("name", name);
            PositiveTotalOnPeriod = calculateTotal2(goodsList);

        } else {
            goodsList = customerGoodsService.getAllGoods();
            PositiveTotalOnPeriod = calculateTotal(goodsList);

        }

        // int PositiveTotalOnPeriod = calculateTotal2(goodsList);

        model.addAttribute("goodsList", goodsList);
        model.addAttribute("previousBalance", previousBalance);
        model.addAttribute("totalSumONPeriod", PositiveTotalOnPeriod);
        model.addAttribute("negativeTotal", negativeTotal);
        model.addAttribute("totalSum", previousBalance + PositiveTotalOnPeriod + negativeTotal);
        model.addAttribute("fromDate", from.toLocalDate().toString());
        model.addAttribute("toDate", to.toLocalDate().toString());

        return "goods";
    }

    @GetMapping("/exportcustomerreport")
    public void exportCustomerReport(
            HttpServletResponse response,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate)
            throws IOException {

        String customerName = (name != null) ? name.trim() : "";

        LocalDateTime[] dates = resolveDates(customerName, fromDate, toDate);
        LocalDateTime from = dates[0];
        LocalDateTime to = dates[1];

        fromDate = from.toLocalDate().toString();
        toDate = to.toLocalDate().toString();
        int previousBalance = 0;

        List<CustomerGoods> goodsList;

        if (!customerName.isEmpty()) {
            goodsList = customerGoodsService.getCustomerGoods(customerName, from, to);
            previousBalance = customerGoodsService.getCustomerPreviousBalance(name, from);

        } else {
            goodsList = customerGoodsService.getAllGoods();
            customerName = "all_customer_report";
        }

        String cleanName = sanitizeFileName(customerName);

        String fileName = cleanName + "_" + LocalDateTime.now() + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment; filename*=UTF-8''" + encodedFileName);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Report");
        sheet.setRightToLeft(true);

        CellStyle titleStyle = createTitleStyle(workbook);
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle borderedStyle = createBorderedStyle(workbook);
        CellStyle totalStyle = createTotalStyle(workbook);
        CellStyle previousDebtStyle = createCustomBoldStyle(workbook, (short) 13);
        CellStyle grandTotalStyle = createCustomBoldStyle(workbook, (short) 15);

        // ===== Header =====
        createHeaderSection(sheet, titleStyle, cleanName, fromDate, toDate, previousBalance, previousDebtStyle);
        // ===== Table Header =====
        String[] headers = { "الصنف", "المستلم", "الكمية", "السعر", "المجموع", "ملاحظات", "التاريخ" };
        Row headerRow = sheet.createRow(4);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // ===== Data =====
        int rowNum = 5;
        int totalSum = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (CustomerGoods g : goodsList) {
            Row row = sheet.createRow(rowNum++);

            createCell(row, 0, safe(g.getProductName()), borderedStyle);
            createCell(row, 1, safe(g.getReceiverName()), borderedStyle);
            createCell(row, 2, g.getQuantity(), borderedStyle);
            createCell(row, 3, g.getSalePrice(), borderedStyle);
            createCell(row, 4, g.getTotal(), borderedStyle);
            createCell(row, 5, safe(g.getNote()), borderedStyle);
            createCell(row, 6,
                    g.getDate() != null ? g.getDate().format(formatter) : "",
                    borderedStyle);

            totalSum += g.getTotal();
        }

        // ===== Total Row =====
        Row totalRow = sheet.createRow(rowNum);
        createCell(totalRow, 3, "المجموع:", totalStyle);
        createCell(totalRow, 4, totalSum, totalStyle);

        Row tt = sheet.createRow(rowNum + 1);
        Cell gg = tt.createCell(0);
        gg.setCellValue("المجموع الكلي للدفع :    " + (totalSum + previousBalance) + " شيكل ");
        gg.setCellStyle(grandTotalStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowNum + 1, rowNum + 1, 0, 6));

        // Auto size
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // ===================== HELPERS =====================

    private CellStyle createCustomBoldStyle(Workbook wb, short fontSize) {
        CellStyle style = wb.createCellStyle();

        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints(fontSize);

        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);

        return style;
    }

    private LocalDateTime[] resolveDates(String name, String fromDate, String toDate) {

        LocalDateTime from;
        LocalDateTime to;
        System.out.println("RESOLVED NAME :  " + name);

        if (fromDate != null && !fromDate.isBlank()) {
            from = LocalDate.parse(fromDate).atStartOfDay();
        } else {
            from = customerGoodsService.findMinDateByCustomer(name);
            if (from == null) {
                from = LocalDate.of(2000, 1, 1).atStartOfDay();
            }
        }

        if (toDate != null && !toDate.isBlank()) {
            // to = LocalDate.parse(toDate).atTime(23, 59, 59);
            to = LocalDateTime.now();
        } else {
            to = LocalDateTime.now();
        }
        System.out.println("RESOLVED DATES :  " + from + " --- " + to);
        return new LocalDateTime[] { from, to };
    }

    private int calculateTotal(List<CustomerGoods> list) {
        return list.stream().mapToInt(CustomerGoods::getTotal).sum();
    }

    private int calculateTotal2(List<CustomerGoods> list) {
        return list.stream()
                .mapToInt(CustomerGoods::getTotal)
                .filter(total -> total > 0) // فقط الموجبة
                .sum();
    }

    private List<CustomerGoods> addGroupedTotals(List<CustomerGoods> goodsList) {

        List<CustomerGoods> result = new ArrayList<>();

        int runningTotal = 0;

        for (int i = 0; i < goodsList.size(); i++) {

            CustomerGoods current = goodsList.get(i);
            result.add(current);

            runningTotal += current.getTotal();

            // كل 5 عناصر حط سطر المجموع التراكمي
            if ((i + 1) % 5 == 0) {

                result.add(new CustomerGoods("", "*  مجموع   *", "<<<<<<<>>>>>>>", "", 0, 0, 0,
                        "*   " + runningTotal + "   *",
                        current.getDate()));
            }
        }

        if (!goodsList.isEmpty()) {
            int total = calculateTotal(goodsList);
            result.add(new CustomerGoods("", "*  مجموع  *", "<<<<<<<>>>>>>>", "", 0, 0, 0,
                    "*   " + total + "   *",
                    goodsList.get(goodsList.size() - 1).getDate()));
        }

        return result;
    }

    private void createHeaderSection(Sheet sheet, CellStyle style,
            String name, String from, String to,
            int previousBalance, CellStyle previousDebtStyle) {

        Row companyRow = sheet.createRow(0);
        Cell companyCell = companyRow.createCell(0);
        companyCell.setCellValue("محلات الراجح لقطع غيار الشاحنات");
        companyCell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

        Row customerRow = sheet.createRow(1);
        Cell customerCell = customerRow.createCell(0);
        customerCell.setCellValue("السيد: " + name);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));

        Row periodRow = sheet.createRow(2);
        Cell periodCell = periodRow.createCell(0);
        periodCell.setCellValue("الفترة: " + from + " - " + to);
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 6));

        Row previousBalanceRow = sheet.createRow(3);
        Cell previousBalanceCell = previousBalanceRow.createCell(0);
        previousBalanceCell.setCellValue("ديون سابقة: " + previousBalance + " شيكل ");
        previousBalanceCell.setCellStyle(previousDebtStyle);
        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 6));
    }

    private CellStyle createTitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        setBorders(style);
        return style;
    }

    private CellStyle createBorderedStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.RIGHT);
        setBorders(style);
        return style;
    }

    private CellStyle createTotalStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.RIGHT);
        setBorders(style);
        return style;
    }

    private void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private void createCell(Row row, int col, Object value, CellStyle style) {
        Cell cell = row.createCell(col);

        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value != null ? value.toString() : "");
        }

        cell.setCellStyle(style);
    }

    private String sanitizeFileName(String name) {
        String clean = name.replaceAll("[\\\\/:*?\"<>|]", "").trim();
        return clean.isBlank() ? "customer_report" : clean;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}

// @GetMapping("/goods")
// public String showGoodsPage(
// @RequestParam(required = false) String name,
// @RequestParam(required = false) String fromDate,
// @RequestParam(required = false) String toDate,
// Model model) {

// if (name != null && !name.isEmpty()) {
// name = name.trim();
// } else {
// name = "";
// }
// List<CustomerGoods> goodsList;
// LocalDateTime from;
// LocalDateTime to;

// if (fromDate != null && !fromDate.isBlank()) {
// from = LocalDate.parse(fromDate).atTime(0, 0, 0);

// } else {
// from = customerGoodsService.findMinDateByCustomer(name);
// if (from == null) {
// from = LocalDate.of(2000, 1, 1).atStartOfDay();
// }

// }
// fromDate = from.toLocalDate().toString(); // <--- مهم

// System.out.println("from date: " + from);

// if (toDate != null && !toDate.isBlank()) {
// to = LocalDate.parse(toDate).atTime(23, 59, 59);

// } else {
// to = LocalDateTime.now();

// }
// toDate = to.toLocalDate().toString(); // <--- مهم
// System.out.println("to date: " + to);

// if (name != null && !name.isEmpty()) {
// goodsList = customerGoodsService.getCustomerGoods(name, from, to);

// double totalSum = goodsList.stream()
// .mapToDouble(CustomerGoods::getTotal)
// .sum();
// model.addAttribute("totalSum", totalSum);

// List<CustomerGoods> result = new ArrayList<>();

// int counter = 0;

// for (CustomerGoods item : goodsList) {
// result.add(item);
// counter++;

// if (counter % 5 == 0) {

// double partTotal = result.stream()
// .mapToDouble(CustomerGoods::getTotal)
// .sum();
// result.add(new CustomerGoods("", "* مجموع *", "", "", 0, 0, 0,
// "* " + String.valueOf(partTotal) + " *", item.getDate()));
// }
// }
// int size = goodsList.size();
// if (size != 0) {
// result.add(new CustomerGoods("", "* مجموع *", "", "", 0, 0, 0,
// "* " + String.valueOf(totalSum) + " *",
// goodsList.get(size - 1).getDate()));
// }
// goodsList = result;
// model.addAttribute("name", name);

// } else {
// goodsList = customerGoodsService.getAllGoods();
// double totalSum = goodsList.stream()
// .mapToDouble(CustomerGoods::getTotal)
// .sum();
// model.addAttribute("totalSum", totalSum);

// }

// model.addAttribute("goodsList", goodsList);

// model.addAttribute("fromDate", fromDate); // <--- أرسل للقالب
// model.addAttribute("toDate", toDate); // <--- أرسل للقالب

// return "goods";
// }

// @GetMapping("/exportcustomerreport")
// public void exportCustomerReport(
// HttpServletResponse response,
// @RequestParam(required = false) String name,
// @RequestParam(required = false) String fromDate,
// @RequestParam(required = false) String toDate)
// throws IOException {

// String customerName = name != null ? name.trim() : "";

// LocalDateTime from;
// LocalDateTime to;

// if (fromDate != null && !fromDate.isBlank()) {
// from = LocalDate.parse(fromDate).atTime(0, 0, 0);
// // fromDate = from.toLocalDate().toString(); // <--- مهم

// } else {
// from = customerGoodsService.findMinDateByCustomer(customerName);
// if (from == null) {
// from = LocalDate.of(2000, 1, 1).atStartOfDay();
// }
// }
// System.out.println("from date export: " + from);
// fromDate = from.toLocalDate().toString(); // <--- مهم

// if (toDate != null && !toDate.isBlank()) {
// to = LocalDate.parse(toDate).atTime(23, 59, 59);

// } else {
// to = LocalDateTime.now();

// }
// System.out.println("to date export: " + to);
// toDate = to.toLocalDate().toString(); // <--- مهم

// List<CustomerGoods> goodsList;
// if (!customerName.isEmpty()) {
// goodsList = customerGoodsService.getCustomerGoods(customerName, from, to);
// } else {
// goodsList = customerGoodsService.getAllGoods();
// customerName = "allcustomer_report";
// }

// if (customerName.isBlank()) {
// customerName = "all_customer_report";
// }

// String cleanName = customerName
// .replaceAll("[\\\\/:*?\"<>|]", "")
// .trim();

// if (cleanName.isBlank()) {
// cleanName = "customer_report";
// }

// String fileName = cleanName + "_" + LocalDateTime.now() + ".xlsx";
// String encodedFileName = URLEncoder.encode(fileName,
// StandardCharsets.UTF_8).replaceAll("\\+", "%20");

// response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
// response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" +
// encodedFileName);

// Workbook workbook = new XSSFWorkbook();
// Sheet sheet = workbook.createSheet("Report");

// // الشيت من اليمين لليسار
// sheet.setRightToLeft(true);

// // ستايل عنوان كبير
// CellStyle titleStyle = workbook.createCellStyle();
// Font titleFont = workbook.createFont();
// titleFont.setBold(true);
// titleFont.setFontHeightInPoints((short) 16);
// titleStyle.setFont(titleFont);
// titleStyle.setAlignment(HorizontalAlignment.CENTER);

// // سطر الشركة
// Row companyRow = sheet.createRow(0);
// Cell companyCell = companyRow.createCell(0);
// companyCell.setCellValue("محلات الراجح لقطع غيار الشاحنات");
// companyCell.setCellStyle(titleStyle);
// sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

// // سطر اسم العميل
// Row customerRow = sheet.createRow(1);
// Cell customerCell = customerRow.createCell(0);
// customerCell.setCellValue("السيد: " + cleanName);
// sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 6));

// Row periodRow = sheet.createRow(2);
// Cell periodCell = periodRow.createCell(0);
// periodCell.setCellValue("الفترة: " + fromDate + " - " + toDate);
// sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 6));
// // سطر فاضي
// // sheet.createRow(2);

// // هيدر الجدول
// String[] headers = { "الصنف", "المستلم", "الكمية", "السعر", "المجموع",
// "ملاحظات", "التاريخ" };
// Row headerRow = sheet.createRow(3);

// // ستايل الهيدر (غامق + خلفية فاتحة + حدود)
// CellStyle headerStyle = workbook.createCellStyle();
// Font headerFont = workbook.createFont();
// headerFont.setBold(true);
// headerStyle.setFont(headerFont);
// headerStyle.setAlignment(HorizontalAlignment.RIGHT);
// headerStyle.setBorderTop(BorderStyle.THIN);
// headerStyle.setBorderBottom(BorderStyle.THIN);
// headerStyle.setBorderLeft(BorderStyle.THIN);
// headerStyle.setBorderRight(BorderStyle.THIN);
// headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
// headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

// // ستايل الخلايا العادية مع حدود
// CellStyle borderedStyle = workbook.createCellStyle();
// borderedStyle.setBorderTop(BorderStyle.THIN);
// borderedStyle.setBorderBottom(BorderStyle.THIN);
// borderedStyle.setBorderLeft(BorderStyle.THIN);
// borderedStyle.setBorderRight(BorderStyle.THIN);
// borderedStyle.setAlignment(HorizontalAlignment.RIGHT);

// for (int i = 0; i < headers.length; i++) {
// Cell cell = headerRow.createCell(i);
// cell.setCellValue(headers[i]);
// cell.setCellStyle(headerStyle);
// }

// // بيانات
// int rowNum = 4;
// double totalSum = 0;
// DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

// for (CustomerGoods g : goodsList) {

// Row row = sheet.createRow(rowNum++);

// Cell c0 = row.createCell(0);
// c0.setCellValue(safe(g.getProductName()));
// c0.setCellStyle(borderedStyle);

// Cell c1 = row.createCell(1);
// c1.setCellValue(safe(g.getReceiverName()));
// c1.setCellStyle(borderedStyle);

// Cell c2 = row.createCell(2);
// c2.setCellValue(g.getQuantity());
// c2.setCellStyle(borderedStyle);

// Cell c3 = row.createCell(3);
// c3.setCellValue(g.getSalePrice());
// c3.setCellStyle(borderedStyle);

// Cell c4 = row.createCell(4);
// c4.setCellValue(g.getTotal());
// c4.setCellStyle(borderedStyle);

// Cell c5 = row.createCell(5);
// c5.setCellValue(safe(g.getNote()));
// c5.setCellStyle(borderedStyle);

// Cell c6 = row.createCell(6);
// c6.setCellValue(g.getDate() != null ? g.getDate().format(formatter) : "");
// c6.setCellStyle(borderedStyle);

// totalSum += g.getTotal();
// }

// // سطر الإجمالي غامق
// Row totalRow = sheet.createRow(rowNum);
// Cell totalLabel = totalRow.createCell(3);
// totalLabel.setCellValue("المجموع:");
// CellStyle totalStyle = workbook.createCellStyle();
// Font totalFont = workbook.createFont();
// totalFont.setBold(true);
// totalStyle.setFont(totalFont);
// totalStyle.setBorderTop(BorderStyle.THIN);
// totalStyle.setBorderBottom(BorderStyle.THIN);
// totalStyle.setBorderLeft(BorderStyle.THIN);
// totalStyle.setBorderRight(BorderStyle.THIN);
// totalStyle.setAlignment(HorizontalAlignment.RIGHT);
// totalLabel.setCellStyle(totalStyle);

// Cell totalValue = totalRow.createCell(4);
// totalValue.setCellValue(totalSum);
// totalValue.setCellStyle(totalStyle);

// // ضبط عرض الأعمدة تلقائي
// for (int i = 0; i < headers.length; i++) {
// sheet.autoSizeColumn(i);
// }

// workbook.write(response.getOutputStream());
// workbook.close();
// }

// private String safe(String value) {
// return value == null ? "" : value;
// }
// }
