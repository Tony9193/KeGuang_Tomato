# 刻光 · Android

极简专注与番茄钟工具，带 Lv.100 成长体系与多厂商灵动岛 / 灵动胶囊支持。

## 技术栈

- Kotlin 2.0、Jetpack Compose、Material 3
- Room、Preferences DataStore
- 前台 Service、常驻通知、检查点恢复
- minSdk 26 / targetSdk 35

## 已实现

- 番茄倒计时与正向计时双模式，可暂停 / 继续 / 结算 / 放弃
- 四科专注计时、可配置科目与目标
- 按时间戳和有效区间计时，5 秒检查点、进程恢复、会话去重
- 原版等级曲线、超额经验折算、Lv.100 后继续升级
- 跨日/跨年统计、连续学习、30 天与全年热力图
- 六种界面风格：经典、磨砂玻璃、柔和拟态、手绘纸感、液态玻璃和 Material You
- 明暗模式、自定义十六进制主题色、动态取色、圆角、字体缩放、减少动效/透明
- 首页极简收纳：计时配置抽屉、等级卡片、科目进度均可折叠隐藏
- 设置入口位于统计页右上角，底部导航只保留专注与统计
- 灵动岛 / 灵动胶囊：小米澎湃焦点通知、OPPO 流体云、vivo 原子岛、荣耀灵动胶囊、
  Android 16+ 实时活动（Promoted Ongoing），以及不依赖厂商白名单的通用顶部悬浮胶囊
- JSON 备份导入导出（系统文件选择器，无存储权限）

## 使用 Android Studio 打开

1. 在 Android Studio 中选择 **Open**，打开本目录。
2. 使用 JDK 17 或 21，Android SDK 35。
3. 等待 Gradle Sync，然后运行 `app`。

也可以使用 Gradle Wrapper：

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 灵动岛说明

- **系统灵动岛 / 实时胶囊**（默认开启）：标准通知 + `android.requestPromotedOngoing`
  与 `setUsesChronometer` / `setChronometerCountDown`，在 Android 16+、HyperOS 3/4、
  ColorOS 16、MagicOS 10 等系统上可被系统识别为实时活动。
- **顶部悬浮胶囊**（需授权悬浮窗）：通过 `TYPE_APPLICATION_OVERLAY` 在屏幕顶部居中渲染
  可展开的大岛卡片，含暂停 / 结算 / 打开操作，不受厂商白名单限制。
- 小米 / vivo / OPPO / 荣耀 的完整岛形态通常还需要厂商开放平台审核与签名白名单；
  未获授权时应用会自动回退到标准常驻通知，不会崩溃或静默失效。

## 真机调试

```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -s AndroidRuntime:E
```

计时期间请允许通知权限。拒绝通知不会影响计时和统计，但后台提醒与灵动岛体验会降低。

## 数据说明

- 历史记录只增加，不提供编辑或删除。
- 正常结束先写数据库，再清除检查点；保存失败会保留检查点。
- 番茄倒计时到点会自动结算并发出完成通知。
- 跨鸿蒙/安卓没有自动数据通道，可使用 JSON 备份迁移。
- 旧鸿蒙签名材料不应随 Android 工程分发。

## 外观说明

在设置中选择界面风格，并展开“高级外观微调”调整主题色和其他选项。Material You 在
Android 12 及以上使用壁纸动态配色，旧系统使用 Material 默认配色；其他风格可单独开启
动态强调色。自定义主题色优先，清除后恢复动态色或风格默认色。玻璃风格采用半透明、
渐变和高光模拟，不对背后内容进行实时模糊；Android 12 及以下的液态玻璃回退为磨砂玻璃。
减少透明会使用实色表面，已有外观设置与备份继续兼容。
