# TIFF 多页计数与预览提示（v0.593.0，第 482/595 轮）

- 背景：自定义 `decodeTiffArgb` 之前只解码第一个 IFD；多页 TIFF 会静默显示第 1 页，用户不知道还有后续页。本轮只新增页数检测与明确提示，**不实现多页翻页/全部解码**。
- `TiffImage` 增 `pageCount: Int = 1`（保留原有构造默认参数）。
- `parseTiff` 在首 IFD 后遍历 `next IFD offset` 链：只在偏移位于 `8..size-2`、next pointer 在文件内、地址未见过的环检测、总数上限 1000 时计数；遇到 0 / 截断 / 环即停，至少记 1 页。仅解析目录头/next指针，不读取/解码后续页像素。
- 预览 `RightSidebarContent` 的 TIFF decode 分支捕获 `tiff.pageCount`：`imageMeta` 原为「字节 · W×H」，现在多页时追加「 · 共N页（仅显示第1页）」；单页/非 TIFF 文案不变。
- JVM 测试：`TiffCompressionTest.countsTiffDirectoriesWithoutDecodingLaterPages`（总 **147→148**）：对 raw single-page TIFF 断言 pageCount=1；把原 IFD block 复制到文件尾并把首 IFD 的 next pointer 指向它，伪造合法2页 TIFF；解码后 pageCount=2，且 pixels/width/height 与第一页一致，证第二目录不改变第1页像素。
- 真机：Host workspace 放 Pillow 生成的 `_mp_tiff_probe.tiff`（320B、2×1 RGB、raw、2页，第一页红、第二页绿）；安装 v0.593 debug build→重启→右栏文件列表可见→打开：
  - `workspaceFiles/readBytes` 成功，未出现「无法解码图片」；
  - uiautomator 文本「320 字节 · 2×1 · 共2页（仅显示第1页）」；
  - 截图：`docs/reference/android-screens/tiff-multipage-note-1080.png`（1080×2400，sha256 e83d6b79…）。
- 清理：删除 `_mp_tiff_probe.tiff` 与临时生成脚本；force-stop 重启 app → `node tools\\ui-smoke.mjs`→16 PASS行/exit0；148单测/assembleDebug/lintDebug通过；ROLE-AUDIT仍 PASS。
- 限制：多页仅计数+hint；不能切换第2页、不会解码多页页序/缩略图；坏 next pointer 可能令页数少计（只保证安全停止）；未见压缩后多页真实文件；BitmapFactory 若直接解码 TIFF 则不会进入自定义页数提示（本机原始 raw TIFF 确实走自定义路径，见元数据）。

## v0.594.0 第 483 轮：补 IFD 环 / 越界 next pointer 的页数回归测试

- 新测试 `TiffCompressionTest.stopsCountingAtCyclicOrOutOfRangeNextDirectory`（**总 148→149**）：
  - raw single-page TIFF 的首 IFD next pointer patch 回 8（自环）→ `decodeTiffArgb` 返回 pageCount=1，不无限循环；
  - next pointer patch 为 `Int.MAX_VALUE`（越界）→ pageCount=1，pixels 仍与 single 相同；
  - 验证 v0.593 的 seen 集合与边界检查；只测试/文档，无 app 行为修改。
- 149 单测、assembleDebug、lintDebug 通过；ROLE-AUDIT PASS；`node tools\\ui-smoke.mjs`→16 PASS行/exit0。仍不实现多页翻页；未对截断的目录表另加测试（现有 nextAt+4>size break 逻辑）。

## v0.595.0 第 484 轮：TIFF 多页真正可翻页（上一页 / 下一页）

