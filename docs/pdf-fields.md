# PDF 补钻清单字段说明

## 文档概述
PDF 文件由后端使用 **iText 8** 生成，文件名格式：`补钻清单_{outTradeNo}.pdf`

接口路径：`GET /api/drill/pdf/manifest/{outTradeNo}`

---

## 文档结构

### 1. 标题区
| 内容 | 样式 |
|------|------|
| "大图分月贴 - 补钻清单" | 字体 Helvetica-Bold，20号，居中 |

---

### 2. 订单头信息表（2列）
| 字段标签 | 对应数据源 | 说明 |
|----------|------------|------|
| 订单编号 | `orders.out_trade_no` | 唯一订单号，格式 ORD-{timestamp}-{random} |
| 下单时间 | `orders.created_at` | 格式 yyyy-MM-dd HH:mm:ss |
| 支付状态 | `orders.status` | 中文映射：PENDING=待支付, PAID=已支付, FAILED=支付失败, CANCELLED=已取消 |
| 收货人 | `users.receiver_name` | |
| 联系电话 | `users.receiver_phone` | **注意：** PDF 内为完整手机号（用于发货），API 层脱敏返回 |
| 收货地址 | `users.address` | |
| 运单号 | `parcels.tracking_no` | 仅支付成功后存在，格式 SF + 时间戳 |

---

### 3. 补包明细表（6列）
| 列标题 | 对应数据源 | 格式/说明 |
|--------|------------|-----------|
| 包号 | `drill_packages.package_no` | 格式 PKG-{timestamp}-{random6} |
| 画布名称 | `canvases.canvas_name` | 通过 drill_packages.canvas_id 关联 |
| 起始行 | `drill_packages.start_row` | 整数 |
| 结束行 | `drill_packages.end_row` | 整数 |
| 钻量(颗) | `drill_packages.drill_count` | 千分位格式化，如 `50,000` |
| 金额(元) | `drill_packages.price` | 保留 2 位小数的 BigDecima |

---

### 4. 合计行
合并前 4 列显示"合计"，后两列分别为：
| 列 | 计算方式 |
|----|----------|
| 总钻量 | 所有补包 drill_count 之和，千分位格式化 |
| 总金额 | 所有订单项 price 之和（使用 order_items.price 确保与订单一致） |

---

### 5. 页脚
`— 本清单由系统自动生成，如有疑问请联系客服 —`

样式：10号灰色字体，居中。

---

## 配色方案

| 用途 | RGB |
|------|-----|
| 表头背景 | (66, 133, 244) 蓝色 |
| 表头文字 | (255, 255, 255) 白色 |
| 合计行背景 | (240, 240, 240) 浅灰 |
| 头信息标签背景 | (245, 245, 245) 浅灰 |

---

## 生成类与依赖

**生成类：** `com.drill.subscription.service.PdfService`

**Maven 依赖：**
```xml
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext-core</artifactId>
    <version>8.0.4</version>
    <type>pom</type>
</dependency>
```

**核心方法：** `byte[] generateDrillManifest(String outTradeNo)`

返回值为 PDF 二进制字节数组，Controller 层设置正确的 HTTP 头后写入响应。

---

## 隐私保护说明

1. **API 层**：`/api/drill/user` 和 `/api/drill/next-packages` 等接口返回的手机号均经过脱敏处理（中间 4 位替换为 `****`），脱敏逻辑在 `User.getMaskedReceiverPhone()` 方法中实现。
2. **PDF 层**：补钻清单 PDF 内包含完整收货手机号，因为该文件用于库房实际发货使用，下载接口与订单绑定，仅允许订单所属用户下载。
