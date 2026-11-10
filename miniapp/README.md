# miniapp

房间预约 C 端：uni-app（Vue3 + Vite）多端项目，主打微信小程序。

## 技术栈

- uni-app + Vue 3（Options / Composition 均可）
- Vite
- Pinia
- SCSS

## 目录结构

```
src/
├── api/              # 接口定义（按业务模块拆分）
├── components/       # 通用组件（bk-*，easycom 自动引入）
├── config/           # 环境与常量
├── pages/            # 页面
├── store/            # Pinia stores
├── styles/           # 全局样式
├── utils/            # 工具（request / storage 等）
├── App.vue
├── main.js
├── manifest.json
├── pages.json
└── uni.scss
```

## 开发

```bash
pnpm install

# 微信小程序
pnpm dev:mp-weixin

# H5
pnpm dev:h5
```

微信开发者工具导入目录：`dist/dev/mp-weixin`。

## 约定

- 组件前缀 `bk-`，通过 easycom 自动注册
- 请求封装见 `src/utils/request.js`，统一响应 `{ code, message, data }`，`code === 0` 为成功
- Token 存本地，请求自动带 `Authorization: Bearer <token>`