- `decodeTiffArgb(data, pageIndex: Int = 0)`：原 pageCount 遍历改为收集有界/环检测的 IFD 偏移目录 `directories`；默认仍第0页，`pageCount=directories.size`；`pageIndex` 越界抛错使 wrapper 返回 null；选定页的 tags/strip 解码沿用原逻辑。只解码所选页，不批量解码。
- `WorkspaceFilePreview` 增加 `tiffPageIndex`/`tiffPageCount` state（remember(path)），`LaunchedEffect` key 加入 `tiffPageIndex`；TIFF 自定义解码调用 `decodeTiffArgb(file.data, tiffPageIndex)`，成功后更新 pageCount；metadata 多页时为「… · 共N页 · 第X/N页」。
- 图片预览下新增多页导航 Row：`上一页` / `第 X / N 页` / `下一页`，均 Role.Button；首/尾按钮 `enabled = false` 且文字用 caption 色，内部更新 tiffPageIndex 触发重新加载该页。无非 TIFF 行为/无单页行为变化。
- 测试：新增 `decodesRequestedTiffPageAndRejectsOutOfRangeIndex`（**总149→150**）：把红色RGB页 + 白色灰度页两个TIFF合并，patch next pointer + 第二页 strip 绝对偏移；`decodeTiffArgb(merged,0)` 两像素红、`pageIndex=1` 一像素白且 pageCount2、`pageIndex=2` 返回 null。148 etc仍通过。
- 真机：`_mp_tiff_pager_probe.tiff`（Pillow 64×32 raw 两页，第1页红、第2页绿，12576B）→安装 build→重启→右栏列表→打开→metadata「12576 字节 · 64×32 · 共2页 · 第1/2页」：两截图 `tiff-pager-page1-1080.png`（红）/`tiff-pager-page2-1080.png`（绿，sha7a17b15b…），肉眼可见图片颜色与页号/高亮按钮同步变化。
- 点下一页 `460,380`：第1/2→第2/2，红图变绿图，上一页高亮；在末页再点下一页仍第2/2（disabled 无动作）；点上一页 `115,380`→回到第1/2且第1页红图。清理probe/脚本→force-stop重启ui-smoke16 PASS；150单测/assemble/lint；ROLE-AUDIT仍 PASS。
- 限制：每次翻页重新拉取文件并只解码所选单页；不缓存页图；高度复杂/压缩多页文件未真机验证；未TalkBack朗读页按钮；仍 base TIFF 格式限制同前。

## v0.596.0 第 485 轮：TIFF 图片的无障碍描述随当前页更新

- 图片 `Image(contentDescription=…)` 对多页 TIFF 改成 `"图片预览：<文件名>，第X/N页"`；单页/普通图仍为原 `"图片预览：<文件名>"`。辅助阅读当前显示页，不改变图像或 pager 逻辑。
- 真机 `_mp_tiff_desc_probe.tiff`（64×32 raw 两页，红/绿，12576B）：打开 page1 dump 的图片节点 `content-desc=图片预览：_mp_tiff_desc_probe.tiff，第1/2页`；点下一页后 → `…，第2/2页`，与 metadata `共2页 · 第2/2页` 同步。
- probe 删除/重启 `node tools\\ui-smoke.mjs`→16 PASS行/exit0；150单测/assemble/lint；ROLE-AUDIT 现 total178/withRole170/intentional8 PASSED（v0.595 pager新增两个Role.Button）。无新增截图（v0.595 red/green 两图仍为视觉证据）。限制：未TalkBack朗读；只更新图片内容desc；pager按钮未单独contentDescription/stateDescription。

## v0.597.0 第 486 轮：补查分页边界的 enabled 语义（复用 v0.595 真机 dump）

- 回读 v0.595 保存的 `tp1.xml`（第1/2页）：`上一页` `enabled=false clickable=true`、`下一页` `enabled=true`；`tp2.xml`（第2/2页）：`上一页 enabled=true`、`下一页 enabled=false`，bounds 分别 `[42,317][191,443]`/`[386,317][535,443]`。
- 说明首/末页 disabled 不只是文字变灰：uiautomator `enabled` 属性正确翻转，且 v0.595 在末页再点下一页页号/图像保持第2/2。无 app 代码修改；150单测/assemble/lint不变，ROLE-AUDIT 178/170/8 PASSED。未做 TalkBack/stateDescription。

