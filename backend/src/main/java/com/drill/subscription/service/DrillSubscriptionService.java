package com.drill.subscription.service;

import com.drill.subscription.config.DrillConfig;
import com.drill.subscription.dto.*;
import com.drill.subscription.entity.*;
import com.drill.subscription.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DrillSubscriptionService {

    private final DrillConfig drillConfig;
    private final UserRepository userRepository;
    private final CanvasRepository canvasRepository;
    private final ProgressReportRepository progressReportRepository;
    private final DrillPackageRepository drillPackageRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ParcelRepository parcelRepository;
    private final PaymentCallbackRepository paymentCallbackRepository;

    public UserDTO getUserInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setReceiverName(user.getReceiverName());
        dto.setMaskedReceiverPhone(user.getMaskedReceiverPhone());
        dto.setAddress(user.getAddress());
        return dto;
    }

    @Transactional
    public Canvas bindCanvas(Long userId, BindCanvasRequest request) {
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        Optional<Canvas> existing = canvasRepository.findByCanvasCode(request.getCanvasCode());
        if (existing.isPresent()) {
            Canvas canvas = existing.get();
            if (canvas.getUserId() != null && !canvas.getUserId().equals(userId)) {
                throw new RuntimeException("该画布已被其他用户绑定");
            }
            canvas.setUserId(userId);
            canvas.setStatus("ACTIVE");
            canvas.setSubscribedAt(LocalDateTime.now());
            return canvasRepository.save(canvas);
        }

        Canvas canvas = new Canvas();
        canvas.setCanvasCode(request.getCanvasCode());
        canvas.setCanvasName(request.getCanvasName());
        canvas.setTotalRows(request.getTotalRows() != null ? request.getTotalRows() : 500);
        canvas.setUserId(userId);
        canvas.setStatus("ACTIVE");
        canvas.setSubscribedAt(LocalDateTime.now());
        return canvasRepository.save(canvas);
    }

    public List<CanvasProgressDTO> getUserCanvases(Long userId) {
        List<Canvas> canvases = canvasRepository.findByUserId(userId);
        List<CanvasProgressDTO> result = new ArrayList<>();
        for (Canvas canvas : canvases) {
            Integer maxRows = progressReportRepository.findMaxCompletedRowsByCanvasId(canvas.getId());
            Optional<ProgressReport> latest = progressReportRepository.findFirstByCanvasIdOrderByReportDateDesc(canvas.getId());
            LocalDate lastReportDate = latest.map(ProgressReport::getReportDate).orElse(null);
            result.add(CanvasProgressDTO.from(canvas, maxRows, lastReportDate));
        }
        return result;
    }

    @Transactional
    public ProgressReport reportProgress(Long userId, ProgressReportRequest request) {
        Canvas canvas = canvasRepository.findByCanvasCode(request.getCanvasCode())
                .orElseThrow(() -> new RuntimeException("画布不存在"));

        if (!canvas.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此画布");
        }

        Integer existingMax = progressReportRepository.findMaxCompletedRowsByCanvasId(canvas.getId());
        int currentMax = existingMax != null ? existingMax : 0;

        if (request.getCompletedRows() < currentMax) {
            throw new RuntimeException("上报行数不能小于当前已完成行数 " + currentMax);
        }

        if (request.getCompletedRows() > canvas.getTotalRows()) {
            throw new RuntimeException("上报行数不能超过画布总行数 " + canvas.getTotalRows());
        }

        ProgressReport report = new ProgressReport();
        report.setCanvasId(canvas.getId());
        report.setCompletedRows(request.getCompletedRows());
        report.setReportDate(LocalDate.now());
        report.setReportWeek(LocalDate.now().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
        progressReportRepository.save(report);

        generatePendingPackages(canvas);

        return report;
    }

    private void generatePendingPackages(Canvas canvas) {
        Integer completedRows = progressReportRepository.findMaxCompletedRowsByCanvasId(canvas.getId());
        int current = completedRows != null ? completedRows : 0;
        int rowsPerPkg = drillConfig.getRowsPerPackage();

        int lastGeneratedEnd = 0;
        List<DrillPackage> existingPkgs = drillPackageRepository.findByCanvasId(canvas.getId());
        for (DrillPackage pkg : existingPkgs) {
            if (pkg.getEndRow() > lastGeneratedEnd) {
                lastGeneratedEnd = pkg.getEndRow();
            }
        }

        int nextStart = Math.max(lastGeneratedEnd + 1, 1);

        while (nextStart <= current + rowsPerPkg && nextStart <= canvas.getTotalRows()) {
            int endRow = Math.min(nextStart + rowsPerPkg - 1, canvas.getTotalRows());
            int drillCount = (endRow - nextStart + 1) * drillConfig.getDrillsPerRow();

            DrillPackage pkg = new DrillPackage();
            pkg.setPackageNo("PKG-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            pkg.setCanvasId(canvas.getId());
            pkg.setStartRow(nextStart);
            pkg.setEndRow(endRow);
            pkg.setDrillCount(drillCount);
            pkg.setPrice(BigDecimal.valueOf(drillConfig.getPackagePrice()));
            pkg.setStatus("PENDING");
            drillPackageRepository.save(pkg);

            nextStart = endRow + 1;
        }
    }

    public List<DrillPackageDTO> getPendingPackages(Long userId) {
        List<Canvas> canvases = canvasRepository.findByUserId(userId);
        List<DrillPackageDTO> result = new ArrayList<>();
        for (Canvas canvas : canvases) {
            List<DrillPackage> pkgs = drillPackageRepository.findByCanvasIdAndStatus(canvas.getId(), "PENDING");
            for (DrillPackage pkg : pkgs) {
                result.add(DrillPackageDTO.from(pkg, canvas.getCanvasName()));
            }
        }
        return result;
    }

    public List<DrillPackageDTO> getAllPackages(Long userId) {
        List<Canvas> canvases = canvasRepository.findByUserId(userId);
        List<DrillPackageDTO> result = new ArrayList<>();
        for (Canvas canvas : canvases) {
            List<DrillPackage> pkgs = drillPackageRepository.findByCanvasId(canvas.getId());
            for (DrillPackage pkg : pkgs) {
                result.add(DrillPackageDTO.from(pkg, canvas.getCanvasName()));
            }
        }
        return result;
    }

    @Transactional
    public OrderDTO createOrder(Long userId, List<Long> packageIds) {
        if (packageIds == null || packageIds.isEmpty()) {
            throw new RuntimeException("请选择补包");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        List<DrillPackage> packages = drillPackageRepository.findByIdIn(packageIds);
        if (packages.size() != packageIds.size()) {
            throw new RuntimeException("部分补包不存在");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (DrillPackage pkg : packages) {
            if (!"PENDING".equals(pkg.getStatus())) {
                throw new RuntimeException("补包 " + pkg.getPackageNo() + " 状态异常");
            }
            Canvas canvas = canvasRepository.findById(pkg.getCanvasId()).orElse(null);
            if (canvas == null || !canvas.getUserId().equals(userId)) {
                throw new RuntimeException("无权购买此补包");
            }
            total = total.add(pkg.getPrice());
        }

        Order order = new Order();
        order.setOutTradeNo("ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        order = orderRepository.save(order);

        for (DrillPackage pkg : packages) {
            pkg.setStatus("ORDERED");
            drillPackageRepository.save(pkg);

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setPackageId(pkg.getId());
            item.setPrice(pkg.getPrice());
            orderItemRepository.save(item);
        }

        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOutTradeNo(order.getOutTradeNo());
        dto.setUserId(order.getUserId());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }

    @Transactional
    public synchronized boolean handlePaymentCallback(PaymentCallbackRequest request) {
        if (paymentCallbackRepository.existsByOutTradeNo(request.getOutTradeNo())) {
            log.info("支付回调已处理，幂等返回: out_trade_no={}", request.getOutTradeNo());
            return true;
        }

        PaymentCallback callback = new PaymentCallback();
        callback.setOutTradeNo(request.getOutTradeNo());
        callback.setCallbackData(request.toString());
        paymentCallbackRepository.save(callback);

        Order order = orderRepository.findByOutTradeNo(request.getOutTradeNo())
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!"TRADE_SUCCESS".equals(request.getTradeStatus()) && !"SUCCESS".equals(request.getTradeStatus())) {
            order.setStatus("FAILED");
            orderRepository.save(order);
            return false;
        }

        if ("PAID".equals(order.getStatus())) {
            return true;
        }

        order.setStatus("PAID");
        order.setPaidAt(LocalDateTime.now());
        orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            Optional<DrillPackage> pkgOpt = drillPackageRepository.findById(item.getPackageId());
            pkgOpt.ifPresent(pkg -> {
                pkg.setStatus("SHIPPING");
                drillPackageRepository.save(pkg);
            });
        }

        Parcel parcel = new Parcel();
        parcel.setTrackingNo("SF" + System.currentTimeMillis());
        parcel.setOrderId(order.getId());
        parcel.setStatus("SHIPPED");
        parcel.setShippedAt(LocalDateTime.now());
        parcelRepository.save(parcel);

        log.info("支付成功，订单已发货: out_trade_no={}, tracking_no={}",
                request.getOutTradeNo(), parcel.getTrackingNo());
        return true;
    }

    public List<NextPackagePreview> getNextPackagePreviews(Long userId) {
        List<Canvas> canvases = canvasRepository.findByUserIdAndStatus(userId, "ACTIVE");
        List<NextPackagePreview> result = new ArrayList<>();
        int rowsPerPkg = drillConfig.getRowsPerPackage();

        for (Canvas canvas : canvases) {
            Integer completedRows = progressReportRepository.findMaxCompletedRowsByCanvasId(canvas.getId());
            int current = completedRows != null ? completedRows : 0;

            if (current >= canvas.getTotalRows()) {
                continue;
            }

            int nextStart = current + 1;
            int nextEnd = Math.min(nextStart + rowsPerPkg - 1, canvas.getTotalRows());
            int drillCount = (nextEnd - nextStart + 1) * drillConfig.getDrillsPerRow();

            result.add(new NextPackagePreview(
                    canvas.getId(),
                    canvas.getCanvasCode(),
                    canvas.getCanvasName(),
                    nextStart,
                    nextEnd,
                    drillCount,
                    LocalDate.now().plusDays(drillConfig.getNextPackageDaysAhead())
            ));
        }
        return result;
    }

    @Transactional
    public void cancelSubscription(Long userId, Long canvasId) {
        List<String> inTransitStatuses = List.of("PROCESSING", "SHIPPED");
        List<Parcel> inTransit = parcelRepository.findInTransitByUserId(userId, inTransitStatuses);

        if (!inTransit.isEmpty()) {
            throw new RuntimeException("存在在途包裹，无法取消订阅，请等待包裹签收后再操作");
        }

        Canvas canvas = canvasRepository.findById(canvasId)
                .orElseThrow(() -> new RuntimeException("画布不存在"));

        if (!canvas.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此画布");
        }

        canvas.setStatus("CANCELLED");
        canvasRepository.save(canvas);
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
