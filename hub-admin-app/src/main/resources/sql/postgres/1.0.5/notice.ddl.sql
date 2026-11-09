-- 1.消息模板
drop table if exists sys_notice_template;
create table sys_notice_template
(
    template_id    bigserial primary key,
    tenant_id      int4         not null,
    template_code  varchar(128)  not null,
    title          varchar(255),
    content        text,
    button_text    varchar(255),
    button_url     text,
    content_format int2         not null default 1,
    type_id        int8,
    channel_type   varchar(32),
    variables      jsonb,
    status         int2                  default 0,
    remark         varchar(255),
    is_deleted     int2                  default 0,
    create_by      varchar(64),
    create_time    timestamptz  not null default current_timestamp,
    update_by      varchar(64),
    update_time    timestamptz
);
create unique index uk_notice_template_tenant_code on sys_notice_template(tenant_id, type_id, template_code) where is_deleted = 0;
comment on table sys_notice_template is '消息模板表';
comment on column sys_notice_template.template_id is '模板id';
comment on column sys_notice_template.tenant_id is '租户id';
comment on column sys_notice_template.template_code is '模板编码';
comment on column sys_notice_template.title is '模板标题';
comment on column sys_notice_template.content is '模板内容';
comment on column sys_notice_template.button_text is '卡片按钮文字';
comment on column sys_notice_template.button_url is '卡片跳转地址';
comment on column sys_notice_template.type_id is '分类id';
comment on column sys_notice_template.channel_type is '渠道类型';
comment on column sys_notice_template.variables is '变量定义(JSON)';
comment on column sys_notice_template.status is '状态(0停用 1启用)';
comment on column sys_notice_template.remark is '备注';
comment on column sys_notice_template.is_deleted is '是否删除(0否 1是)';
comment on column sys_notice_template.create_by is '创建人';
comment on column sys_notice_template.create_time is '创建时间';
comment on column sys_notice_template.update_by is '更新人';
comment on column sys_notice_template.update_time is '更新时间';
comment on column sys_notice_template.content_format is '内容格式';

-- 2.消息渠道
drop table if exists sys_notice_channel;
create table sys_notice_channel
(
    channel_type varchar(32) not null,
    channel_name varchar(64) not null,
    tenant_id    int4        not null,
    type_id      int8        not null,
    config_json  jsonb,
    status       int2                 default 1,
    remark       varchar(255),
    create_by    varchar(64),
    create_time  timestamptz not null default current_timestamp,
    update_by    varchar(64),
    update_time  timestamptz,
    primary key (tenant_id, type_id, channel_type)
);
comment on table sys_notice_channel is '消息发送渠道配置表';
comment on column sys_notice_channel.tenant_id is '租户id';
comment on column sys_notice_channel.type_id is '类型id';
comment on column sys_notice_channel.channel_name is '渠道名称';
comment on column sys_notice_channel.channel_type is '渠道类型';
comment on column sys_notice_channel.config_json is '渠道配置(JSON)';
comment on column sys_notice_channel.status is '状态(0停用 1启用)';
comment on column sys_notice_channel.remark is '备注';
comment on column sys_notice_channel.create_by is '创建人';
comment on column sys_notice_channel.create_time is '创建时间';
comment on column sys_notice_channel.update_by is '更新人';
comment on column sys_notice_channel.update_time is '更新时间';

-- 3.消息类型
drop table if exists sys_notice_type;
create table sys_notice_type
(
    type_id     bigserial primary key,
    tenant_id   int4        not null,
    type_code   varchar(64),
    type_name   varchar(64) not null,
    status      int2                 default 1,
    is_deleted  int2                 default 0,
    create_by   varchar(64),
    create_time timestamptz not null default current_timestamp,
    update_by   varchar(64),
    update_time timestamptz
);
create unique index uk_notice_type_tenant_code on sys_notice_type(tenant_id, type_code) where is_deleted = 0;
comment on table sys_notice_type is '消息分类表';
comment on column sys_notice_type.type_id is '分类id';
comment on column sys_notice_type.tenant_id is '租户id';
comment on column sys_notice_type.type_code is '分类编码';
comment on column sys_notice_type.type_name is '分类名称';
comment on column sys_notice_type.status is '状态(0停用 1启用)';
comment on column sys_notice_type.is_deleted is '是否删除(0否 1是)';
comment on column sys_notice_type.create_by is '创建人';
comment on column sys_notice_type.create_time is '创建时间';
comment on column sys_notice_type.update_by is '更新人';
comment on column sys_notice_type.update_time is '更新时间';

