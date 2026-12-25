# HongGuoBackgroundPlay 1.1.12-multihost 反编译与源码重建

本文档对应样本 `多软件适配版HongGuoBackgroundPlay-1.1.12-multihost-final.apk`。
本项目是基于该 APK 的 `classes.dex` 反编译结果整理出的**可编译源码重建工程**，不是作者原始工程
本项目仅供学习，禁止牟利等行为。

## 1. 模块定位

这是一个基于 libxposed API 102 的 Xposed 模块，围绕三个宿主 App：

| 宿主包名 | 模块内显示名 | 版本门槛 | 适配内容 |
|---|---|---|---|
| `com.phoenix.xxxx` | 某果短剧 | 74332 | 完整适配：后台播放、MediaSession/通知、去广告、组件精简、本地 VIP、设置入口、听剧（listen）界面与控件兼容层 |
| `com.kylin.xxxx` | 某果免费漫剧 | 74732 | 共享宿主适配：后台播放、设置入口、去广告、SDK 广告配置改写、组件精简、本地 VIP |
| `com.dragon.xxxx` | 某茄免费小说 | 74732 | 同上 |

版本门槛在 `HostTargets.java` 中写死（`PHOENIX_VERSIONS={74332}`、`SHARED_VERSIONS={74732}`），不属于这些版本的宿主会跳过对应 hook。

## 2. 核心功能与代码映射

### 2.1 入口、后台播放与播放控制

- `HookEntry.java`：模块入口。
  - `onModuleLoaded` / `onPackageReady`：只对白名单包名生效，且只处理主进程。
  - Hook `Instrumentation.callActivityOnCreate/Start/Resume/Pause`，以及 `Application.attach`。
  - Hook `com.ss.ttvideoengine.TTVideoEngine.play()` / `pause()` / `release()`（`releaseAsync`）。
  - 某果短剧（phoenix）：额外 Hook `setVolume(float,float)`，并安装 `PlaybackOwnerBinding`，处理多播放器所有权、音量静音、旧引擎暂停与交接。
  - 漫剧/某茄（shared）：对 `TTVideoEngine.play/pause` 做透传 + 后台暂停拦截，并 Hook `AudioTrack.pause/stop` 阻止后台被静音/停止。
  - 后台判定：Activity 生命周期计数、`Application.ActivityLifecycleCallbacks`、`SCREEN_OFF` 广播、`PowerManager.isInteractive()`。
  - 创建 `MediaSession`，可选发布媒体通知（偏好 `playback_notification_enabled`，默认 `false`），通知/MediaSession 的播放、暂停会反射调用引擎。
  - 开关：`background_play_host` 本地偏好 + libxposed `RemotePreferences("background_play")` 同步。
- `PlaybackOwnership.java`：引擎所有权表（弱引用）、generation、release/retire 状态机，阻止旧引擎继续播放。
- `PlaybackHandoff.java`：Activity 切换时 3 秒窗口内延迟暂停，前台恢复或新引擎播放时再决定是否真正 pause。
- `PlaybackOwnerBinding.java`：针对 phoenix 74332 的宿主播放器（混淆类 `c95.x`、`dt4.a`、`...view.adapter.a` 等）建立 Activity→engine 绑定。
- `HongGuoApplication.java`：模块 App 自身（非宿主）Application，注册 `XposedServiceHelper` 监听，把开关同步到远端偏好。
- `Config.java`：模块 App 的 `background_play` 偏好与远端同步。
- `ToggleReceiver.java`：模块 App 接收 `STORE_ENABLED` 广播并写入开关。
- `ModuleFeatures.java`：三个功能位（去广告 `ads_enabled`、组件精简 `components_enabled`、本地 VIP `vip_enabled`，默认全开），偏好文件 `hongguo_module_features_v1`。

### 2.2 设置界面与设置入口