## v0.598.0 第 487 轮：补负 pageIndex 防护测试、更新解码器注释

- 新增 `TiffCompressionTest.rejectsNegativeTiffPageIndex`（**总150→151**）：`decodeTiffArgb(rawSingle, -1)` 必须 null（getOrNull(-1) 防护），无 pageIndex 的默认调用仍解出第0页首像素 0xff0a141e（[10,20,30,40,50,60] RGB）；
- `decodeTiffArgb` KDoc 更新为明确多页 classic TIFF 按请求页逐页解码（默认第一页）；无运行时行为修改。
- 151单测、assembleDebug、lintDebug通过；ROLE-AUDIT 178/170/8 PASSED；`node tools\\ui-smoke.mjs`→16 PASS行/exit0。未新增截图/设备操作。

## v0.599.0 第 488 轮：TIFF 同一路径翻页复用已取字节缓存，避免每页重复 readBytes

- `WorkspaceFilePreview` 增 `tiffBytes: ByteArray?`、`tiffTotalBytes: Long?`、`tiffCacheReload: Int`（均 `remember(path)`）。图片 effect 内若 `isTiff && tiffPageIndex>0 && tiffBytes!=null && tiffCacheReload==watchReload`，直接用缓存 bytes/totalBytes 解码该页，不再调用 `workspaceFilesReadBytes`；首屏/重试/watchReload 变化/path 切换仍重新拉取并在 TIFF 成功取到字节后填缓存。SVG/普通位图/PDF/其它 preview 路径不变。
- 翻页仍重新 `BitmapFactory` / `decodeTiffArgb(bytes, tiffPageIndex)` 解码所选页；只缓存字节不缓存位图。缓存失败/成功 logging：cache 命中日志追加 `cachedTiffPage`。
- 真机 `_mp_tiff_cache_probe.tiff`（12576B、64×32、raw 两页红/绿）：清 logcat→打开第1页→日志1条 `workspaceFiles/readBytes ok … bytes=12576`；点下一页（460,380）→元数据/desc/按钮变第2/2，日志新增 `… bytes=12576 cachedTiffPage`。计数：all_log_lines=2、network_fetches=1、cached_pages=1；证翻页未再次走 Host readBytes。图像第2页逻辑沿用 v0.595 已验证。
- 清理 probe/脚本→force-stop 重启 `node tools\\ui-smoke.mjs`→16 PASS行/exit0；151单测/assemble/lint；ROLE-AUDIT 178/170/8 PASSED。限制：缓存仅当前 composable/path 生命周期内（切 tab/path 后重建需重取）；watchReload 失效重取未在真机强制触发；未缓存解码位图，未改变每页只解一页策略。

## v0.600.0 第 489 轮：TIFF 缓存/页码状态改按 (scopeId, path) 键，防切换工作区后复用旧字节

- 风险：v0.599 用 `remember(path)` 保存 tiffBytes/tiffPageIndex/tiffPageCount/tiffTotalBytes/tiffCacheReload；若同一 path 在不同 scopeId（连接/工作区）间切换，remember(path) 状态可能保留而 effect(scopeId,path…) 重跑时命中旧缓存，理论上会显示/解码上一个 scope 的文件字节。
- 修正：五个 TIFF 相关 state 全部改 `remember(scopeId, path)`（tiffPageIndex/tiffPageCount/tiffBytes/tiffTotalBytes/tiffCacheReload），scope 或 path 改变都会重建状态为 index=0,count=1,bytes=null,total=null,reload=-1；effect key 本身已含 scopeId/path，因此切 scope 会正常重新 fetch，重新从第1页开始。
- 验证：151单测/assembleDebug/lintDebug通过；ROLE-AUDIT178/170/8 PASSED；安装新 build重启ui-smoke16 PASS。重建 `_mp_tiff_scope_probe.tiff` 真机清 logcat：打开→下一页→metadata `12576 字节 · 64×32 · 共2页 · 第2/2页`、按钮第2/2；日志 all=2 network=1 cached=1（同 scope 缓存仍生效）；probe/脚本删后重启。没有真机切换两个 scope 同 path 的测试（无隔离第二个 scope 准备），此项为源码键隔离保证。
- 限制：remember(scopeId,path) 仍只在当前 composable 生命周期；切 tab 若 composable 被移除会重置；其它 preview 状态仍按 path（既有行为）。

