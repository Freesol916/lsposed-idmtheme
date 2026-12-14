# 构建

无 Gradle，直接用 Android SDK build-tools。

依赖（需自行准备，路径与 `build.sh` 里的变量对应）：

- `aapt2`（Debian 的 `aapt2` 或 build-tools 里的）
- `android.jar`：编译用 API 36，链接用 API 32 或以下（aapt2 2.19 加载 API 36 会报 `entry offsets overlap`）
- `d8.jar`（build-tools 里的）
- libxposed API 102 的 classes
- 签名密钥

```bash
bash build.sh
```

产物：`idmtheme-signed.apk`

签名密钥口令在脚本里写死为 `dshmodule`，正式发布请换成你自己的。