- `HostSettingsEntry.java`：
  - phoenix：Hook `SettingsActivity`、`KmpRootSettingsActivity`、`KmpSettingsActivity` 的 `onResume`，在标题栏挂“红果模块设置”入口；在 KMP 设置页列表插入一行 `hongguo_module_settings`。
  - kylin/dragon：长按设置页标题“设置”打开模块对话框。
- `CleanupSettings.java`：`AlertDialog` 设置面板，包含四个复选框：
  - 启用去广告
  - 启用组件精简（仅已验证宿主版本可用）
  - 允许切到后台后继续播放
  - 启用本机会员（VIP）
  - 保存 / 恢复默认 / 取消；写入 `ModuleFeatures` 与 `HookEntry.setBackgroundPlaybackEnabled`。
- 宿主偏好键：`hongguo_module_settings`（KMP 行）、`background_play_host`（宿主内后台开关副本）、`background_play`（远端偏好）。

### 2.3 去广告

- `AdBlockHooks.java`：Hook `com.dragon.read.reader.ad.experiment.ExperimentUtil` 的静态布尔方法，按宿主映射：
  - phoenix：`u0`、`t0`、`p`
  - kylin：`qQ9qGgG6`、`qgqG`、`qGqQq`
  - dragon：`z0`、`y0`、`q`
  - 对应广告位：`portrait-insert`、`landscape-insert`、`multi-series-flow`。
  - 结论为 `true` 时改为 `false`；`AdFeaturePolicy` 是包装器。
- `BrandSplashAdHooks.java`：Hook `ae3.a.checkAdAvailable(String,String)`，当参数为 `splash_ad` 时强制返回 `false`。仅覆盖普通品牌/热启动开屏入口，不覆盖所有开屏广告路径。
- `SdkAdConfigHooks.java`：按宿主取 SDK 广告配置访问类和 getter：
  - phoenix：`gs1.a` 的 `h/l/k`
  - dragon：`zw1.a` 的 `h/l/k`
  - kylin：`Gqg6gq.gQ96GqQQ` 的 `gQ96GqQQ/qQgGq/g66q669`
  - Hook 返回对象后，通过 `AdConfigCopy` 做反射克隆，把 `shortVideoAdEnable`、`landscapeInsertAdEnable`、`enableMultiSeriesFlowAd` 等字段置 `false`。
- `AdConfigCopy.java`：通用 DTO 克隆器，处理可变/不可变（final 字段）DTO、子对象递归复制，避免直接修改宿主共享配置对象。

### 2.4 组件精简

- `ComponentTrimHooks.java` / `ComponentTrimPolicy.java`：
  - 只处理 `com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView`（弹幕输入入口），在宿主版本受支持时隐藏该入口。
  - Hook `View.setVisibility(int)`，记录原生可见性请求，仅对本模块标记的 view 强制 `GONE`（8）；同时 Hook 该 View 的构造器做标记。
  - 扫描窗口根视图（`WindowManagerGlobal.mViews/mRoots`），保护 `.DanmakuView`、`.BarrageView`、`.DanmakuSurfaceView` 等渲染内容。
  - 不隐藏右侧按钮、剧集、进度、弹幕渲染、定时等原生控件；奖励浮层也未验证、直接跳过。

### 2.5 本地 VIP 解锁

`VipUnlockHooks.java` 对宿主内存对象做反射改写（`ModuleFeatures.vipEnabled()` 为真时）：
- `com.dragon.read.user.model.VipInfoModel`：Hook 8 参数构造器，强制写入到期/剩余时间与 VIP 标志。
- `com.dragon.read.component.biz.impl.privilege.PrivilegeManager`：
  - 一组布尔方法（`isVip`、`isAnyVip`、`hasNoAdPrivilege`、`hasTtsPrivilege`、`hasOfflineReadingPrivilege` 等 19 个）返回指定值；
  - `hasPrivilege`、`hasBookDownloadPrivilege`、`hasLocalOfflineReadPrivilege` 等按参数数量匹配；
  - `isBookAdFree` 返回 1，`getOfflineReadTime` 返回 315360000L，`getVipInfo` 为空时构造新的 VipInfoModel，`getAllVipInfo` 返回覆盖全部枚举子类型的列表；
  - 构造器/`getInstance` 后调用 `ensureVipState` 写入列表与主 VipInfoModel。
