-- 去掉部门 / 邮件 / 公告站内信 / OAuth2 授权码相关表和菜单
-- 登录 Token（access_token / refresh_token / client）保留
-- 已有库执行本脚本；system_users.dept_id 列保留不删

DELETE FROM system_role_menu WHERE menu_id IN (103,107,1017,1018,1019,1020,1036,1037,1038,1039,2130,2131,2132,2133,2134,2135,2136,2137,2138,2139,2140,2141,2142,2143,2144,2151,2152);
DELETE FROM system_menu WHERE id IN (103,107,1017,1018,1019,1020,1036,1037,1038,1039,2130,2131,2132,2133,2134,2135,2136,2137,2138,2139,2140,2141,2142,2143,2144,2151,2152);
DELETE FROM system_dict_data WHERE dict_type IN ('system_notice_type','system_mail_send_status','system_notify_template_type');
DELETE FROM system_dict_type WHERE type IN ('system_notice_type','system_mail_send_status','system_notify_template_type');

DROP TABLE IF EXISTS system_oauth2_code;
DROP TABLE IF EXISTS system_oauth2_approve;
DROP TABLE IF EXISTS system_mail_log;
DROP TABLE IF EXISTS system_mail_template;
DROP TABLE IF EXISTS system_mail_account;
DROP TABLE IF EXISTS system_notify_message;
DROP TABLE IF EXISTS system_notice;
DROP TABLE IF EXISTS system_dept;
