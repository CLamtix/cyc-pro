-- Dufs 文件存储接入
-- 执行前请确认：本机已通过端口转发访问 dufs，例如 ssh -L 5000:127.0.0.1:5000 user@server
-- 自测：curl -T ./a.jpg http://127.0.0.1:5000/reservation/temp/test.jpg 后浏览器打开该 URL
-- 目录约定：前端上传 → reservation/temp/；表单落库 → reservation/{tenantCode}/（见 ReservationFilePaths）

-- 1. 字典：文件存储器增加 Dufs
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 13, 'Dufs', '13', 'infra_file_storage', 0, 'default', '', 'HTTP 文件服务 dufs', '1', NOW(), '1', NOW(), b'0'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `system_dict_data`
    WHERE `dict_type` = 'infra_file_storage' AND `value` = '13' AND `deleted` = b'0'
);

-- 2. 原主配置取消 master
UPDATE `infra_file_config`
SET `master` = b'0', `updater` = '1', `update_time` = NOW()
WHERE `master` = b'1' AND `deleted` = b'0';

-- 3. 插入 Dufs 配置并设为主配置（若已存在同名则跳过插入，仅确保有一条 master=1 的 Dufs）
INSERT INTO `infra_file_config` (`name`, `storage`, `remark`, `master`, `config`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'Dufs（本地开发）', 13, '端口转发后访问 http://127.0.0.1:5000', b'1',
       '{"@class":"cn.iocoder.yudao.module.infra.framework.file.core.client.dufs.DufsFileClientConfig","domain":"http://127.0.0.1:5000","basePath":""}',
       '1', NOW(), '1', NOW(), b'0'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `infra_file_config`
    WHERE `storage` = 13 AND `name` = 'Dufs（本地开发）' AND `deleted` = b'0'
);

-- 若上面因已存在而跳过插入，则把该条设为 master
UPDATE `infra_file_config`
SET `master` = b'1', `updater` = '1', `update_time` = NOW()
WHERE `storage` = 13 AND `name` = 'Dufs（本地开发）' AND `deleted` = b'0';
