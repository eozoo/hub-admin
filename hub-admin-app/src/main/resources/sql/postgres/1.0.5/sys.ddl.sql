-- 1.领域模块
drop table if exists sys_module;
create table sys_module
(
    module_id    serial primary key,
    tenant_id    int4                   not null,
    parent_code  character varying(100),
    module_code  character varying(100) not null,
    module_name  character varying(100) not null,
    module_order int4                   not null default 0,
    status       int2                   not null default 1,
    is_template  int2                   not null default 0,
    remark       character varying(200),
    create_by    character varying(64),
    create_time  timestamptz            not null default current_timestamp,
    update_by    character varying(64),
    update_time  timestamptz
);
create unique index sys_module_code_uq on sys_module(tenant_id, module_code);
create index sys_module_parent on sys_module(tenant_id, parent_code, status);
comment on table sys_module is '领域模块';
comment on column sys_module.module_id is '模块id';
comment on column sys_module.tenant_id is '租户id';
comment on column sys_module.parent_code is '上级模块编码，空表示顶级模块';
comment on column sys_module.module_code is '租户内唯一模块编码';
comment on column sys_module.module_name is '模块名称';
comment on column sys_module.module_order is '模块排序';
comment on column sys_module.status is '状态 1启用 2停用';
comment on column sys_module.is_template is '是否新租户模板数据 1是 0否，仅system租户有效，复制后置0';
comment on column sys_module.remark is '备注';
comment on column sys_module.create_by is '创建人';
comment on column sys_module.create_time is '创建时间';
comment on column sys_module.update_by is '更新人';
comment on column sys_module.update_time is '更新时间';

-- 2.系统配置
drop table if exists sys_config;
create table sys_config
(
    config_id    serial primary key,
    tenant_id    int4                   not null,
    config_name  character varying(100) not null,
    config_key   character varying(100) not null,
    config_value text,
    value_type   character varying(64)           default 'string',
    value_parser character varying(100),
    is_default   int2                   not null default 0,
    is_template  int2                   not null default 0,
    status       int2                   not null default 1,
    remark       character varying(500),
    create_by    character varying(64),
    create_time  timestamptz            not null default current_timestamp,
    update_by    character varying(64),
    update_time  timestamptz
);
create unique index sys_config_key_uq on sys_config(tenant_id, config_key);
comment on table sys_config is '系统配置';
comment on column sys_config.config_id is '配置id';
comment on column sys_config.tenant_id is '租户id，系统默认配置归属tenant_code为hub的系统租户';
comment on column sys_config.config_name is '配置名称';
comment on column sys_config.config_key is '租户内唯一配置键';
comment on column sys_config.config_value is '配置值';
comment on column sys_config.value_parser is '值转换器';
comment on column sys_config.value_type is '值类型，默认string';
comment on column sys_config.is_default is '是否系统默认配置 1是 0否';
comment on column sys_config.is_template is '是否新租户模板数据 1是 0否，仅system租户有效，复制后置0';
comment on column sys_config.status is '状态 1启用 0停用';
comment on column sys_config.remark is '备注';
comment on column sys_config.create_by is '创建人';
comment on column sys_config.create_time is '创建时间';
comment on column sys_config.update_by is '更新人';
comment on column sys_config.update_time is '更新时间';

-- 3.字典类型
drop table if exists sys_dict_type;
create table sys_dict_type
(
    type_id     serial primary key,
    tenant_id   int4                   not null,
    module_code character varying(100),
    type_code   character varying(100) not null,
    type_name   character varying(100) not null,
    status      int2                   not null default 1,
    is_template int2                   not null default 0,
    remark      character varying(200),
    create_by   character varying(64),
    create_time timestamptz            not null default current_timestamp,
    update_by   character varying(64),
    update_time timestamptz
);
create unique index sys_dict_type_code_uq on sys_dict_type(tenant_id, type_code);
create index sys_dict_type_module on sys_dict_type(tenant_id, module_code, status);
comment on table sys_dict_type is '字典类型';
comment on column sys_dict_type.type_id is '类型id';
comment on column sys_dict_type.tenant_id is '租户id';
comment on column sys_dict_type.module_code is '所属模块编码';
comment on column sys_dict_type.type_code is '租户内唯一类型编码';
comment on column sys_dict_type.type_name is '类型名称';
comment on column sys_dict_type.status is '状态 1启用 0停用';
comment on column sys_dict_type.is_template is '是否新租户模板数据 1是 0否，仅system租户有效，复制后置0';
comment on column sys_dict_type.remark is '备注';
comment on column sys_dict_type.create_by is '创建人';
comment on column sys_dict_type.create_time is '创建时间';
comment on column sys_dict_type.update_by is '更新人';
comment on column sys_dict_type.update_time is '更新时间';