-- 4.消息类型渠道策略
drop table if exists sys_notice_type_channel;
create table sys_notice_type_channel
(
    id             bigserial primary key,
    tenant_id      int4        not null,
    type_id        int8        not null,
    channel_type   varchar(32) not null,
    record_mode    int2        not null default 0,
    retry_enabled  boolean     not null default false,
    max_retries    int4        not null default 3,
    retry_interval int4        not null default 60,
    retry_policy   int2        not null default 1,
    create_by      varchar(64),
    create_time    timestamptz not null default current_timestamp,
    update_by      varchar(64),
    update_time    timestamptz
);
create unique index uk_notice_type_channel on sys_notice_type_channel(tenant_id, type_id, channel_type);

-- 5.公告消息
drop table if exists sys_notice;
create table sys_notice
(
    notice_id       bigserial primary key,
    event_id        varchar(36),
    event_type      varchar(32),
    tenant_id       int4         not null,
    type_id         int8         not null default 0,
    channel_type    varchar(32)  not null default 'system',
    template_id     int8,
    content_format  int2         not null default 4,
    title           varchar(255) not null,
    content         text,
    button_text    varchar(255),
    button_url     text,
    sms_provider   varchar(32),
    sms_template_id varchar(128),
    content_params  jsonb,
    notice_priority int2         not null default 0,
    target_scope    jsonb        not null default '{}'::jsonb,
    sender_id       int4,
    sender_name     varchar(64),
    notice_status   int2         not null default 0,
    receiver_count  int4         not null default 0,
    read_count      int4         not null default 0,
    comment_enabled int2         not null default 1,
    comment_count   int4         not null default 0,
    like_count      int4         not null default 0,
    dislike_count   int4         not null default 0,
    schedule_time   timestamptz,
    expire_time     timestamptz,
    publish_time    timestamptz,
    revoke_time     timestamptz,
    is_deleted      int2         not null default 0,
    create_by       varchar(64),
    create_time     timestamptz  not null default current_timestamp,
    update_by       varchar(64),
    update_time     timestamptz
);
create unique index uk_notice_event_id on sys_notice(event_id);
create index idx_notice_channel on sys_notice(tenant_id, type_id, channel_type, template_id, create_time desc);
create index idx_notice_target_scope on sys_notice using gin(target_scope);
comment on table sys_notice is '系统消息主表';
comment on column sys_notice.notice_id is '消息id';
comment on column sys_notice.event_id is '来源事件标识，用于重复投递去重';
comment on column sys_notice.event_type is '来源事件类型';
comment on column sys_notice.tenant_id is '租户id';
comment on column sys_notice.type_id is '消息类型id，0为自定义消息';
comment on column sys_notice.channel_type is '渠道类型';
comment on column sys_notice.template_id is '生成内容使用的模板id';
comment on column sys_notice.content_format is '内容格式';
comment on column sys_notice.title is '消息标题';
comment on column sys_notice.content is '消息内容';
comment on column sys_notice.button_text is '卡片按钮文字';
comment on column sys_notice.button_url is '卡片跳转地址';
comment on column sys_notice.sms_provider is '短信服务商快照';
comment on column sys_notice.sms_template_id is '云平台短信模板id快照';
comment on column sys_notice.content_params is '实际发送的参数快照';
comment on column sys_notice.notice_priority is '优先级(0普通 1重要 2紧急)';
comment on column sys_notice.target_scope is '发送目标(JSON)：all、userIds、deptIds、roleIds，可组合选择';
comment on column sys_notice.sender_id is '发送人id';
comment on column sys_notice.sender_name is '发送人名称';
comment on column sys_notice.notice_status is '业务状态(0草稿 1待发布 2发布中 3已发布 4已撤回 5已过期 6发布失败)';
comment on column sys_notice.receiver_count is '展开去重后的实际接收人数';
comment on column sys_notice.read_count is '已读人数统计';
comment on column sys_notice.comment_enabled is '评论点赞开关(0关闭 1打开)，关闭后保留历史互动数据';
comment on column sys_notice.comment_count is '评论数统计';
comment on column sys_notice.like_count is '点赞数统计';
comment on column sys_notice.dislike_count is '差评数统计';
comment on column sys_notice.schedule_time is '计划发布时间，空值表示未设置定时发布';
comment on column sys_notice.expire_time is '消息有效期截止时间，空值表示长期有效';
comment on column sys_notice.publish_time is '实际发布时间';
comment on column sys_notice.revoke_time is '撤回时间';
comment on column sys_notice.is_deleted is '是否删除(0否 1是)';
comment on column sys_notice.create_by is '创建人';
comment on column sys_notice.create_time is '创建时间';
comment on column sys_notice.update_by is '更新人';
comment on column sys_notice.update_time is '更新时间';

