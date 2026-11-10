package cn.iocoder.yudao.module.booking.app.controller.room.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * C 端 - 某日可约时段 Response VO
 */
@Schema(description = "C 端 - 房间可约时段 Response VO")
@Data
public class AppRoomAvailabilityRespVO {

    @Schema(description = "日期", example = "2026-07-25")
    private String date;
    @Schema(description = "时段粒度（分钟）", example = "60")
    private Integer slotMinutes;
    @Schema(description = "时段列表")
    private List<Slot> slots;

    /**
     * 单个可约时段
     */
    @Schema(description = "可约时段")
    @Data
    public static class Slot {
        @Schema(description = "开始时间 ISO-8601 +08:00", example = "2026-07-25T09:00:00+08:00")
        private String startAt;
        @Schema(description = "结束时间 ISO-8601 +08:00", example = "2026-07-25T10:00:00+08:00")
        private String endAt;
        @Schema(description = "OPEN/SOLD/CLOSED", example = "OPEN")
        private String status;
        @Schema(description = "价格（分）", example = "3000")
        private Integer priceFen;
        @Schema(description = "会员价（分）")
        private Integer memberPriceFen;
    }

}
