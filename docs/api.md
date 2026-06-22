# 接口文档

所有接口均以 `/api` 为前缀，返回格式统一为：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 1. 用户信息

### GET `/api/drill/user`

获取当前用户信息（演示环境使用固定用户 ID=1）。

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "username": "demo_user",
    "receiverName": "张三",
    "maskedReceiverPhone": "138****8000",
    "address": "上海市浦东新区张江高科技园区"
  }
}
```

**字段说明：**
| 字段 | 类型 | 说明 |
|------|------|------|
| maskedReceiverPhone | string | 脱敏手机号，中间4位打码 |

---

## 2. 画布管理

### POST `/api/drill/canvas/bind`

绑定画布编号到用户。

**请求体：**
```json
{
  "canvasCode": "CV-2024-003",
  "canvasName": "清明上河图",
  "totalRows": 500
}
```

### GET `/api/drill/canvas/list`

获取用户画布列表及进度。

**响应示例：**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "canvasCode": "CV-2024-001",
      "canvasName": "富春山居图（全卷）",
      "totalRows": 500,
      "completedRows": 120,
      "progressPercent": 24.0,
      "lastReportDate": "2024-06-20",
      "status": "ACTIVE"
    }
  ]
}
```

### POST `/api/drill/canvas/{canvasId}/cancel`

取消画布订阅。**重要：** 存在在途包裹（状态为 PROCESSING/SHIPPED）时会拒绝并返回错误。

**错误响应：**
```json
{
  "code": 400,
  "message": "存在在途包裹，无法取消订阅，请等待包裹签收后再操作"
}
```

---

## 3. 进度上报

### POST `/api/drill/progress/report`

每周上报完成行数，系统自动计算应补钻包。

**请求体：**
```json
{
  "canvasCode": "CV-2024-001",
  "completedRows": 120
}
```

**业务规则：**
- 上报行数不能小于当前已完成最大行数
- 上报行数不能超过画布总行数
- 每完成 50 行（可配置）自动生成一个 PENDING 状态的补钻包

---

## 4. 补包购物车

### GET `/api/drill/packages/pending`

获取待支付补包列表（购物车）。

**响应示例：**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "packageNo": "PKG-1719000000-ABC123",
      "canvasId": 1,
      "canvasName": "富春山居图（全卷）",
      "startRow": 1,
      "endRow": 50,
      "drillCount": 50000,
      "price": 9.90,
      "status": "PENDING"
    }
  ]
}
```

### GET `/api/drill/packages/all`

获取所有补包记录（包含历史）。

---

## 5. 订单与支付

### POST `/api/drill/order/create`

创建订单（结算购物车）。

**请求体：**
```json
{
  "packageIds": [1, 2, 3]
}
```

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "outTradeNo": "ORD-1719000000-A1B2C3D4",
    "userId": 1,
    "totalAmount": 29.70,
    "status": "PENDING",
    "createdAt": "2024-06-22T10:00:00"
  }
}
```

### GET `/api/drill/order/list`

获取用户订单列表。

### POST `/api/drill/payment/callback`

模拟支付回调（**幂等接口**）。

**请求体：**
```json
{
  "outTradeNo": "ORD-1719000000-A1B2C3D4",
  "tradeStatus": "TRADE_SUCCESS",
  "totalAmount": "29.70",
  "buyerId": "user_001"
}
```

**幂等保障：**
- 数据库 `payment_callbacks.out_trade_no` 字段设为唯一索引
- 处理前先查询是否已存在该 `out_trade_no`，存在则直接返回成功
- 整个回调处理使用 `@Transactional` 和 `synchronized` 双重保障

**支付成功后触发的操作：**
1. 订单状态更新为 `PAID`
2. 关联补包状态更新为 `SHIPPING`
3. 自动生成发货包裹（运单号 SF + 时间戳）

---

## 6. 账户页预览

### GET `/api/drill/next-packages`

获取下次预计补包预览（不暴露敏感信息）。

**响应示例：**
```json
{
  "code": 200,
  "data": [
    {
      "canvasId": 1,
      "canvasCode": "CV-2024-001",
      "canvasName": "富春山居图（全卷）",
      "nextStartRow": 151,
      "nextEndRow": 200,
      "estimatedDrillCount": 50000,
      "estimatedShipDate": "2024-06-25"
    }
  ]
}
```

---

## 7. PDF 下载

### GET `/api/drill/pdf/manifest/{outTradeNo}`

下载补钻清单 PDF 文件。

Content-Type: `application/pdf`
Content-Disposition: `attachment; filename="补钻清单_ORD-xxx.pdf"`

详见 [PDF 字段说明](./pdf-fields.md)。

---

## 状态枚举

| 实体 | 状态值 | 含义 |
|------|--------|------|
| Canvas | ACTIVE | 订阅中 |
| Canvas | CANCELLED | 已取消 |
| DrillPackage | PENDING | 待支付 |
| DrillPackage | ORDERED | 已下单 |
| DrillPackage | SHIPPING | 已发货 |
| DrillPackage | DELIVERED | 已签收 |
| Order | PENDING | 待支付 |
| Order | PAID | 已支付 |
| Order | FAILED | 支付失败 |
| Order | CANCELLED | 已取消 |
| Parcel | PROCESSING | 待发货 |
| Parcel | SHIPPED | 运输中 |
| Parcel | DELIVERED | 已签收 |
