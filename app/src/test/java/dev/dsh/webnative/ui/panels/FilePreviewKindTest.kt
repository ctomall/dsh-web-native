package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Test

class FilePreviewKindTest {
    @Test
    fun imageSuffixesUseTheImagePreview() {
        assertEquals(FilePreviewKind.Image, filePreviewKind("docs/shot.png"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("a.b.JPG"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("C:\\tmp\\x.webp"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("anim.gif"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("photo.heic"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("photo.HEIF"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("next.avif"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("scan.tiff"))
        assertEquals(FilePreviewKind.Image, filePreviewKind("photo.TIF"))
    }

    @Test
    fun svgUsesTheSvgPreview() {
        assertEquals(FilePreviewKind.Svg, filePreviewKind("assets/logo.svg"))
        assertEquals(FilePreviewKind.Svg, filePreviewKind("A.SVG"))
    }

    @Test
    fun knownBinaryContainersGetTheUnsupportedState() {
        assertEquals(FilePreviewKind.Binary, filePreviewKind("build/app.apk.zip"))
        assertEquals(FilePreviewKind.Binary, filePreviewKind("music.mp3"))
        assertEquals(FilePreviewKind.Binary, filePreviewKind("report.pages"))
        assertEquals(FilePreviewKind.Binary, filePreviewKind("clips/a.mp4"))
    }

    @Test
    fun pdfAndDocxHaveDedicatedPreviewKinds() {
        assertEquals(FilePreviewKind.Pdf, filePreviewKind("docs/guide.pdf"))
        assertEquals(FilePreviewKind.Pdf, filePreviewKind("A.PDF"))
        assertEquals(FilePreviewKind.Docx, filePreviewKind("docs/report.docx"))
        assertEquals(FilePreviewKind.Docx, filePreviewKind("A.DOCX"))
        assertEquals(FilePreviewKind.Pptx, filePreviewKind("talk.pptx"))
        assertEquals(FilePreviewKind.Pptx, filePreviewKind("A.PPTX"))
        assertEquals(FilePreviewKind.Xlsx, filePreviewKind("book.xlsx"))
        assertEquals(FilePreviewKind.Xlsx, filePreviewKind("A.XLSX"))
        assertEquals(FilePreviewKind.Xls, filePreviewKind("legacy.xls"))
        assertEquals(FilePreviewKind.Xls, filePreviewKind("LEGACY.XLS"))
        assertEquals(FilePreviewKind.Odf, filePreviewKind("letter.odt"))
        assertEquals(FilePreviewKind.Odf, filePreviewKind("sheet.ods"))
        assertEquals(FilePreviewKind.Odf, filePreviewKind("slides.odp"))
    }

    @Test
    fun textAndUnknownSuffixesKeepTheTextPager() {
        assertEquals(FilePreviewKind.Text, filePreviewKind("README.md"))
        assertEquals(FilePreviewKind.Text, filePreviewKind("src/Main.kt"))
        assertEquals(FilePreviewKind.Text, filePreviewKind("Makefile"))
        assertEquals(FilePreviewKind.Text, filePreviewKind("notes.unknown"))
    }
}
