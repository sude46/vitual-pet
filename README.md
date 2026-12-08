# 虚拟宠物养成与日记系统

Java Web 课程设计项目，采用经典 **SSM（Spring + Spring MVC + MyBatis）+ JSP** 实现，运行在 Tomcat 10.1。
系统围绕“领养宠物—日常互动—自动结算—三类日记—图鉴收集—广场分享”的闭环展开，区分普通用户与管理员两种角色。

## 1. 技术栈

| 层次 | 技术 |
| --- | --- |
| 视图 | JSP、JSTL 3.0、原生 CSS、Three.js r149（本地引入）3D 宠物小屋 |
| 控制层 | Spring MVC 6.2.19（注解 Controller） |
| 业务层 | Spring 6.2.19（IoC、声明式事务、`@Scheduled`） |
| 持久层 | MyBatis 3.5.16（Mapper 接口 + XML） |
| 数据库 | MySQL 8.0（InnoDB、utf8mb4） |
| 连接池 | HikariCP 5.0.1 |
| Web 容器 | Tomcat 10.1.59（`jakarta.servlet`） |
| 构建 | Maven 3.9、JDK 17 |

> Tomcat 10 只支持 `jakarta.*` 命名空间，因此项目使用 Spring 6 + JSTL 3.0，而不是课本里 Spring 5 + `javax.servlet` 的旧组合。

## 2. 功能清单

### 2.1 用户端

- 注册 / 登录 / 退出；注册后自动赠送两种基础道具
- 宠物种类浏览与领养（共 9 种，每人最多 3 只）
- 3D 宠物小屋：首页展示、详情页可交互；宠物会呼吸、眨眼、走动、摇尾巴，喂食/玩耍/使用道具或点击时播放反应动画（WebGL 不可用时自动降级为插画）
- 小屋布置：奶油 / 森林 / 星空三种主题，每个宠物独立保存
- 宠物装扮：19 种装饰（蝴蝶结、贝雷帽、小草帽、花环、星星发夹、派对帽、光环、耳罩、耳边小花、圆框 / 墨镜、铃铛、围巾、领结、奖牌、披风、小翅膀、小书包、围兜），每只最多佩戴 4 件，另可选 6 种项圈颜色
- 小屋摆件：小球、毛线球、相框、彩旗，可自由勾选；墙上挂木质宠物门牌
- 成长系统：互动获得经验与亲密度，自动升级并解锁等级称号；9 级为“家人”
- 成就墙：安家啦、长大了一岁、细心照料、手账作者、毛孩子之家、形影不离
- 亲密度排行榜：按公开宠物的亲密度、等级排序，展示陪伴天数
- 宠物主页：饥饿 / 心情 / 健康进度条、等级与经验条、状态标签、最近一条内心日记
- 互动：喂食、玩耍、使用背包道具；属性变化实时汇总
- 金币经济：每日签到 +10 金币；喂食 / 玩耍 / 使用道具每次 +2 金币，每日上限 20
- 金币商店：用金币购买上架道具并自动放入背包，展示余额与最近 10 条金币流水
- 培养日记：分页查看、按日期筛选、补写备注
- 内心日记：只读，以便签墙形式展示系统按规则生成的正文
- 主人心得：新增 / 编辑 / 删除；公开后进入待审核
- 我的图鉴：已领养种类、用过的道具、经历过的状态
- 广场：查看审核通过的心得与主人公开的宠物，并可举报；公开宠物可进入只读详情页，查看它的 3D 小屋、当前装扮与成长数据
- 导出：通过原生 Servlet 将一只宠物的三类日记与图鉴导出为单个 HTML 文件
- 个人中心：修改昵称、修改密码

> 视觉采用奶油手账风：纸张质感、胶带、拍立得宠物卡和便签日记墙，与“养成 + 日记”的主题一致。

### 2.2 管理端（`/admin/login`）