-- 4.字典
drop table if exists sys_dict;
create table sys_dict
(
    dict_id      bigserial primary key,
    tenant_id    int4                   not null,
    type_code    character varying(100) not null,
    dict_code    character varying(100) not null,
    dict_name    character varying(100) not null,
    dict_value   text,
    value_type   character varying(64)           default 'string',
    value_parser character varying(100),
    dict_order   int4                   not null default 0,
    is_default   int2                   not null default 0,
    css          character varying(100),
    status       int2                   not null default 1,
    is_template  int2                   not null default 0,
    remark       character varying(200),
    create_by    character varying(64),
    create_time  timestamptz            not null default current_timestamp,
    update_by    character varying(64),
    update_time  timestamptz
);
create unique index sys_dict_code_uq on sys_dict(tenant_id, type_code, dict_code);
create unique index sys_dict_default_uq on sys_dict(tenant_id, type_code) where is_default = 1 and status = 1;
create index sys_dict_type_order on sys_dict(tenant_id, type_code, status, dict_order);
comment on table sys_dict is '字典项';
comment on column sys_dict.dict_id is '字典项id';
comment on column sys_dict.tenant_id is '租户id';
comment on column sys_dict.type_code is '所属类型编码';
comment on column sys_dict.dict_code is '类型内唯一字典项编码';
comment on column sys_dict.dict_name is '字典项名称';
comment on column sys_dict.dict_value is '字典项值';
comment on column sys_dict.value_type is '值类型，默认string';
comment on column sys_dict.value_parser is '值转换器';
comment on column sys_dict.dict_order is '字典项排序';
comment on column sys_dict.is_default is '是否类型内默认项 1是 0否';
comment on column sys_dict.css is '展示样式';
comment on column sys_dict.status is '状态 1启用 0停用';
comment on column sys_dict.is_template is '是否新租户模板数据 1是 0否，仅system租户有效，复制后置0';
comment on column sys_dict.remark is '备注';
comment on column sys_dict.create_by is '创建人';
comment on column sys_dict.create_time is '创建时间';
comment on column sys_dict.update_by is '更新人';
comment on column sys_dict.update_time is '更新时间';

