# ODT/ODP 图片替代文字（draw:frame 内 svg:title/desc）预览（v0.535.0，第 424/537 轮）

- ODF 非 spreadsheet 分支此前不读图片说明。本轮：
  - 新状态 `odfImageDescriptions`、`odfFrameDepth`、`odfFrameTitle`、`odfFrameDescription`、`odfAltKind`、`odfAltText`；
  - START `frame`：frameDepth++ 并清空当前 title/desc；frameDepth>0 的 `title`/`desc`：开始收集文字；
  - TEXT：在 title/desc 内同时 append odfAltText（不新增正文，正文仍由 paragraphDepth 控制）；
  - END `title`/`desc`：保存到 frameTitle / frameDescription；END `frame`：description 优先，空则回退 title，非空加入列表，frameDepth--。
  - 解析结束后（超链接区之后）追加：
    ```
    —— 图片说明 ——
    Example ODF image description
    Fallback only title
    ```
    无 alt 的 ODT/ODP 输出不变。
- 真机：手工最小 ODT（mimetype application/vnd.oasis.opendocument.text + content.xml），正文 `Image below.` / `After image.`，两个 draw:frame：第一个同时有 `svg:title=Fallback title` 和 `svg:desc=Example ODF image description`，第二个仅 `svg:title=Fallback only title` →安装 build→右栏 dump：
  `Image below.\nAfter image.\n\n—— 图片说明 ——\nExample ODF image description\nFallback only title`
  截图 `docs/reference/android-screens/odt-image-descriptions-1080.png`；删 Host probe（exists_after=False）重启OK；133 单测不变、assembleDebug/lintDebug通过；`node tools\ui-smoke.mjs`→16 PASS行/exit0。
- 限制：仅非 spreadsheet ODF 分支（`.odt/.odp`；ODS drawing 未测）；只输出元数据、不渲染图片；desc 优先 title；不引用外部图片文件/尺寸；嵌套 frame 只按简单深度、外层未保存；测试为 ASCII alt；不处理表格内 caption。
