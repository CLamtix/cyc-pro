import request from '@/config/axios'

export interface DltDrawNumberVO {
  red1: number
  red2: number
  red3: number
  red4: number
  red5: number
  blue1: number
  blue2: number
}

export interface DltPrizeLevelVO {
  prizeLevel: string
  sort: number
  groupCode: string
  stakeCount: number
  stakeAmount: number
  totalPrizeAmount: number
  lotteryCondition: string
}

export interface DltDrawVO {
  id: number
  lotteryDrawNum: string
  lotteryDrawTime: string
  lotteryDrawStatus: number
  lotteryGameName: string
  totalSaleAmount: number
  poolBalance: number
  poolBalanceAfterdraw: number
  drawPdfUrl: string
  naturalSortNumbers?: DltDrawNumberVO
  drawOrderNumbers?: DltDrawNumberVO
  prizeLevelList?: DltPrizeLevelVO[]
}

export interface DltDrawPageReqVO extends PageParam {
  lotteryDrawNum?: string
  lotteryDrawTime?: string[]
}

// 查询大乐透开奖分页
export const getDltDrawPage = (params: DltDrawPageReqVO) => {
  return request.get({ url: '/lottery/dlt-draw/page', params })
}

// 查询大乐透开奖详情
export const getDltDraw = (id: number) => {
  return request.get({ url: '/lottery/dlt-draw/get', params: { id } })
}

export interface DltDrawImportRespVO {
  totalCount: number
  createCount: number
  updateCount: number
  failureCount: number
  durationMs: number
  failureDrawNums: Record<string, string>
}

// 从 JSON 文件导入
export const importDltDrawJson = (filePath: string) => {
  return request.post<DltDrawImportRespVO>({ url: '/lottery/dlt-draw/import-json', data: { filePath } })
}