- 数据总览：用户数、宠物数、待审心得、未处理举报
- 用户管理：分页、禁用 / 解禁、删除（级联清理宠物与日记）
- 宠物种类管理：新增 / 编辑 / 上传图片 / 启停 / 删除
- 道具管理：新增 / 编辑 / 上传图片 / 设置售价 / 上下架 / 删除
- 心得审核：待审 / 已通过 / 已驳回 / 全部，可填写驳回原因
- 举报处理：标记已处理并填写备注
- 宠物管理：查看全部宠物、删除（级联清理日记）
- 培养日记 / 内心日记：分页查看与删除
- 立即结算：手动触发一次全宠物结算，便于答辩演示

## 3. 目录结构

```
virtual-pet
├─ pom.xml
├─ sql/init.sql                     # 建库、建账号、建表、演示数据
├─ scripts/run-tomcat.ps1           # 使用独立 CATALINA_BASE 构建并启动
└─ src/main
   ├─ java/com/petdiary
   │  ├─ controller/                # 页面与接口控制器
   │  ├─ service / service.impl     # 业务层
   │  ├─ mapper/                    # MyBatis Mapper 接口
   │  ├─ entity/                    # 实体
   │  ├─ interceptor/               # 登录拦截、管理员拦截
   │  ├─ filter/                    # UTF-8 编码、CSRF Token、安全响应头
   │  ├─ listener/                  # 启动初始化上传目录
   │  ├─ servlet/                   # 原生导出 Servlet
   │  └─ util/                      # 分页、密码（BCrypt）、状态工具
   ├─ resources
   │  ├─ applicationContext.xml     # 根容器
   │  ├─ spring-mvc.xml             # MVC 容器
   │  ├─ mybatis-config.xml
   │  ├─ jdbc.properties / app.properties
   │  └─ mapper/                    # 14 个 Mapper XML
   └─ webapp
      ├─ WEB-INF/web.xml            # Listener、Filter、Servlet 注册
      ├─ WEB-INF/views/             # JSP 页面
      └─ static/                    # CSS、SVG 插画、Three.js 与 3D 场景脚本
```

## 4. 数据库初始化

```powershell
cd e:\virtual-pet
cmd /c "mysql -u root -p --default-character-set=utf8mb4 < sql\init.sql"
```

脚本会创建数据库 `petdiary`、应用账号 `petdiary / PetDiary@2026`，以及 15 张表和演示数据。
脚本可重复执行（开头会 DROP 并重建表）。

如果数据库是旧版本，按顺序执行增量脚本即可，不会清空已有数据：

```powershell
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v2_3d.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v3_growth.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v4_room.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v5_dress.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v6_multi_dress.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v7_integrity_indexes.sql"
mysql -u petdiary -p --default-character-set=utf8mb4 petdiary -e "source sql/upgrade_v8_economy.sql"
```

| 脚本 | 内容 |
| --- | --- |
| `upgrade_v2_3d.sql` | 9 种宠物与 `model_key` |
| `upgrade_v3_growth.sql` | 等级 / 经验 / 亲密度、成就表与成就定义 |
| `upgrade_v4_room.sql` | 3D 小屋主题字段 |
| `upgrade_v5_dress.sql` | 宠物头饰、项圈颜色与小屋摆件字段 |
| `upgrade_v6_multi_dress.sql` | 头饰升级为逗号分隔的多装饰字段（最多 4 件） |
| `upgrade_v7_integrity_indexes.sql` | 排行榜、举报、广场查询所需复合索引 |
| `upgrade_v8_economy.sql` | 金币余额、道具售价、金币流水与每日签到表 |

## 5. 构建与运行

### 方式一：脚本启动（推荐）

```powershell
cd e:\virtual-pet
powershell -ExecutionPolicy Bypass -File scripts\run-tomcat.ps1
```

