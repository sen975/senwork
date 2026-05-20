# 17天软件测试学习打卡清单

时间：2026年5月12日 - 2026年5月28日

## 使用说明

- 每天建议学习 8 小时：`09:00-11:30` 看课与记笔记，`14:00-17:00` 实操项目，`19:30-21:00` 复盘与面试题。
- 每天完成后可在对应任务后手动打勾。
- 学习重点以功能测试、接口测试、SQL、Linux、JMeter、基础自动化和面试准备为主。

## Day 1｜05月12日｜测试基础入门

- 学习链接：软件测试总课 https://www.bilibili.com/video/BV1AsNZe6EEL/
- [ ] 了解软件测试岗位主要做什么
- [ ] 了解功能测试、接口测试、自动化测试、性能测试区别
- [ ] 了解测试流程和 bug 生命周期
- [ ] 记下 10 个基础术语
- [ ] 用你自己的话写 200 字“什么是软件测试”
- 今日产出：
- [ ] 一页测试基础笔记

## Day 2｜05月13日｜测试用例设计

- 学习链接：软件测试总课 https://www.bilibili.com/video/BV1AsNZe6EEL/
- [ ] 学会等价类划分
- [ ] 学会边界值分析
- [ ] 学会场景法
- [ ] 给登录功能写 10 条测试用例
- [ ] 给注册功能写 10 条测试用例
- 今日产出：
- [ ] 登录/注册测试用例文档

## Day 3｜05月14日｜HTTP 和接口基础

- 学习链接：MDN HTTP https://developer.mozilla.org/en-US/docs/Web/HTTP/Guides/Overview
- [ ] 理解 GET、POST、PUT、DELETE
- [ ] 理解常见状态码 200/400/401/403/404/500
- [ ] 理解 header、body、query、path
- [ ] 理解 token 和 cookie 基本区别
- [ ] 整理你项目 5 个接口
- 今日产出：
- [ ] 一张接口结构表

## Day 4｜05月15日｜Postman 入门

- 学习链接：Postman 入门 https://www.bilibili.com/video/BV1Ch5TzLENx/
- [ ] 安装并打开 Postman
- [ ] 学会发 GET 请求
- [ ] 学会发 POST 请求
- [ ] 学会设置环境变量
- [ ] 调通登录接口
- [ ] 调通商品列表接口
- 今日产出：
- [ ] Postman 截图 2 张

## Day 5｜05月16日｜Postman 断言与接口关联

- 学习链接：Postman 进阶 https://www.bilibili.com/video/BV15D4y1a77D/
- 学习链接：Postman 官方测试脚本 https://learning.postman.com/docs/writing-scripts/test-scripts/
- [ ] 学会检查状态码断言
- [ ] 学会检查返回字段断言
- [ ] 学会提取 token
- [ ] 学会把 token 传给下一个接口
- [ ] 给登录接口加断言
- [ ] 给商品列表接口加断言
- 今日产出：
- [ ] 一套最基础接口断言

## Day 6｜05月17日｜接口测试集合

- 学习链接：Postman 进阶 https://www.bilibili.com/video/BV15D4y1a77D/
- [ ] 学会 Collection
- [ ] 学会批量运行 Collection
- [ ] 把登录、商品列表、商品详情放进一个集合
- [ ] 尝试增加发布商品接口
- [ ] 记录 3 个异常测试点
- 今日产出：
- [ ] 你的项目第一版 Postman Collection

## Day 7｜05月18日｜SQL 基础查询

- 学习链接：MySQL 教程 https://www.bilibili.com/video/BV15t41177pv/
- 学习链接：MySQL 官方 SELECT https://dev.mysql.com/doc/refman/8.4/en/select.html
- [ ] 学会 SELECT
- [ ] 学会 WHERE
- [ ] 学会 ORDER BY
- [ ] 学会 LIMIT
- [ ] 对你项目数据库写 10 条 SQL
- 今日产出：
- [ ] SQL 练习文档

## Day 8｜05月19日｜SQL 多表查询

- 学习链接：MySQL JOIN https://dev.mysql.com/doc/en/join.html
- [ ] 理解 `inner join` / `left join`
- [ ] 查询用户和商品关联数据
- [ ] 查询订单和用户关联数据
- [ ] 查询投诉和订单关联数据
- [ ] 补 10 条 SQL
- 今日产出：
- [ ] 20 条可复用 SQL

## Day 9｜05月20日｜Linux 常用命令

