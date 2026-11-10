/**
 * 房间预约业务模块。
 * <p>
 * 包结构约定：
 * <ul>
 *     <li>{@code controller.admin} — 管理端 API，前缀 {@code /admin-api/booking}</li>
 *     <li>{@code controller.app} — C 端 API，前缀 {@code /app-api/booking}</li>
 *     <li>{@code service} — 业务逻辑</li>
 *     <li>{@code dal.dataobject} / {@code dal.mysql} — 持久层</li>
 *     <li>{@code job} — 定时任务（超时关单、自动开闸等）</li>
 *     <li>{@code convert} — MapStruct 转换</li>
 * </ul>
 */
package cn.iocoder.yudao.module.booking;