脚本会执行 Maven 打包，在 `.runtime/tomcat` 建立独立的 `CATALINA_BASE`，复制配置与 WAR 后前台启动 Tomcat。
默认访问 <http://localhost:8081/petdiary/>（本机 8080 常被 Docker/WSL 占用）。

脚本顶部可修改 `CATALINA_HOME` 与 `JAVA_HOME`；端口可通过 `-Port` 指定，例如：

```powershell
powershell -ExecutionPolicy Bypass -File scripts\run-tomcat.ps1 -Port 8080
```

> 如果打开 `http://localhost:8080/` 看到的是其他项目，说明该端口已被 Docker/WSL 等服务占用，请改用脚本输出的 8081 地址。

### 方式二：IDEA + Smart Tomcat

1. Maven 面板执行 `clean package`，得到 `target/petdiary.war`；
2. Smart Tomcat 新增配置，Deployment directory 选择 `src/main/webapp`，Context path 填 `/petdiary`；
3. 启动后访问 <http://localhost:8080/petdiary/>。

> 注意：编译必须带 `-parameters`（`pom.xml` 已配置），否则 Spring 6 无法解析 `@RequestParam` 参数名。

## 6. 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 普通用户 | alice | 123456 |
| 普通用户 | bob | 123456 |

管理员入口：<http://localhost:8080/petdiary/admin/login>

## 7. 关键设计说明

### 7.1 三类日记区分

- **培养日记**：由喂食、玩耍、使用道具、领养等动作自动生成，用户只能补写 100 字以内备注。
- **内心日记**：只读，任何用户都不能手写正文；由定时结算按“规则标签”从模板表随机选取生成。
- **主人心得**：用户自由撰写，与培养日记完全分离；公开后必须经管理员审核。

### 7.2 属性与状态

- 三项属性范围均为 0–100，所有变更统一做边界裁剪。
- 状态优先级：健康 < 30 为虚弱；否则饥饿 < 30 为饥饿；否则心情 < 30 为低落；其余为正常。
- 每次结算：饥饿 -5；若饥饿 < 30，心情与健康再各 -3。若一个结算间隔内有过互动，本轮不衰减。
- 单次结算最多补算 288 个周期（约 1 天），可通过 `pet.settle.max.steps` 调整；每只宠物独立事务，避免长事务和互相影响。

### 7.3 内心日记生成规则

- 触发：本次结算属性或状态发生变化，或距该宠物上一条内心日记已超过 `pet.inner.diary.interval.minutes`（默认 60 分钟），避免每 5 分钟生成一条。
- 标签优先级：虚弱 → 最近一次互动（喂食 / 玩耍 / 道具）→ 饥饿 → 心情 > 80 → 长时间未互动 → 正常。
- 模板表 `inner_template` 按标签存放多条文案，生成时随机取一条。

### 7.4 权限与安全

- 会话保存登录用户，未登录访问受限路径由 `AuthInterceptor` 跳转登录；管理员路径由 `AdminInterceptor` 二次校验角色。
- 所有写操作带 CSRF Token（`CsrfFilter` + 表单隐藏域）；文件上传表单把 Token 放在查询串上，AJAX 请求通过 `X-CSRF-Token` 请求头携带。
- 密码使用 BCrypt（cost 10）存储；旧版“随机盐 + SHA-256”账号在登录成功后自动升级为 BCrypt，不影响已有演示数据。
- 登录失败防护：同一用户名 + IP 连续失败 5 次锁定 10 分钟，可通过 `app.properties` 调整；失败记录闲置 60 分钟后自动清理，避免随机用户名撑大内存。
- 宠物 ID 统一做归属校验，不能操作他人宠物。
- 上传限制：仅 jpg/png/gif，单文件 ≤ 2MB；同时校验文件头魔数，要求扩展名与真实图片类型一致，随机文件名保存到容器外置目录。
- 安全响应头：`X-Content-Type-Options`、`X-Frame-Options`、`Referrer-Policy`、`Permissions-Policy`；CSP 已收紧为 `script-src 'self'`，页面脚本全部外置。
- 会话 Cookie 通过 `META-INF/context.xml` 设置 `SameSite=Lax`。
- 密码长度 6–64 位，且不超过 BCrypt 可处理的 72 字节。
- 金币扣减使用 `SELECT ... FOR UPDATE` 行锁，避免并发购买导致余额透支；签到通过 `(user_id, checkin_date)` 唯一键防止重复领取；互动收益先锁用户行再统计当日上限。
- 数据库连接可通过 `-Djdbc.url`、`-Djdbc.username`、`-Djdbc.password` 覆盖（`applicationContext.xml` 已设置 `system-properties-mode="OVERRIDE"`），生产环境不要把真实密码写进仓库。

