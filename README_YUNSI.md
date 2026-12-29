# Notate · 云墨版（云思智学 RK3566 移植分支）

本分支（`yunsi-rk3566`）基于上游开源项目 [alexdremov/notate](https://github.com/alexdremov/notate)（MIT License）移植，针对 **云思智学电纸书（Rockchip RK3566 / Android 11 / 1404×1872）** 进行了硬件手写直绘适配、中文汉化与功能增强。

## 主要改动

1. **RK3566 硬件 0 延迟手写直绘适配**
   - 新增 [`RkStylusBridge.kt`](app/src/main/java/com/alexdremov/notate/rk/RkStylusBridge.kt)，将系统预装的 `libhandwriting_jni.so`（通过 `com.yitoa.rk.handwriting3.RKHandWritingManager`）桥接到 Notate 的 `PenInputHandler`：
     - 落笔实时硬件预览 + 抬笔矢量渲染无缝衔接（保留预览直到 `drawContent()` 完成）；
     - 拦截 `RKHandWritingManager` 非书写态下发的杂散 `ACTION_UP` 事件，避免主线程重绘死循环；
     - 过滤透明非交互浮层（`MinimapView`、`CursorView`、`ErrorBannerView`），修复右上角 200dp×200dp 禁写死角；
     - 支持电磁笔压感归一化与笔尾橡皮（`toolType == 4`）。
   - 新增 [`OnyxCompat.kt`](app/src/main/java/com/alexdremov/notate/rk/OnyxCompat.kt)，在非文石（Onyx）设备上安全屏蔽所有私有 EPD / `EpdController` / `EpdDeviceManager` / `Device.currentDevice()` 调用，消除闪退。
   - **不打包闭源 `.so`**：直接调用平板系统白名单 `/system/lib64/libhandwriting_jni.so`（见设备 `/system/etc/public.libraries.txt`）。

2. **导入 PDF 批注**
   - 新增 [`PdfImporter.kt`](app/src/main/java/com/alexdremov/notate/pdf/PdfImporter.kt)，在项目顶栏新增 PDF 导入按钮。
   - 使用 `PdfRenderer` 逐页高清渲染为 PNG，并作为锁定底层背景 `CanvasImage`（`zIndex = -1000f`）写入 `FIXED_PAGES` 分页笔记本，避免误拖/误删，原生兼容全部矢量画笔、橡皮、套索与 Vector PDF 导出。

3. **界面汉化与易用性优化**
   - 新增 `app/src/main/res/values-zh-rCN/strings.xml`，并汉化主页、侧边栏、项目/文件操作、设置面板、PDF 导出说明及 WebDAV 云存储配置弹窗。
   - 在画布浮动工具栏左侧新增常驻 **`←` 返回主页** 按钮（自动保存并退出）。

4. **稳定性修复**
   - 修复未配置云同步的项目在退出画布时强行触发同步并弹出 `Sync failed` 的问题（`CanvasActivity.onPause` / `SyncManager`）。
   - 移除 `CanvasRepository` 中 `SaveWorker` 的 `setExpedited(...)`，修复 Android 11 上 `getForegroundInfo()` 未实现导致的后台打包异常。
   - 独立包名 `com.alexdremov.notate.yunmo`，可与原版「云墨」并存安装。

## 编译说明

- 本分支在 `app/build.gradle.kts` 中将 Kotlin `jvmToolchain` 调整为 `17`（兼容 OpenJDK 17）。
- `compileSdk = 36`、`minSdk = 26`。

```bash
./gradlew assembleDebug
```

## 开源协议与致谢

- 保留上游 [LICENSE](LICENSE)（MIT License）。
- 感谢原作者 [alexdremov/notate](https://github.com/alexdremov/notate) 提供优秀的矢量 E-Ink 笔记架构。
- **提醒**：`com.yitoa.rk.handwriting3.*` 为设备端调用系统 `libhandwriting_jni.so` 所需的 JNI 桥接类，不包含任何 `.so` 二进制文件，也不包含任何账号或密钥。
