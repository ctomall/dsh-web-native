# ODS 隐藏工作表标记（v0.521.0，第 410/523 轮）

- ODS 预览此前只输出真实表名（v0.518），忽略 ODF 的 `table:display="false"` 隐藏表。本轮 START `table` 读取 `table:display`（或无前缀 `display`），忽略大小写等于 `false` → 标题 `—— 工作表 Secret（隐藏） ——`；否则普通标题。文本照常输出便于检索，其它行/列/span/repeat/time 回退逻辑不变。
- 真机：手工最小 ODS（mimetype + content.xml）Visible 表 A1=Shown、Secret 表 A1=Hidden value 且 `table:display="false"` →安装 build→右栏 dump：
  `—— 工作表 Visible ——\nShown\n\n—— 工作表 Secret（隐藏） ——\nHidden value`
  截图 `docs/reference/android-screens/ods-hidden-sheet-1080.png`；删 Host probe（exists_after=False）重启OK；127 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：只文字标记、不提供取消隐藏；不处理 `table:visibility`/filter/场景等；hidden table 的文本仍全部参与输出；无前缀 display 兼容可能误判极端自定义属性，但 ODF 常用命名空间属性优先。
