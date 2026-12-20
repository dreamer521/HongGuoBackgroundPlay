# HongGuoBackgroundPlay 1.1.12-multihost 反编译与源码重建

本文档对应样本 `多软件适配版HongGuoBackgroundPlay-1.1.12-multihost-final.apk`。
本项目是基于该 APK 的 `classes.dex` 反编译结果整理出的**可编译源码重建工程**，不是作者原始工程。

## 1. 样本指纹

| 项目 | 值 |
|---|---|
| 文件 | `多软件适配版HongGuoBackgroundPlay-1.1.12-multihost-final.apk` |
| 大小 | 747,034 字节 |
| SHA-256 | `D5DB419C08240203C40099C095DC24C0A188D03D4BE738DC3E2968B2CD7F626C` |
| 包名 | `io.github.hongguo.backgroundplay` |
| versionName / versionCode | `1.1.12-multihost` / `31` |
| compileSdk / minSdk / targetSdk | 36 / 26 / 28 |
| DEX | 单个 `classes.dex`，约 2.3 MB |
| Native 库 | 无（纯 Java/Dalvik + 运行期反射） |
| 构建元数据 | AGP `8.5.2`；`BuildConfig.BUILD_ID="local"`、`BUILD_TYPE="release"`；内嵌 Kotlin 标准库元数据 `2.2.0` |
| Xposed 模块 API | `minApiVersion=101`、`targetApiVersion=102` |
| Xposed 入口 | `io.github.hongguo.backgroundplay.HookEntry` |
| Xposed 作用域 | `com.phoenix.read`、`com.kylin.read`、`com.dragon.read` |
| APK 签名 | v1 / v2 / v3 均存在，三者 signer 证书 SHA-256 一致：`579BAC4557EC48C9E17E1DB13AAAFDE878F5E198200383E660144A68C9463C5F`（仅结构检查，未做密码学验签） |

`AndroidManifest.xml` 在原始 APK 中声明了：
- `HongGuoApplication`（初始化 XposedService 连接）
- `ToggleReceiver`（接收 `STORE_ENABLED` 广播）
- `io.github.libxposed.service.XposedProvider`（由 `io.github.libxposed:service` AAR 的 manifest 合并而来）

## 2. 模块定位

这是一个基于 libxposed API 102 的 Xposed 模块，围绕三个宿主 App：

| 宿主包名 | 模块内显示名 | 版本门槛 | 适配内容 |
|---|---|---|---|
| `com.phoenix.read` | 红果短剧 | 74332 | 完整适配：后台播放、MediaSession/通知、去广告、组件精简、本地 VIP、设置入口、听剧（listen）界面与控件兼容层 |
| `com.kylin.read` | 红果免费漫剧 | 74732 | 共享宿主适配：后台播放、设置入口、去广告、SDK 广告配置改写、组件精简、本地 VIP |
| `com.dragon.read` | 番茄免费小说 | 74732 | 同上 |

版本门槛在 `HostTargets.java` 中写死（`PHOENIX_VERSIONS={74332}`、`SHARED_VERSIONS={74732}`），不属于这些版本的宿主会跳过对应 hook。

## 3. 核心功能与代码映射

### 3.1 入口、后台播放与播放控制

- `HookEntry.java`：模块入口。
  - `onModuleLoaded` / `onPackageReady`：只对白名单包名生效，且只处理主进程。
  - Hook `Instrumentation.callActivityOnCreate/Start/Resume/Pause`，以及 `Application.attach`。
  - Hook `com.ss.ttvideoengine.TTVideoEngine.play()` / `pause()` / `release()`（`releaseAsync`）。
  - 红果短剧（phoenix）：额外 Hook `setVolume(float,float)`，并安装 `PlaybackOwnerBinding`，处理多播放器所有权、音量静音、旧引擎暂停与交接。
  - 漫剧/番茄（shared）：对 `TTVideoEngine.play/pause` 做透传 + 后台暂停拦截，并 Hook `AudioTrack.pause/stop` 阻止后台被静音/停止。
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

### 3.2 设置界面与设置入口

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

### 3.3 去广告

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

### 3.4 组件精简

- `ComponentTrimHooks.java` / `ComponentTrimPolicy.java`：
  - 只处理 `com.dragon.read.component.shortvideo.danmaku.PublishDanmakuEntranceView`（弹幕输入入口），在宿主版本受支持时隐藏该入口。
  - Hook `View.setVisibility(int)`，记录原生可见性请求，仅对本模块标记的 view 强制 `GONE`（8）；同时 Hook 该 View 的构造器做标记。
  - 扫描窗口根视图（`WindowManagerGlobal.mViews/mRoots`），保护 `.DanmakuView`、`.BarrageView`、`.DanmakuSurfaceView` 等渲染内容。
  - 不隐藏右侧按钮、剧集、进度、弹幕渲染、定时等原生控件；奖励浮层也未验证、直接跳过。

