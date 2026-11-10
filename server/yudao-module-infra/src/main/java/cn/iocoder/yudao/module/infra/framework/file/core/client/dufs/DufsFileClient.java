package cn.iocoder.yudao.module.infra.framework.file.core.client.dufs;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.module.infra.framework.file.core.client.AbstractFileClient;
import cn.iocoder.yudao.module.infra.framework.file.core.utils.FilePathUtils;

/**
 * Dufs 文件客户端
 * <p>
 * 通过 HTTP PUT/GET/DELETE 与 dufs 交互，返回公开直链 URL。
 *
 * @author 芋道源码
 */
public class DufsFileClient extends AbstractFileClient<DufsFileClientConfig> {

    private static final int TIMEOUT_MS = 30_000;

    public DufsFileClient(Long id, DufsFileClientConfig config) {
        super(id, config);
    }

    @Override
    protected void doInit() {
    }

    @Override
    public String upload(byte[] content, String path, String type) {
        String url = buildFileUrl(path);
        try (HttpResponse response = HttpRequest.put(url)
                .body(content)
                .contentType(StrUtil.blankToDefault(type, "application/octet-stream"))
                .timeout(TIMEOUT_MS)
                .execute()) {
            // dufs 成功一般为 201 Created（2xx）
            if (!response.isOk()) {
                throw new IllegalStateException(StrUtil.format(
                        "上传文件到 dufs 失败，url={}, status={}, body={}",
                        url, response.getStatus(), response.body()));
            }
        }
        return url;
    }

    @Override
    public void delete(String path) {
        String url = buildFileUrl(path);
        try (HttpResponse response = HttpRequest.delete(url)
                .timeout(TIMEOUT_MS)
                .execute()) {
            // 404 视为已不存在，幂等删除
            if (!response.isOk() && response.getStatus() != 404) {
                throw new IllegalStateException(StrUtil.format(
                        "从 dufs 删除文件失败，url={}, status={}, body={}",
                        url, response.getStatus(), response.body()));
            }
        }
    }

    @Override
    public byte[] getContent(String path) {
        String url = buildFileUrl(path);
        try (HttpResponse response = HttpRequest.get(url)
                .timeout(TIMEOUT_MS)
                .execute()) {
            if (response.getStatus() == 404) {
                return null;
            }
            if (!response.isOk()) {
                throw new IllegalStateException(StrUtil.format(
                        "从 dufs 读取文件失败，url={}, status={}, body={}",
                        url, response.getStatus(), response.body()));
            }
            return response.bodyBytes();
        }
    }

    /**
     * dufs 无鉴权，预签名上传地址就是对象的 PUT 直链。
     */
    @Override
    public String presignPutUrl(String path) {
        return buildFileUrl(path);
    }

    /**
     * dufs 公开可读，预签名读取地址就是对象直链。
     */
    @Override
    public String presignGetUrl(String url, Integer expirationSeconds) {
        if (StrUtil.isBlank(url)) {
            return url;
        }
        String domain = StrUtil.removeSuffix(config.getDomain(), StrUtil.SLASH);
        String path = url;
        if (StrUtil.startWith(url, domain + StrUtil.SLASH)) {
            path = StrUtil.removePrefix(url, domain + StrUtil.SLASH);
            path = HttpUtils.removeUrlPathQueryAndFragment(path);
            path = HttpUtils.decodeUrlPath(path);
        }
        return buildFileUrl(path);
    }

    /**
     * 拼接公开访问 / API 地址：{domain}/{basePath}/{path}
     */
    private String buildFileUrl(String path) {
        FilePathUtils.validatePath(path);
        String domain = StrUtil.removeSuffix(config.getDomain(), StrUtil.SLASH);
        String relative = path;
        if (StrUtil.isNotEmpty(config.getBasePath())) {
            String basePath = StrUtil.removePrefix(StrUtil.removeSuffix(config.getBasePath(), StrUtil.SLASH), StrUtil.SLASH);
            if (StrUtil.isNotEmpty(basePath)) {
                relative = basePath + StrUtil.SLASH + path;
            }
        }
        return domain + StrUtil.SLASH + HttpUtils.encodeUrlPath(relative);
    }

}
