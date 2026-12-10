LeicaDualCamera

项目简介

LeicaDualCamera 是一个面向 Android 手机的相机开发项目。

项目以 Camera2 API 为基础，逐步开发具备 RAW 拍摄、DNG 数据处理和专业色彩渲染能力的相机应用。

开发设备

- 手机：OPPO Find X9 Ultra
- 型号：PMA110
- 系统：Android
- 开发方式：GitHub + GitHub Actions 云端构建
- 开发环境：无需电脑、无需 Root

项目目标

1. 探测手机 Camera2 硬件能力。
2. 获取 RAW_SENSOR 和 DNG 拍摄能力。
3. 研究并整合 OffLineM9 RAW 渲染技术。
4. 研究 Adobe DCP 色彩配置文件。
5. 实现双 DCP 色彩映射与转换。
6. 提供多种徕卡风格色彩模式。
7. 最终生成可安装的 Android 相机 APK。

色彩风格目标

- Leica M9
- Leica M10-R
- Leica M3
- 传奇 CCD
- 当代经典
- 黑白胶片

开发路线

第一阶段： Camera2 硬件探测。

第二阶段： RAW / DNG 拍摄与数据验证。

第三阶段： OffLineM9 渲染引擎研究与整合。

第四阶段： Adobe DCP 双 DCP 色彩桥接。

第五阶段： 相机界面、风格切换与 APK 完善。

重要说明

本项目目前处于基础开发阶段。所有硬件能力和图像处理效果都需要在目标设备上实际测试。