### 3.5 本地 VIP 解锁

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

### 3.6 听剧/“听视频”界面兼容层（仅红果短剧 74332）

这是一组围绕宿主原生 listen mode 的 UI/交互兼容 hook，使“听剧”模式复用视频页的控制和菜单：

| 文件 | 作用 |
|---|---|
| `ListenDefaultRoute.java` | 给默认短剧启动 Intent 和 Fragment 参数补 `is_listen_mode=true`，恢复竖屏 Fragment 的 listen 参数 |
| `ListenMainUi.java` | 在 listen 模式下恢复原生底部控件、标题、视频区域 inset，并代理标题和布局 |
| `ListenControlsUi.java` | 给原生控件补 contentDescription/tooltip 和 22dp 触控扩展区域；由 `ListenTimerParity.install` 调用 |
| `ListenClearScreenParity.java` | 清屏按钮点击走宿主原生状态动作并同步图标；`attach` 由 `ListenTimerParity` 调用，但 `install()` 在本版本未被 `HookEntry` 调用（未接线） |
| `ListenCollectParity.java` | 恢复收藏按钮的可见性门控，但保留宿主收藏回调 |
| `ListenFullscreenParity.java` | 恢复全屏按钮的可见性和绑定 |
| `ListenDanmakuParity.java` | 恢复弹幕 View 工厂和底部弹幕入口 |
| `ListenTimerParity.java` | 让原生定时按钮和“更多”可见，调整约束布局；打开原生 listen 定时器；安装 `ListenControlsUi` |
| `ListenBackgroundMenu.java` | 在“更多”菜单插入“后台播放”开关（`SUPPORT_LISTEN_EXIT`），定时项路由到原生 listen 定时器 |
| `ListenQuickEntry.java` | 在弹幕按钮旁添加“听视频”快捷入口（`install()` 在本版本未被 `HookEntry` 调用，未接线） |
| `ListenSmallWindowParity.java` | 把宿主小窗菜单项复用到 listen 菜单 |
| `ListenSmallWindowLifecycle.java` | 小窗进入后台前的生命周期桥接 |
| `ListenSmallWindowCloseParity.java` | 小窗关闭时保留宿主原生暂停行为 |
| `ListenVideoPositionParity.java` | 恢复视频区域 inset 并补 8dp（`install()` 在本版本未被 `HookEntry` 调用，未接线） |
| `NativeTimerDiagnostics.java` | 定时器相关只读诊断日志（`NTDIAG`）；`install()` 未接线 |
| `SmallWindowDiagnostics.java` | 小窗/音量相关只读诊断日志（`SWDIAG`、`VOLTRACE`、`MULTIPLIER`、`PLAYERGAIN`、`AUDIOTRACE`、`VOLSNAP`）；`install()` 未接线 |

实际由 `HookEntry.installListenParity()` 接线的 Listen 类：
`HostSettingsEntry`、`ListenSmallWindowParity`（内部再装 `ListenSmallWindowLifecycle`）、`ListenSmallWindowCloseParity`、`ListenCollectParity`、`ListenDanmakuParity`、`ListenFullscreenParity`、`ListenTimerParity`（内部再装 `ListenControlsUi`）、`ListenMainUi`、`ListenDefaultRoute`、`ListenBackgroundMenu`。

## 4. 工程结构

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
│     ├─ java/io/github/hongguo/backgroundplay/   # 36 个重建 Java 源文件
│     ├─ res/values/styles.xml
│     ├─ res/xml/xposed_init.xml
│     └─ resources/META-INF/xposed/                 # module.prop / scope.list / java_init.list
└─ analysis/
   ├─ AndroidManifest.decoded.xml                   # JADX 原始解码输出
   ├─ decompiler-fixes.patch                        # 相对 JADX 原始输出的全部修正
   └─ issue-auto-next-spinner.log                   # 自动连播转圈问题的复现/修复日志（仅修复提交包含）
```

> 完整的 JADX 1.5.7 原始输出（6.3 MB，含内嵌 Kotlin stdlib、libxposed service 等第三方反编译产物）仅保留在本地重建包中，未纳入 Git 仓库。

## 5. 构建配置

- AGP `8.5.2`（与原 APK `app-metadata.properties` 一致）
- `compileSdk = 36`、`minSdk = 26`、`targetSdk = 28`
- `versionCode = 31`、`versionName = "1.1.12-multihost"`
- 依赖：
  - `compileOnly("io.github.libxposed:api:102.0.0")`
  - `implementation("io.github.libxposed:service:102.0.0")`
  - `implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.0")`
