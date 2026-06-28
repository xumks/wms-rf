# WMS RF

WMS RF 是一款面向仓储现场作业的 Android 手持终端应用，主要用于收货、上架、拣货、发货、移库、盘点、补货、质检、装车、AGV 交接和标签打印等 WMS RF 场景。项目采用 Java + AndroidX 开发，通过接口与 WMS/SAP WMS 服务交互，支持多语言与在线升级。

## 功能特性

- 用户登录、记住密码、服务器环境切换和多语言切换。
- 收货作业：扫描商品收货、序列号收货、无单盲收、混合收货、SAP 完工入库、调拨收货、拒收扫描。
- 上架与备货：序列号上架、备货上架、库位补打、备货标签打印、组托回库。
- 拣货与发货：序列号拣货、码盘拣货、拣货派单、拣货回单、盲发、调拨出库、装箱与关箱。
- 库存与移动：库存查询、按库位/条码/托盘查询、序列号移库、标准移库、整库位移库、批量移库。
- 盘点与补货：序列号盘点、库存盘盈/盘亏处理、标准补货和补货详情确认。
- 质检与异常：QC 质检、AGV 异常任务取消、提升机口异常、装车复核。
- 外设能力：二维码/条码扫描、蓝牙打印、Excel 读写、APK 在线更新。

## 技术栈

- 语言：Java
- 构建：Gradle，Android Gradle Plugin 3.5.0
- Android SDK：`compileSdkVersion 28`，`minSdkVersion 16`，`targetSdkVersion 28`
- 架构模式：基于 Activity/Fragment、Presenter、View Interface 的分层结构
- 网络：OkGo、OkRx2、OkServer、OkHttp Cookie 管理
- 异步：RxJava2、RxAndroid、RxBinding
- UI：AndroidX AppCompat、Material Components、ConstraintLayout、ButterKnife、BaseRecyclerViewAdapterHelper、FlycoTabLayout、自定义 SweetAlertDialog
- 数据处理：Fastjson、Gson、Apache POI
- 能力组件：ZBar 扫码、Android-PickerView、Bugly 升级与崩溃组件、SwipeBackLayout、RxPermissions

## 项目结构

```text
.
├── app/                         # 主 Android 应用模块
│   ├── libs/                    # 本地 jar 依赖
│   └── src/main/
│       ├── assets/              # 静态资源配置
│       ├── java/com/jdkukarf/
│       │   ├── global/          # Application、全局常量、拦截器
│       │   ├── model/           # 基类、实体、请求/响应、工具类
│       │   ├── presenter/       # 业务 Presenter
│       │   ├── ui/              # Activity、Fragment、Adapter
│       │   ├── view/            # View 接口定义
│       │   └── widget/          # 自定义控件
│       └── res/                 # 布局、图片、字符串和多语言资源
├── sweetalertdialog/            # 自定义弹窗组件模块
├── build.gradle                 # 根构建脚本
├── settings.gradle              # 模块配置
├── gradlew / gradlew.bat        # Gradle Wrapper
└── README.md
```

## 模块说明

- `app`：主业务应用，包含登录、首页、仓储作业页面、网络请求、打印、升级和工具类。
- `sweetalertdialog`：本地弹窗库模块，提供成功、错误、警告、加载等交互弹窗。

## 运行环境

- Android Studio 3.5 或更高版本
- JDK 8
- Android SDK Platform 28
- 可访问项目配置的 Maven 仓库和业务接口环境
- 真机或模拟器，建议使用支持扫码/蓝牙的 Android 手持终端进行完整验证

## 构建运行

1. 使用 Android Studio 打开项目根目录。
2. 等待 Gradle 同步完成。
3. 选择 `app` 模块并连接 Android 设备。
4. 点击 Run 运行，或使用命令行构建 Debug 包：

```powershell
.\gradlew.bat assembleDebug
```

Release 包构建命令：

```powershell
.\gradlew.bat assembleRelease
```

Release APK 名称由 `app/build.gradle` 中的 `releaseTime()` 与 `versionCode` 生成。

## 配置说明

- 应用包名：`com.jdkukarf`
- 应用名：`WMS RF`
- 当前版本号：`versionCode 326`
- 当前版本名：`ZH_1.03.26T_yyyyMMdd`
- 支持语言：中文、英文、越南语、西班牙语
- ABI：`armeabi-v7a`、`x86`
- 入口页面：`LoginActivity`
- 主页面：`HomePageActivity`
- 全局 Application：`App`

## 权限说明

应用使用以下主要权限：

- 网络访问：连接 WMS/SAP WMS 服务。
- 存储读写：APK 更新、文件读写、Excel 处理。
- 蓝牙：连接蓝牙打印机。
- 设备状态与网络状态：登录、网络判断和设备环境判断。
- 安装 APK：支持应用内更新安装。
- 震动：扫码或操作反馈。

## 核心实现

- `App` 初始化 OkGo、Cookie 存储、请求超时、Bugly 和日志组件。
- `LoginActivity` 负责登录、权限申请、语言切换、记住密码和版本检查。
- `HomePageActivity` 使用 ViewPager 管理首页与个人中心，并根据配置保存服务地址。
- `Constants` 统一维护语言、菜单标识、请求码、服务地址和自动更新地址。
- `presenter` 层承载各业务流程的接口调用和页面逻辑。
- `model/entity` 与 `model/request` 定义 WMS 业务数据结构。
- `model/util` 提供网络、文件、Excel、打印、图片、键盘、SP 和更新等工具能力。

## 截图

当前仓库未发现独立的应用截图文件。已有资源图片主要为图标、登录背景和 Tab 图标。若需要在 GitHub 首页展示界面截图，可将截图放入 `docs/screenshots/`，再在本节补充 Markdown 图片引用。

## 注意事项

- 请勿提交 `local.properties`、签名文件、密钥、账号密码或本地环境配置。
- 项目包含多个业务环境地址，公开仓库前请确认这些地址是否允许暴露。
- 首次运行需要配置可访问的 WMS 服务地址，并确保设备网络正常。
- 蓝牙打印、扫码、APK 更新等能力建议在真实设备上验证。

## License

当前项目未声明开源许可证。如需公开发布，请先补充合适的 License 文件并确认代码发布权限。
