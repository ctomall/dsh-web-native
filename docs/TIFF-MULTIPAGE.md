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
