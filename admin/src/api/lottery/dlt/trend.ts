import request from '@/config/axios'

export interface DltTrendRowVO {
  lotteryDrawNum: string
  lotteryDrawTime: string
  redNumbers: number[]
  blueNumbers: number[]
}

export interface DltTrendListReqVO {
  limit?: number
}

// 查询大乐透走势图
export const getDltTrendList = (params?: DltTrendListReqVO) => {
  return request.get<DltTrendRowVO[]>({ url: '/lottery/dlt-trend/list', params })
}
