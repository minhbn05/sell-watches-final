package vn.fpoly.backend_datn.Service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.fpoly.backend_datn.Entity.SanPham;
import vn.fpoly.backend_datn.Entity.ThuongHieu;
import vn.fpoly.backend_datn.Entity.DanhMuc;
import vn.fpoly.backend_datn.Entity.BoMay;
import vn.fpoly.backend_datn.Repository.SanPhamRepository;
import vn.fpoly.backend_datn.Repository.ThuongHieuRepository;
import vn.fpoly.backend_datn.Repository.DanhMucRepository;
import vn.fpoly.backend_datn.Repository.BoMayRepository;
import vn.fpoly.backend_datn.Repository.SanPhamChiTietRepository;
import vn.fpoly.backend_datn.Repository.MauSacRepository;
import vn.fpoly.backend_datn.Repository.DayDeoRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExcelService {

    @Autowired
    private SanPhamRepository sanPhamRepository;

    @Autowired
    private ThuongHieuRepository thuongHieuRepository;

    @Autowired
    private DanhMucRepository danhMucRepository;

    @Autowired
    private BoMayRepository boMayRepository;

    @Autowired
    private SanPhamChiTietRepository sanPhamChiTietRepository;

    @Autowired
    private MauSacRepository mauSacRepository;

    @Autowired
    private DayDeoRepository dayDeoRepository;

    public Resource getTemplateFile() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        
        // Tạo sheet cho sản phẩm (duy nhất)
        Sheet sanPhamSheet = workbook.createSheet("Sản phẩm");
        createSanPhamHeader(sanPhamSheet);
        
        // Tạo sheet cho sản phẩm chi tiết
        Sheet spctSheet = workbook.createSheet("Sản phẩm chi tiết");
        createSpctHeader(spctSheet);

        // Sheet ẩn để chứa các danh sách dropdown
        Sheet hiddenListSheet = workbook.createSheet("__lists");
        workbook.setSheetHidden(workbook.getSheetIndex(hiddenListSheet), true);

        java.util.List<String> thuongHieuNames = thuongHieuRepository.findAll().stream()
                .map(ThuongHieu::getTenThuongHieu)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        java.util.List<String> danhMucNames = danhMucRepository.findAll().stream()
                .map(DanhMuc::getTenDanhMuc)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        java.util.List<String> boMayNames = boMayRepository.findAll().stream()
                .map(BoMay::getTenBoMay)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        writeListToHiddenColumn(hiddenListSheet, 0, thuongHieuNames);
        writeListToHiddenColumn(hiddenListSheet, 1, danhMucNames);
        writeListToHiddenColumn(hiddenListSheet, 2, boMayNames);
        // Danh sách cho SPCT: Màu sắc và Dây đeo
        java.util.List<String> mauSacNames = mauSacRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.MauSac::getTenMauSac)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
        java.util.List<String> dayDeoNames = dayDeoRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.DayDeo::getTenChatLieuDay)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
        java.util.List<String> sanPhamNames = sanPhamRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.SanPham::getTenSanPham)
                .filter(Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
        writeListToHiddenColumn(hiddenListSheet, 3, mauSacNames);
        writeListToHiddenColumn(hiddenListSheet, 4, dayDeoNames);
        writeListToHiddenColumn(hiddenListSheet, 5, sanPhamNames);

        createNamedRange(workbook, "ThuongHieuList", hiddenListSheet.getSheetName(), 0, thuongHieuNames.size());
        createNamedRange(workbook, "DanhMucList", hiddenListSheet.getSheetName(), 1, danhMucNames.size());
        createNamedRange(workbook, "BoMayList", hiddenListSheet.getSheetName(), 2, boMayNames.size());
        createNamedRange(workbook, "MauSacList", hiddenListSheet.getSheetName(), 3, mauSacNames.size());
        createNamedRange(workbook, "DayDeoList", hiddenListSheet.getSheetName(), 4, dayDeoNames.size());
        createNamedRange(workbook, "SanPhamList", hiddenListSheet.getSheetName(), 5, sanPhamNames.size());

        DataValidationHelper dvHelper = sanPhamSheet.getDataValidationHelper();
        // Tìm vị trí cột theo tiêu đề để tránh lệch chỉ số
        int colThuongHieu = findHeaderIndex(sanPhamSheet, "Thương hiệu", 11);
        int colDanhMuc = findHeaderIndex(sanPhamSheet, "Danh mục", 12);
        int colBoMay = findHeaderIndex(sanPhamSheet, "Bộ máy", 13);
        // Áp dụng cho nhiều dòng (1..1000)
        addDropdownValidation(dvHelper, sanPhamSheet, 1, 1000, colThuongHieu, "ThuongHieuList");
        addDropdownValidation(dvHelper, sanPhamSheet, 1, 1000, colDanhMuc, "DanhMucList");
        addDropdownValidation(dvHelper, sanPhamSheet, 1, 1000, colBoMay, "BoMayList");

        // Dropdown cho sheet SPCT: cột Màu sắc, Dây đeo
        DataValidationHelper spctDv = spctSheet.getDataValidationHelper();
        int colTenSanPham = findHeaderIndex(spctSheet, "Tên sản phẩm", 0);
        int colMauSac = findHeaderIndex(spctSheet, "Màu sắc", 4);
        int colDayDeo = findHeaderIndex(spctSheet, "Dây đeo", 5);
        addDropdownValidation(spctDv, spctSheet, 1, 10000, colTenSanPham, "SanPhamList");
        addDropdownValidation(spctDv, spctSheet, 1, 10000, colMauSac, "MauSacList");
        addDropdownValidation(spctDv, spctSheet, 1, 10000, colDayDeo, "DayDeoList");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return new ByteArrayResource(outputStream.toByteArray());
    }

    // Chỉ template Sản phẩm
    public Resource getSanPhamTemplate() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sanPhamSheet = workbook.createSheet("Sản phẩm");
        createSanPhamHeader(sanPhamSheet);

        Sheet hidden = workbook.createSheet("__lists");
        workbook.setSheetHidden(workbook.getSheetIndex(hidden), true);

        java.util.List<String> thuongHieuNames = thuongHieuRepository.findAll().stream()
                .map(ThuongHieu::getTenThuongHieu).filter(Objects::nonNull).collect(Collectors.toList());
        java.util.List<String> danhMucNames = danhMucRepository.findAll().stream()
                .map(DanhMuc::getTenDanhMuc).filter(Objects::nonNull).collect(Collectors.toList());
        java.util.List<String> boMayNames = boMayRepository.findAll().stream()
                .map(BoMay::getTenBoMay).filter(Objects::nonNull).collect(Collectors.toList());

        writeListToHiddenColumn(hidden, 0, thuongHieuNames);
        writeListToHiddenColumn(hidden, 1, danhMucNames);
        writeListToHiddenColumn(hidden, 2, boMayNames);
        createNamedRange(workbook, "ThuongHieuList", hidden.getSheetName(), 0, thuongHieuNames.size());
        createNamedRange(workbook, "DanhMucList", hidden.getSheetName(), 1, danhMucNames.size());
        createNamedRange(workbook, "BoMayList", hidden.getSheetName(), 2, boMayNames.size());

        DataValidationHelper dv = sanPhamSheet.getDataValidationHelper();
        int colThuongHieu = findHeaderIndex(sanPhamSheet, "Thương hiệu", 11);
        int colDanhMuc = findHeaderIndex(sanPhamSheet, "Danh mục", 12);
        int colBoMay = findHeaderIndex(sanPhamSheet, "Bộ máy", 13);
        addDropdownValidation(dv, sanPhamSheet, 1, 10000, colThuongHieu, "ThuongHieuList");
        addDropdownValidation(dv, sanPhamSheet, 1, 10000, colDanhMuc, "DanhMucList");
        addDropdownValidation(dv, sanPhamSheet, 1, 10000, colBoMay, "BoMayList");

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        workbook.write(os);
        workbook.close();
        return new ByteArrayResource(os.toByteArray());
    }

    // Chỉ template Sản phẩm chi tiết
    public Resource getSpctTemplate() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet spctSheet = workbook.createSheet("Sản phẩm chi tiết");
        createSpctHeader(spctSheet);

        Sheet hidden = workbook.createSheet("__lists");
        workbook.setSheetHidden(workbook.getSheetIndex(hidden), true);
        java.util.List<String> mauSacNames = mauSacRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.MauSac::getTenMauSac).filter(Objects::nonNull).collect(Collectors.toList());
        java.util.List<String> dayDeoNames = dayDeoRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.DayDeo::getTenChatLieuDay).filter(Objects::nonNull).collect(Collectors.toList());
        java.util.List<String> sanPhamNames = sanPhamRepository.findAll().stream()
                .map(vn.fpoly.backend_datn.Entity.SanPham::getTenSanPham).filter(Objects::nonNull).collect(Collectors.toList());
        writeListToHiddenColumn(hidden, 0, mauSacNames);
        writeListToHiddenColumn(hidden, 1, dayDeoNames);
        writeListToHiddenColumn(hidden, 2, sanPhamNames);
        createNamedRange(workbook, "MauSacList", hidden.getSheetName(), 0, mauSacNames.size());
        createNamedRange(workbook, "DayDeoList", hidden.getSheetName(), 1, dayDeoNames.size());
        createNamedRange(workbook, "SanPhamList", hidden.getSheetName(), 2, sanPhamNames.size());

        DataValidationHelper dv = spctSheet.getDataValidationHelper();
        int colTenSanPham = findHeaderIndex(spctSheet, "Tên sản phẩm", 0);
        int colMauSac = findHeaderIndex(spctSheet, "Màu sắc", 4);
        int colDayDeo = findHeaderIndex(spctSheet, "Dây đeo", 5);
        addDropdownValidation(dv, spctSheet, 1, 10000, colTenSanPham, "SanPhamList");
        addDropdownValidation(dv, spctSheet, 1, 10000, colMauSac, "MauSacList");
        addDropdownValidation(dv, spctSheet, 1, 10000, colDayDeo, "DayDeoList");

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        workbook.write(os);
        workbook.close();
        return new ByteArrayResource(os.toByteArray());
    }

    public Map<String, Object> importSanPhamExcel(MultipartFile file) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        try {
            Sheet sanPhamSheet = workbook.getSheet("Sản phẩm");
            if (sanPhamSheet != null && sanPhamSheet.getLastRowNum() >= 1) {
                importSanPham(sanPhamSheet, errors);
            } else {
                errors.add("Không tìm thấy sheet 'Sản phẩm' hoặc sheet trống.");
            }
            result.put("success", errors.isEmpty());
            if (!errors.isEmpty()) result.put("errors", errors);
        } finally { workbook.close(); }
        return result;
    }

    public Map<String, Object> importSpctExcel(MultipartFile file) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        try {
            Sheet spctSheet = workbook.getSheet("Sản phẩm chi tiết");
            if (spctSheet != null && spctSheet.getLastRowNum() >= 1) {
                importSpct(spctSheet, errors);
            } else {
                errors.add("Không tìm thấy sheet 'Sản phẩm chi tiết' hoặc sheet trống.");
            }
            result.put("success", errors.isEmpty());
            if (!errors.isEmpty()) result.put("errors", errors);
        } finally { workbook.close(); }
        return result;
    }

    private void createSanPhamHeader(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        String[] columns = {
            // Bỏ "Mã sản phẩm" và "Trạng thái" vì sẽ tự sinh khi import
            "Tên sản phẩm", "Ngày sản xuất", "Tính năng", "Bảo hành",
            "Bề dày mặt số", "Chất liệu kính", "Hình dáng", "Chất liệu thân máy",
            "Đường kính mặt số", "Nơi sản xuất", "Độ chống nước",
            "Thương hiệu", "Danh mục", "Bộ máy"
        };
        
        // Tạo style header: nền navy, chữ trắng, đậm, viền mảnh, canh giữa
        Workbook wb = sheet.getWorkbook();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        CellStyle headerStyle = wb.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.autoSizeColumn(i);
        }
        headerRow.setHeightInPoints(22f);
        // Cố định hàng tiêu đề (không bật AutoFilter)
        sheet.createFreezePane(0, 1);
    }
    // Không còn tạo header cho sheet khác trong template mới
    private void createSpctHeader(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        String[] columns = {
            // Bỏ "Mã biến thể" và "Trạng thái" vì tự sinh/trạng thái mặc định
            "Tên sản phẩm", "Giá gốc", "Giá khuyến mãi", "Mô tả chi tiết",
            "Màu sắc", "Dây đeo", "Hình ảnh mặc định"
        };

        Workbook wb = sheet.getWorkbook();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        CellStyle headerStyle = wb.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.autoSizeColumn(i);
        }
        headerRow.setHeightInPoints(22f);
        sheet.createFreezePane(0, 1);
    }

    public Map<String, Object> importExcel(MultipartFile file) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();

        try {
            Sheet sanPhamSheet = workbook.getSheet("Sản phẩm");
            Sheet spctSheet = workbook.getSheet("Sản phẩm chi tiết");
            boolean anySheetHadData = false;

            if (sanPhamSheet != null && sanPhamSheet.getLastRowNum() >= 1) {
                importSanPham(sanPhamSheet, errors);
                    anySheetHadData = true;
            }
            if (spctSheet != null && spctSheet.getLastRowNum() >= 1) {
                importSpct(spctSheet, errors);
                    anySheetHadData = true;
            }

            if (errors.isEmpty() && !anySheetHadData) {
                errors.add("File Excel không chứa dữ liệu trong sheet 'Sản phẩm'.");
            }

            result.put("success", errors.isEmpty());
            if (!errors.isEmpty()) {
                result.put("errors", errors);
            }
        } finally {
            workbook.close();
        }

        return result;
    }

    private void importSanPham(Sheet sheet, List<String> errors) {
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            try {
                String tenSanPham = getCellValueAsString(row.getCell(0)).trim();
                if (tenSanPham.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm: Tên sản phẩm không được trống.");
                    continue;
                }
                // Check trùng theo tên sản phẩm
                if (sanPhamRepository.existsByTenSanPham(tenSanPham)) {
                    errors.add("Lỗi dòng " + (i + 1) + ": Tên sản phẩm đã tồn tại, vui lòng nhập tên khác.");
                    continue;
                }

                // Lấy giá trị các cột
                LocalDate ngaySanXuat = getCellValueAsLocalDate(row.getCell(1));
                String tinhNang = getCellValueAsString(row.getCell(2)).trim();
                String baoHanh = getCellValueAsString(row.getCell(3)).trim();
                String beDayMatSo = getCellValueAsString(row.getCell(4)).trim();
                String chatLieuKinh = getCellValueAsString(row.getCell(5)).trim();
                String hinhDang = getCellValueAsString(row.getCell(6)).trim();
                String chatLieuThanMay = getCellValueAsString(row.getCell(7)).trim();
                String duongKinhMatSo = getCellValueAsString(row.getCell(8)).trim();
                String noiSanXuat = getCellValueAsString(row.getCell(9)).trim();
                String doChongNuoc = getCellValueAsString(row.getCell(10)).trim();
                String tenThuongHieu = getCellValueAsString(row.getCell(11)).trim();
                String tenDanhMuc = getCellValueAsString(row.getCell(12)).trim();
                String tenBoMay = getCellValueAsString(row.getCell(13)).trim();

                // Thu thập các cột bị trống/sai định dạng để báo cùng lúc
                java.util.List<String> missingCols = new java.util.ArrayList<>();
                if (ngaySanXuat == null) missingCols.add("Ngày sản xuất");
                if (tinhNang.isEmpty()) missingCols.add("Tính năng");
                if (baoHanh.isEmpty()) missingCols.add("Bảo hành");
                if (beDayMatSo.isEmpty()) missingCols.add("Bề dày mặt số");
                if (chatLieuKinh.isEmpty()) missingCols.add("Chất liệu kính");
                if (hinhDang.isEmpty()) missingCols.add("Hình dáng");
                if (chatLieuThanMay.isEmpty()) missingCols.add("Chất liệu thân máy");
                if (duongKinhMatSo.isEmpty()) missingCols.add("Đường kính mặt số");
                if (noiSanXuat.isEmpty()) missingCols.add("Nơi sản xuất");
                if (doChongNuoc.isEmpty()) missingCols.add("Độ chống nước");
                if (tenThuongHieu.isEmpty()) missingCols.add("Thương hiệu");
                if (tenDanhMuc.isEmpty()) missingCols.add("Danh mục");
                if (tenBoMay.isEmpty()) missingCols.add("Bộ máy");
                if (!missingCols.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + ": Vui lòng nhập các cột: " + String.join(", ", missingCols) + ".");
                    continue;
                }

                ThuongHieu thuongHieu = tenThuongHieu.isEmpty() ? null : thuongHieuRepository.findByTenThuongHieu(tenThuongHieu);
                if (thuongHieu == null && !tenThuongHieu.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + ": Không tìm thấy giá trị '" + tenThuongHieu + "' trong cột 'Thương hiệu'.");
                    continue;
                }
                DanhMuc danhMuc = tenDanhMuc.isEmpty() ? null : danhMucRepository.findByTenDanhMuc(tenDanhMuc).orElse(null);
                if (danhMuc == null && !tenDanhMuc.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + ": Không tìm thấy giá trị '" + tenDanhMuc + "' trong cột 'Danh mục'.");
                    continue;
                }
                BoMay boMay = tenBoMay.isEmpty() ? null : boMayRepository.findByTenBoMay(tenBoMay).orElse(null);
                if (boMay == null && !tenBoMay.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + ": Không tìm thấy giá trị '" + tenBoMay + "' trong cột 'Bộ máy'.");
                    continue;
                }

                SanPham sanPham = new SanPham();
                sanPham.setMaSanPham(generateMaSanPham());
                sanPham.setTenSanPham(tenSanPham);
                sanPham.setNgaySanXuat(ngaySanXuat);
                sanPham.setTinhNang(tinhNang);
                sanPham.setBaoHanh(baoHanh);
                sanPham.setBeDayMatSo(beDayMatSo);
                sanPham.setChatLieuKinh(chatLieuKinh);
                sanPham.setHinhDang(hinhDang);
                sanPham.setChatLieuThanMay(chatLieuThanMay);
                sanPham.setDuongKinhMatSo(duongKinhMatSo);
                sanPham.setNoiSanXuat(noiSanXuat);
                sanPham.setDoChongNuoc(doChongNuoc);
                // Trạng thái mặc định
                sanPham.setTrangThai("Còn hàng");

                LocalDateTime now = LocalDateTime.now();
                sanPham.setNgayTao(now);
                sanPham.setNgayUpdate(now);
                
                if (thuongHieu != null) sanPham.setIdThuongHieu(thuongHieu);
                if (danhMuc != null) sanPham.setIdDanhMuc(danhMuc);
                if (boMay != null) sanPham.setIdBoMay(boMay);

                sanPhamRepository.save(sanPham);
            } catch (Exception e) {
                errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm: " + e.getMessage());
            }
        }
    }

    // Bỏ import Sản phẩm chi tiết và Serial theo yêu cầu mới
    private void importSpct(Sheet sheet, List<String> errors) {
        java.math.BigDecimal min = new java.math.BigDecimal("1");
        java.math.BigDecimal max = new java.math.BigDecimal("10000000000"); // 10 tỷ
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            try {
                String tenSanPham = getCellValueAsString(row.getCell(0)).trim();
                String giaGocStr = getCellValueAsString(row.getCell(1)).trim();
                String giaKmStr = getCellValueAsString(row.getCell(2)).trim();
                String moTa = getCellValueAsString(row.getCell(3)).trim();
                String tenMauSac = getCellValueAsString(row.getCell(4)).trim();
                String tenDayDeo = getCellValueAsString(row.getCell(5)).trim();
                String anhMacDinh = getCellValueAsString(row.getCell(6)).trim();

                java.util.List<String> missingCols = new java.util.ArrayList<>();
                if (tenSanPham.isEmpty()) missingCols.add("Tên sản phẩm");
                if (giaGocStr.isEmpty()) missingCols.add("Giá gốc");
                if (giaKmStr.isEmpty()) missingCols.add("Giá khuyến mãi");
                if (moTa.isEmpty()) missingCols.add("Mô tả chi tiết");
                if (tenMauSac.isEmpty()) missingCols.add("Màu sắc");
                if (tenDayDeo.isEmpty()) missingCols.add("Dây đeo");
                if (anhMacDinh.isEmpty()) missingCols.add("Hình ảnh mặc định");
                if (!missingCols.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm chi tiết: Vui lòng nhập các cột: " + String.join(", ", missingCols));
                    continue;
                }

                // Resolve sản phẩm theo tên, trả lỗi rõ ràng nếu không duy nhất
                java.util.List<vn.fpoly.backend_datn.Entity.SanPham> spMatches = sanPhamRepository.findAllByTenSanPham(tenSanPham);
                if (spMatches.isEmpty()) {
                    errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm chi tiết: Không tìm thấy Tên sản phẩm '" + tenSanPham + "'.");
                    continue;
                }
                if (spMatches.size() > 1) {
                    errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm chi tiết: Tên sản phẩm '" + tenSanPham + "' không duy nhất (" + spMatches.size() + " kết quả). Vui lòng nhập tên khác hoặc đảm bảo tên duy nhất.");
                    continue;
                }
                vn.fpoly.backend_datn.Entity.SanPham sanPham = spMatches.get(0);

                java.math.BigDecimal giaGoc;
                java.math.BigDecimal giaKm;
                try { giaGoc = new java.math.BigDecimal(giaGocStr); } catch (Exception e) { errors.add("Lỗi dòng " + (i + 1) + ": Giá gốc không hợp lệ."); continue; }
                try { giaKm = new java.math.BigDecimal(giaKmStr); } catch (Exception e) { errors.add("Lỗi dòng " + (i + 1) + ": Giá khuyến mãi không hợp lệ."); continue; }
                if (giaGoc.compareTo(min) < 0 || giaGoc.compareTo(max) >= 0) { errors.add("Lỗi dòng " + (i + 1) + ": Giá gốc phải > 0 và < 10 tỷ."); continue; }
                if (giaKm.compareTo(min) < 0 || giaKm.compareTo(max) >= 0) { errors.add("Lỗi dòng " + (i + 1) + ": Giá khuyến mãi phải > 0 và < 10 tỷ."); continue; }

                vn.fpoly.backend_datn.Entity.MauSac ms = mauSacRepository.findByTenMauSac(tenMauSac).orElse(null);
                if (ms == null) { errors.add("Lỗi dòng " + (i + 1) + ": Không tìm thấy giá trị '" + tenMauSac + "' trong cột 'Màu sắc'."); continue; }
                vn.fpoly.backend_datn.Entity.DayDeo dd = dayDeoRepository.findByTenChatLieuDay(tenDayDeo).orElse(null);
                if (dd == null) { errors.add("Lỗi dòng " + (i + 1) + ": Không tìm thấy giá trị '" + tenDayDeo + "' trong cột 'Dây đeo'."); continue; }

                // Tạo SPCT
                vn.fpoly.backend_datn.Entity.SanPhamChiTiet spct = new vn.fpoly.backend_datn.Entity.SanPhamChiTiet();
                spct.setIdSanPham(sanPham);
                spct.setMaBienThe(generateMaBienThe());
                spct.setGiaGoc(giaGoc);
                spct.setGiaKhuyenMai(giaKm);
                spct.setMoTaChiTiet(moTa);
                spct.setIdMauSac(ms);
                spct.setIdDayDeo(dd);
                spct.setHinhAnhMacDinh(anhMacDinh);
                spct.setTrangThai("Còn hàng");
                spct.setNgayTao(LocalDateTime.now());
                spct.setNgayUpdate(LocalDateTime.now());
                sanPhamChiTietRepository.save(spct);
            } catch (Exception e) {
                errors.add("Lỗi dòng " + (i + 1) + " sheet Sản phẩm chi tiết: " + e.getMessage());
            }
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf((int) cell.getNumericCellValue());
            default:
                return "";
        }
    }

    private LocalDate getCellValueAsLocalDate(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();
                }
                return null;
            case STRING:
                try {
                    return LocalDate.parse(cell.getStringCellValue());
                } catch (Exception e) {
                    return null;
                }
            default:
                return null;
        }
    }

    private LocalDateTime getCellValueAsLocalDateTime(Cell cell) { return null; }

    private void writeListToHiddenColumn(Sheet hiddenSheet, int columnIndex, java.util.List<String> values) {
        for (int i = 0; i < values.size(); i++) {
            Row row = hiddenSheet.getRow(i);
            if (row == null) row = hiddenSheet.createRow(i);
            Cell cell = row.createCell(columnIndex);
            cell.setCellValue(values.get(i));
        }
    }

    private void createNamedRange(Workbook wb, String rangeName, String sheetName, int columnIndex, int size) {
        if (size == 0) {
            Name name = wb.createName();
            name.setNameName(rangeName);
            name.setRefersToFormula("'" + sheetName + "'!$A$1:$A$1");
            return;
        }
        String columnLetter = toExcelColumn(columnIndex);
        String refersTo = "'" + sheetName + "'!$" + columnLetter + "$1:$" + columnLetter + "$" + size;
        Name name = wb.createName();
        name.setNameName(rangeName);
        name.setRefersToFormula(refersTo);
    }

    private String toExcelColumn(int index) {
        // 0 -> A, 1 -> B, ..., 25 -> Z, 26 -> AA, ...
        StringBuilder sb = new StringBuilder();
        int i = index;
        while (i >= 0) {
            int rem = i % 26;
            sb.insert(0, (char)('A' + rem));
            i = (i / 26) - 1;
        }
        return sb.toString();
    }

    private void addDropdownValidation(DataValidationHelper helper, Sheet sheet, int firstRow, int lastRow, int columnIndex, String listName) {
        DataValidationConstraint constraint = helper.createFormulaListConstraint("=" + listName);
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, columnIndex, columnIndex);
        DataValidation validation = helper.createValidation(constraint, addressList);
        // Đảm bảo hiện mũi tên dropdown và chặn nhập ngoài danh sách
        validation.setSuppressDropDownArrow(false);
        validation.setShowErrorBox(true);
        validation.createErrorBox("Giá trị không hợp lệ", "Vui lòng chọn từ danh sách xổ xuống.");
        sheet.addValidationData(validation);
    }

    private int findHeaderIndex(Sheet sheet, String headerName, int fallbackIndex) {
        Row header = sheet.getRow(0);
        if (header != null) {
            short last = header.getLastCellNum();
            for (int c = 0; c < last; c++) {
                Cell cell = header.getCell(c);
                if (cell != null && headerName.equalsIgnoreCase(cell.getStringCellValue())) {
                    return c;
                }
            }
        }
        return fallbackIndex;
    }

    private String generateMaSanPham() {
        String base = "SP" + java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(java.time.LocalDateTime.now());
        String code = base;
        int attempt = 0;
        while (sanPhamRepository.findByMaSanPham(code).isPresent()) {
            attempt++;
            code = base + String.format("%02d", attempt % 100);
        }
        return code;
    }

    private String generateMaBienThe() {
        String base = "BT" + java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(java.time.LocalDateTime.now());
        String code = base;
        int attempt = 0;
        while (sanPhamChiTietRepository.findByMaBienThe(code).isPresent()) {
            attempt++;
            code = base + String.format("%02d", attempt % 100);
        }
        return code;
    }
} 