## v0.601.0 第 490 轮：补三页 IFD 链与回边成环的页数回归

- 新测试 `TiffCompressionTest.countsThreePageChainAndStopsAtBackEdge`（**总151→152**）：把原始单页 IFD block（含2字节count+12*entries+4字节next）复制到文件尾部两份，patch首IFD next→第二、第二 next→第三，构成3页链（各IFD strip仍指向原像素）；`decodeTiffArgb(chain).pageCount == 3` 且 `pageIndex=2` 也返回pageCount3；再把第三 next 指回第二形成 back-edge cycle → pageCount仍3，不无限循环，pixels与single相同。
- 测试验证 `directories` 列表按链顺序收集/选页、seen 环检测；仅测试/文档，无 app 代码。152单测、assembleDebug、lintDebug通过；ROLE-AUDIT PASSED；未新增截图/设备操作。`ui-smoke16 PASS` 为上次app未变基线。

## v0.602.0 第 491 轮：每个文件 tab 记住自己的 TIFF 页码（切 tab 再回来仍原页）

- 之前 `tiffPageIndex` 是 WorkspaceFilePreview 内部 remember(scopeId,path)，切到别的 tab 后 composable key 改变会丢状态，回到 A 总回第1页。本轮把页码记忆抬到父级 `WorkspaceFilesPanel`：`var fileTiffPages by remember(scopeId) { mutableStateOf<Map<String,Int>>(emptyMap()) }`。
- `WorkspaceFilePreview` 新参数 `initialTiffPageIndex` / `onTiffPageIndexChange`；内部 `tiffPageIndex` 初始取 initial；`LaunchedEffect(tiffPageIndex)` 通知父级（父级只在值变化时更新 map）；`index<=0` 从 map 移除，>0 写入。`onCloseTab` 同步 `fileTiffPages - closing`；scopeId 变化 remember key 改变清空 map。字节缓存仍按 remember(scopeId,path) 仅在当前 preview 生效，切 tab 回原页会重新 fetch 该页 bytes（不是缓存跨 tab）。
- 真机两页 TIFF 两个：`_mp_tiff_tab_a.tiff`（红/绿）、`_mp_tiff_tab_b.tiff`（蓝/黄），各64×32、12576B。打开 A→下一页→A 第2/2页绿；返回文件列表→打开 B→B 第1/2页（另种颜色）；点顶部 A tab（130,145）→3s 后 dump：`图片预览…tab_a.tiff，第2/2页`、meta `12576 字节 · 64×32 · 共2页 · 第2/2页`、按钮第2/2；证 A 页码被记住独立于 B。
- logcat `_mp_tiff_tab_a`：all=3 / network=2 / cached=1（A 初次fetch、A内部下一页cached、切回A page2重新fetch），符合字节缓存不跨 tab、页码 map 跨 tab 保留。
- probe/脚本删除→force-stop重启→`node tools\\ui-smoke.mjs`→16 PASS行/exit0；152单测/assemble/lint；ROLE-AUDIT178/170/8 PASSED。限制：仅当前 WorkspaceFilesPanel 生命周期，离开/关闭面板/关 tab 会忘；watchReload 后页数变少未加自动回退（仍 decode null 报错）；未测关 tab 后重开（源码移除key应回 page1）。

## v0.603.0 第 492 轮：记住的 TIFF 页在文件重读后不存在 → 自动回退第1页

