-- 系统租户注册验证码邮件配置
insert into sys_notice_type(type_id, tenant_id, type_code, type_name, status, is_deleted, create_by, create_time, update_by, update_time)
values(1, 1, 'register_captcha', '注册验证码', 1, 0, 'system', current_timestamp, 'system', current_timestamp);

select setval(pg_get_serial_sequence('sys_notice_type', 'type_id'), (select max(type_id) from sys_notice_type));

insert into sys_notice_channel(tenant_id, type_id, channel_name, channel_type, status, remark, create_by, create_time, update_by, update_time)
values (1, 1, '邮箱', 'email', 1, null, 'system', current_timestamp, 'system', current_timestamp);

insert into sys_notice_type_channel(tenant_id, type_id, channel_type, record_mode, retry_enabled, max_retries, create_by, create_time, update_by, update_time)
values (1, 1, 'email', 2, false, 3, 'system', current_timestamp, 'system', current_timestamp);

insert into sys_notice_template(template_id, tenant_id, template_code, title, content, type_id, channel_type, status, is_deleted, create_by, create_time, update_by, update_time)
values (1, 1, 'register_captcha_email', '验证码', '【HubAdmin】感谢注册，您的验证码为：${code}，有效期为${minutes}分钟，请勿泄漏。', 1, 'email', 1, 0, 'system', current_timestamp, 'system', current_timestamp);
select setval(pg_get_serial_sequence('sys_notice_template', 'template_id'), (select max(template_id) from sys_notice_template));

update sys_notice_channel set config_json = '{"host": "smtp.163.com", "username": "hubadmin@163.com", "from": "hubadmin@163.com", "port": 465, "security": "ssl", "password": "ZBSWYBMkkPiMX3Tk"}'::jsonb where tenant_id = 1 and type_id = 1 and channel_type = 'email';
