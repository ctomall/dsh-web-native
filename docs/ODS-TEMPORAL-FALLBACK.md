# ODS 属性回退中的日期/时间可读化（v0.464.0，第 353/466 轮）

- v0.445 起 ODS 单元格没有 `text:p` 显示文本时回退 `office:string-value / office:value / office:boolean-value / office:date-value / office:time-value`；但 `office:time-value` 常为 ISO8601 duration（如 `PT12H34M56S`），`office:date-value` 带 T 分隔符，直接显示不友好。
- 新增 `OdsTemporal.kt` `formatOdsTemporalFallback(value)`（仅用于 date/time 属性路径）：
  - 解析 `[-]P[nD]T[nH][nM][n[.f]S]`：总小时 = 天×24+小时；输出 `HH:mm:ss`，小时至少两位可超24；秒至少两位、保留小数秒；支持负号；不匹配的普通字符串原样返回。
  - `yyyy-MM-ddTHH:mm:ss[Z]`（或空格分隔）→ `yyyy-MM-dd HH:mm:ss`，去掉尾部Z；纯日期 `yyyy-MM-dd` 不变。
- ODS `<table-cell>` 开始读取属性时，仅当命中的是 `date-value`/`time-value` 才调用 formatter；string-value 即使内容像 `PT1H` 也不改。显示文本 `text:p` 仍优先，完全不受影响。
- 新增 `OdsTemporalTest` 2条：duration 12:34:56 / 26:05:09 / P2DT1H→49:00:00 / 负小数秒；ISO datetime（含Z）+普通字符串。**总单测109→111**。
- 真机：Python zip 手造最小 `odstemporalprobe.ods`（content.xml，一行4格：time PT12H34M56S、date 2024-01-01T12:34:56、time PT26H5M9S、string-value PT1H，均无 text:p）→右栏搜索打开→dump：
  `—— 工作表 1 ——\n12:34:56 | 2024-01-01 12:34:56 | 26:05:09 | PT1H`
  截图 `docs/reference/android-screens/ods-temporal-fallback-1080.png`；删 Host probe（exists_after=False），重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0；111单测、assembleDebug、lintDebug通过。
- 限制：只做属性回退的简单可读化，不按区域/LO样式做货币百分比日期本地化；不支持 PnW 等所有 ISO 变体；text:p 显示文本不会重排。
