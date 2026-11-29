# Contributing Guide — 豆绘工坊 (Pindou Studio)

感谢关注 **豆绘工坊**！本项目包含离线 Android 应用（Kotlin + Jetpack Compose）、Python 核心算法与本地 Web 工坊（`web-studio/`）以及可视化的版本交付回溯档案馆（`deliveries/`）。

为了保持仓库长期整洁、模块化且可放心重构，请所有贡献与后续改动遵循以下流程。

---

## 1. 环境准备

### Android 客户端（JDK 17 + Android SDK 36）
```bash
cd android-app
./gradlew testDebugUnitTest lintDebug assembleDebug
```
> 签名配置 `android-app/keystore.properties` 与 `.jks` 密钥仅存放在本地，**严禁提交至 Git**。

### Python 核心库 & Web 工坊（Python >= 3.10）
```bash
pip install -r web-studio/requirements.txt
python web-studio/run_app.py
```

---

## 2. 提交前自检（CI 同款门禁）

每次提交与推送前，请运行全量校验命令：

```bash
python scripts/verify_repo.py
pytest -v
cd android-app && ./gradlew testDebugUnitTest lintDebug assembleRelease --no-daemon
```

具体代码边界与红线规范详见根目录 [AGENTS.md](AGENTS.md)。

---

## 3. 版本发布与交付档案工作流

1. 修改 `android-app/app/build.gradle.kts` 中的 `versionCode` 与 `versionName`。
2. 构建签名 Release APK 并使用 `apksigner verify` 校验签名与安装到模拟器/真机做端到端实测。
3. 使用 `scripts/archive_delivery.py` 追加版本交付记录（`#01..#NN` 更新前/更新后对比 + 优缺点复盘），保持 `deliveries/data/deliveries.json` 与 `deliveries.js` 严格同步。
4. 使用 `scripts/publish_update_manifest.py` 更新 `update/version.json`，同步更新 `README.md` 下载链接与 SHA-256 校验值后打 Tag 发布 GitHub Release。
