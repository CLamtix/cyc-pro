# 07 · 微信小程序设计

## 1. 产品形态

单一小程序承载 **多企业**：

- 平台入口页：附近企业 / 搜索 / 扫码进入
- **企业主页**：`pages/tenant/home?code={tenantCode}`（开业后生成的「企业小程序主页」，本质是子页面 + 后端数据）
- 用户通过分享卡片、门店二维码、公众号菜单跳转到该 path

```
扫码/分享
   │
   ▼
pages/tenant/home?code=xxx  ──GET /tenant/home──► 渲染品牌、公告、房间
   │
   ├─► pages/room/detail?id=
   ├─► pages/order/create
   ├─► pages/order/pay
   ├─► pages/order/detail（开闸）
   └─► pages/cs/chat
```

## 2. 页面结构

```
miniapp/
├── pages/
│   ├── index/              # 平台首页（可选）
│   ├── tenant/
│   │   └── home            # 企业主页 ★
│   ├── room/
│   │   ├── list            # 可并入 home
│   │   └── detail          # 房间详情 + 选时段
│   ├── order/
│   │   ├── create          # 确认订单
│   │   ├── pay             # 拉起支付
│   │   ├── list            # 我的订单
│   │   └── detail          # 订单详情 / 开闸 / 客服
│   ├── member/
│   │   └── index           # 会员与积分
│   ├── cs/
│   │   └── chat            # 客服会话
│   └── user/
│       └── index           # 个人中心
├── package-merchant/       # 可选：员工核销端分包
└── utils/request.js        # 统一请求封装
```

`app.json` 中为企业主页配置分享与扫码合法 path。

## 3. 企业主页（核心）

### 3.1 进入参数

| 参数 | 来源 | 说明 |
|------|------|------|
| code | query | `tenantCode`，必填 |
| scene | 扫码 | 短链 scene 解析出 code |

### 3.2 数据依赖

页面 `onLoad` → `onShow`：

1. 写入全局 `currentTenantCode`
2. `GET /api/v1/tenant/home?code=`
3. 按 `tenant.status` 分支 UI：
   - `OPEN`：正常展示
   - `CLOSED`：歇业公告，禁用下单
   - 其他 / 错误码 `20002`：未开业占位页

### 3.3 展示区块（建议）

| 区块 | 数据字段 |
|------|----------|
| 顶栏品牌 | name, logoUrl |
| Banner | home.banners |
| 公告 | home.notice / businessHours |
| 房间列表 | rooms[] |
| 底部 | 客服入口（csEnabled）、联系电话 |

**不做**本地写死企业文案；换企业只换 `code`。

### 3.4 分享

```js
onShareAppMessage() {
  return {
    title: this.tenant.name,
    path: `pages/tenant/home?code=${this.tenant.code}`,
    imageUrl: this.tenant.logoUrl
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