- 修补 v0.602 已知限制：当 tab 记住 pageIndex 但文件重读后页数变少（如2页→1页），旧逻辑 `decodeTiffArgb(bytes, oldIndex)` 返回 null → 「无法解码图片」。
- `useCachedTiff` 条件去掉了 `tiffPageIndex > 0`：只要有当前 scope/path 的 bytes 且 reload 版本匹配即可用（首次仍 cache null 会 fetch；回退到 index0 可复用缓存，不再多一轮网络）。
- 图片解码分支先试图当前页；若 TIFF 当前页解码 null 且 index>0，再解第0页；**仅当 firstPage.pageCount <= index**（即记住页确已不存在）才 `tiffPageIndex=0` 并改用 firstPage。若只是当前页损坏但页数仍足够，则不静默回第1页，继续报无法解码。BitmapFactory 可解时仍优先；SVG/普通图片不变。
- 真机复现：`_mp_tiff_shrink_a.tiff` 两页红/绿12576B → 打开翻到第2/2；`_mp_tiff_shrink_b.tiff` 单页黄6284B → 返回列表打开B；在B预览时把磁盘A替换为单页蓝6284B → 点顶部A tab（180,145）→3s dump：`content-desc=图片预览：_mp_tiff_shrink_a.tiff`（不再有第2/2），meta `6284 字节 · 64×32`（无多页/按钮），无「无法解码图片」；证明回退到新第1页且 pager 消失、父级 map 也随 index0移除。截图 `docs/reference/android-screens/tiff-shrink-fallback-1080.png`（1080×2400，40166B）。
- 清理probe/脚本→force-stop重启ui-smoke16 PASS；152单测/assemble/lint；ROLE-AUDIT178/170/8 PASSED。限制：仅在解码当前页null且first页能解码且越界时回退；如果文件变成非TIFF/整页损坏仍报错；没有单元测试覆盖此UI分支（通过真机场景验证）。

## v0.604.0 第 493 轮：把 TIFF 页失效回退抽成可测 helper（TiffPageResult / decodeTiffPageOrFirst）

- `TiffDecoder` 新增 `data class TiffPageResult(val image: TiffImage, val pageIndex: Int)` 与 `internal fun decodeTiffPageOrFirst(data, pageIndex): TiffPageResult?`：pageIndex<0 → null；请求页解码成功 → 返回 image+请求页；请求页失败且 index>0 → 解第0页，只有 `first.pageCount <= index` 才返回 first+pageIndex0；页数够但该页坏 → null，不静默回首页。
- `RightSidebarContent` 图片分支改用 helper：得到 result 后若 result.pageIndex 与 tiffPageIndex 不同就同步 state（父级 tab map 也随之回0），使用 result.image；原先内联的 double-decode/边界逻辑删除。行为与 v0.603 相同，纯重构增加可单测入口。
- 测试：扩展 `decodesRequestedTiffPageAndRejectsOutOfRangeIndex`（红/白两页 merged）：helper index1 返回 pageIndex1 + 白像素；index2 返回 pageIndex0 + 红像素；negative → null。新增 `pageOrFirstHelperFallsBackForMissingRetainedPage`（**总152→153**）：单页 raw 请求0 → pageIndex0 原像素；请求1 → pageIndex0 原像素；-1 → null。
- 真机复测回退重构：A两页红/绿→翻2/2；B单页打开时替换A为单页蓝6284B→点A tab（180,145）→3s desc=`图片预览：_mp_tiff_refactor_a.tiff`（无第2页后缀）、meta=`6284 字节 · 64×32`、无「无法解码」/pager。清理probe与脚本→重启ui-smoke16 PASS；153单测/assemble/lint；ROLE-AUDIT178/170/8 PASSED。无新增截图（v0.603 tiff-shrink-fallback-1080.png仍同场景）。限制同前：损坏页不复用首页；文件变非TIFF仍error。

## v0.605.0 第 494 轮：补“页存在但解码失败绝不静默回第1页”的回归断言

