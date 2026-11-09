[![Build Status](https://github.com/eozoo/hub-admin/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/eozoo/hub-admin/actions)
![Static Badge](https://img.shields.io/badge/Java-17-brightgreen)
![Maven central](https://img.shields.io/badge/release-1.0.3-brightgreen)
[![codecov.io](https://codecov.io/github/eozoo/hub-admin/coverage.svg?branch=master)](https://codecov.io/github/eozoo/hub-admin?branch=master)
[![License](https://img.shields.io/badge/license-Apache--2.0-brightgreen)](http://www.apache.org/licenses/LICENSE-2.0.txt)

## hub-admin 系统管理

hub-admin 提供 Hub 的账号、租户、权限和系统运维能力，并维护办公审批的业务单据。

## 业务模块

| 模块 | 主要能力 |
| --- | --- |
| 认证与个人中心（auth） | 账号登录与注册、LDAP 和 OAuth 认证、身份绑定、个人资料、会话与 API 令牌管理。 |
| 租户与权限（rbac） | 租户与管理员管理、全局账号和租户成员维护、部门岗位、角色、菜单及数据权限授权。 |
| 系统管理（sys） | 系统参数、数据字典、附件、告警、操作日志，以及意见反馈和系统评分。 |
| 消息公告（notice） | 公告发布、站内收件与互动，以及业务消息的类型、模板、渠道、发送策略和记录管理。 |
| 办公审批（oa） | 维护请假、会议和采购单据，由 hub-flow 执行流程，由 hub-job 调度单据同步。 |
| 门户应用（home） | 维护门户应用及其授权关系，提供应用 OAuth 授权和门户成员资料接口。 |

## 设计文档

- 账号与授权 · [认证](docs/design-auth.md)、[租户](docs/design-tenant.md)、[RBAC](docs/design-rbac.md)
- 系统管理 · [参数与告警](docs/design-system.md)、[字典](docs/design-dict.md)、[附件](docs/design-attach.md)、[操作日志](docs/design-operation.md)、[反馈与评分](docs/design-issue.md)
- 业务协作 · [消息公告](docs/design-notice.md)、[流程与办公单据](https://github.com/eozoo/hub-flow/blob/master/docs/design-flow.md)