-- 5.系统告警
drop table if exists sys_alarm;
create table sys_alarm
(
    alarm_id      bigserial primary key,
    tenant_id     int4                   not null,
    alarm_code    character varying(128) not null,
    alarm_type_id int8                   not null,
    alarm_level   int2                   not null default 1,
    source_type   character varying(64)  not null,
    source_id     character varying(128),
    source_name   character varying(128),
    alarm_status  int2                   not null default 0,
    alarm_times   int4                   not null default 1,
    first_time    timestamptz            not null default current_timestamp,
    last_time     timestamptz            not null default current_timestamp,
    alarm_desc    character varying(500),
    alarm_content jsonb                  not null default '{}'::jsonb,
    resolve_user  int4,
    resolve_msg   character varying(500),
    resolve_time  timestamptz
);
create unique index sys_alarm_code_uq on sys_alarm(tenant_id, alarm_type_id, alarm_code);
create index sys_alarm_status on sys_alarm(tenant_id, alarm_status, alarm_level, last_time desc);
create index sys_alarm_source on sys_alarm(tenant_id, source_type, source_id);
comment on table sys_alarm is '系统告警';
comment on column sys_alarm.tenant_id is '继承告警配置所属租户';
comment on column sys_alarm.alarm_id is '告警id';
comment on column sys_alarm.alarm_code is '告警唯一编码或聚合指纹';
comment on column sys_alarm.alarm_type_id is '告警类型id';
comment on column sys_alarm.source_id is '告警来源业务标识';
comment on column sys_alarm.source_name is '告警来源名称快照';
comment on column sys_alarm.source_type is '告警来源类型';
comment on column sys_alarm.alarm_level is '告警级别：1提示 2普通 3重要 4严重 5灾难';
comment on column sys_alarm.alarm_status is '告警状态：0未解决 1误报 2待确认 3已解决';
comment on column sys_alarm.alarm_times is '同一告警累计发生次数';
comment on column sys_alarm.first_time is '首次告警时间';
comment on column sys_alarm.last_time is '最后告警时间';
comment on column sys_alarm.alarm_desc is '告警描述';
comment on column sys_alarm.alarm_content is '告警扩展内容';
comment on column sys_alarm.resolve_user is '解决人用户id';
comment on column sys_alarm.resolve_time is '解决时间';
comment on column sys_alarm.resolve_msg is '解决意见';

-- 6.告警配置
drop table if exists sys_alarm_type;
create table sys_alarm_type
(
    id            bigserial primary key,
    tenant_id     int4                   not null,
    type_code     character varying(128) not null,
    type_name     character varying(128) not null,
    default_level int2                   not null default 1,
    status        int2                   not null default 1,
    template_id   int8,
    description   text,
    create_by     character varying(64),
    create_time   timestamptz            not null default current_timestamp,
    update_by     character varying(64),
    update_time   timestamptz
);
create unique index sys_alarm_type_code_uq on sys_alarm_type(tenant_id, type_code);
comment on table sys_alarm_type is '租户告警配置';
comment on column sys_alarm_type.tenant_id is '所属租户id';
comment on column sys_alarm_type.id is '告警类型id';
comment on column sys_alarm_type.type_code is '告警类型稳定编码';
comment on column sys_alarm_type.type_name is '类型名称';
comment on column sys_alarm_type.default_level is '默认告警级别';
comment on column sys_alarm_type.status is '状态 1启用 0停用';
comment on column sys_alarm_type.template_id is '详情模板id';
comment on column sys_alarm_type.description is '类型描述';
comment on column sys_alarm_type.create_by is '创建人';
comment on column sys_alarm_type.create_time is '创建时间';
comment on column sys_alarm_type.update_by is '更新人';
comment on column sys_alarm_type.update_time is '更新时间';

-- 7.告警处理轨迹
drop table if exists sys_alarm_handle;
create table sys_alarm_handle
(
    id             bigserial primary key,
    tenant_id      int4                  not null,
    alarm_id       int8                  not null,
    alarm_times    int4                  not null,
    action         int2                  not null,
    before_status  int2,
    after_status   int2                  not null,
    handle_type    int2                  not null,
    handle_user    int4,
    operator       character varying(64) not null,
    operation_time timestamptz           not null,
    remark         character varying(500)
);
create index sys_alarm_handle_alarm on sys_alarm_handle(tenant_id, alarm_id, operation_time, id);
comment on table sys_alarm_handle is '告警状态变化与处理轨迹';
comment on column sys_alarm_handle.id is '处理记录id';
comment on column sys_alarm_handle.tenant_id is '继承告警所属租户';
comment on column sys_alarm_handle.alarm_id is '告警id';
comment on column sys_alarm_handle.alarm_times is '状态变化时的累计发生次数';
comment on column sys_alarm_handle.action is '动作：0创建 1标记误报 2标记待确认 3解决 4重新打开 5标记未解决';
comment on column sys_alarm_handle.before_status is '变更前状态，创建时为空';
comment on column sys_alarm_handle.after_status is '变更后状态';
comment on column sys_alarm_handle.handle_type is '处理方式：1手动 2自动';
comment on column sys_alarm_handle.handle_user is '人工操作用户id';
comment on column sys_alarm_handle.operator is '操作人，自动操作为system';
comment on column sys_alarm_handle.operation_time is '操作时间';
comment on column sys_alarm_handle.remark is '处理说明';