- 扩展 `decodesRequestedTiffPageAndRejectsOutOfRangeIndex`（测试数仍153）：在红/白两页 merged TIFF 验证完成后读取第二页 IFD 的 tag259(compression)，把内联值从1改99（不支持压缩）；断言：
  - `decodeTiffArgb(merged,1)` null（请求页损坏）；
  - `decodeTiffPageOrFirst(merged,1)` null（pageCount仍2 → index1并不越界，helper不回退首页）；
  - `decodeTiffArgb(merged).pageCount == 2`（目录链仍完整）；
  - `decodeTiffPageOrFirst(merged,0).image.pixels` 仍与红页一致（其它页不受累）。
- 这锁定 v0.604 KDoc 的「damaged page inside still-large directory chain is not silently replaced」；仅测试/文档，无 app 代码。153单测/assembleDebug/lintDebug通过；ROLE-AUDIT PASSED；无新增截图/设备操作。

## v0.606.0 第 495 轮：TIFF 当前页损坏时的错误页提供「返回第 1 页」恢复入口

- 之前：第2页损坏（页数仍2）时 helper 按设计返回 null，显示「读取文件失败：无法解码图片」+「点此重试」；重试会再次解同一坏页，用户被卡在错误页，只能关 tab/离开。
- `RightSidebarContent` 预览 error 分支新增条件：若 `tiffPageIndex > 0`，在「点此重试」下再显示 `返回第 1 页` Role.Button（accent、垂直padding同重试）；点击 `tiffPageIndex=0` 触发 effect，index0 可复用当前缓存 bytes 解码第一页，父级 tab map 同步归0。不清除/不吞掉错误页判断，保持“不静默回首页”。
- 真机夹具：Pillow raw两页 TIFF 64×32（红/绿，12576B），Python patch第二个IFD的tag259 compression为99（不支持压缩，保留10条entries/next0）；安装 build→右栏打开→第1页正常 `12576字节·64×32·共2页·第1/2页`。点下一页460,380→2s dump：`读取文件失败：无法解码图片`、`点此重试`、**`返回第 1 页`** 三行；截图 `docs/reference/android-screens/tiff-corrupt-page-recovery-1080.png`。
- 点返回第1页中心540,1370→2s：desc `图片预览：…corrupt_p2_probe.tiff，第1/2页`、meta `12576 字节 · 64×32 · 共2页 · 第1/2页`、按钮第1/2，错误消失；logcat all3/network1/cached2（首次fetch，翻坏页前读缓存，回第1页又命中缓存，无重复网络）。
- 清理probe/脚本→force-stop重启→ui-smoke16 PASS；153单测/assemble/lint；ROLE-AUDIT total179/withRole171/intentional8 PASSED（新增1个Role.Button）。限制：恢复按钮仅在tiffPageIndex>0的error分支显示；错误仍保留「点此重试」；未改损坏页解码能力；未TalkBack。

## v0.610.0 第 499 轮：关闭 TIFF 文件 tab 后重开回第1页（补 v0.602 未实测项）

- 真机 `_mp_tiff_close_probe.tiff`（两页64×32红/绿12576B）：打开→点下一页→meta `…第2/2页`；dump tab 行：active selectable `[16,82][485,192]`，关闭 clickable 节点 `[385,83][511,192]`（× text `[439,127][457,164]`）。
- 点关闭中心 `448,137` →1s 后 dump 回到工作区文件列表（搜索文件存在、列表可见 probe），preview/tab 关闭；
- 再点列表 `_mp_tiff_close_probe.tiff` `250,618` →3s 后 dump：`图片预览：_mp_tiff_close_probe.tiff，第1/2页`、meta `12576 字节 · 64×32 · 共2页 · 第1/2页`、按钮第1/2。证明 `onCloseTab` 的 `fileTiffPages - closing` 生效，重开不会继承已关闭 tab 的第2页。
- 清理probe/脚本→force-stop重启→ui-smoke16 PASS；156单测/assemble/lint不变（无app代码）；ROLE-AUDIT179/171/8。
