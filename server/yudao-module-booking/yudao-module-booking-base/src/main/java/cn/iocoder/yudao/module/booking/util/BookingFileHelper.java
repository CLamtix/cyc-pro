package cn.iocoder.yudao.module.booking.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.infra.api.file.FileApi;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 预约业务文件落库：表单提交时把 reservation/temp 拷贝到租户目录。
 */
@Component
public class BookingFileHelper {

    @Resource
    private FileApi fileApi;

    /**
     * 解析租户存储目录名：优先 tenantCode，未开业时用 t{id}。
     *
     * @param tenantId   租户编号
     * @param tenantCode 企业 code，可空
     * @return 存储目录名
     */
    public String resolveStorageCode(Long tenantId, String tenantCode) {
        if (tenantId == null) {
            throw new IllegalArgumentException("tenantId 不能为空");
        }
        if (StrUtil.isNotBlank(tenantCode)) {
            return tenantCode.trim();
        }
        return "t" + tenantId;
    }

    /**
     * 基于商家解析存储目录
     *
     * @param merchant 商家
     * @return 存储目录名
     */
    public String resolveStorageCode(MerchantDO merchant) {
        if (merchant == null) {
            throw new IllegalArgumentException("merchant 不能为空");
        }
        return resolveStorageCode(merchant.getTenantId(), merchant.getTenantCode());
    }

    /**
     * 单个 URL：temp → 租户目录；非 temp 原样返回。
     */
    public String promoteUrl(String url, Long tenantId, String tenantCode) {
        if (StrUtil.isBlank(url)) {
            return url;
        }
        return fileApi.promoteTempToTenant(url.trim(), resolveStorageCode(tenantId, tenantCode));
    }

    public String promoteUrl(String url, MerchantDO merchant) {
        return promoteUrl(url, merchant.getTenantId(), merchant.getTenantCode());
    }

    /**
     * 批量 promote URL 列表。
     */
    public List<String> promoteUrls(List<String> urls, Long tenantId, String tenantCode) {
        if (CollUtil.isEmpty(urls)) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>(urls.size());
        for (String url : urls) {
            if (StrUtil.isBlank(url)) {
                continue;
            }
            result.add(promoteUrl(url, tenantId, tenantCode));
        }
        return result;
    }

    public List<String> promoteUrls(List<String> urls, MerchantDO merchant) {
        return promoteUrls(urls, merchant.getTenantId(), merchant.getTenantCode());
    }

    /**
     * 将 configJson 内 banners 的 temp URL promote 后写回。
     */
    public String promoteConfigJson(String configJson, Long tenantId, String tenantCode) {
        if (StrUtil.isBlank(configJson)) {
            return configJson;
        }
        HomeConfig config = JsonUtils.parseObject(configJson, HomeConfig.class);
        if (config == null) {
            return configJson;
        }
        config.setBanners(promoteUrls(config.getBanners(), tenantId, tenantCode));
        return JsonUtils.toJsonString(config);
    }

    public String promoteConfigJson(String configJson, MerchantDO merchant) {
        return promoteConfigJson(configJson, merchant.getTenantId(), merchant.getTenantCode());
    }

    /**
     * 主页 configJson 里需要 promote 的字段，与 C 端主页配置字段一致。
     */
    @Data
    private static class HomeConfig {
        private List<String> banners;
        private String notice;
        private String themeColor;
        private String businessHours;
        private Boolean csEnabled;
    }

}