-- 8.问题与建议
drop table if exists sys_issue;
create table sys_issue
(
    issue_id      bigserial primary key,
    title         varchar(200) not null,
    content       text         not null,
    issue_type    int2         not null,
    status        int2         not null default 0,
    user_id       int4         not null,
    comment_count int4         not null default 0,
    like_count    int4         not null default 0,
    dislike_count int4         not null default 0,
    status_user   int4         not null,
    status_time   timestamptz  not null default current_timestamp,
    is_deleted    int2         not null default 0,
    create_by     varchar(64),
    create_time   timestamptz  not null default current_timestamp,
    update_by     varchar(64),
    update_time   timestamptz  not null default current_timestamp
);
create index sys_issue_status on sys_issue(status, create_time desc, issue_id desc) where is_deleted = 0;
create index sys_issue_type on sys_issue(issue_type, status, create_time desc, issue_id desc) where is_deleted = 0;
create index sys_issue_user on sys_issue(user_id, create_time desc, issue_id desc) where is_deleted = 0;
comment on table sys_issue is '问题与建议';
comment on column sys_issue.issue_id is '问题id，同时作为全局展示编号';
comment on column sys_issue.title is '标题';
comment on column sys_issue.content is '富文本正文，保存清理后的HTML';
comment on column sys_issue.issue_type is '类型：1缺陷 2建议';
comment on column sys_issue.status is '状态：0打开 1解决 2关闭';
comment on column sys_issue.user_id is '提交人用户id';
comment on column sys_issue.comment_count is '未删除的普通评论数，不包含状态变更记录';
comment on column sys_issue.like_count is '当前好评数';
comment on column sys_issue.dislike_count is '当前差评数';
comment on column sys_issue.status_user is '最近一次状态操作用户id，创建时为提交人';
comment on column sys_issue.status_time is '最近一次状态操作时间，创建时为创建时间';
comment on column sys_issue.is_deleted is '是否删除 0否 1是';
comment on column sys_issue.create_by is '创建人账号';
comment on column sys_issue.create_time is '创建时间';
comment on column sys_issue.update_by is '更新人账号';
comment on column sys_issue.update_time is '更新时间';

-- 9.问题评论与状态时间线
drop table if exists sys_issue_comment;
create table sys_issue_comment
(
    comment_id    bigserial primary key,
    issue_id      int8        not null,
    comment_type  int2        not null default 0,
    parent_id     int8        not null default 0,
    root_id       int8        not null default 0,
    reply_user_id int4,
    user_id       int4        not null,
    content       text,
    before_status int2,
    after_status  int2,
    like_count    int4        not null default 0,
    dislike_count int4        not null default 0,
    is_deleted    int2        not null default 0,
    create_by     varchar(64),
    create_time   timestamptz not null default current_timestamp,
    update_by     varchar(64),
    update_time   timestamptz not null default current_timestamp
);
create index sys_issue_comment_timeline on sys_issue_comment(issue_id, create_time, comment_id);
create index sys_issue_comment_root on sys_issue_comment(issue_id, root_id, create_time, comment_id);
create index sys_issue_comment_parent on sys_issue_comment(parent_id) where parent_id <> 0;
comment on table sys_issue_comment is '问题评论与状态时间线';
comment on column sys_issue_comment.comment_id is '评论或状态变更记录id';
comment on column sys_issue_comment.issue_id is '所属问题id';
comment on column sys_issue_comment.comment_type is '记录类型：0普通评论 1状态变更';
comment on column sys_issue_comment.parent_id is '直接回复的评论id，0表示顶级记录';
comment on column sys_issue_comment.root_id is '根评论id，顶级记录为0，回复继承所属根评论';
comment on column sys_issue_comment.reply_user_id is '被回复用户id，顶级记录为空';
comment on column sys_issue_comment.user_id is '评论人或状态操作用户id';
comment on column sys_issue_comment.content is '普通评论为清理后的富文本HTML，状态变更为操作说明';
comment on column sys_issue_comment.before_status is '变更前状态，仅状态变更记录填写';
comment on column sys_issue_comment.after_status is '变更后状态，仅状态变更记录填写';
comment on column sys_issue_comment.like_count is '当前好评数';
comment on column sys_issue_comment.dislike_count is '当前差评数';
comment on column sys_issue_comment.is_deleted is '是否删除 0否 1是，状态变更记录不单独删除';
comment on column sys_issue_comment.create_by is '创建人账号';
comment on column sys_issue_comment.create_time is '创建时间';
comment on column sys_issue_comment.update_by is '更新人账号';
comment on column sys_issue_comment.update_time is '更新时间';

