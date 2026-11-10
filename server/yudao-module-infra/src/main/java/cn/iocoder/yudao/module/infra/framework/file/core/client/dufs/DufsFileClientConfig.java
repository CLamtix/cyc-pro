package cn.iocoder.yudao.module.infra.framework.file.core.client.dufs;

import cn.iocoder.yudao.module.infra.framework.file.core.client.FileClientConfig;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

/**
 * Dufs 文件客户端配置
 *
 * @author 芋道源码
 */
@Data
public class DufsFileClientConfig implements FileClientConfig {

    /**
     * Dufs 访问地址，例如 http://127.0.0.1:5000
     * <p>
     * 同时作为上传/删除的 API 基址，以及对外返回的文件直链域名
     */
    @NotEmpty(message = "domain 不能为空")
    @URL(message = "domain 必须是 URL 格式")
    private String domain;

    /**
     * 可选路径前缀，例如 uploads；为空则直接写在 domain 根下
     */
    private String basePath;

}
