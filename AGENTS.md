# hub-admin 代码规范

遵循上级 `AGENTS.md` 和 `../zoo/README.md` 的 DDD 工程约定。以下规范适用于新增代码和重构代码；修改现有代码时保持所属模块、目录及命名风格一致。

## 架构与依赖

- 模块依赖单向：`app → service → domain ← infra`；client 保持独立。
- 调用关系：Controller → Service → Biz / RepositoryFacade → Repository → Dao → Mapper。
- Service 查询通过 RepositoryFacade，业务写入通过 Biz，不直接引用 Dao、Mapper 或通过 Repository 绕过 Biz。
- Biz 使用对应 Repository；Biz 之间不互相引用，跨聚合操作使用相应聚合的 Repository。
- Dao 实现 Repository，使用 Mapper；Dao 之间不互相引用。
- Service 之间不互相引用。共用的应用编排可复用 Service 模块已有 support 组件，例如 `SysUserDetailsServiceImpl.createAccount`，避免为单个简单方法增加独立类或多余中间层。

## 各层职责

- **Controller**：路由、权限、请求参数校验、响应包装；保持入口简洁，调用 Service。
- **Service**：管理事务、编排跨域用例、组装请求实体，设置执行上下文、默认值和审计字段，组合跨域展示结果。
- **Biz**：聚合内业务规则、业务步骤的执行顺序、新增或更新的选择、持久化结果的业务校验。系统租户保护、公共租户限制、账号和成员状态、角色授权等规则归 Biz。
- **RepositoryFacade**：只读查询契约。
- **Repository**：继承对应 Facade，提供聚合持久化契约，并复用适用的框架能力。
- **Dao**：查询和持久化实现，返回影响行数或操作结果。可封装聚合内多表持久化、查询结果组装及批量空集合处理等持久化细节，不决定业务步骤或业务异常。
- **Mapper**：实体表的基础操作及必要的自定义 SQL。

## 聚合根与实体域

- 先确定聚合根和子实体归属，再确定领域入口；不按每张表或每个实体机械创建独立 Biz、Repository、Facade、Dao，也不因参数含 `tenantId` 就归入租户域。
- 聚合根下的子实体不独立建立 Biz、Repository、RepositoryFacade 或 Dao；业务操作、查询和持久化统一通过聚合根入口。
- 子实体保留独立实体类和 Mapper。聚合根 Dao 可以注入子实体 Mapper，不要求合并 Mapper 或将所有 SQL 放入聚合根 Mapper。
- `SysTenant` 管理 `SysTenantUser` 成员关系，成员操作归 `SysTenantBiz`、`SysTenantRepository`、`SysTenant2Dao`。
- `SysUser` 管理用户角色关系 `SysUserRole` 和汇报关系 `SysUserDiagram`。`grantRole` 通过用户 Biz、Repository、Dao，Dao 调用独立的关系 Mapper。
- 角色配置、角色编码、名称及管理员/访客角色 ID 属于角色域；权限及数据范围属于菜单域；部门及关联岗位 ID 属于部门域；岗位查询属于岗位域；汇报对象名称通过用户域查询。
- 租户 Facade 提供租户、成员关系和租户访问上下文查询。跨域展示由 Service 组合；租户管理员业务可由租户 Biz 使用相应聚合的 Repository。
- 认证 Dao 以 `SysAuthIdentity` 复用框架 API，密码、LDAP 配置和 OAuth 提供方使用对应 Mapper。

## 事务、上下文与并发

- 写操作事务统一在入口 Service 声明 `@Transactional(rollbackFor = Exception.class)`，放在 `@Override` 上方；同一调用链的 Biz、Dao 不重复声明事务。
- 共用 support 方法参与入口 Service 的事务，不另起事务。
- `Access` 的用户、租户、操作人、时间、分页等上下文统一在 Service 获取，通过实体或明确参数传入；Biz、Dao、Mapper 不直接读取 `Access`。
- 已查询出的实体直接传入后续业务操作，避免为相同校验重复查询。
- 常规操作不引入 `FOR UPDATE`，不为加锁重复查询。
- 计数使用数据库原子表达式，例如 `user_count = user_count + 1`；人数上限使用条件更新，由 Biz 根据结果判断。事务不能代替原子计数和并发约束。
- 保留必要的数据库条件及约束；多步操作失败时由入口事务统一回滚。

## 查询与框架复用

- 查询允许返回空。调用查询的 Service 或 Biz 根据用例决定是否断言非空、使用何种 HTTP 状态和错误消息；不提供 `queryNoNull*`、`queryAndValid*` 等混合查询与业务校验的方法。
- Repository 可继承 `IService<实体>`，Dao 继承 `ServiceImpl<Mapper, 实体>`。
- Biz 对框架实体的普通写入直接调用 Repository 继承的 `save`、`updateById`、`removeById` 等方法，不在 Repository、Dao 再包装一遍普通 CRUD。
- Facade 按 ID 查询使用 `queryById`，Dao 委托框架 `getById`；Facade 不声明框架同名的 `getById`，Repository 不编写默认方法转接。
- 普通条件查询、分页及更新优先使用 `lambdaQuery()`、`lambdaUpdate()`；必要的自定义 SQL 使用 `baseMapper`，Dao 不额外注入框架实体自身的 Mapper。
- 其他实体和子实体操作使用对应 Mapper，不将当前 Dao 的 Lambda API 用于其他实体。
- 限定字段更新保留明确的自定义方法，避免普通全量更新改变不应修改的字段；需要清空的字段明确处理 null。
- 关联查询和跨域展示尽量批量处理，避免逐条查询；部门、岗位展示由资料 Service 批量查询后组合。

