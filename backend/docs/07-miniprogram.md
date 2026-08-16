# 07 · 微信小程序设计

## 1. 产品形态

单一小程序承载 **多商户多店**：

- 平台入口页：输入 / 扫码入口码
- **店铺主页**：`pages/shop/home?code={shopCode}`（主入口）
- **商户选店**：`pages/merchant/shops?code={merchantCode}`
- 兼容旧路径：`pages/tenant/home?code=` → 重定向店铺主页

```
扫码/分享
   │
   ├─ shopCode ──► pages/shop/home ──GET /booking/shop/home──► 渲染品牌、公告、房间
   └─ merchantCode ► pages/merchant/shops ──GET /booking/merchant/shops──► 选店
   │
   ├─► pages/room/detail?id=
   ├─► pages/order/create
   ├─► pages/order/pay
   ├─► pages/order/detail（开闸）
   └─► pages/cs/chat
```

## 2. 页面结构

```
booking/src/
├── pages/
│   ├── index/              # 平台首页（入口码解析）
│   ├── shop/
│   │   └── home            # 店铺主页 ★
│   ├── merchant/
│   │   └── shops           # 商户选店
│   ├── tenant/
│   │   └── home            # 兼容旧路径（redirect）
│   ├── room/
│   │   └── detail
│   ├── order/
│   ├── member/
│   ├── cs/
│   └── user/
└── store/shop.js           # current shopCode
```

## 3. 店铺主页（核心）

### 3.1 进入参数

| 参数 | 来源 | 说明 |
|------|------|------|
| code | query | `shopCode`（兼容旧企业码） |
| scene | 扫码 | 短链 scene 解析出 code |

### 3.2 数据依赖

1. 写入全局 `shopCode`
2. `GET /app-api/booking/shop/home?code=`
3. 按 `shop.status` 分支：OPEN / CLOSED / 未开业(20002) / 租户停用(20009)

### 3.3 展示区块（建议）

| 区块 | 数据字段 |
|------|----------|
| 顶栏品牌 | name, logoUrl |
| Banner | home.banners |
| 公告 | home.notice / businessHours |
| 房间列表 | rooms[] |
| 底部 | 客服入口（csEnabled）、联系电话 |

**不做**本地写死店铺文案；换店只换 `code`。

### 3.4 分享

```js
onShareAppMessage() {
  return {
    title: this.shop.name,
    path: `pages/shop/home?code=${this.shop.code}`,
    imageUrl: this.shop.logoUrl
  }
}
```

开业接口返回的 `miniProgramPath` 即用于生成门店码。

## 4. 预约下单交互

1. 房间详情拉 `availability`
2. 用户选择连续时段（或多个 slot）
3. 确认页展示原价 / 会员价 / 积分抵扣
4. `POST /orders/create`（带 `Idempotency-Key`，Body JSON）
5. `POST /payments/prepay` → `wx.requestPayment`
6. 支付成功跳转订单详情；失败可重新支付（订单仍 CREATED 且未过期）

## 5. 开闸交互

订单详情页：

- 状态 `PAID` 且当前时间 ∈ [startAt, endAt]：显示「开启电源」
- 调用 `POST /orders/start`（Body：`{ "orderId": "..." }`）
- 成功：展示「电源已开」；失败按错误码提示（`26002` 设备离线等）并引导联系客服
- 状态 `IN_USE`：显示「结束使用」→ `finish`

安全：按钮仅订单本人可见；防重复点击（请求中 disable）。

## 6. 请求封装约定

仅使用 **GET** 与 **POST**；POST 写操作 Body 必须为 JSON（`Content-Type: application/json`）。

```js
// utils/request.js 伪代码
function request({ url, method = 'GET', data }) {
  const isPost = method.toUpperCase() === 'POST'
  return wx.request({
    url: BASE + url,
    method: isPost ? 'POST' : 'GET',
    data: isPost ? data : data, // GET 时 data 作为 query；POST 时作为 JSON body
    header: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
      'X-Tenant-Code': getTenantCode(),
      'X-Client': 'miniapp',
      'X-Request-Id': uuid(),
      ...(isPost && data?.idempotencyKey ? { 'Idempotency-Key': data.idempotencyKey } : {})
    }
  }).then(res => {
    if (res.statusCode === 401) return reLogin()
    const body = res.data
    if (body.code !== 0) {
      wx.showToast({ title: body.message, icon: 'none' })
      return Promise.reject(body)
    }
    return body.data
  })
}

// GET 示例
request({ url: '/api/v1/tenant/home', data: { code: tenantCode } })
// POST 示例 — JSON body
request({ url: '/api/v1/orders/create', method: 'POST', data: { roomId, startAt, endAt } })
```

## 7. 登录时机

- 静默：进企业主页可先不登录（只读）
- 强制登录点：下单、支付、开闸、会员、客服发消息
- `wx-login` 时可带当前 `tenantCode`，便于静默建会员

## 8. 订阅消息（建议）

支付成功后申请订阅：

- 预约开始提醒
- 订单取消/退款通知
- 开闸失败通知（可选）

模板与后端短信场景互补。

## 9. 与后端契约检查清单

- [ ] 主页只依赖 `code`，不依赖本地企业配置包
- [ ] 所有金额按分展示时 `/100` 并四舍五入到分
- [ ] 枚举状态与 [03](03-database.md) / [05](05-api-convention.md) 一致
- [ ] 开业后二维码 path 与文档 `miniProgramPath` 一致
- [ ] Token 过期统一跳转登录，不丢当前 `tenantCode`
