package com.drill.subscription.controller;

import com.drill.subscription.dto.*;
import com.drill.subscription.entity.Canvas;
import com.drill.subscription.entity.Order;
import com.drill.subscription.entity.ProgressReport;
import com.drill.subscription.service.DrillSubscriptionService;
import com.drill.subscription.service.PdfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "补钻订阅", description = "大图分月贴补钻订阅相关接口")
@RestController
@RequestMapping("/drill")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DrillController {

    private final DrillSubscriptionService drillService;
    private final PdfService pdfService;

    private static final Long DEMO_USER_ID = 1L;

    @Operation(summary = "获取用户信息")
    @GetMapping("/user")
    public ApiResponse<UserDTO> getUserInfo() {
        return ApiResponse.success(drillService.getUserInfo(DEMO_USER_ID));
    }

    @Operation(summary = "绑定画布")
    @PostMapping("/canvas/bind")
    public ApiResponse<Canvas> bindCanvas(@Valid @RequestBody BindCanvasRequest request) {
        return ApiResponse.success(drillService.bindCanvas(DEMO_USER_ID, request));
    }

    @Operation(summary = "获取用户画布列表及进度")
    @GetMapping("/canvas/list")
    public ApiResponse<List<CanvasProgressDTO>> getCanvases() {
        return ApiResponse.success(drillService.getUserCanvases(DEMO_USER_ID));
    }

    @Operation(summary = "上报每周完成行数")
    @PostMapping("/progress/report")
    public ApiResponse<ProgressReport> reportProgress(@Valid @RequestBody ProgressReportRequest request) {
        return ApiResponse.success(drillService.reportProgress(DEMO_USER_ID, request));
    }

    @Operation(summary = "获取待支付补包列表（购物车）")
    @GetMapping("/packages/pending")
    public ApiResponse<List<DrillPackageDTO>> getPendingPackages() {
        return ApiResponse.success(drillService.getPendingPackages(DEMO_USER_ID));
    }

    @Operation(summary = "获取所有补包记录")
    @GetMapping("/packages/all")
    public ApiResponse<List<DrillPackageDTO>> getAllPackages() {
        return ApiResponse.success(drillService.getAllPackages(DEMO_USER_ID));
    }

    @Operation(summary = "创建订单（结算购物车）")
    @PostMapping("/order/create")
    public ApiResponse<OrderDTO> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Long userId = request.getUserId() != null ? request.getUserId() : DEMO_USER_ID;
        return ApiResponse.success(drillService.createOrder(userId, request.getPackageIds()));
    }

    @Operation(summary = "获取用户订单列表")
    @GetMapping("/order/list")
    public ApiResponse<List<Order>> getOrders() {
        return ApiResponse.success(drillService.getUserOrders(DEMO_USER_ID));
    }

    @Operation(summary = "模拟支付回调（幂等）")
    @PostMapping("/payment/callback")
    public ApiResponse<String> paymentCallback(@RequestBody PaymentCallbackRequest request) {
        boolean success = drillService.handlePaymentCallback(request);
        return success ? ApiResponse.success("SUCCESS") : ApiResponse.error(500, "支付处理失败");
    }

    @Operation(summary = "获取下次预计补包预览（账户页）")
    @GetMapping("/next-packages")
    public ApiResponse<List<NextPackagePreview>> getNextPackagePreviews() {
        return ApiResponse.success(drillService.getNextPackagePreviews(DEMO_USER_ID));
    }

    @Operation(summary = "取消画布订阅（需校验在途包裹）")
    @PostMapping("/canvas/{canvasId}/cancel")
    public ApiResponse<String> cancelSubscription(@PathVariable Long canvasId) {
        drillService.cancelSubscription(DEMO_USER_ID, canvasId);
        return ApiResponse.success("订阅已取消");
    }

    @Operation(summary = "下载补钻清单 PDF")
    @GetMapping("/pdf/manifest/{outTradeNo}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable String outTradeNo) throws IOException {
        byte[] pdfBytes = pdfService.generateDrillManifest(outTradeNo);
        String filename = URLEncoder.encode("补钻清单_" + outTradeNo + ".pdf", StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
