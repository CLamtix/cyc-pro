package cn.iocoder.yudao.module.infra.framework.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * dufs 连接信息。启动时同步为主文件配置。
 */
@ConfigurationProperties(prefix = "yudao.file.dufs")
@Data
public class DufsFileProperties {

    /**
     * 访问地址，例如 http://127.0.0.1:5000。上传和对外直链都用这个地址。
     */
    private String domain;

    /**
     * 路径前缀。空则写在 domain 根下。
     */
    private String basePath;

}