-- 6.消息接收
drop table if exists sys_notice_msg;
create table sys_notice_msg
(
    msg_id            bigserial primary key,
    tenant_id         int4        not null,
    notice_id         int8        not null,
    recipient         text,
    recipient_type    varchar(16) default 'user',
    user_id           int4,
    user_name         varchar(128),
    read_status       int2        not null default 0,
    read_time         timestamptz,
    delete_status     int2        not null default 0,
    delete_time       timestamptz,
    status            int2        not null default 1,
    retry_status      int2        not null default 0,
    record_mode       int2        not null default 1,
    retry_interval    int4        not null default 60,
    retry_policy      int2        not null default 1,
    retry_count       int4        not null default 0,
    max_retries       int4        not null default 0,
    next_retry_time   timestamptz,
    last_attempt_time timestamptz,
    error_code        varchar(128),
    error_message     varchar(2000),
    create_time       timestamptz not null default current_timestamp,
    update_time       timestamptz
);
create unique index uk_notice_msg_tenant_notice_user on sys_notice_msg(tenant_id, notice_id, user_id);
create index idx_notice_msg_unread on sys_notice_msg(tenant_id, user_id, read_status, delete_status, create_time desc);
create index idx_notice_msg_notice on sys_notice_msg(tenant_id, notice_id, create_time desc);
create index idx_notice_msg_retry on sys_notice_msg(tenant_id, retry_status, next_retry_time);
comment on table sys_notice_msg is '消息接收与发送记录';
comment on column sys_notice_msg.msg_id is '主键';
comment on column sys_notice_msg.tenant_id is '租户id';
comment on column sys_notice_msg.notice_id is '消息id';
comment on column sys_notice_msg.user_id is '接收用户id';
comment on column sys_notice_msg.user_name is '接收用户名称快照';
comment on column sys_notice_msg.read_status is '阅读状态(0未读 1已读)';
comment on column sys_notice_msg.read_time is '阅读时间';
comment on column sys_notice_msg.delete_status is '用户侧删除状态(0未删除 1已删除)';
comment on column sys_notice_msg.delete_time is '用户侧删除时间';
comment on column sys_notice_msg.create_time is '创建时间';
comment on column sys_notice_msg.update_time is '更新时间';
comment on column sys_notice_msg.recipient is '外部接收目标快照';
comment on column sys_notice_msg.recipient_type is '接收目标类型';
comment on column sys_notice_msg.status is '发送状态';
comment on column sys_notice_msg.retry_status is '重试状态';
comment on column sys_notice_msg.record_mode is '记录策略快照';
comment on column sys_notice_msg.retry_interval is '首次重试间隔（秒）';
comment on column sys_notice_msg.retry_policy is '重试策略快照';
comment on column sys_notice_msg.retry_count is '已重试次数';
comment on column sys_notice_msg.max_retries is '最大重试次数快照';
comment on column sys_notice_msg.next_retry_time is '下次重试时间';
comment on column sys_notice_msg.last_attempt_time is '最近尝试时间';
comment on column sys_notice_msg.error_code is '失败错误码';
comment on column sys_notice_msg.error_message is '失败原因';