### 7.5 3D 宠物小屋

- 使用 Three.js r149 在浏览器端用基础几何体拼装房间（地板、窗户、地毯、宠物床、食盆、绿植）和宠物，不依赖任何外部模型文件或 CDN，断网也能演示。
- 9 种宠物共用一个骨架，通过 `pet_species.model_key` 切换耳朵、尾巴、配色和特征（企鹅的鳍与喙、熊猫的黑眼圈等）。
- 小屋主题保存在 `pet.room_theme`：奶油（暖米色）、森林（浅绿 + 多一盆植物和蘑菇）、星空（深色墙 + 月亮星星 + 暖灯）。
- 装扮保存在 `pet.accessory`（逗号分隔，最多 4 件）、`pet.collar_color`、`pet.room_props`：装饰与项圈直接挂在宠物模型上，小球、毛线球、相框、彩旗放在房间里；前后端都会校验 4 件上限。
- 墙上用 CanvasTexture 生成木质挂牌门牌（木纹、爪印、吊绳与钉子），比原来的白纸牌更贴合小屋。
- 首页与宠物详情页都以展示模式面向镜头，方便看清装扮；公开宠物详情页复用同一套 3D 渲染。
- 等级配饰会出现在 3D 模型上：5 级且未戴头饰时戴小皇冠。
- 动画包括呼吸、眨眼、尾巴摆动、随机走动；点击小屋、喂食、玩耍、使用道具会触发跳跃、旋转和爱心粒子。
- 属性状态会影响姿态：虚弱时趴下、饥饿时走得更慢。
- WebGL 不可用或脚本异常时自动降级显示原来的 2D 插画。

### 7.6 成长与成就

- 每次互动获得 12 点经验、3 点亲密度；经验达到 `60 + (等级 - 1) × 30` 时升级。
- 等级称号：1–2 初识、3–4 熟悉、5–6 亲密、7–8 挚友、9+ 家人。
- 亲密度与陪伴天数展示在宠物主页、列表、成就页和排行榜。
- 成就由 `AchievementServiceImpl.refresh()` 按实时数据判定并写入 `user_achievement`，使用 `INSERT IGNORE` 保证同一成就只解锁一次。
- 排行榜只统计主动公开的宠物，避免暴露私有宠物信息。

### 7.7 定时任务

`SettlementServiceImpl` 上的 `@Scheduled` 每 5 分钟执行一次（间隔可通过 `app.properties` 的 `pet.settle.interval.ms` 调整），首次延迟 30 秒。
每只宠物在独立的 `TransactionTemplate` 中结算，失败只影响当只宠物；结算只更新属性、状态和结算时间，并用旧值做条件更新，避免覆盖结算期间用户刚完成的互动。
后台“立即结算”按钮与定时任务调用同一套业务逻辑，仅用于演示。

### 7.8 金币与商店

