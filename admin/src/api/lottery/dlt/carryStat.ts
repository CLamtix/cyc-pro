import request from '@/config/axios'

export interface DltNumberCarryItemVO {
  number: number
  count: number
}

export interface DltNumberCarryStatVO {
  id: number
  mainNumber: number
  zoneType: string
  carryCountJson: Record<string, number>
  carrySortedJson: DltNumberCarryItemVO[]
}

export interface DltNumberCarryStatPageReqVO extends PageParam {
  mainNumber?: number
  zoneType?: string
}

export interface DltNumberCarryStatComputeRespVO {
  pairCount: number
  rowCount: number
  durationMs: number
}

// 重新计算号码带出统计
export const computeDltCarryStat = () => {
  return request.post<DltNumberCarryStatComputeRespVO>({ url: '/lottery/dlt-carry-stat/compute' })
}

// 查询号码带出统计分页
export const getDltCarryStatPage = (params: DltNumberCarryStatPageReqVO) => {
  return request.get({ url: '/lottery/dlt-carry-stat/page', params })
}

// 查询全部号码带出统计
export const getDltCarryStatList = () => {
  return request.get<DltNumberCarryStatVO[]>({ url: '/lottery/dlt-carry-stat/list' })
}
