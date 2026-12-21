# 多线程智能体追捕仿真系统

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

> Java 程序课程设计（2026-2027-1）
> 多线程并发 · 共享记忆协作 · 寻路算法 · 对局数据统计

## 一、项目简介

迷宫中有 1 只兔子（逃逸者）与 N 个机器人（追捕者），每个智能体由独立线程驱动并发行动。
机器人通过线程安全的共享记忆协作，一旦获知兔子位置便用最短路径前往围堵；兔子则寻找出口逃脱。
系统全程记录对局数据入库，用于对比不同策略与不同机器人数量下的抓捕效率。

## 二、技术栈

| 类别 | 技术选型 | 说明 |
|---|---|---|
| 开发语言 | **Java 21**（JDK 21 或更新） | 使用 record 表示坐标、枚举与 switch 表达式 |
| 图形界面 | **Java Swing + Java 2D** | 迷宫渲染、智能体绘制、指标面板、策略切换 |
| 并发 | `java.util.concurrent` | 每智能体一线程 + `CyclicBarrier` 同步 tick 推进 |
| 线程安全容器 | `ConcurrentHashMap` / `AtomicReference` | 共享记忆（探索图、兔子情报、占位表） |
| 同步控制 | `ReentrantLock` + `Condition` | 全局暂停 / 恢复 / 调速 |
| 算法 | 自研 | 迷宫生成（递归回溯、随机 Prim）、BFS/A* 寻路、探索与围堵策略 |
| 数据库 | **MySQL 8.0** | 对局记录、每局指标、策略对比实验数据 |
| 数据访问 | **JDBC**（mysql-connector-j 8.x） | 手写 DAO，对局结束一次性写入 |
| 构建打包 | `javac` + `jar`（`build.bat` 一键脚本） | 不依赖 Maven / Gradle |
| 运行环境 | Windows + JDK 21 + MySQL 8.0 | 无数据库时仍可运行，仅不做统计存档 |

## 三、功能模块

| 分类 | 功能 |
|---|---|
| 迷宫 | 递归回溯 / 随机 Prim 两种生成算法，可指定尺寸与随机种子 |
| 智能体 | 兔子（逃逸者）与机器人（追捕者），每实体独立线程 |
| 共享记忆 | 已探索格子、兔子最后已知位置、瞬时占位表，全部并发安全 |
| 策略 | 兔子：贪心出口 / 威胁度规避；机器人：随机游走 / 系统化探索 / 协作围堵 |
| 寻路 | BFS 与 A* 两种实现，可切换对比 |
| 运行控制 | 开始、暂停、单步、调速、重新生成；守护线程计时与超时判负 |
| 可视化 | 迷宫与智能体实时渲染、感知范围、已探索热区、追捕路径 |
| 统计 | 抓捕耗时、总步数、探索覆盖率、各机器人贡献度 |
| 数据存档 | 对局结果与指标写入 MySQL，支持历史查询与策略对比 |

## 四、数据库设计

数据库名：`chasesim`，字符集 `utf8mb4`。

| 表名 | 字段要点 | 用途 |
|---|---|---|
| `tb_match` | id, maze_width, maze_height, seed, generator, robot_count, bunny_strategy, robot_strategy, result, ticks, cost_ms, created_at | 对局主记录 |
| `tb_match_metric` | id, match_id, metric_name, metric_value | 每局的扩展指标（覆盖率、平均决策耗时等） |
| `tb_robot_score` | id, match_id, robot_id, first_sighting, steps, captured | 各机器人贡献度明细 |
| `tb_experiment` | id, name, description, created_at | 对比实验分组（如同一批参数的多局） |

## 五、目录结构

```
多线程智能体追捕仿真/
  ChaseSim/src/
    Main.java                  # 程序入口
    model/                     # Position / Cell / Maze / Agent / Bunny / Robot / SharedMemory
    pathfind/                  # PathFinder 接口与 BFS / A* 实现
    strategy/                  # 兔子与机器人的各类移动策略
    controller/                # SimulationEngine（tick 与屏障）、RefereeThread、SpeedController
    db/                        # 连接管理、DAO、对局写入
    view/                      # 迷宫面板、智能体渲染、指标面板、控制栏
  lib/                         # mysql-connector-j 驱动
  sql/schema.sql               # 建库建表脚本
  tools/                     # SelfTest 自测
  docs/                      # 开题报告与设计文档
  build.bat / run.bat / run_tests.bat
```

## 六、运行方式

```
1) （可选）执行 sql/schema.sql 建库建表；未建库时程序自动跳过存档功能
2) 修改 db/DbConfig.java 中的连接地址、用户名、密码
3) build.bat        编译并打包
4) run.bat          启动界面
5) run_tests.bat    运行逻辑自测
```

## 七、当前进度

- 已完成：迷宫生成、智能体模型、BFS 寻路、策略接口、Swing 可视化、自测（1106 项断言全部通过）、jar 打包。
- 待完成：智能体线程化与 `CyclicBarrier` 同步、A* 寻路、协作围堵策略、MySQL 对局存档。
