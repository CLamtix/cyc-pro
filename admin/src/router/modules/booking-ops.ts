import { Layout } from '@/utils/routerHelper'

/**
 * 平台运营后台路由。租户 CRUD 仍走 system 租户管理；此处仅 booking 扩展。
 * 权限按钮由 system_menu 5200+ 控制。
 */
const bookingOpsRouter: AppRouteRecordRaw[] = [
  {
    path: '/booking-ops',
    component: Layout,
    name: 'BookingOps',
    meta: {
      title: '运营后台',
      icon: 'ep:monitor',
      alwaysShow: true
    },
    children: [
      {
        path: 'shop',
        component: () => import('@/views/booking/ops/shop/index.vue'),
        name: 'BookingOpsShop',
        meta: { title: '店铺巡检', icon: 'ep:shop', noCache: true }
      },
      {
        path: 'tenant',
        component: () => import('@/views/booking/ops/tenant/index.vue'),
        name: 'BookingOpsTenant',
        meta: { title: '企业管理(旧)', icon: 'ep:office-building', noCache: true, hidden: true }
      },
      {
        path: 'order',
        component: () => import('@/views/booking/ops/order/index.vue'),
        name: 'BookingOpsOrder',
        meta: { title: '订单巡检', icon: 'ep:search', noCache: true }
      }
    ]
  }
]

export default bookingOpsRouter
