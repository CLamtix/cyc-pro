package cn.iocoder.yudao.module.infra.service.file;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileConfigDO;
import cn.iocoder.yudao.module.infra.dal.mysql.file.FileConfigMapper;
import cn.iocoder.yudao.module.infra.framework.file.config.DufsFileProperties;
import cn.iocoder.yudao.module.infra.framework.file.core.client.dufs.DufsFileClientConfig;
import cn.iocoder.yudao.module.infra.framework.file.core.enums.FileStorageEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 按 {@code yudao.file.dufs} 写入主文件配置，保证进程连的是当前环境的 dufs。
 */
@Component
@Slf4j
public class DufsFileConfigInitializer implements ApplicationRunner {

    @Resource
    private DufsFileProperties dufsFileProperties;
    @Resource
    private FileConfigMapper fileConfigMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        String domain = normalizeDomain(dufsFileProperties.getDomain());
        if (StrUtil.isBlank(domain)) {
            return;
        }
        String basePath = StrUtil.blankToDefault(dufsFileProperties.getBasePath(), "");
        DufsFileClientConfig desired = new DufsFileClientConfig();
        desired.setDomain(domain);
        desired.setBasePath(basePath);

        List<FileConfigDO> configs = fileConfigMapper.selectList(FileConfigDO::getStorage, FileStorageEnum.DUFS.getStorage());
        FileConfigDO existing = null;
        for (FileConfigDO config : configs) {
            if (Boolean.TRUE.equals(config.getMaster())) {
                existing = config;
                break;
            }
            if (existing == null) {
                existing = config;
            }
        }
        if (existing == null) {
            clearMaster();
            FileConfigDO created = new FileConfigDO();
            created.setName("Dufs");
            created.setStorage(FileStorageEnum.DUFS.getStorage());
            created.setRemark("由 yudao.file.dufs 启动写入");
            created.setMaster(true);
            created.setConfig(desired);
            fileConfigMapper.insert(created);
            log.info("已写入 dufs 主文件配置 domain={}", domain);
            return;
        }
        if (Boolean.TRUE.equals(existing.getMaster()) && same(existing, domain, basePath)) {
            return;
        }
        if (!Boolean.TRUE.equals(existing.getMaster())) {
            clearMaster();
        }
        FileConfigDO update = new FileConfigDO();
        update.setId(existing.getId());
        update.setMaster(true);
        update.setConfig(desired);
        fileConfigMapper.updateById(update);
        log.info("已同步 dufs 主文件配置 domain={}", domain);
    }

    /**
     * 把当前主配置改成非主，避免同时存在两条主配置。
     */
    private void clearMaster() {
        fileConfigMapper.update(new FileConfigDO().setMaster(false),
                new LambdaQueryWrapper<FileConfigDO>().eq(FileConfigDO::getMaster, true));
    }

    private static boolean same(FileConfigDO existing, String domain, String basePath) {
        if (!(existing.getConfig() instanceof DufsFileClientConfig current)) {
            return false;
        }
        return StrUtil.equals(normalizeDomain(current.getDomain()), domain)
                && StrUtil.equals(StrUtil.blankToDefault(current.getBasePath(), ""), basePath);
    }

    private static String normalizeDomain(String domain) {
        return StrUtil.removeSuffix(StrUtil.trim(domain), StrUtil.SLASH);
    }

}
