# 操作日志设计

## 核心结论

**操作日志按租户及授权数据范围读取、删除；日志管理与日志采集写入分离。** 日志保存在 Elasticsearch 的 sys_operation_log 索引。

管理入口为 OperationController，领域归 sys。采集回调、登录、门户授权及 Kafka 消费共用日志模型和保存入口。

## 数据模型

| 字段 | 含义 |
|---|---|
| id | Elasticsearch 文档 ID |
| opModule、opType、opAction、opDesc | 操作模块、类型、动作及描述 |
| opTime、opStatus | 操作时间及成功/失败结果 |
| ip、url | 请求来源及地址 |
| request、opContent、response | 请求参数、数据快照和响应内容 |
| access | 当时操作人的租户、账号、姓名和部门信息 |

列表不携带请求、数据快照及响应等大字段，详情按需返回完整文档。导出使用独立模型，包含操作人姓名、账号及操作结果含义。

## 权限与数据范围

- 接口分别要求查询、删除、清空或导出许可；Service 从认证上下文解析数据范围，Dao 接收明确范围条件。
- 所有管理操作必须带当前租户条件，包括按文档 ID 查看、删除及清空。
- 未指定数据范围时按当前租户查询；指定范围时按当前租户加载授权规则，多份规则取并集：本人、主部门、全部。
- 指定范围不存在或无法解析时，该规则不贡献权限。指定的范围全部失效时，列表、详情、导出、删除和清空均使用空范围。本部门范围缺少主部门时不解释为全部部门。
- 清空仅清理当前用户获准访问的数据，不能绕过列表范围清空整租户。

授权规则按租户批量读取并转换为 OperationScopeBo。规则维护和生效边界见 [RBAC 设计](design-rbac.md)。

## 管理接口

基础路径为 `/api/v1/oplog`。

| 方法与路径 | 作用 |
|---|---|
| GET | 分页列表 |
| GET /{id} | 详情，范围外或不存在返回空 |
| DELETE /{ids} | 批量删除授权范围内的指定日志 |
| DELETE /clean | 清空授权范围内日志 |
| POST /export | 按相同筛选和权限导出 |

- 按模块、类型、操作动作、操作结果、操作人姓名/账号及时间区间筛选，按操作时间倒序。
- 操作人筛选为字面包含匹配，不将输入中的通配符作为查询表达式。
- 时间区间起点不得晚于终点；分页每页最多 1000 条，查询窗口最多 25000 条，超出时缩小范围或使用导出。
- 列表精确统计命中总数。导出使用 scroll 逐批读取全部匹配记录并释放游标。

## 日志记录

- 各入口 Service 将操作信息与账号、租户、部门、时间、IP、请求及响应组合为快照，调用 OperationBiz 保存。
- 操作日志回调及密码、LDAP、OAuth 登录在各自 Service 组装日志；门户应用授权自行提供完整认证快照后保存。
- Kafka 消费从 `hub.kafka.topic.oplog` 指定的主题写入日志，默认 `hub-oplog`。独立服务发送日志快照时保留原操作人、租户和来源。
- 统一保存入口生成独立日志副本，请求、数据快照和响应中的 `@Sensitive` 字段及密码、令牌、密钥等结构化凭证字段脱敏后保存；不修改原请求对象和接口响应。
- OperationDao 统一负责索引初始化、25000 条查询窗口配置及文档写入，管理与写入使用同一 sys_operation_log 索引。

## 管理操作采集

- Controller 使用框架 `@Operation` 声明模块、动作和描述；既有采集回调统一补齐请求、响应、操作上下文和成功/失败结果。
- 已覆盖账号、成员、租户、菜单、角色、部门、岗位、数据权限、字典类型与字典项、告警类型与模板、消息类型与模板的主要管理写操作，以及管理员、成员、岗位和角色权限等关联调整。
- 修改、删除时优先复用已查询的原记录写入 `opContent`；需要在原对象上继续赋值时先复制快照。新增记录由请求描述本次输入。
- `opContent` 支持两种快照：历史的原记录/原记录列表，以及 `OperationChangeBo` 的 `snapshotType=change`、`before`、`after`、`names`。`after` 表示本次设置，是否成功由操作结果决定，不等同于完整数据库更新后快照。
- 角色权限、模板角色、成员角色、成员汇报关系和部门岗位、数据权限适用菜单记录可比较的前后字段。关联名称保存在当时的 `names` 中，不在读取日志时依赖当前数据回填；缺失名称保留标识，缺失原值不推测为新增或空值。
- 管理员及角色成员调整记录目标名称和本次设置；未采集完整原关系的操作不能据此声称具有完整前后对比。路径中的数字标识补入请求参数，避免删除、移除等操作丢失目标。
- 系统参数值、认证配置、渠道凭证、个人安全设置、文件生命周期及公告/反馈互动等操作尚未统一接入；涉及敏感数据或独立业务历史的场景，需分别确定采集和脱敏边界。

## 实现边界

- 操作日志尚非全部业务的完整审计；失败结果由切面记录，失败原因和业务快照的完整性按入口分别完善。
- Elasticsearch 操作不参与关系数据库事务，删除及清空不能通过数据库回滚恢复。
- 导出按批从 ES 读取，但结果在应用内汇总，超大导出仍需考虑内存与任务化处理。

## 实现定位

- [Controller](../hub-admin-app/src/main/java/com/cowave/hub/admin/controller/sys/OperationController.java)、[Service](../hub-admin-service/src/main/java/com/cowave/hub/admin/service/sys/impl/OperationServiceImpl.java)。
- [领域入口](../hub-admin-domain/src/main/java/com/cowave/hub/admin/domain/sys/biz/impl/OperationBizImpl.java)、[Elasticsearch Dao](../hub-admin-infra/src/main/java/com/cowave/hub/admin/infra/sys/dao/OperationDao.java)。
