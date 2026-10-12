# 操作日志设计

## 核心结论

**操作日志按租户及授权数据范围读取、删除；日志管理与日志采集写入分离。** 日志保存在 Elasticsearch 的 sys_operation_log 索引，不新增关系型日志表。

管理入口为 SysOperationController，日志实体、领域与仓储统一位于 sys。采集回调、登录日志、门户授权日志及 Kafka 消费共用该模型与保存入口；各 RBAC 操作的业务快照语义单独维护。

## 数据模型

| 字段 | 含义 |
|---|---|
| id | Elasticsearch 文档 ID |
| opModule、opType、opAction、opDesc | 操作模块、类型、动作及描述 |
| opTime、opStatus | 操作时间及成功/失败结果 |
| ip、url | 请求来源及地址 |
| request、opContent、response | 请求参数、业务操作内容和响应快照 |
| access | 当时操作人的租户、账号、姓名和部门信息 |

读取与写入使用同一日志模型，保留既有文档格式。列表不携带请求、操作内容及响应等大字段，详情按需返回完整文档。导出使用独立模型，包含操作人姓名、账号及操作结果含义。

## 权限与数据范围

- 接口分别要求查询、删除、清空或导出许可；数据范围由 Service 从当前认证上下文解析，Dao 不读取 Access 或查询 RBAC 表。
- 所有管理操作必须带当前租户条件，包括按文档 ID 查看、删除及清空。
- 未指定数据范围时按当前租户查询；指定范围时按当前租户加载授权规则，多份规则取并集：本人、主部门、全部。
- 指定范围不存在或无法解析时，该规则不贡献权限；没有任何有效规则时返回空范围。数据范围停用不自动撤销已有授权。本部门范围缺少主部门时不解释为全部部门。
- 清空仅清理当前用户获准访问的数据，不能绕过列表范围清空整租户。

授权规则由 rbac2 的数据范围 RepositoryFacade 按整数租户 ID 批量读取；操作日志 Dao 只接收已经解析的 OperationScopeBo。数据范围维护由 RBAC 管理负责。

## 管理接口

基础路径为 `/api/v1/oplog`。

| 方法与路径 | 作用 |
|---|---|
| GET | 分页列表 |
| GET /{id} | 详情，范围外或不存在返回空 |
| DELETE /{ids} | 批量删除授权范围内的指定日志 |
| DELETE /clean | 清空授权范围内日志 |
| POST /export | 按相同筛选和权限导出 |

- 按模块、类型、操作结果、操作人姓名/账号及时间区间筛选，按操作时间倒序。
- 操作人筛选为字面包含匹配，不将输入中的通配符作为查询表达式。
- 时间区间起点不得晚于终点；分页每页最多 1000 条，查询窗口最多 25000 条，超出时缩小范围或使用导出。
- 列表精确统计命中总数。导出使用 scroll 逐批读取全部匹配记录并释放游标，不依赖默认十条或普通分页窗口。

## 日志记录

- SysOperation.fromOperation 仅转换操作信息；各入口 Service 填充账号、租户、部门、时间、IP、地址、请求及响应后，直接调用 SysOperationBiz 保存。领域与 Dao 不读取 Access。
- 操作日志回调及密码、LDAP、OAuth 登录在各自 Service 组装日志；门户应用授权自行提供完整认证快照后保存。
- Kafka 消费反序列化为同一 SysOperation 并保存，不重新用消费线程上下文覆盖日志来源。
- SysOperationDao 统一负责索引初始化、25000 条查询窗口配置及文档写入，管理与写入使用同一 sys_operation_log 索引。

## 实现边界

- RBAC 操作的动作、业务快照、异常记录及脱敏策略仍需在对应业务重构时完善。
- Elasticsearch 操作不参与关系数据库事务，删除及清空不能通过数据库回滚恢复。
- 导出按批从 ES 读取，但结果在应用内汇总，超大导出仍需考虑内存与任务化处理。
- PC 操作日志页面尚未实施；真实 Elasticsearch 环境的联调单独验证。

## 实现定位

- [Controller](../hub-admin-app/src/main/java/com/cowave/hub/admin/controller/sys/SysOperationController.java)、[Service](../hub-admin-service/src/main/java/com/cowave/hub/admin/service/sys/impl/SysOperationServiceImpl.java)。
- [领域入口](../hub-admin-domain/src/main/java/com/cowave/hub/admin/domain/sys/biz/impl/SysOperationBizImpl.java)、[Elasticsearch Dao](../hub-admin-infra/src/main/java/com/cowave/hub/admin/infra/sys/dao/SysOperationDao.java)。