- 学习链接：Linux 视频 https://www.bilibili.com/video/BV1WSt1z9EpE/
- 学习链接：Ubuntu CLI https://documentation.ubuntu.com/desktop/en/latest/tutorial/the-linux-command-line-for-beginners/
- [ ] 学会 `cd` / `ls` / `pwd`
- [ ] 学会 `cat` / `tail` / `grep`
- [ ] 学会 `ps` / `netstat`
- [ ] 学会查看日志
- [ ] 模拟查一次后端报错日志
- 今日产出：
- [ ] Linux 常用命令清单

## Day 10｜05月21日｜业务测试设计

- 学习链接：软件测试总课 https://www.bilibili.com/video/BV1AsNZe6EEL/
- [ ] 给商品发布写测试点
- [ ] 给下单流程写测试点
- [ ] 给退款流程写测试点
- [ ] 给投诉流程写测试点
- [ ] 给聊天功能写测试点
- 今日产出：
- [ ] 一份业务主流程测试清单

## Day 11｜05月22日｜JMeter 入门

- 学习链接：JMeter 教程 https://www.bilibili.com/video/BV1bgUQB7E3b/
- 学习链接：JMeter 官方 https://jmeter.apache.org/usermanual/get-started.html
- [ ] 安装并打开 JMeter
- [ ] 新建线程组
- [ ] 新建 HTTP 请求
- [ ] 跑通商品列表接口
- [ ] 查看结果树
- 今日产出：
- [ ] JMeter 测试截图

## Day 12｜05月23日｜JMeter 基础压测

- 学习链接：JMeter 教程 https://www.bilibili.com/video/BV1bgUQB7E3b/
- [ ] 学会设置并发数
- [ ] 学会看响应时间
- [ ] 学会看吞吐量
- [ ] 对一个接口做简单压测
- [ ] 记录压测结果
- 今日产出：
- [ ] 一页性能测试结果说明

## Day 13｜05月24日｜自动化测试认知

- 学习链接：Selenium Java https://www.bilibili.com/video/BV1Ts4y1f7gM/
- [ ] 理解什么是 UI 自动化
- [ ] 理解元素定位
- [ ] 理解断言
- [ ] 理解等待机制
- [ ] 理解 POM 思想
- [ ] 记住自动化测试适合哪些场景
- 今日产出：
- [ ] 一页自动化测试概念笔记

## Day 14｜05月25日｜面试题第一轮

- 学习链接：软件测试面试 300 问 https://www.bilibili.com/video/BV1Z8411T7RU/
- [ ] 准备“什么是黑盒测试”
- [ ] 准备“如何设计登录测试用例”
- [ ] 准备“token 和 session 区别”
- [ ] 准备“接口测试流程”
- [ ] 准备“发现 bug 怎么定位”
- 今日产出：
- [ ] 10 个高频面试题答案

## Day 15｜05月26日｜项目包装

- 学习链接：复习 Postman、JMeter、面试题相关链接
- [ ] 把你的校园交易平台整理成测试项目
- [ ] 写项目背景
- [ ] 写测试模块
- [ ] 写测试方法
- [ ] 写使用工具
- [ ] 写测试结果
- 今日产出：
- [ ] 一段简历项目描述初稿

## Day 16｜05月27日｜模拟面试

- 学习链接：软件测试面试 300 问 https://www.bilibili.com/video/BV1Z8411T7RU/
- [ ] 做一次 30 分钟模拟面试
- [ ] 回答“为什么转测试”
- [ ] 回答“你做过哪些接口测试”
- [ ] 回答“你会 SQL 吗”
- [ ] 回答“你会 Linux 吗”
- [ ] 回答“你了解自动化吗”
- 今日产出：
- [ ] 一版 1 分钟自我介绍
- [ ] 一版项目介绍稿

## Day 17｜05月28日｜投递准备

- 学习链接：复盘前 16 天的笔记和视频
- [ ] 完善简历
- [ ] 整理项目截图
- [ ] 整理 Postman 截图
- [ ] 整理 JMeter 截图
- [ ] 整理 SQL 能力描述
- [ ] 开始投递初级测试岗位
- 今日产出：
- [ ] 可投递简历
- [ ] 第一批投递记录

## 每日固定动作

- [ ] 看课至少 2 小时
- [ ] 实操至少 3 小时
- [ ] 记笔记至少 30 分钟
- [ ] 复盘至少 30 分钟
- [ ] 围绕你自己的项目练测试，不空学

## 17天最终必须拿到的 5 个成果

- [ ] 一份功能测试用例
- [ ] 一套 Postman 接口测试集合
- [ ] 20 条左右 SQL
- [ ] 一份 JMeter 简单压测记录
- [ ] 一段测试项目简历描述