- 说明：
  - `BuildConfig.java` 采用反编译恢复版本，Gradle 中关闭 `buildConfig` 生成，以保留 `BUILD_ID="local"`、`BUILD_TYPE="release"`。
  - `R.java` 不放入源码，由 AAPT 生成；原 `res/xml/xposed_init.xml` 仍保留（兼容旧入口发现机制），实际 libxposed 入口由 `resources/META-INF/xposed/java_init.list` 指定。
  - `XposedProvider` 不写在源 manifest 中，由 `libxposed:service` AAR 的 manifest 合并（`authorities=${applicationId}.XposedService`）。

构建需要 JDK 17+、Android SDK Platform 36、Gradle 8.7+（AGP 8.5.2 要求）。本环境没有安装 Android SDK/Gradle，因此**未执行 assembleRelease 生成 APK**；只做了下面的源码级编译验证。

## 6. 对 JADX 结果的修正

JADX 1.5.7 对 app 包的反编译是完整的；6 个反编译错误全部出现在内嵌 Kotlin 标准库类（`IntrinsicsKt__IntrinsicsJvmKt`、`SlidingWindowKt`、`PathTreeWalk` 等），与模块逻辑无关。

为让重建源码通过 javac，我修正了 JADX 的以下产物（详见 `analysis/decompiler-fixes.patch`）：

1. **多 catch 变量赋值残留**：JADX 生成 `e = e2;` 等未声明赋值；改为在 catch 块内使用对应 catch 变量。
2. **Hooker 匿名类缺少 `throws Throwable`**：libxposed `Hooker.intercept` 声明 `throws Throwable`；给 81 处匿名实现补上。
3. **`this.f$0` 外部实例引用**：JADX 生成的匿名类合成字段名无法直接编译；改为 `HookEntry.this` / `RootBinding.this`。
4. **`Class.forName(..., 0, ...)` 常量错位**：把应为 `boolean false` 的参数恢复为 `false`，把 `new Class[0]` 恢复为空参数数组。
5. **非法类型推断**：`AdConfigCopy.shortSeries/series/sdk` 的 `Object[] objArr = 0` 改为返回 `new Plan(null, describe(e))`。
6. **局部变量未初始化**：`HookEntry.z`、`ListenDanmakuParity.zEquals`、`ListenSmallWindowLifecycle.z/z2` 按 fallback 字节码语义补默认值。
7. **finally/return 缺失**：`ListenTimerParity.lambda$install$2` 末尾补 `return objProceed`。
8. **`ListenBackgroundMenu` 的 `(boolean) r15`**：用 fallback 反编译确认该寄存器恒为 `1`，恢复为 `Boolean.TRUE`。
9. **`final` 参数被重新赋值**：`ListenBackgroundMenu.install` 改为局部 final `resolvedContext` 供匿名类捕获。
10. **`ContextResolver` 匿名实现缺 `throws`**：补 `throws ReflectiveOperationException`。

验证命令（本机已执行）：

```text
javac -encoding UTF-8 -source 17 -target 17 \
  -cp android-36.jar;libxposed-api-102.0.0-classes.jar;libxposed-service-102.0.0-classes.jar;kotlin-stdlib-2.2.0.jar \
  -d javac_out app/src/main/java/io/github/hongguo/backgroundplay/*.java
```

结果：`javac exit=0`，生成 198 个 class 文件（含匿名类/合成 lambda 类），无错误。该验证覆盖 Java 语法、Android API 引用和 libxposed API 签名，不等价于 Gradle/AAPT 打包与真机运行验证。

## 7. 逆向结论与不确定性

