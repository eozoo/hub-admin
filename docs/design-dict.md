# 字典设计

## 核心结论

**字典按租户隔离，以类型编码关联字典项；业务读取同时要求类型和字典项启用。** 类型改码、状态变化及字典编辑必须同步维护关联和缓存。

类型与字典项具有独立 Controller、Service；领域统一由 SysDict 的 Biz、Repository、Dao 管理，类型保留独立 Mapper。模块数据由 SysModule 提供，后台维护，只开放查询树。

## 数据模型

| 表/模型 | 职责与约束 |
|---|---|
| `sys_module` | 租户模块编码、父编码、名称、排序、状态及模板标记 |
| `sys_dict_type` | 租户、所属模块、类型编码/名称、状态、模板标记、备注；同租户类型编码唯一 |
| `sys_dict` | 租户、类型编码、字典编码/名称/值、值类型及解析器、排序、默认标记、样式、状态、模板标记、备注；同租户同类型字典编码唯一 |
| `DictPto` | 包含类型与模块名称的查询投影 |
| `DictCodePto` | 类型编码与字典编码构成的缓存失效目标 |

类型与项使用物理删除，不使用表间外键。dict_code 是识别编码，dict_name 用于展示，dict_value 是按 value_type 转换的业务值。

## 类型与字典项维护

- 类型所属模块须存在，编码不得冲突；只有系统租户 ID 1 可设置模板标记。
- 类型改码同步迁移所属字典项的 type_code，并清理旧、新编码的缓存。
- 类型启停不逐条修改字典项状态；删除类型同时删除所属项。
- 字典值须能按声明类型转换，custom 类型必须指定解析器；持久化保存文本值。
- 一个类型最多有一个启用的默认项；新增、编辑和启用默认项均检查冲突。
- 字典项可修改类型及编码，旧、新查询结果都需失效。
- 按租户和 ID 查询未命中时，普通编辑、删除及状态操作静默结束。

## 查询范围

| 查询 | 规则 |
|---|---|
| 管理列表、详情、导出 | 当前租户，可维护停用类型和字典项；按需关联模块与类型名称 |
| 按类型读取业务字典 | 类型及字典项均启用，按排序值、主键排序 |
| 按类型和字典编码读取 | 类型及字典项均启用，未命中为空 |

模板复制后属于目标租户自己的数据；运行时不跨租户联合读取系统模板。导出状态由枚举转换，不在业务表保存导出展示字段。

## 缓存

| 内容 | 缓存及键 |
|---|---|
| 类型下字典列表 | DICT_TYPE：`tenant:{tenantId}:{typeCode}` |
| 指定字典 | DICT_CODE：`tenant:{tenantId}:{typeCode}:{dictCode}` |

- Dao 缓存读取，Biz 按受影响类型和编码失效，不全量清库。多个键通过缓存接口逐项 evict，不保证 Redis 原子批量删除。
- 类型改码覆盖旧、新编码及可能存在的空结果；类型状态变更失效所属项；字典变更清理旧、新项和相关类型列表。
- 框架通过 spring.cache.cache-null-values 决定是否缓存 null，默认 true；空列表不受该开关影响。
- 缓存由事务感知装饰器管理：事务提交后执行 put/evict，回滚不执行，无事务立即执行；替换缓存管理器须保留这一语义。

## 初始化与实现定位

初始化将系统模板复制到公共租户及演示租户；运行时创建租户尚未自动复制模块和字典模板。

- [字典领域](../hub-admin-domain/src/main/java/com/cowave/hub/admin/domain/sys/biz/impl/SysDictBizImpl.java)、[字典 Dao](../hub-admin-infra/src/main/java/com/cowave/hub/admin/infra/sys/dao/SysDictDao.java)。
- [sys.ddl.sql](../hub-admin-app/src/main/resources/sql/postgres/1.0.5/sys.ddl.sql)、[sys.dml.sql](../hub-admin-app/src/main/resources/sql/postgres/1.0.5/sys.dml.sql)。