-- 10.问题与评论评价
drop table if exists sys_issue_reaction;
create table sys_issue_reaction
(
    reaction_id   bigserial primary key,
    issue_id      int8        not null,
    target_type   int2        not null,
    target_id     int8        not null,
    user_id       int4        not null,
    reaction_type int2        not null,
    create_by     varchar(64),
    create_time   timestamptz not null default current_timestamp,
    update_by     varchar(64),
    update_time   timestamptz not null default current_timestamp
);
create unique index sys_issue_reaction_target_user_uq on sys_issue_reaction(target_type, target_id, user_id);
create index sys_issue_reaction_issue on sys_issue_reaction(issue_id);
create index sys_issue_reaction_user on sys_issue_reaction(user_id, create_time desc, reaction_id desc);
comment on table sys_issue_reaction is '问题与评论评价';
comment on column sys_issue_reaction.reaction_id is '评价id';
comment on column sys_issue_reaction.issue_id is '所属问题id，用于按问题查询和清理';
comment on column sys_issue_reaction.target_type is '评价目标：1问题正文 2普通评论';
comment on column sys_issue_reaction.target_id is '问题id或评论id';
comment on column sys_issue_reaction.user_id is '评价用户id';
comment on column sys_issue_reaction.reaction_type is '评价类型：1好评 2差评，取消评价物理删除记录';
comment on column sys_issue_reaction.create_by is '创建人账号';
comment on column sys_issue_reaction.create_time is '创建时间';
comment on column sys_issue_reaction.update_by is '更新人账号';
comment on column sys_issue_reaction.update_time is '更新时间';

-- 11.通用附件
drop table if exists sys_attach_owner;
drop table if exists sys_attach;
create table sys_attach
(
    attach_id    bigserial primary key,
    tenant_id    int4                    not null,
    attach_name  character varying(255)  not null,
    file_type    character varying(64),
    content_type character varying(128),
    attach_size  int8                    not null default 0,
    attach_path  character varying(1024) not null,
    storage_type character varying(32)   not null default 'local',
    bucket_name  character varying(128),
    md5          character varying(64),
    create_by    character varying(64),
    create_time  timestamptz             not null default current_timestamp,
    update_by    character varying(64),
    update_time  timestamptz
);
create index sys_attach_md5 on sys_attach(tenant_id, md5) where md5 is not null;
comment on table sys_attach is '共享附件文件元数据';
comment on column sys_attach.attach_id is '附件id';
comment on column sys_attach.tenant_id is '文件首次上传租户，访问范围由业务关联决定';
comment on column sys_attach.attach_name is '原始附件名称';
comment on column sys_attach.file_type is '文件扩展名';
comment on column sys_attach.content_type is '文件MIME类型';
comment on column sys_attach.attach_size is '附件大小，单位字节';
comment on column sys_attach.attach_path is '附件存储路径或对象键';
comment on column sys_attach.storage_type is '存储类型，如local、minio';
comment on column sys_attach.bucket_name is '对象存储桶名称';
comment on column sys_attach.md5 is '文件内容MD5';
comment on column sys_attach.create_by is '创建人';
comment on column sys_attach.create_time is '创建时间';
comment on column sys_attach.update_by is '更新人';
comment on column sys_attach.update_time is '更新时间';

