/**
 * 预约业务文件目录约定（与后端 ReservationFilePaths 一致）
 *
 * 前端上传 → reservation/temp/...
 * 表单落库 → reservation/{tenantCode}/...（由后端 promote）
 */
export const RESERVATION_TEMP_DIRECTORY = 'reservation/temp'
