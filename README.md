<img src="docs/project-cover.png" width="100%" alt="星海手札 · Stella Atlas">

**在 Android 桌面离线绘制月相，按组件实例切换星座与星系图。**

月相组件根据日期估算月龄和照亮比例，再按球面法向绘制月面的明暗分界。星座和星系组件使用预制星图，按组件 ID 保存当前选择，同一张桌面可以并排显示不同星图。

![星海手札预览](preview.png)

## 在桌面上看一次月落

- **今夜月相**　按时间估算月相。轻触切换照亮比例和近似月龄，系统可延迟小时级刷新。
- **星座手札**　北斗七星、猎户座、仙后座循环切换。
- **漫游星海**　银河系、太阳系、仙女星系依次出现。放两份组件，可以各自停在不同画面。

[Stella.java](src/Stella.java) 以组件 ID 保存选择。月球的亮暗分界由日期和球面法向计算，其他星图使用静态透明图。应用不请求网络或定位权限。

公开演示使用轻量星图与示意月面。行星大小、距离和方位经过排版调整，不提供实时星历。替换 `luna.png` 时使用 620 × 620 的透明方图，其他图由桌面等比缩放。

## 本地检查

安装 Pillow 后运行 `python check.py`，检查七张图片的透明通道，以及两个已知日期的月相估算。

## Android 构建

使用 JDK 17、Android SDK 35、Gradle 8.9，在仓库根目录运行 `gradle assembleDebug`。项目使用 Android Gradle Plugin 8.7.3，不含 Gradle Wrapper 和发布签名。调试包位于 `build/outputs/apk/debug/`。 安装后从桌面的小组件列表添加，应用没有单独的启动页。

---

[黄震阳 · Walden](https://huangzhenyang.cn/)　·　[更多项目](https://github.com/pythonwalden)

此仓库未附开源许可证。商业使用或再分发请先联系作者取得授权。
