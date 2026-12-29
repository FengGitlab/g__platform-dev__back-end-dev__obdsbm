# obdsbm — 反编译 Java 工程（master）

本分支保存由 `C_编译后-部署打包/04-文档/技术资料/obdsbm` 编译产物反编译还原的 Java 工程；
原始 `.class` 与静态资源请见 [`test` 分支](https://github.com/FengGitlab/g__platform-dev__back-end-dev__obdsbm/tree/test)。

## 反编译信息
- 工具：CFR 0.152（`java -jar cfr.jar obdsbm_classes.jar --outputdir decompiled --silent true`）
- 输入：60 个 `.class`（其中 10 个业务类 `BOOT-INF/classes/com/orbita/obdsbm/**`、50 个 Spring Boot Loader 引导类 `org/springframework/boot/loader/**`）
- 输出：37 个 `.java`（9 个业务类 + 28 个引导类；内部/匿名类由 CFR 合并至主类文件）

## 目录结构
| 路径 | 说明 |
|---|---|
| `src/main/java/com/orbita/obdsbm/` | 业务源码：启动类、Controller、Service、Utils、视图模型（9 个 Java 文件） |
| `src/main/resources/static/` | 原始静态资源（css/js，共 9 个文件） |
| `src/main/resources/templates/` | Thymeleaf 页面 `index.html` |
| `third-party/spring-boot-loader/src/main/java/org/springframework/boot/loader/` | Spring Boot 可执行 Jar 引导类反编译结果（28 个 Java 文件，属框架运行时代码，未混入业务源码） |
| `pom.xml` | 依据反编译依赖推断的 Maven 工程骨架（Spring Boot 2.1.x + Thymeleaf + commons-io + Guava），仅作阅读/重建参考，原工程版本未验证 |

## 说明
- 反编译代码保留 CFR 的 `"Could not load the following classes"` 注释头，便于追溯原始类依赖。
- `test` 分支按原始目录结构（`BOOT-INF/classes/`、`org/springframework/`）完整保存编译产物。
