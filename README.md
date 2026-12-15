# 基于SpringBoot+Vue的医院信息管理系统的设计与实现

**项目编号** `A-075`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-075，基于SpringBoot+Vue的医院信息管理系统的设计与实现」。具体材料以回复为准。

## 项目简介

本项目旨在利用前后端分离开发模式，结合 SpringBoot 的敏捷开发优势与 Vue.js 的响应式前端特性，构建一个功能完善、性能稳定、界面友好、易于维护的现代化医院信息管理系统。

开发一套功能完备、运行稳定的系统，涵盖患者管理、药品库存、门诊接诊、财务统计等核心功能，并配备完善的权限管理体系。系统采用模块化设计思路，确保各功能模块之间的独立性与协同性，便于后期维护与升级。

#### 适用角色

- **系统管理员**　拥有全部权限，负责系统管理、用户管理、角色权限分配。
- **医生**　门诊接诊、患者病历管理、处方开具、检查申请。
- **药房人员**　药品信息管理、药品出入库管理、处方发药。
- **财务人员**　收费管理、费用查询、财务报表统计。
- **管理员**　系统最高权限，负责全局监管、用户管理、数据维护、统计分析。
- **普通用户**　注册登录后使用系统的核心业务功能。

#### 核心功能

**系统管理模块**

- **用户管理**　管理系统用户账号，包括新增、修改、删除、查询用户信息。
- **角色管理**　定义系统角色（管理员、医生、护士、药房人员、财务人员等），分配不同权限。
- **权限管理**　基于角色的权限控制体系（RBAC），控制不同角色对系统功能和数据的访问权限。
- **系统日志**　记录用户操作日志，便于审计和问题排查。

**患者管理模块**

- **患者信息登记**　录入患者基本信息（姓名、性别、年龄、联系方式、身份证号、病史等）。
- **患者信息查询**　按姓名、编号、联系方式等条件查询患者信息。
- **患者病历管理**　记录和管理患者的就诊病历、诊断记录。
- **患者列表展示**　分页展示所有患者信息，支持排序与筛选。

**门诊接诊模块**

- **挂号管理**　患者挂号登记，选择科室和医生。
- **接诊记录**　医生填写接诊信息，包括主诉、现病史、诊断结果。
- **处方开具**　医生为患者开具电子处方，关联药品信息。
- **就诊历史**　查看患者历次就诊记录。

**药房管理模块（药品库存）**

- **药品信息管理**　录入、修改、删除药品基本信息（名称、规格、单位、价格、厂家等）。
- **药品库存管理**　实时查看药品库存数量，支持库存预警。
- **药品入库**　记录药品采购入库信息。
- **库存查询**　按药品名称、分类等条件查询库存情况。

**财务统计模块**

- **收费管理**　门诊收费、住院收费的费用结算。
- **费用查询**　查询患者的费用明细和缴费状态。
- **财务报表**　生成日/月/年财务统计报表。
- **收入统计**　按科室、项目等维度统计收入数据。

**个人中心模块**

- **个人信息**　查看和修改当前登录用户的个人基本信息。
- **操作记录**　查看个人的操作历史记录。

该模块的接口由框架路由直接映射到处理函数，核心逻辑集中在服务端对数据表的读写与参数校验上。请求参数与返回结构遵循第 2 章 3.4 节的统一约定。

#### 系统设计

- **前端框架**　Vue 3（渐进式JavaScript框架）。

**主要待解决技术问题**

前后端数据交互 — RESTful API 设计，JSON 数据格式约定。三大框架集成 — SpringBoot + SpringMVC + MyBatisPlus 框架整合。类属性与数据库字段映射 — 实体类属性与数据库表字段的正确对应。

## 界面截图

[![演示视频 00:25](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/01.jpg)
[![演示视频 00:34](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/02.jpg)

[![演示视频 00:52](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/03.jpg)
[![演示视频 01:11](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/965c34cdbc9e1cb0724103329bc70dbc7bf74ff9/assets/project-details/a-075/10.jpg)

图片来自项目原始截图、演示视频截帧。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-075」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
