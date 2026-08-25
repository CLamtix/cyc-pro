import request from '@/config/axios'

/** 定时任务类型 */
export interface ScheduledJobTypeVO {
  type: string
  name: string
}

/** 获得定时任务类型列表 */
export const getScheduledJobTypes = () => {
  return request.get<ScheduledJobTypeVO[]>({ url: '/infra/scheduled-job/types' })
}

/** 手动触发定时任务（超时 60s） */
export const triggerScheduledJob = (data: { jobType: string }) => {
  return request.post<boolean>({
    url: '/infra/scheduled-job/trigger',
    data,
    timeout: 60000
  })
}
