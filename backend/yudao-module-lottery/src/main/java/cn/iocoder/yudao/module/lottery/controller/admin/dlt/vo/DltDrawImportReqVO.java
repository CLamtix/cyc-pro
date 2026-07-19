package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 大乐透 JSON 导入 Request VO")
@Data
public class DltDrawImportReqVO {

    @Schema(description = "后端服务器可访问的 JSON 绝对路径（非浏览器上传）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "/Users/caol/Desktop/dlt_history_list.json")
    @NotBlank(message = "JSON 文件路径不能为空")
    private String filePath;

}