-- 7.消息评论
drop table if exists sys_notice_comment;
create table sys_notice_comment
(
    comment_id        bigserial primary key,
    tenant_id         int4        not null,
    notice_id         int8        not null,
    parent_id         int8                 default 0,
    root_id           int8                 default 0,
    level             int2                 default 1,
    comment_user_id   int4        not null,
    comment_user_name varchar(64),
    reply_user_id     int4,
    reply_user_name   varchar(64),
    content           text        not null,
    is_pinned         int2        not null default 0,
    like_count        int4                 default 0,
    dislike_count     int4                 default 0,
    status            int2                 default 1,
    is_deleted        int2                 default 0,
    create_by         varchar(64),
    create_time       timestamptz not null default current_timestamp,
    update_by         varchar(64),
    update_time       timestamptz
);
create index idx_notice_comment_tenant_parent on sys_notice_comment(tenant_id, parent_id);
create index idx_notice_comment_tenant_root   on sys_notice_comment(tenant_id, root_id);
comment on table sys_notice_comment is '消息评论表';
comment on column sys_notice_comment.comment_id is '评论id';
comment on column sys_notice_comment.tenant_id is '租户id';
comment on column sys_notice_comment.notice_id is '消息id';
comment on column sys_notice_comment.parent_id is '上级评论id,0为顶级';
comment on column sys_notice_comment.root_id is '根评论id';
comment on column sys_notice_comment.level is '层级';
comment on column sys_notice_comment.comment_user_id is '评论人id';
comment on column sys_notice_comment.comment_user_name is '评论人昵称';
comment on column sys_notice_comment.reply_user_id is '被回复用户id';
comment on column sys_notice_comment.reply_user_name is '被回复用户名称';
comment on column sys_notice_comment.content is '评论内容';
comment on column sys_notice_comment.is_pinned is '是否置顶';
comment on column sys_notice_comment.like_count is '点赞数统计';
comment on column sys_notice_comment.dislike_count is '差评数统计';
comment on column sys_notice_comment.status is '状态(0屏蔽 1正常)';
comment on column sys_notice_comment.is_deleted is '是否删除(0否 1是)';
comment on column sys_notice_comment.create_by is '创建人';
comment on column sys_notice_comment.create_time is '创建时间';
comment on column sys_notice_comment.update_by is '更新人';
comment on column sys_notice_comment.update_time is '更新时间';

-- 8.消息/评论 好评/差评
drop table if exists sys_notice_reaction;
create table sys_notice_reaction
(
    reaction_id   bigserial primary key,
    tenant_id     int4        not null,
    target_type   int2        not null,
    target_id     int8        not null,
    notice_id     int8,
    reaction_type int2        not null,
    user_id       int4        not null,
    user_name     varchar(64),
    create_time   timestamptz not null default current_timestamp,
    update_time   timestamptz
);
create unique index uk_notice_reaction_tenant_target_user on sys_notice_reaction(tenant_id, target_type, target_id, user_id);
create index idx_notice_reaction_tenant_notice on sys_notice_reaction(tenant_id, notice_id);
create index idx_notice_reaction_tenant_user   on sys_notice_reaction(tenant_id, user_id);
comment on table sys_notice_reaction is '消息/评论评价表';
comment on column sys_notice_reaction.reaction_id is '评价id';
comment on column sys_notice_reaction.tenant_id is '租户id';
comment on column sys_notice_reaction.target_type is '目标类型(1消息 2评论)';
comment on column sys_notice_reaction.target_id is '目标id';
comment on column sys_notice_reaction.notice_id is '消息id(冗余,便于按消息统计)';
comment on column sys_notice_reaction.reaction_type is '评价类型(1点赞 2差评)';
comment on column sys_notice_reaction.user_id is '评价用户id';
comment on column sys_notice_reaction.user_name is '评价用户昵称';
comment on column sys_notice_reaction.create_time is '首次评价时间';
comment on column sys_notice_reaction.update_time is '评价更新时间';
