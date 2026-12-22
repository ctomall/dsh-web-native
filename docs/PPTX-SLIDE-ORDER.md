# PPTX 预览按演示文稿幻灯片顺序输出（v0.478.0，第 367/480 轮）

- 之前 PPTX 预览按 `ppt/slides/slideN.xml` 文件编号升序输出；PowerPoint 移动幻灯片顺序后文件编号不变，文本预览顺序可能与演示顺序不一致。
- PPTX ZIP 解析新增 `ppt/presentation.xml` 与 `ppt/_rels/presentation.xml.rels`：
  - rels 中 `Type` 以 `/slide` 结尾的 `Id→Target` 映射到 `ppt/slides/slideN.xml` 的数字 N（Target 规范化支持 `slides/slideN.xml` 等）；
  - presentation.xml 的 `<p:sldId ...>` 取带命名空间的 `r:id`（跳过纯数值 `id` 属性；跳过 `id` 的原因与 sheetId 不同，sldId 同时含两种 id），按出现顺序得到 `slideOrder`；
  - 输出与备注仍按实际文件编号 `number` 查 `slides`/`notesTargets`，但遍历顺序改为 `xlsxOrderedSheetNumbers(slideOrder, slides.keys)`（复用通用序号排序逻辑）；标题使用**演示顺序序号** `slideDisplayIndex`（1,2,3…），不再用文件名编号。无 presentation/rels 元数据时回退原文件编号升序。
- 真机：python-pptx 创建标题 First Slide/Second Slide/Third Slide 后重排 `prs.slides._sldIdLst` 为 Third,First,Second（文件仍 slide1/2/3）→`pptxslideorderprobe.pptx`→右栏打开。首次输出顺序正确但标题显示旧编号 `幻灯片3/1/2`；改为显示顺序序号并重装后 dump：
  `—— 幻灯片 1 ——\nThird Slide\n\n—— 幻灯片 2 ——\nFirst Slide\n\n—— 幻灯片 3 ——\nSecond Slide`
  截图 `docs/reference/android-screens/pptx-slide-order-1080.png`；删 Host probe（exists_after=False）重启OK；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 总单测保持121（复用已测试的序号排序helper，无新单测）；121单测、assembleDebug、lintDebug通过。
- 限制：仅读取标准 presentation relationship；隐藏幻灯片仍输出、无隐藏标记；图表/动画/母版未做；备注关系按原 slide 文件编号查，应与重排兼容但未用带备注重排组合真机验证。
## v0.479.0 第 368 轮：隐藏幻灯片标记

- 上轮只读 presentation 顺序，隐藏幻灯片（slide 根 `<p:sld show="0">`）仍与普通页同样输出且无标记。本轮不隐藏内容（保持文本可检索），只显式标注。
- 解析每个 slide 数据时先把事件定位到根 START_TAG，读根属性 `show`；`show` 为 `0`/`false`/`no`（忽略大小写）则标题追加「（隐藏）」：`—— 幻灯片 N（隐藏） ——`；否则仍为 `—— 幻灯片 N ——`。随后照常继续原表格/文本解析。
- 真机：python-pptx 建 Visible First / Hidden Second / Visible Third 三页，对第二页 `_element.set('show','0')`→`pptxhiddenprobe.pptx`→右栏打开 dump：
  `—— 幻灯片 1 ——\nVisible First\n\n—— 幻灯片 2（隐藏） ——\nHidden Second\n\n—— 幻灯片 3 ——\nVisible Third`
  截图 `docs/reference/android-screens/pptx-hidden-slide-1080.png`；删 Host probe（exists_after=False）重启OK；121单测（无新增）、assembleDebug、lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅标注该属性；隐藏页文本仍输出，不是放映模式；不处理自定义放映范围、节/大纲隐藏或动画标记。