- `com.dragon.read.user.AcctManager`：Hook `getVipInfo`、`h`/`getUserInfo`，改写 `userModel.vipInfo`、`adVipAvailable`、`vipInfoList`。
- `com.dragon.read.component.biz.impl.NsVipImpl`：`isAnyVip`、`isNormalUser`、`getDirShowLock`、`isDisableVipInGoogle`、`isVip`、`canReadPaidBook` 等。
- `com.dragon.read.user.model.PrivilegeInfoModel`：`available`、`isForever`、`isCustomizeType`、`getLeftTime`、`getExpireTime`。
- 关键常量：`EXPIRE="4102415999"`、`LEFT="100000000"`、到期时间戳 `4102415999L`、剩余时间 `315360000L`。
- 这些修改仅作用于宿主进程内存，不写服务端账号，也不修改支付逻辑；服务端强校验内容仍以服务端返回为准。

## 3. 工程结构

```
HongGuoBackgroundPlay/
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle.properties
├─ app/
│  ├─ build.gradle.kts
│  ├─ proguard-rules.pro
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/io/github/hongguo/backgroundplay/   # 37 个重建 Java 源文件
│     ├─ res/values/styles.xml
│     ├─ res/xml/xposed_init.xml
│     └─ resources/META-INF/xposed/                 # module.prop / scope.list / java_init.list
└─ analysis/
   ├─ AndroidManifest.decoded.xml                   # JADX 原始解码输出
   ├─ decompiler-fixes.patch                        # 相对 JADX 原始输出的全部修正
   └─ issue-auto-next-spinner.log                   # 自动连播转圈问题的复现/修复日志（仅修复提交包含）
```

> 完整的 JADX 1.5.7 原始输出（6.3 MB，含内嵌 Kotlin stdlib、libxposed service 等第三方反编译产物）仅保留在本地重建包中，未纳入 Git 仓库。

## 4. 更新记录

### source-v2：自动转集后转圈修复

- `PlaybackOwnership.acquire()` 在旧引擎仍绑定旧 Activity 时，将未绑定 owner 的新引擎认领给当前 Activity，并按 `handoff` 放行。
- 对应日志与 APK 见 `analysis/issue-auto-next-spinner.log`、`release/HongGuoBackgroundPlay-1.1.12-multihost-unbound-fix.apk`。

### source-v3：1.1.13-multihost

- 媒体控制：`HookEntry.publishSession()` 在 `videoEngine != null` 时保持 MediaSession 激活（前台+后台），发布 `PLAYING/PAUSED` 与 `actions=518`，修复蓝牙耳机/系统媒体控制在后台有效、前台无效的问题。
- 通知栏：新增 `HostNotificationHooks`，仅 Hook 宿主系列通知广播接收器，标记真正的通知动作为用户播放命令；移除过宽的宿主 MediaSession 回调 Hook 和调用栈判断，避免系统自动暂停被误判为用户命令而停掉宿主通知。
- 省电/锁屏恢复：从后台、锁屏或省电冻结回到前台时，重置播放所有权、Handoff 与 Activity 绑定；保留 `videoEngine` 引用维持媒体会话，并通过 `TTVideoEngine.getPlaybackState()` 恢复播放状态。
- 版本：`versionCode 32` / `1.1.13-multihost`；测试包 `release/HongGuoBackgroundPlay-1.1.13-multihost-fix.apk`，SHA-256 `7B140DE949B83380BD5CBF97A6F964489573120A6EC42717F2227A12A3F346FB`。
- 验证日志：`analysis/issue-media-session-foreground.log`。