- 金币余额保存在 `user.coins`，新用户默认 50，所有变动写入 `coin_log`（含变动值、原因与变动后余额），方便核对与展示流水。
- 收入来源：每日签到 +10（`daily_checkin` 表按用户和日期唯一）；喂食 / 玩耍 / 使用道具每次 +2，通过按日汇总 `coin_log` 控制每日最多 20。
- 支出：在 `/shop` 购买上架道具，价格取 `item.price`（后台可维护，默认 30，最低 1 金币）。
- 并发安全：扣款前对用户行执行 `SELECT ... FOR UPDATE`，余额不足直接抛出业务异常；购买成功后背包 `user_item` 不存在则新增、已存在则累加数量。
- 道具下架只影响购买，已经买进背包的道具仍然可以正常使用。
- 宠物三项属性都满时，互动不再增加经验、亲密度与金币，避免刷成长。
- 页面展示：余额、签到状态、商品卡片（属性变化与价格）以及最近 10 条金币流水。

## 8. 演示路径建议

1. 首页 → 注册新账号 → 自动赠送道具；
2. 宠物种类 → 领养 → 宠物主页喂食 / 玩耍 / 使用道具；
3. 打开顶部“商店”→ 每日签到领金币 → 购买道具 → 返回宠物主页在背包中使用；
4. 培养日记查看变化摘要并补写备注；切换内心日记查看只读文案；
5. 宠物主页多互动几次，观察经验条与等级变化；打开“成长”查看成就墙；
6. 切换奶油 / 森林 / 星空小屋主题，给宠物最多选 4 件装饰、项圈和摆件，保存后观察 3D 变化与木质门牌；再打开广场里的公开宠物详情页核对展示一致；
7. 写一篇公开心得 → 管理员登录审核 → 广场可见；
8. 广场举报 → 管理员处理举报；
9. 查看亲密度排行榜；
10. 个人主页导出 HTML 记录；
11. 管理员后台“立即结算” → 回前台查看属性下降与新的内心日记；
12. 管理员禁用用户、调整道具价格、上下架道具、删除宠物等后台操作。

## 9. 自动化测试（JUnit 5）

项目内置 55 个自动化测试，覆盖工具类与服务层核心业务。

运行前需保证 MySQL 已启动，且已执行 `sql/init.sql` 初始化数据库。测试与开发共用同一个数据库，
但每个用例都运行在事务中并在结束后自动回滚，不会污染演示数据；测试容器不启用定时结算任务。

```powershell
cd e:\virtual-pet
mvn test
```

| 测试类 | 覆盖内容 |
| --- | --- |
| `PasswordUtilTest` | BCrypt 加密与校验、旧版“盐 + SHA-256”兼容、非法存储格式 |
| `PasswordUpgradeTest` | 旧密码登录成功后自动升级为 BCrypt |
| `LoginAttemptServiceTest` | 连续失败锁定、成功登录后计数清零 |
| `StatusUtilTest` | 状态优先级、0–100 边界裁剪、动作与审核文案映射 |
| `UserServiceTest` | 注册登录、重复用户名、密码长度与上限、账号禁用、修改密码、注册赠礼 |
| `PetServiceTest` | 领养默认值、3 只上限、互动成长、5 次升级、装扮 4 件上限与非法值、主题校验、排行榜只含公开宠物 |
| `JournalServiceTest` | 公开心得审核闭环、私密隔离、驳回原因必填、修改后重新待审、越权校验 |
| `SettlementServiceTest` | 结算属性衰减、刚互动不衰减、属性不低于 0 |
| `AchievementServiceTest` | 首次领养与 3 种宠物成就解锁、重复刷新幂等 |
| `EconomyServiceTest` | 签到奖励与重复签到、购买扣款与背包累加、余额不足、下架道具不能购买但可使用、售价必须大于 0、属性已满不再刷成长、互动金币每日上限 |
| `CascadeDeleteTest` | 删除用户 / 宠物时级联清理相关数据 |
| `UploadServiceTest` | 图片魔数校验、扩展名与真实类型一致性 |

`mvn test` 会输出 `Tests run: 55, Failures: 0, Errors: 0`。

