# 召集之钟 (Summoning Bell) - Forge 1.20.1

- 触发方式：右键、红石信号、箭矢及所有投掷物（三叉戟、雪球、鸡蛋、末影珍珠、药水等）。
- 核心效果：村庄袭击进行时，将当前袭击波次中的所有存活袭击者（含劫掠兽骑手联动）传送至钟的周围，附加粒子特效与 5 秒发光。
- 已包含 `assets/minecraft/atlases/blocks.json` 图集注册，避免自定义钟体材质变成紫黑方块。
- 已包含 `.github/workflows/build.yml`（使用 `gradle/actions/setup-gradle@v4` 安装 Gradle 8.8，无需上传 `gradle-wrapper.jar` 也能在 GitHub Actions 云端自动构建）。

## 云端构建步骤

1. 在 GitHub 新建一个仓库（公开或私有均可）。
2. 解压本压缩包，将 `summoning_bell` 文件夹内的所有内容推送/上传到仓库根目录（注意：若通过网页拖拽上传，请确认 `.github/workflows/build.yml` 也已出现在仓库中，如被系统隐藏可手动在网页点击 Add file -> Create new file 创建）。
3. 打开仓库的 **Actions** 页面，等待 **Build Summoning Bell** 运行完成并变成绿色对勾（如未自动触发，点击该工作流右侧的 **Run workflow**）。
4. 点开已完成的运行记录，在底部 **Artifacts** 中下载 `summoningbell-1.20.1-forge`，解压得到 `summoningbell-1.0.0.jar`，放入 1.20.1 Forge 整合包的 `mods` 文件夹。
