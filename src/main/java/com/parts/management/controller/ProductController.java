package com.parts.management.controller;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.parts.management.service.CustomerGoodsService;
import com.parts.management.service.ProductService;
import com.parts.management.service.PurchaseCartService;

import com.parts.management.model.CustomerGoods;
import com.parts.management.model.Product;
import com.parts.management.model.PurchaseCart;

import org.springframework.ui.Model;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CustomerGoodsService customerGoodsService;
    @Autowired
    private PurchaseCartService purchaseCartService;

    // this is for search box needed
    @GetMapping("/api/products")
    @ResponseBody
    public List<Product> searchProductsApi(@RequestParam("query") String query) {
        return productService.search1(query); // Return just List<Product>, not Page
    }

    // list all products,,, query here not used because we used the above api needed
    @GetMapping("/products")
    public String viewProducts(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model) throws Exception {
        Pageable pageable = PageRequest.of(page, size);

        // Get all products with pagination
        Page<Product> productPage = productService.getAll(pageable);

        model.addAttribute("productPage", productPage);
        model.addAttribute("currentPage", page);
        return "product-list"; // The name of your template
    }

    // @GetMapping("/products")
    // public String viewProducts(Model model) throws Exception {
    // // Page loads once. Search is handled via AJAX.
    // return "product-list";
    // }

    // New method to get product details by ID needed
    @GetMapping("/products/{id}")
    @ResponseBody // This will return the response as JSON
    public Product getProductDetails(@PathVariable("id") int id) {
        return productService.getProductById(id); // Fetch product by ID
    }

    @PostMapping("/products/update") // needed
    @ResponseBody
    public String updateProduct(@RequestBody Product product) {
        productService.updateProduct(product);
        return "success";
    }

    @PostMapping("/products/add") // needed
    @ResponseBody
    public String addProduct(@RequestBody Product product) {
        productService.addProduct(product);
        return "success";
    }

    @DeleteMapping("/products/{id}") // needed
    public ResponseEntity<Void> deleteProduct(@PathVariable int id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // @GetMapping("/exportproduct")
    // public void exportProduct(HttpServletResponse response) throws IOException,
    // InterruptedException {
    // // مسار psql حسب تنصيبك
    // String psqlPath = "C:/Program Files/PostgreSQL/16/bin/psql.exe";

    // String host = "localhost";
    // String port = "5432";
    // String db = "ladb";
    // String user = "postgres";
    // String password = "postgres";

    // // مسار CSV الوجهة
    // String csvFile = "C:/Users/WesamM/Desktop/producttt_export.csv";
    // // String csvFile = "C:/Users/wesam/Documents/product_export_from_java.csv";

    // // أمر \copy كما في pgAdmin
    // String copyCommand = "\\copy product TO '" + csvFile + "' WITH (FORMAT csv,
    // HEADER false, ENCODING 'UTF8');";

    // List<String> command = Arrays.asList(
    // psqlPath,
    // "-h", host,
    // "-p", port,
    // "-U", user,
    // "-d", db,
    // "-c", copyCommand);

    // ProcessBuilder pb = new ProcessBuilder(command);

    // // تمرير كلمة السر
    // Map<String, String> env = pb.environment();
    // env.put("PGPASSWORD", password);

    // pb.redirectErrorStream(true);
    // Process process = pb.start();

    // // قراءة مخرجات العملية
    // // int lineCount = 0;

    // // // قراءة مخرجات العملية وعد السطور
    // // try (BufferedReader reader = new BufferedReader(new
    // InputStreamReader(process.getInputStream()))) {
    // // while (reader.readLine() != null) {
    // // lineCount++;
    // // }
    // // }

    // // اطبع عدد السطور فقط بعد الانتهاء
    // // System.out.println("number of lines products exported" + lineCount);

    // int exitCode = process.waitFor();
    // System.out.println("Exit code: " + exitCode);

    // // إرسال رسالة للمستخدم
    // response.setContentType("text/plain");
    // response.getWriter().write("CSV exported to " + csvFile + " (Exit code: " +
    // exitCode + ")");
    // }

    // @GetMapping("/exportproduct")
    @Scheduled(fixedRate = 180000) // كل 10 دقائق (600000 ms)
    public void exportProduct() throws IOException, InterruptedException {
        String psqlPath = "C:/Program Files/PostgreSQL/16/bin/psql.exe";
        String host = "localhost";
        String port = "5432";
        String db = "postgres";
        String user = "postgres";
        String password = "postgres";

        // String csvFile1 = "C:/Users/WesamM/Desktop/product.csv"; // my laptop
        // String csvFile2 = "C:/Users/WesamM/Desktop/customer_goods.csv";
        // String csvFile3 = "C:/Users/WesamM/Desktop/customers.csv";
        // String csvFile4 = "C:/Users/WesamM/Desktop/purchase_cart.csv";

        String csvFile1 = "C:/Users/wesam/Documents/product_export_from_java.csv"; // nidal laptop
        String csvFile2 = "C:/Users/wesam/Documents/customer_goods_from_java.csv";
        String csvFile3 = "C:/Users/wesam/Documents/customers_from_java.csv";
        String csvFile4 = "C:/Users/wesam/Documents/purchase_cart.csv";

        // قائمة الأوامر للجدول الأول
        String copyCommand1 = "\\copy product TO '" + csvFile1 + "' WITH (FORMAT csv, HEADER false, ENCODING 'UTF8');";
        List<String> command1 = Arrays.asList(psqlPath, "-h", host, "-p", port, "-U", user, "-d", db, "-c",
                copyCommand1);

        // قائمة الأوامر للجدول الثاني
        String copyCommand2 = "\\copy customer_goods TO '" + csvFile2
                + "' WITH (FORMAT csv, HEADER false, ENCODING 'UTF8');";
        List<String> command2 = Arrays.asList(psqlPath, "-h", host, "-p", port, "-U", user, "-d", db, "-c",
                copyCommand2);

        // قائمة الأوامر للجدول الثاني
        String copyCommand3 = "\\copy customers TO '" + csvFile3
                + "' WITH (FORMAT csv, HEADER false, ENCODING 'UTF8');";
        List<String> command3 = Arrays.asList(psqlPath, "-h", host, "-p", port, "-U", user, "-d", db, "-c",
                copyCommand3);

        // قائمة الأوامر للجدول الثاني
        String copyCommand4 = "\\copy purchase_cart TO '" + csvFile4
                + "' WITH (FORMAT csv, HEADER false, ENCODING 'UTF8');";
        List<String> command4 = Arrays.asList(psqlPath, "-h", host, "-p", port, "-U", user, "-d", db, "-c",
                copyCommand4);

        // تنفيذ الجدول الأول
        ProcessBuilder pb1 = new ProcessBuilder(command1);
        pb1.environment().put("PGPASSWORD", password);
        pb1.redirectErrorStream(true);
        Process process1 = pb1.start();
        int exitCode1 = process1.waitFor();

        // تنفيذ الجدول الثاني
        ProcessBuilder pb2 = new ProcessBuilder(command2);
        pb2.environment().put("PGPASSWORD", password);
        pb2.redirectErrorStream(true);
        Process process2 = pb2.start();
        int exitCode2 = process2.waitFor();

        // تنفيذ الجدول الثاني
        ProcessBuilder pb3 = new ProcessBuilder(command3);
        pb3.environment().put("PGPASSWORD", password);
        pb3.redirectErrorStream(true);
        Process process3 = pb3.start();
        int exitCode3 = process3.waitFor();

        // تنفيذ الجدول الثاني
        ProcessBuilder pb4 = new ProcessBuilder(command4);
        pb4.environment().put("PGPASSWORD", password);
        pb4.redirectErrorStream(true);
        Process process4 = pb4.start();
        int exitCode4 = process4.waitFor();

        int lineCount1 = 0;
        int lineCount2 = 0;
        int lineCount3 = 0;
        int lineCount4 = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile1))) {
            lineCount1 = (int) reader.lines().count();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile2))) {
            lineCount2 = (int) reader.lines().count();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile3))) {
            lineCount3 = (int) reader.lines().count();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile4))) {
            lineCount4 = (int) reader.lines().count();
        }
        System.out.println("tables exported------ " + lineCount1 + " ------ " + lineCount2 + " ------ " + lineCount3
                + " ------ " + lineCount4);
        // إرسال رسالة للمستخدم
        // response.setContentType("text/plain");
        // response.getWriter().write("CSV exported:\n" +
        // "Product: " + lineCount1 + csvFile1 + " (Exit code: " + exitCode1 + ")\n" +
        // "customer_goods: " + lineCount2 + csvFile2 + " (Exit code: " + exitCode2 +
        // ")\n" +
        // "customers: " + lineCount3 + csvFile3 + " (Exit code: " + exitCode3 + ")");
    }

    @PostMapping("/customergoods/add") // needed
    @ResponseBody
    public String addgoods(@RequestBody CustomerGoods customerGoods) {
        System.out.println("Incoming customerId = " + customerGoods.getCustomerId());
        customerGoodsService.addgoods(customerGoods);
        return "success";
    }

    @PostMapping("/add-to-purchase-cart/{productId}")
    public String addToPurchaseCart(@PathVariable int productId) {

        if (!purchaseCartService.existsByProductId(productId)) {

            Product product = productService.getProductById(productId);
            System.out.println("add to chart: " + product.getProductName());

            PurchaseCart cartItem = new PurchaseCart();
            cartItem.setProduct(product);

            purchaseCartService.save(cartItem);
        }

        return "redirect:/products";
    }

}
