-- 租户信息：系统、公共访客、魏、蜀、吴
insert into sys_tenant (tenant_id, tenant_code, tenant_name, tenant_logo, tenant_type, title, view_index, tenant_addr, user_count, user_limit, remark, create_by, create_time, update_by, update_time) values
(1, 'hub', 'Hub', '/logos/hub.svg', 'system', 'Hub', 'index_system', '洛阳', 3, 1000, null, 'system', '2022-04-25 09:00:00+08', 'system', '2022-04-25 09:00:00+08'),
(2, 'hub_open', 'Hub', '/logos/open.svg', 'public', 'Hub', 'index_open', null, 53, 0, '永久公共访客租户', 'system', '2022-04-25 09:00:00+08', 'system', '2022-04-25 09:00:00+08'),
(3, 'wei', '魏', '/logos/wei.svg', 'normal', '魏', 'index_tenant', '许昌', 17, 1000, null, 'system', '2022-04-25 09:00:00+08', 'system', '2022-04-25 09:00:00+08'),
(4, 'shu', '蜀', '/logos/shu.svg', 'normal', '蜀', 'index_tenant', '成都', 17, 1000, null, 'system', '2022-04-25 09:00:00+08', 'system', '2022-04-25 09:00:00+08'),
(5, 'wu', '吴', '/logos/wu.svg', 'normal', '吴', 'index_tenant', '建业', 16, 1000, null, 'system', '2022-04-25 09:00:00+08', 'system', '2022-04-25 09:00:00+08');
select setval(pg_get_serial_sequence('sys_tenant', 'tenant_id'), (select max(tenant_id) from sys_tenant));