-- 12.附件关联
create table sys_attach_owner
(
    id           bigserial primary key,
    access_key   varchar(36)            not null,
    attach_id    int8                   not null,
    tenant_id    int4                   not null,
    owner_module character varying(100) not null,
    owner_id     character varying(64),
    attach_type  character varying(64),
    attach_name  character varying(255) not null,
    is_private   int2                   not null default 1,
    sort         int4                   not null default 0,
    is_deleted   int2                   not null default 0,
    expire_time  timestamptz,
    create_by    character varying(64),
    create_time  timestamptz            not null default current_timestamp,
    update_by    character varying(64),
    update_time  timestamptz
);
create unique index sys_attach_owner_access_key_uq on sys_attach_owner(access_key);
create index sys_attach_owner_business on sys_attach_owner(owner_module, owner_id, attach_type, create_time desc, id desc) where is_deleted = 0;
create index sys_attach_owner_tenant on sys_attach_owner(tenant_id, attach_id) where is_deleted = 0;
-- 包含回收站引用，供后续清理无引用文件时查询。
create index sys_attach_owner_attach on sys_attach_owner(attach_id);
create index sys_attach_owner_expire on sys_attach_owner(expire_time) where expire_time is not null;
comment on table sys_attach_owner is '附件业务关联，逻辑删除用于回收站';
comment on column sys_attach_owner.id is '关联id';
comment on column sys_attach_owner.access_key is '随机访问标识，用于兑换实际地址';
comment on column sys_attach_owner.attach_id is '共享附件id';
comment on column sys_attach_owner.tenant_id is '关联所属租户id';
comment on column sys_attach_owner.owner_module is '宿主模块编码，对应sys_module.module_code';
comment on column sys_attach_owner.owner_id is '宿主业务id，允许上传后再绑定';
comment on column sys_attach_owner.attach_type is '附件业务类型';
comment on column sys_attach_owner.attach_name is '当前业务使用的附件名称';
comment on column sys_attach_owner.is_private is '是否私有 0否 1是';
comment on column sys_attach_owner.sort is '同一宿主下排序';
comment on column sys_attach_owner.is_deleted is '是否删除 0否 1是';
comment on column sys_attach_owner.expire_time is '临时关联过期时间';
comment on column sys_attach_owner.create_by is '创建人';
comment on column sys_attach_owner.create_time is '创建时间';
comment on column sys_attach_owner.update_by is '更新人';
comment on column sys_attach_owner.update_time is '更新时间';

-- 13.告警详情模板
drop table if exists sys_alarm_template;
create table sys_alarm_template
(
    id              bigserial primary key,
    tenant_id       int4         not null,
    template_code   varchar(128) not null,
    template_name   varchar(128) not null,
    template_schema jsonb        not null,
    create_by       varchar(64),
    create_time     timestamptz  not null default current_timestamp,
    update_by       varchar(64),
    update_time     timestamptz  not null default current_timestamp
);
create unique index sys_alarm_template_code_uq on sys_alarm_template(tenant_id, template_code);
comment on table sys_alarm_template is '租户告警详情展示模板';
comment on column sys_alarm_template.template_schema is '声明式只读布局和字段配置';

-- 14.系统使用评分
drop table if exists sys_issue_rating;
create table sys_issue_rating
(
    user_id     int4        primary key,
    score       int2        not null,
    create_by   varchar(64),
    create_time timestamptz not null default current_timestamp,
    update_by   varchar(64),
    update_time timestamptz not null default current_timestamp
);
comment on table sys_issue_rating is '系统使用评分';
comment on column sys_issue_rating.user_id is '评分用户id，每个账号保留一份当前评分';
comment on column sys_issue_rating.score is '使用评分，1至5分';
comment on column sys_issue_rating.create_by is '创建人账号';
comment on column sys_issue_rating.create_time is '创建时间';
comment on column sys_issue_rating.update_by is '更新人账号';
comment on column sys_issue_rating.update_time is '更新时间';
