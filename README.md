# Notate · 云墨版（云思智学 RK3566 移植版）

**专为云思智学电纸书（Rockchip RK3566 / Android 11 / 1404×1872）适配的高性能全矢量手写笔记与 PDF 批注应用**

> 本仓库基于优秀开源项目 [alexdremov/notate](https://github.com/alexdremov/notate)（MIT License）移植。原版针对 Onyx Boox 设计，本仓库将其硬件手写层移植适配到云思智学原厂 `libhandwriting_jni.so` 驱动，并新增中文汉化、导入 PDF 批注、返回主页按钮与多项 Android 11 稳定性修复。

<p align="center"><img width="50%" src="assets/infinite.jpeg"><img width="50%" src="assets/finite.jpeg"></p>

---

## 📦 下载安装

前往 [GitHub Releases](https://github.com/haokow/Notate-RK3566/releases/latest) 获取最新安装包：

- **直接下载（v1.0.0）**：[Notate-RK3566-v1.0.0-debug.apk](https://github.com/haokow/Notate-RK3566/releases/download/v1.0.0-rk3566/Notate-RK3566-v1.0.0-debug.apk)（约 64 MB）
- **SHA-256**：`51c848c259e6cc58592e8d202c0c5e20d966c564ccabfcb02b41e2733c25f73c`
- **适用设备**：云思智学电纸书（RK3566 / Android 11），包名 `com.alexdremov.notate.yunmo`，可与原版「云墨」并存安装、互不覆盖。

---

## ✨ 本分支核心适配与新增功能

| 模块 | 说明 |
|---|---|
| ⚡ **RK3566 零延迟硬件直绘** | 通过 [`RkStylusBridge.kt`](app/src/main/java/com/alexdremov/notate/rk/RkStylusBridge.kt) 调用平板系统预装的 `/system/lib64/libhandwriting_jni.so`（不打包闭源 `.so`），实现落笔 0 延迟硬件预览 + 抬笔矢量渲染无缝衔接 |
| 🛡️ **Onyx 私有 API 安全隔离** | 新增 [`OnyxCompat.kt`](app/src/main/java/com/alexdremov/notate/rk/OnyxCompat.kt)，在非文石设备上自动屏蔽 `EpdController` / `EpdDeviceManager` / `Device.currentDevice()` 等调用，消除闪退 |
| 🚫 **事件风暴 & 禁写区修复** | 拦截 `RKHandWritingManager` 非书写态下发的杂散 `ACTION_UP` 事件（消除主线程重绘死循环）；过滤透明非交互浮层（`MinimapView` / `CursorView` / `ErrorBannerView`），修复右上角 200dp×200dp 禁写死角 |
| 📑 **导入 PDF 批注** | 新增 [`PdfImporter.kt`](app/src/main/java/com/alexdremov/notate/pdf/PdfImporter.kt)，支持在项目顶栏一键导入多页 PDF 为 `FIXED_PAGES` 分页笔记，底图锁定在底层（`zIndex = -1000f`）防误拖误删，支持全部矢量画笔批注与 Vector PDF 导出 |
| 🇨🇳 **核心界面中文汉化** | 新增 `values-zh-rCN/strings.xml`，汉化主页、侧边栏、项目/文件操作、设置面板、PDF 导出（矢量/位图说明）及 WebDAV 同步配置弹窗 |
| ↩️ **工具栏常驻返回按钮** | 在横/竖排浮动工具栏最左侧新增 `←` 返回按钮，点击自动保存并返回主页 |
| 🐛 **Android 11 稳定性修复** | 修复未配置云同步项目退出时误弹 `Sync failed` 的问题；移除 `SaveWorker` 的 `setExpedited(...)`，避免 Android 11 上 `getForegroundInfo()` 未实现导致后台打包失败 |
| 📦 **独立包名并存安装** | 使用 `applicationId = com.alexdremov.notate.yunmo`，可与原版「云墨」并存安装、互不覆盖 |

---

## 🎨 原生核心特性（继承自上游 Notate）

| 功能 | 说明 |
|---|---|
| ♾️ **无限画布** | 基于 Quadtree 空间索引与 Tile 分块 + LOD 优化，支持 1%～1000% 无损缩放 |
| 📐 **图形自动规整** | 书写停顿自动识别直线、三角形、矩形、圆形、五边形、六边形 |
| 📄 **自定义纸张模板** | 空白、横线、方格、点阵，支持调节间距、线宽、颜色和边距 |
| ✏️ **涂抹擦除 & 智能橡皮** | 来回涂抹即可擦除；支持笔画橡皮、局部像素橡皮、套索橡皮 |
| 🔗 **深度链接 & 浮窗阅读** | 支持插入内部笔记链接、网页链接、本地 PDF 浮窗对照阅读 |
| 🔲 **圈选与变换** | 矩形/套索选中，支持移动、缩放、旋转（含角度吸附） |
| 🧭 **分页模式** | `FIXED_PAGES` 固定页模式，支持多页导航与缩略图预览 |
| 🎨 **多种笔刷** | 钢笔（Fountain）、圆珠笔（Ballpoint）、勾线笔（Fineliner）、荧光笔（Highlighter）、毛笔（Brush）、炭笔（Charcoal） |
| 📤 **矢量 / 位图 PDF 导出** | 支持 **Vector（无限放大不糊）** 与 **Bitmap（还原纹理叠色）** 两种导出模式 |
| ☁️ **WebDAV / Google Drive 同步** | 原生支持坚果云等 WebDAV 双向同步，可选同时上传 PDF 副本 |

---

## 🎮 手势与操作说明

### 电磁笔
| 手势 | 作用 |
|---|---|
| **书写** | 0 延迟硬件直绘，抬笔自动转为矢量笔迹 |
| **停顿（Dwell）** | 触发图形自动规整（可在设置中开关及调延迟） |
| **涂抹** | 触发涂抹擦除（可在设置中开关） |
| **笔尾橡皮** | 翻转电磁笔直接使用橡皮擦（支持 `toolType == 4`） |

### 手指手势
| 手势 | 作用 |
|---|---|
| **单指拖动** | 平移画布视口 |
| **双指捏合** | 放大 / 缩小画布 |
| **长按笔迹/图片** | 选中对象并拖动移动 |
| **长按空白处** | 打开粘贴 / 插入图片 / 插入链接菜单 |
| **双指双击** | 撤销（Undo） |

---

## ☁️ 坚果云 WebDAV 配置提示

1. 在主页「设置 → 云同步 → 添加云存储」中选择 **WebDAV**；
2. **服务器地址**：`https://dav.jianguoyun.com/dav/`；
3. **用户名**：坚果云登录邮箱；**密码**：坚果云网页端生成的**应用专用密码**（非登录密码）；
4. 测试连接显示 `Success!` 并保存后，**长按左侧项目 → 云同步**，打开开关并选择该存储；
5. **重要**：坚果云禁止在根目录 `/dav/` 直接上传文件，请务必在 **「远程目录路径」** 中填写一个子文件夹名（例如 `Notate`）。

---

## 🛠️ 从源码编译

### 环境要求
- **目标设备**：云思智学电纸书（Rockchip RK3566，Android 11，系统已自带 `/system/lib64/libhandwriting_jni.so`）
- **JDK**：OpenJDK 17（本分支已将 `jvmToolchain` 从 21 调整为 `17`）
- **Android SDK**：`compileSdk 36`、`minSdk 26`

### 编译步骤

```bash
git clone git@github.com:haokow/Notate-RK3566.git
cd Notate-RK3566
./gradlew assembleDebug
```

产物位于：`app/build/outputs/apk/debug/app-debug.apk`

---

## 🏗️ 架构简述

- **空间索引**：`Quadtree`（`util/Quadtree.kt`）实现 $O(\log N)$ 笔画检索。
- **分块缓存**：`TileManager` 按 LOD 缓存位图瓦片，支撑超大/无限画布流畅缩放。
- **硬件桥接**：`RkStylusBridge` 负责 `RKHandWritingManager` 的 1:1 视口预览层与输入转发，`OnyxCompat` 负责非文石设备兼容隔离。
- **并发调度**：瓦片光栅化与图形识别在后台线程池执行，保证 UI 响应。

---

## 📄 开源协议与致谢

- 本项目遵循上游 **MIT License**，详见 [LICENSE](LICENSE)。
- 感谢原作者 [alexdremov/notate](https://github.com/alexdremov/notate) 提供出色的矢量 E-Ink 笔记架构。
- 感谢 [Notable](https://github.com/Ethran/notable) 与 [HiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass)。
- 说明：`com.yitoa.rk.handwriting3.*` 为调用设备系统 `libhandwriting_jni.so` 所需的 JNI Java 桥接接口，仓库内**不包含任何闭源 `.so` 二进制文件，也不包含任何账号或密钥**。
