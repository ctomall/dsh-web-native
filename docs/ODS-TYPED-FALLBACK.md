# ODS 无 text:p 的类型化值回退（v0.530.0，第 419/532 轮）

- ODS 典型单元格有 `<text:p>` 显示文本；当缺失时 `cellFallback` 取 `office:string-value` / `office:value` / `office:boolean-value` / `office:date-value` / `office:time-value`。之前 boolean 原样小写 `true`，percentage 只是原始小数 `0.255`，与电子表格显示不一致。本轮：
  - 记录 `office:value-type`（或 `value-type`）；
  - boolean-value：忽略大小写 true→`TRUE`、false→`FALSE`，其它原样；
  - value-type=percentage 且为数值 `office:value` → `formatOdsPercentageFallback`：BigDecimal *100，setScale(6,HALF_UP).stripTrailingZeros，整数补 scale0，输出 `25.5%` / `100%` / `0%`；非数值原样；
  - date/time 仍走 `formatOdsTemporalFallback`；普通 float/number/string 原值不变；有 text:p 的显示文本优先不变。
- 真机：手工最小 ODS（mimetype+content.xml，表 Typed 一行无 text:p：boolean true、boolean false、percentage 0.255、float1.5）→安装 build→右栏 dump：
  `—— 工作表 Typed ——\nTRUE | FALSE | 25.5% | 1.5`
  截图 `docs/reference/android-screens/ods-typed-fallback-1080.png`；删 Host probe（exists_after=False）重启OK；单测新增 formatsOdsPercentageFallbackWithoutLosingWholePercents（4断言）**总131→132**；assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只影响无显示文本的 fallback；不处理 currency/date 的本地化显示或 percentage 的小数位格式（采用最多6位十进制近似）；带格式的 text:p 优先级不变；未验证 LibreOffice 全量类型。
