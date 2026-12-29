# obdsbm — 编译产物备份（test）

本分支按原始目录结构保存 `C_编译后-部署打包/04-文档/技术资料/obdsbm` 的编译产物；
反编译后的 Java 工程请见 [`master` 分支](https://github.com/FengGitlab/g__platform-dev__back-end-dev__obdsbm/tree/master)。

## 清单
- 共 70 个文件（0.57 MB）：60 个 `.class` + 9 个 `.js` + 4 个 `.css` + 1 个 `.html`
- `BOOT-INF/classes/com/orbita/obdsbm/`：10 个业务 `.class`（含 1 个内部类）
- `BOOT-INF/classes/static/`、`BOOT-INF/classes/templates/`：前端静态资源与 Thymeleaf 页面
- `org/springframework/boot/loader/`：50 个 Spring Boot 可执行 Jar 引导类 `.class`

> 本分支为独立孤儿分支（orphan），只包含编译产物，不含反编译源码。
