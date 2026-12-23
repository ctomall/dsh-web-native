package dev.dsh.webnative.ui.panels

enum class FilePreviewKind { Image, Svg, Pdf, Docx, Pptx, Xlsx, Xls, Odf, Binary, Text }

private val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "gif", "webp", "bmp", "heic", "heif", "avif", "tif", "tiff")
private val SVG_EXTENSIONS = setOf("svg")
private val ODF_EXTENSIONS = setOf("odt", "ods", "odp")

/**
 * Suffixes the reference document preview declares as unviewable binary
 * containers (`dsh-client-ui-sidebar-documentpreview` unviewable.ts). They get
 * the "binary, cannot preview" empty state instead of a garbled text page.
 */
private val UNVIEWABLE_BINARY_EXTENSIONS = setOf(
    // video
    "mp4", "mov", "avi", "mkv", "webm", "flv", "wmv", "m4v",
    // audio
    "mp3", "wav", "flac", "ogg", "m4a", "aac", "wma", "opus",
    // archives
    "zip", "gz", "tgz", "bz2", "xz", "zst", "7z", "rar", "tar", "jar",
    // office documents
    "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "pages", "numbers",
    // executables and compiled objects
    "exe", "dll", "so", "dylib", "bin", "o", "class", "pyc", "wasm",
    // fonts
    "ttf", "otf", "woff", "woff2", "eot",
    // disk images and databases
    "dmg", "iso", "img", "sqlite", "db",
    // design documents and image formats without a native decoder here
    "psd", "ai", "sketch",
)

/** Pick the file preview path: native image decoder, unviewable binary, or text pager. */
fun filePreviewKind(path: String): FilePreviewKind {
    val name = path.substringAfterLast('/').substringAfterLast('\\')
    val ext = name.substringAfterLast('.', "").lowercase()
    return when {
        ext in IMAGE_EXTENSIONS -> FilePreviewKind.Image
        ext in SVG_EXTENSIONS -> FilePreviewKind.Svg
        ext == "pdf" -> FilePreviewKind.Pdf
        ext == "docx" -> FilePreviewKind.Docx
        ext == "pptx" -> FilePreviewKind.Pptx
        ext == "xlsx" -> FilePreviewKind.Xlsx
        ext == "xls" -> FilePreviewKind.Xls
        ext in ODF_EXTENSIONS -> FilePreviewKind.Odf
        ext in UNVIEWABLE_BINARY_EXTENSIONS -> FilePreviewKind.Binary
        else -> FilePreviewKind.Text
    }
}