- 该模块**不是传统 hook 具体广告控件**，而是从广告决策方法、SDK 配置 DTO、会员/权限查询、组件可见性、播放器 `play/pause` 与 Activity 生命周期多个入口进行拦截。
- 混淆名（如 `gs1.a`、`r95.b0`、`zc5.m`、`wr4.i`、`m36.e`、`q86.a`、`c95.x` 等）与字段/方法名均为宿主版本相关的反射契约；宿主升级后大概率失效。
- “本地 VIP”是内存层改写，属于客户端显示/判断绕过；代码自身也注明不涉及服务端账号数据与支付。
- 听剧相关 hook 数量较多，其中 `ListenQuickEntry`、`ListenClearScreenParity.install`、`ListenVideoPositionParity`、`NativeTimerDiagnostics`、`SmallWindowDiagnostics` 在本版本 APK 中没有被 `HookEntry` 调用，属于随包携带但未接线的代码。
- 源码重建保留了 JADX 的合成 lambda 方法名（如 `lambda$install$0`、`m1x921ce7d9`、`$$ExternalSyntheticLambda` 注释），不是作者原始命名。原始 APK 与重建源码未与作者原始工程比对；第 8 节的修复 APK 已在 MuMu 模拟器上按所述场景实测通过。
- 反编译结果不保证与原始 Java 源码逐行一致；只能保证在给定依赖下可编译，并且上述关键修正经过了普通反编译与 fallback 字节码的双重核对。

## 8. 已复现并修复：主界面自动跳到下一集后转圈

### 现象与复现

在 MuMu 模拟器（Android 15）中，宿主 `com.phoenix.read` 7.4.3.32（红果短剧，versionCode 74332），模块原版 1.1.12-multihost：

1. 主界面推荐流正在播放“疯狂电影院”第 3 集；
2. 本集自然结束后，宿主自动跳转到 `ShortSeriesActivity` 的下一集页面；
3. 页面显示加载转圈、进度停在 0，必须点一下屏幕才恢复播放。

### 根因

模块为红果短剧启用了单播放器所有权保护（`PlaybackOwnerBinding` + `PlaybackOwnership`）。
宿主在新页面中异步调用新 `TTVideoEngine.play()` 时，新引擎还没有被 `PlaybackOwnerBinding` 绑定到新的 `ShortSeriesActivity`，但此时：

- `selectedOwner` 已经是 `ShortSeriesActivity`；
- `currentEngine` 仍是主界面上一集使用过的旧引擎；
- 新引擎 `ownerOf(engine) == null`。

`PlaybackOwnership.acquire()` 因此返回 `unbound` 拒绝播放，`HookEntry` 的播放 Hook 直接 `return null`：

```text
single player: blocked unbound engine=TTVideoEngine@4f30e62
```

宿主的 `play()` 被拦截后不会收到播放开始事件，页面停留在缓冲状态，所以显示转圈。
用户点屏幕时，宿主再次触发播放/重新绑定流程，此时引擎已经绑定到 `ShortSeriesActivity`，于是恢复：

```text
TTVideoEngine.pause invoked
single player: previous engine paused engine=TTVideoEngine@d4ec1a2 muted=true
TTVideoEngine.play invoked engine=TTVideoEngine@4f30e62 owner=ShortSeriesActivity@c219b73 decision=handoff
```

### 修复

修改 `PlaybackOwnership.acquire()`：当新引擎 `owner == null`、`selectedOwner != null` 且当前引擎仍绑定在**另一个旧 Activity** 上时，不再以 `unbound` 拒绝，而是把新引擎认领给当前 `selectedOwner` 后按正常 `handoff` 处理；若当前引擎无 owner 或仍属于当前 `selectedOwner`，保持原来的拒绝逻辑。

```java
if (obj2 == null && obj3 != null && this.currentEngine != null) {
    Object currentOwner = ownerOf(this.currentEngine);
    if (currentOwner == null || currentOwner == obj3) {
        return new Decision(false, null, "unbound");
    }
    record.owner = new WeakReference<>(obj3);
    obj2 = obj3;
    HookEntry.log("single player: adopted unbound engine for active owner="
            + obj3.getClass().getSimpleName());
}
```

修复后重新打包、签名并在模拟器安装。相同自动跳转流程在没有点击屏幕的情况下输出：

```text
single player: adopted unbound engine for active owner=ShortSeriesActivity
TTVideoEngine.pause invoked
single player: previous engine paused engine=TTVideoEngine@a0f3ec1 muted=true
TTVideoEngine.play invoked engine=TTVideoEngine@2a764b6 owner=ShortSeriesActivity@651f9c3 decision=handoff
```

页面正常开始播放，不再转圈等待点击。该修复只影响红果短剧（phoenix）的单播放器路径；漫剧/番茄走 shared-host 分支，不经过 `PlaybackOwnership.acquire()`。

> 发布文件：`release/HongGuoBackgroundPlay-1.1.12-multihost-unbound-fix.apk`。修复 APK 由反编译源码重新编译，使用调试签名（v2/v3），与原 APK 签名不同。覆盖安装前需卸载旧模块，随后在 LSPosed/Vector 中重新启用模块并勾选三个宿主作用域。该 APK 已在本机 MuMu 模拟器实测通过。