## 操作语义与结果

- 方法名、参数和返回值应准确表达单项操作，不用一个布尔值混合表示成员创建、人数递增和角色授权等不同结果。
- 成员插入、加入或恢复、人数递增和授权分别提供明确的持久化方法；Biz 根据实际新增或恢复结果决定是否增加人数，然后执行授权。
- 密码切换由 Biz 编排：失效当前密码，检查影响行数，再创建新密码。
- Dao 返回影响行数或语义明确的结果；人数上限、密码切换等业务约束的断言和异常归 Biz。
- 无额外业务影响的更新、删除未命中时静默完成，不因影响行数为零抛异常；保留 ID、租户、提供方、身份类型等操作范围条件。
- 新增或更新的业务选择归 Biz；执行上下文和展示默认值归 Service，例如 API 权限的默认数据范围。

## 参数、转换与返回模型

- 已有租户、用户通过 `tenantId`、`userId` 标识，包括详情、修改、状态、管理员授权和移除；创建账号接收 `userAccount`。
- 创建、修改、授权使用职责明确的 Command。相同字段可由更新 Command 继承创建 Command，例如 `TenantUpdate extends TenantCreate`；不同用途的参数不强行继承。
- 简单请求到实体的转换放在 Command，例如 `newTenant()`、`newUser()`；实体到展示模型的转换放在 VO。状态、时间、操作人等执行上下文由 Service 设置。
- 扁平选项使用专用 VO。租户选项返回 `List<TenantOptionsVo>`，字段为 `tenantCode`、`tenantName`，不使用 Map 或带 children 的通用树形模型。
- 共用账号创建流程保留入口差异，例如初始密码是否强制修改、OAuth 头像和注册邮箱；绑定校验与令牌签发由各入口处理。

## 断言与可读性

- 使用断言前先检查 `HttpAsserts` 是否已有直接 API。非空、非空白、相等及集合非空等优先使用 `notNull`、`notBlank`、`equals`、`notEmpty` 及对应反向 API。
- 布尔变量直接使用 `isTrue`、`isFalse`，不与 `Boolean.TRUE`、`Boolean.FALSE` 比较；复合条件或没有对应 API 的判断使用布尔断言。
- 查询、写入、远程调用及校验方法的结果先赋给含义明确的局部变量，再断言，不为省一行代码将调用嵌入断言参数。简单字段比较及直接断言 API 不需要额外包装变量。
- 使用明确的变量和参数名，例如 `managerGrant`、`managerCreate`、`managerRemove`、`accountConflict`、`affectedRows`，避免泛化的 `command` 和无法表达实际结果的布尔变量。
- 避免重复校验、无依据的兜底和不必要的抽象；优先让职责和执行流程直接可读。
- 不以方法长度或行数作为拆分依据。没有实际复用价值、职责一致且执行顺序清楚的流程保留在一个方法中，可用明确的步骤注释帮助阅读。仅在存在实际复用价值，或某个步骤职责独立且提取后明显改善理解时拆分；避免拆分导致读者来回跳转。

## 方法定义顺序

- 各层整体先放提供给本域的操作，再集中放供其他域调用的操作；以下规则在各组内适用。
- Service 接口顺序按照 Controller。
- RepositoryFacade 接口顺序按照 Service。
- Biz 接口顺序按照 Service。
- Repository 接口顺序按照 RepositoryFacade 和 Biz；Facade 对应的方法整体在前，Biz 对应的方法在后。已继承的方法不重复声明。
- Dao 方法整体按照 Repository，包括 Facade 继承的方法；相似操作优先相邻排列。
- Mapper 接口顺序按照 Dao。
- 实现类沿用对应接口的方法顺序，Dao 遵循相似操作相邻的规则；私有辅助方法集中放在公共方法之后。
- 增加、删除或调整方法时同步维护相关层的定义顺序。

## 修改与验证

- 新增目录、类、方法和注释遵循现有风格；Javadoc 使用多行形式，作者使用 `shanhuiming`。
- 改动限定在目标用例和实体域，不借单个修改请求扩大重构范围。
- 接口或方法签名修改同步检查全部调用方；保留既有校验、错误响应和业务行为。
- 运行与改动相关的编译和必要验证；涉及流程、结果判断或边界行为时，使用有意义的回归测试，不编写仅重复实现的测试。
- `AGENTS.md` 只记录规范结论，不记录修改过程、阶段性实现状态或检查流水。
