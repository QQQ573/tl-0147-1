package com.drill.subscription.service;

import com.drill.subscription.entity.*;
import com.drill.subscription.repository.*;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final DrillPackageRepository drillPackageRepository;
    private final CanvasRepository canvasRepository;
    private final UserRepository userRepository;
    private final ParcelRepository parcelRepository;

    public byte[] generateDrillManifest(String outTradeNo) throws IOException {
        Order order = orderRepository.findByOutTradeNo(outTradeNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        User user = userRepository.findById(order.getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        List<Parcel> parcels = parcelRepository.findByOrderId(order.getId());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        PdfFont font = PdfFontFactory.createFont("Helvetica");
        PdfFont boldFont = PdfFontFactory.createFont("Helvetica-Bold");

        document.setFont(font);

        Paragraph title = new Paragraph("大图分月贴 - 补钻清单")
                .setFont(boldFont)
                .setFontSize(20)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);

        Table headerTable = new Table(UnitValue.createPercentArray(new float[]{1, 3}));
        headerTable.setWidth(UnitValue.createPercentValue(100));
        headerTable.setMarginBottom(15);

        addHeaderCell(headerTable, "订单编号:", boldFont);
        addValueCell(headerTable, order.getOutTradeNo(), font);

        addHeaderCell(headerTable, "下单时间:", boldFont);
        addValueCell(headerTable, order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), font);

        addHeaderCell(headerTable, "支付状态:", boldFont);
        addValueCell(headerTable, formatOrderStatus(order.getStatus()), font);

        addHeaderCell(headerTable, "收货人:", boldFont);
        addValueCell(headerTable, user.getReceiverName(), font);

        addHeaderCell(headerTable, "联系电话:", boldFont);
        addValueCell(headerTable, user.getReceiverPhone(), font);

        addHeaderCell(headerTable, "收货地址:", boldFont);
        addValueCell(headerTable, user.getAddress(), font);

        if (!parcels.isEmpty()) {
            addHeaderCell(headerTable, "运单号:", boldFont);
            addValueCell(headerTable, parcels.get(0).getTrackingNo(), font);
        }

        document.add(headerTable);

        Paragraph sectionTitle = new Paragraph("补包明细")
                .setFont(boldFont)
                .setFontSize(14)
                .setMarginBottom(10);
        document.add(sectionTitle);

        Table packageTable = new Table(UnitValue.createPercentArray(new float[]{2, 3, 1.5f, 1.5f, 1.5f, 1.5f}));
        packageTable.setWidth(UnitValue.createPercentValue(100));

        addTableHeader(packageTable, "包号", boldFont);
        addTableHeader(packageTable, "画布名称", boldFont);
        addTableHeader(packageTable, "起始行", boldFont);
        addTableHeader(packageTable, "结束行", boldFont);
        addTableHeader(packageTable, "钻量(颗)", boldFont);
        addTableHeader(packageTable, "金额(元)", boldFont);

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalDrills = 0;

        for (OrderItem item : items) {
            DrillPackage pkg = drillPackageRepository.findById(item.getPackageId()).orElse(null);
            if (pkg == null) continue;

            Canvas canvas = canvasRepository.findById(pkg.getCanvasId()).orElse(null);
            String canvasName = canvas != null ? canvas.getCanvasName() : "未知";

            addTableCell(packageTable, pkg.getPackageNo(), font);
            addTableCell(packageTable, canvasName, font);
            addTableCell(packageTable, String.valueOf(pkg.getStartRow()), font);
            addTableCell(packageTable, String.valueOf(pkg.getEndRow()), font);
            addTableCell(packageTable, String.format("%,d", pkg.getDrillCount()), font);
            addTableCell(packageTable, pkg.getPrice().toString(), font);

            totalAmount = totalAmount.add(item.getPrice());
            totalDrills += pkg.getDrillCount();
        }

        Cell totalLabelCell = new Cell(1, 4)
                .add(new Paragraph("合计").setFont(boldFont).setTextAlignment(TextAlignment.RIGHT))
                .setBackgroundColor(new DeviceRgb(240, 240, 240));
        packageTable.addCell(totalLabelCell);

        Cell totalDrillCell = new Cell()
                .add(new Paragraph(String.format("%,d", totalDrills)).setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(240, 240, 240));
        packageTable.addCell(totalDrillCell);

        Cell totalPriceCell = new Cell()
                .add(new Paragraph(totalAmount.toString()).setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(240, 240, 240));
        packageTable.addCell(totalPriceCell);

        document.add(packageTable);

        Paragraph footer = new Paragraph("\n\n— 本清单由系统自动生成，如有疑问请联系客服 —")
                .setFont(font)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
        document.add(footer);

        document.close();
        return baos.toByteArray();
    }

    private void addHeaderCell(Table table, String text, PdfFont font) {
        Cell cell = new Cell()
                .add(new Paragraph(text).setFont(font))
                .setBackgroundColor(new DeviceRgb(245, 245, 245))
                .setPadding(5);
        table.addCell(cell);
    }

    private void addValueCell(Table table, String text, PdfFont font) {
        Cell cell = new Cell()
                .add(new Paragraph(text != null ? text : "").setFont(font))
                .setPadding(5);
        table.addCell(cell);
    }

    private void addTableHeader(Table table, String text, PdfFont font) {
        Cell cell = new Cell()
                .add(new Paragraph(text).setFont(font).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(new DeviceRgb(66, 133, 244))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(8);
        table.addCell(cell);
    }

    private void addTableCell(Table table, String text, PdfFont font) {
        Cell cell = new Cell()
                .add(new Paragraph(text != null ? text : "").setFont(font))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(6);
        table.addCell(cell);
    }

    private String formatOrderStatus(String status) {
        return switch (status) {
            case "PENDING" -> "待支付";
            case "PAID" -> "已支付";
            case "FAILED" -> "支付失败";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }
}
