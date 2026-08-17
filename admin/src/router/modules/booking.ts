import { Layout } from '@/utils/routerHelper'

/**
 * 企业管理后台路由。登录后侧边栏可见；权限按钮由 system_menu 5100–5125 控制。
 */
const bookingRouter: AppRouteRecordRaw[] = [
  {
    path: '/booking',
    component: Layout,
    name: 'Booking',
    meta: {
      title: '门店经营',
      icon: 'ep:office-building',
      alwaysShow: true
    },
    children: [
      {
        path: 'merchant',
        component: () => import('@/views/booking/merchant/index.vue'),
        name: 'BookingMerchant',
        meta: { title: '商户管理', icon: 'ep:office-building', noCache: true }
      },
      {
        path: 'shop',
        component: () => import('@/views/booking/shop/index.vue'),
        name: 'BookingShop',
        meta: { title: '店铺管理', icon: 'ep:shop', noCache: true }
      },
      {
        path: 'tenant',
        component: () => import('@/views/booking/tenant/index.vue'),
        name: 'BookingMerchantTenant',
        meta: { title: '企业信息(旧)', icon: 'ep:warning', noCache: true, hidden: true }
      },
      {
        path: 'room',
        component: () => import('@/views/booking/room/index.vue'),
        name: 'BookingMerchantRoom',
        meta: { title: '房间管理', icon: 'ep:house', noCache: true }
      },
      {
        path: 'order',
        component: () => import('@/views/booking/order/index.vue'),
        name: 'BookingMerchantOrder',
        meta: { title: '订单管理', icon: 'ep:list', noCache: true }
      },
      {
        path: 'device',
        component: () => import('@/views/booking/device/index.vue'),
        name: 'BookingMerchantDevice',
        meta: { title: '设备管理', icon: 'ep:cpu', noCache: true }
      },
      {
        path: 'point',
        component: () => import('@/views/booking/point/index.vue'),
        name: 'BookingMerchantPoint',
        meta: { title: '会员积分', icon: 'ep:coin', noCache: true }
      },
      {
        path: 'sms',
        component: () => import('@/views/booking/sms/index.vue'),
        name: 'BookingMerchantSms',
        meta: { title: '短信记录', icon: 'ep:message', noCache: true }
      },
      {
        path: 'cs',
        component: () => import('@/views/booking/cs/index.vue'),
        name: 'BookingMerchantCs',
        meta: { title: '客服会话', icon: 'ep:chat-dot-round', noCache: true }
      }
    ]
  }
]

export default bookingRouter
