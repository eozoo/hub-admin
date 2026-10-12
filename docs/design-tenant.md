# 租户与成员设计

## 核心结论

**账号全局唯一，租户通过成员关系组织用户。所有全局用户都应具有公共租户成员关系及访客角色。** 公共租户不创建专属人员，不等于没有成员。

- 用户名称、头像、联系方式、账号类型属于 sys_user；成员表不维护独立姓名或账号类型。
- 租户中的权限与职责由角色、部门和岗位表达。
- 系统租户固定 ID 1、编码 hub；公共租户编码 hub_open，运行时按 public 类型查找，不依赖初始化 ID。两者名称及标题均为 Hub。

## 数据模型

| 表 | 职责与约束 |
|---|---|
| `sys_user` | 全局 user_id、唯一账号及全局资料；账号类型：1 虚拟、2 运营、3 普通 |
| `sys_tenant` | 租户编码、名称、类型、状态、域名、标题/首页、联系方式、人数/上限、到期时间、Logo 和删除标记；编码不可修改或复用 |
| `sys_tenant_user` | tenant_id、user_id 联合主键；成员编码、职级、状态、默认标记、加入及离开时间 |
| `sys_role`、`sys_user_role` | 租户角色与用户授权；sysAdmin 表示租户管理员，visitor 表示公共访客 |
| `sys_user_dept` 及部门/岗位关系 | 按租户保存部门、岗位、主部门、负责人及层级；同一用户可在多个部门任职 |

SysTenant 聚合管理租户及成员。用户授权归用户相关仓储，角色、部门、岗位与菜单查询归对应实体域，由租户应用流程编排。

## 租户类型与限制

| 类型 | 管理规则 |
|---|---|
| SYSTEM | 初始化维护；普通管理接口不允许编辑、修改状态或增删管理员 |
| PUBLIC | 唯一、永久有效，不允许停用或设置到期时间，人数上限为 0 |
| NORMAL、TRIAL | 可由管理入口创建，允许配置状态、人数上限和到期时间 |

- 创建只接受普通、试用类型；编辑以已存类型为准，不允许改类型。
- user_count 是实际成员数；user_limit=0 表示无限制，正数不得小于当前人数。
- 新增成员将人数约束与 user_count+1 放在同一条件更新中，事务负责整体回滚。
- 创建租户复制系统模板角色、菜单及授权，并重置适用系统参数；字典、模块模板的自动复制尚未接入创建流程。

## 成员与默认租户

| 场景 | 规则 |
|---|---|
| 初始化用户 | 设置所属租户为默认，同时加入公共租户并授予 visitor，公共成员非默认 |
| 普通、LDAP、OAuth 注册 | 创建全局账号后加入公共租户，设为默认并授予 visitor |
| 新建租户管理员账号 | 创建账号与密码，加入目标租户并授权管理员；补齐公共访客关系，不覆盖目标默认关系 |
| 从已有账号授予管理员 | 创建或恢复目标租户成员并授权，不重复创建全局账号 |
| 已在职且启用 | 不重复加入、计数或覆盖原成员资料 |
| 已离开后重新加入 | 恢复关系、清空离开时间并重新计数，不产生多个有效默认成员 |
| 已在职但停用 | 不通过重复授权隐式启用 |
| 取消管理员 | 仅移除管理员角色，不删除全局账号或公共成员 |

公共租户人数应等于实际公共成员数，不应因为“不初始化专属人员”而计为 0。新增全局账号入口必须遵守公共成员规则。

## 登录与业务选人

- 有效成员须启用且未离开；租户须启用、未删除、未到期，关联全局用户未删除，账号状态由认证流程校验。
- 登录优先有效默认租户；随后依次考虑唯一正式租户、公共租户、其他正式租户，同类按租户 ID 稳定排序。
- 切换租户重新校验成员、加载主部门与权限并换发当前设备双令牌，不影响其他设备。
- 普通业务候选用户过滤虚拟账号；成为公共成员不意味着 sysAdmin 应出现在业务选人中。

## 租户 Logo

tenant_logo 保存静态资源路径或 `/api/v1/attach/url/{accessKey}` 稳定引用，不保存临时签名地址。上传使用通用附件，logoOwnerId 表示关联主键，保存时绑定租户并清理旧关联。

普通编辑未更换时保留原 Logo；removeLogo 明确表示移除，关联 ID 为空不能解释为清除预置图片。访问规则见 [附件设计](design-attach.md)。

## 实现定位

- [租户服务](../hub-admin-service/src/main/java/com/cowave/hub/admin/service/rbac/impl/SysTenantServiceImpl.java)、[租户领域](../hub-admin-domain/src/main/java/com/cowave/hub/admin/domain/rbac2/biz/impl/SysTenantBiz2Impl.java)。
- [成员 Mapper](../hub-admin-infra/src/main/java/com/cowave/hub/admin/infra/rbac2/mapper/SysTenantUserMapper.java)。
- [tenant.ddl.sql](../hub-admin-app/src/main/resources/sql/postgres/1.0.5/tenant.ddl.sql)、[tenant.dml.sql](../hub-admin-app/src/main/resources/sql/postgres/1.0.5/tenant.dml.sql)、[rbac.dml.sql](../hub-admin-app/src/main/resources/sql/postgres/1.0.5/rbac.dml.sql)。
