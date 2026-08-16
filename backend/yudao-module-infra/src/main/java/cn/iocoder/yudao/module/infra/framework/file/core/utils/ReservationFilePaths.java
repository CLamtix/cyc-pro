package cn.iocoder.yudao.module.infra.framework.file.core.utils;

import cn.hutool.core.util.StrUtil;

/**
 * 预约业务文件目录约定。
 * <p>
 * 结构：
 * <ul>
 *   <li>前端上传：{@code reservation/temp/...}</li>
 *   <li>表单落库：{@code reservation/{tenantCode}/...}</li>
 * </ul>
 */
public final class ReservationFilePaths {

    /**
     * 业务根目录
     */
    public static final String ROOT = "reservation";
    /**
     * 前端临时上传目录名
     */
    public static final String TEMP = "temp";
    /**
     * 临时目录前缀：{@code reservation/temp}
     */
    public static final String TEMP_PREFIX = ROOT + StrUtil.SLASH + TEMP;

    private ReservationFilePaths() {
    }

    /**
     * 将前端传入的 directory 规范为 {@code reservation/temp} 或其子目录。
     *
     * @param directory 前端 directory，允许空
     * @return 规范化后的临时目录
     */
    public static String ensureTempDirectory(String directory) {
        if (StrUtil.isBlank(directory)) {
            return TEMP_PREFIX;
        }
        String normalized = StrUtil.removePrefix(directory.trim(), StrUtil.SLASH);
        FilePathUtils.validateDirectory(normalized);
        if (TEMP_PREFIX.equals(normalized) || normalized.startsWith(TEMP_PREFIX + StrUtil.SLASH)) {
            return normalized;
        }
        // 禁止前端直接写到租户目录或其他根路径
        if (normalized.startsWith(ROOT + StrUtil.SLASH) || ROOT.equals(normalized)) {
            return TEMP_PREFIX;
        }
        return TEMP_PREFIX + StrUtil.SLASH + normalized;
    }

    /**
     * 判断相对 path 是否位于临时目录下。
     *
     * @param path 文件相对路径
     * @return true 表示 temp 文件
     */
    public static boolean isTempPath(String path) {
        if (StrUtil.isBlank(path)) {
            return false;
        }
        return path.startsWith(TEMP_PREFIX + StrUtil.SLASH) || TEMP_PREFIX.equals(path);
    }

    /**
     * 将 temp 路径映射到租户目录：{@code reservation/temp/a/b} → {@code reservation/{code}/a/b}。
     *
     * @param tempPath   temp 下相对路径
     * @param tenantCode 租户存储 code
     * @return 租户目录下路径
     */
    public static String toTenantPath(String tempPath, String tenantCode) {
        FilePathUtils.validatePath(tempPath);
        validateTenantCode(tenantCode);
        if (!isTempPath(tempPath)) {
            throw new IllegalArgumentException("path 不在 reservation/temp 下: " + tempPath);
        }
        String relative = StrUtil.removePrefix(tempPath, TEMP_PREFIX + StrUtil.SLASH);
        if (StrUtil.isBlank(relative) || TEMP_PREFIX.equals(tempPath)) {
            throw new IllegalArgumentException("temp 路径缺少文件名: " + tempPath);
        }
        return ROOT + StrUtil.SLASH + tenantCode + StrUtil.SLASH + relative;
    }

    /**
     * 校验租户 code 可作为单层目录名。
     *
     * @param tenantCode 租户 code
     */
    public static void validateTenantCode(String tenantCode) {
        if (StrUtil.isBlank(tenantCode)
                || StrUtil.containsAny(tenantCode, StrUtil.SLASH, "\\", ".", " ")
                || TEMP.equals(tenantCode)
                || ROOT.equals(tenantCode)) {
            throw new IllegalArgumentException("非法的租户存储 code: " + tenantCode);
        }
        FilePathUtils.validateDirectory(tenantCode);
    }

}
