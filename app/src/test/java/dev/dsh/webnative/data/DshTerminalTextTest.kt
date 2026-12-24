package dev.dsh.webnative.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DshTerminalTextTest {
    @Test
    fun stripsColorCsiAndNormalizesCrLf() {
        val raw = "\u001B[31mred\u001B[0m\r\nnext"
        assertEquals("red\nnext", terminalPlainText(raw))
    }

    @Test
    fun stripsOscTitleAndOverwritesCarriageReturnProgress() {
        val raw = "\u001B]0;cmd title\u001B\\hello\rworld"
        assertEquals("world", terminalPlainText(raw))
    }

    @Test
    fun stripsCursorQueriesAndBell() {
        val raw = "C:\\workspace>\u001B[6n\u0007"
        assertEquals("C:\\workspace>", terminalPlainText(raw))
    }

    @Test
    fun backspaceRemovesPreviousVisibleCharacterWithoutCrossingLine() {
        assertEquals("OK", terminalPlainText("OX\bK"))
        assertEquals("A\nB", terminalPlainText("A\n\bB"))
        assertEquals("", terminalPlainText("A\b\b"))
    }

    @Test
    fun carriageReturnOverwritesOnlyCurrentLineAndCrLfStillStartsNextLine() {
        assertEquals("100% done", terminalPlainText("10%\r50%\r100% done"))
        assertEquals("A\nB", terminalPlainText("A\r\nB"))
        assertEquals("A\nB", terminalPlainText("A\r\r\nB"))
    }

    @Test
    fun supportsEraseLineAndHorizontalCursorMovement() {
        assertEquals("abc", terminalPlainText("abcdef\u001B[3D\u001B[K"))
        assertEquals("new", terminalPlainText("old line\u001B[2Knew"))
        assertEquals("abX", terminalPlainText("abc\u001B[3D\u001B[2CX"))
        assertEquals("aXc", terminalPlainText("abc\u001B[3D\u001B[2GX"))
    }

    @Test
    fun screenEraseControlsDiscardRenderedLines() {
        assertEquals("abc\n", terminalPlainText("abc\ndef\u001B[3D\u001B[K"))
        assertEquals("", terminalPlainText("abc\ndef\u001B[2J"))
        assertEquals("", terminalPlainText("abc\ndef\u001B[3J"))
    }

    @Test
    fun movesCursorVerticallyAndAddressesRowsAndColumns() {
        assertEquals("aXc\nxyz", terminalPlainText("abc\nxyz\u001B[1A\u001B[2GX"))
        assertEquals("abc\nxXz", terminalPlainText("abc\nxyz\u001B[2;2HX"))
        assertEquals("Xbc\nxyz", terminalPlainText("abc\nxyz\u001B[1A\u001B[3DX"))
        assertEquals("abc\n", terminalPlainText("abc\nxyz\u001B[2K"))
    }

    @Test
    fun editsCharactersAndSavesRestoresCursor() {
        assertEquals("abc  f", terminalPlainText("abcdef\u001B[3D\u001B[2X"))
        assertEquals("abcf", terminalPlainText("abcdef\u001B[3D\u001B[2P"))
        assertEquals("abc  def", terminalPlainText("abcdef\u001B[3D\u001B[2@"))
        assertEquals("abcZ\nxyz", terminalPlainText("abc\u001B[s\nxyz\u001B[uZ"))
        assertEquals("abcA\nxyz", terminalPlainText("abc\nxyz\u001B[1dA"))
    }

    @Test
    fun switchesAlternateScreenAndRestoresMainBuffer() {
        assertEquals("ALT", terminalPlainText("main\nfooter\u001B[?1049hALT"))
        assertEquals("main\nfooter!", terminalPlainText("main\nfooter\u001B[?1049hALT\u001B[?1049l!"))
        assertEquals("main", terminalPlainText("main\u001B[?47hALT\u001B[?47l"))
    }

    @Test
    fun scrollRegionKeepsLinesOutsideRegionAndScrollsInsideIt() {
        assertEquals("1\n4\n5", terminalPlainText("1\n2\n3\u001B[2;3r\n4\n5"))
        assertEquals("1\n2\n3", terminalPlainText("1\n2\n3\u001B[2;3r"))
    }

    @Test
    fun scrollsRegionAndInsertsOrDeletesLines() {
        assertEquals("b\nc\n", terminalPlainText("a\nb\nc\u001B[S"))
        assertEquals("\na\nb", terminalPlainText("a\nb\nc\u001B[T"))
        assertEquals("a\n\nb", terminalPlainText("a\nb\nc\u001B[2;1H\u001B[L"))
        assertEquals("a\nc\n", terminalPlainText("a\nb\nc\u001B[2;1H\u001B[M"))
    }

    @Test
    fun wideCharactersOccupyTwoCellsAndCursorMovementCountsCells() {
        assertEquals("a汉b", terminalPlainText("a汉b"))
        assertEquals("a Xb", terminalPlainText("a汉b\u001B[3GX"))
        assertEquals(" X", terminalPlainText("汉\u001B[1DX"))
        assertEquals(" X", terminalPlainText("カ\u001B[1DX"))
    }

    @Test
    fun wideCharacterOverwriteClearsBothCells() {
        assertEquals("汉c", terminalPlainText("abc\r汉"))
        assertEquals("Ａ", terminalPlainText("汉\rＡ"))
        assertEquals("X ", terminalPlainText("汉\rX"))
    }

    @Test
    fun backspaceErasesWidePair() {
        assertEquals("X", terminalPlainText("汉\bX"))
        assertEquals("XY", terminalPlainText("X汉\bY"))
    }

    @Test
    fun editingRepairsOrphanedWideHalfCells() {
        assertEquals(" ", terminalPlainText("汉X\u001B[2D\u001B[K"))
        assertEquals("a b", terminalPlainText("a汉b\u001B[2D\u001B[P"))
    }

    @Test
    fun surrogatePairEmojiOccupiesTwoCellsAndRepairsHalfOverwrites() {
        val emoji = "\uD83D\uDE00"
        assertEquals("${emoji}X", terminalPlainText("${emoji}X"))
        assertEquals(" X", terminalPlainText("${emoji}\u001B[1DX"))
        assertEquals("a Xb", terminalPlainText("a${emoji}b\u001B[3GX"))
        assertEquals("X", terminalPlainText("${emoji}\bX"))
    }

    @Test
    fun decSaveAndRestoreCursorEsc7Esc8() {
        assertEquals("abXd", terminalPlainText("ab\u001B7cd\u001B8X"))
        assertEquals("abX\ncd", terminalPlainText("ab\u001B7\ncd\u001B8X"))
    }

    @Test
    fun escIndexAndNextLineMoveDownWithColumnRules() {
        assertEquals("ab\n  X", terminalPlainText("ab\u001BDX"))
        assertEquals("ab\nX", terminalPlainText("ab\u001BEX"))
        assertEquals("ab\n\nX", terminalPlainText("ab\u001BD\u001BEX"))
    }

    @Test
    fun escReverseIndexMovesUpOrScrollsDownAtTopMargin() {
        assertEquals("  X\nab", terminalPlainText("ab\u001BMX"))
        assertEquals("abcX\nxyz", terminalPlainText("abc\nxyz\u001BMX"))
        assertEquals("TOP\nR0\nR1\nR2", terminalPlainText("R0\nR1\nR2\u001B[1;1H\u001BMTOP"))
    }

    @Test
    fun escFullResetClearsTextModesAndAlternateScreen() {
        assertEquals("X", terminalPlainText("abc\nxyz\u001BcX"))
        assertEquals("ABCDE\nF", terminalPlainText("abcde\u001B[?7l\u001BcABCDEF", columns = 5))
        assertEquals("X", terminalPlainText("main\u001B[?1049hALT\u001BcX"))
    }

    @Test
    fun autowrapWrapsAtColumnsForNarrowAndWideCharsAndHonorsMode7() {
        assertEquals("abcde\nf", terminalPlainText("abcdef", columns = 5))
        assertEquals("ab汉\n字", terminalPlainText("ab汉字", columns = 5))
        assertEquals("abcde\nf", terminalPlainText("abcde\nf", columns = 5))
        assertEquals("abcdef", terminalPlainText("abcde\u001B[?7lf", columns = 5))
        assertEquals("abcde\nf", terminalPlainText("abcde\u001B[?7l\u001B[?7hf", columns = 5))
    }

    @Test
    fun hprAndVprAliasesMoveRelativeToCursor() {
        assertEquals("abc  X", terminalPlainText("abc\u001B[2aX"))
        assertEquals("abc X", terminalPlainText("abc\u001B[aX"))
        assertEquals("a\nb\nc\n\n X", terminalPlainText("a\nb\nc\u001B[2eX"))
        assertEquals("a\nb\n X", terminalPlainText("a\nb\u001B[eX"))
    }

    @Test
    fun hpaBacktickAliasSetsAbsoluteColumn() {
        assertEquals("abXdef", terminalPlainText("abcdef\u001B[3`X"))
        assertEquals("Xbcdef", terminalPlainText("abcdef\u001B[`X"))
        assertEquals("abc X", terminalPlainText("abc\u001B[99`X", columns = 5))
    }

    @Test
    fun insertModeShiftsRightAndReplaceModeRestoresOverwrite() {
        assertEquals("aXbcdef", terminalPlainText("abcdef\u001B[4h\u001B[2GX"))
        assertEquals("XYbcdef", terminalPlainText("abcdef\u001B[4h\u001B[1GX\u001B[4lY"))
        assertEquals("Xa", terminalPlainText("a\u001B[4h\u001B[1GX"))
        assertEquals("Xa汉b", terminalPlainText("a汉b\u001B[4h\u001B[1GX"))
        assertEquals("abcde\nf", terminalPlainText("abcde\u001B[4hf", columns = 5))
        assertEquals("Y", terminalPlainText("abcdef\u001B[4h\u001BcY"))
    }

    @Test
    fun tabAdvancesToEightColumnStopsAndClipsAtWidth() {
        assertEquals("a       b", terminalPlainText("a\tb"))
        assertEquals("a       b", terminalPlainText("a\tb", columns = 20))
        assertEquals("a       \nb", terminalPlainText("a\tb", columns = 8))
        assertEquals("12345678        x", terminalPlainText("12345678\tx", columns = 20))
    }

    @Test
    fun forwardAndBackwardTabCommandsUseEightColumnStops() {
        assertEquals("a" + " ".repeat(15) + "X", terminalPlainText("a\u001B[2IX", columns = 20))
        assertEquals("12345678        X", terminalPlainText("12345678\u001B[IX", columns = 20))
        assertEquals("a         \nX", terminalPlainText("a\u001B[9IX", columns = 10))
        assertEquals("01234567X9abcdefgh", terminalPlainText("0123456789abcdefgh\u001B[2ZX"))
        assertEquals("abcdefghXj", terminalPlainText("abcdefghij\u001B[1ZX"))
        assertEquals("X", terminalPlainText("X\u001B[9ZX"))
    }

    @Test
    fun htsAndTbcCustomizeTabStopsAndRisRestoresDefaults() {
        assertEquals("012345X", terminalPlainText("012345\u001BH\u001B[1G\tX"))
        assertEquals("12345678        X", terminalPlainText("12345678\u001B[g\u001B[1G\tX"))
        assertEquals("Xbc", terminalPlainText("abc\u001B[3g\u001B[1G\tX"))
        assertEquals("a       X", terminalPlainText("012345\u001BH\u001Bc\u001B[1Ga\tX"))
        assertEquals("a       X", terminalPlainText("12345678\u001B[g\u001Bc\u001B[1Ga\tX"))
        assertEquals("12345678X", terminalPlainText("12345678\u001B[g\u001BH\u001B[1G\tX"))
        assertEquals("012345  X", terminalPlainText("012345\u001BH\u001B[1G\u001B[2IX"))
        assertEquals("012345  X", terminalPlainText("012345\u001BH\u001B[g\u001B[1G\tX"))
        assertEquals("012345X", terminalPlainText("012345\u001BH\u001B[1g\u001B[1G\tX"))
        assertEquals("a       X", terminalPlainText("\u001BHa\tX"))
    }

    @Test
    fun horizontalCursorMovesPadBlanksAndClampToTerminalWidth() {
        assertEquals("abc     X", terminalPlainText("abc\u001B[5CX", columns = 10))
        assertEquals("abc    X", terminalPlainText("abc\u001B[9GX", columns = 8))
        assertEquals("abc  X", terminalPlainText("abc\u001B[1;20HX", columns = 6))
    }

    @Test
    fun combiningAccentsComposeBeforeCheckingZeroWidthCursorEffects() {
        assertEquals("\u00e9X", terminalPlainText("e\u0301X"))
        assertEquals("X", terminalPlainText("e\u0301\bX"))
        assertEquals("\u00e4X", terminalPlainText("a\u0308X"))
    }

    @Test
    fun variationSelectorsAndZeroWidthJoinersDoNotAdvanceColumns() {
        val emoji = "\uD83D\uDE00"
        assertEquals("${emoji}X", terminalPlainText("${emoji}\uFE0FX"))
        assertEquals("X", terminalPlainText("${emoji}\uFE0F\bX"))
        assertEquals("${emoji}X", terminalPlainText("${emoji}\u200DX"))
    }

    @Test
    fun repeatsPrecedingPrintedCharacterWithCountDefaultsAndWideWrapping() {
        assertEquals("aaaa", terminalPlainText("a\u001B[3b"))
        assertEquals("xx", terminalPlainText("x\u001B[b"))
        assertEquals("aaa", terminalPlainText("a\u001B[31m\u001B[2b"))
        assertEquals("😀😀😀", terminalPlainText("😀\u001B[2b"))
        assertEquals("汉汉\n汉", terminalPlainText("汉\u001B[2b", columns = 5))
        assertEquals("", terminalPlainText("\u001B[3b"))
    }

    @Test
    fun acceptsEightBitC1FormsOfCsiOscIndNelAndReverseIndex() {
        assertEquals("red", terminalPlainText("\u009B31mred\u009B0m"))
        assertEquals("ok", terminalPlainText("\u009D0;title\u009Cok"))
        assertEquals("ab\n  X", terminalPlainText("ab\u0084X"))
        assertEquals("ab\nX", terminalPlainText("ab\u0085X"))
        assertEquals("  X\nab", terminalPlainText("ab\u008DX"))
    }

    @Test
    fun stripsDcsApcPmAndSosControlStrings() {
        assertEquals("ok", terminalPlainText("\u001BP+q544e\u001B\\ok"))
        assertEquals("ok", terminalPlainText("ok\u001B_ignored\u001B\\"))
        assertEquals("ok", terminalPlainText("ok\u001B^private\u001B\\"))
        assertEquals("ok", terminalPlainText("ok\u001BXsos\u001B\\"))
        assertEquals("ok", terminalPlainText("ok\u0090data\u009C"))
    }

    @Test
    fun unterminatedControlStringsAreDiscardedThroughEndOfInput() {
        assertEquals("before", terminalPlainText("before\u001BPpayload"))
        assertEquals("before", terminalPlainText("before\u001B_unterminated\nnext"))
        assertEquals("before", terminalPlainText("before\u001B^private"))
        assertEquals("before", terminalPlainText("before\u001BXsos"))
        assertEquals("before", terminalPlainText("before\u0090payload"))
    }

    @Test
    fun oscStopsAtFirstTerminatorAndDiscardsUnterminatedTail() {
        assertEquals("abc", terminalPlainText("a\u001B]0;first\u001B\\b\u001B]1;second\u0007c"))
        assertEquals("ab", terminalPlainText("a\u001B]0;with\nnewline\u001B\\b"))
        assertEquals("before", terminalPlainText("before\u001B]0;unterminated-title"))
        assertEquals("before", terminalPlainText("before\u009D0;unterminated-c1-title"))
    }

    @Test
    fun standaloneStringTerminatorsAreIgnored() {
        assertEquals("ab", terminalPlainText("a\u001B\\b"))
        assertEquals("ab", terminalPlainText("a\u009Cb"))
        assertEquals("abc", terminalPlainText("a\u001B\\b\u009Cc"))
    }

    @Test
    fun ignoresNulAndDeletePaddingCharacters() {
        assertEquals("ab", terminalPlainText("a\u0000b"))
        assertEquals("ab", terminalPlainText("a\u007Fb"))
        assertEquals("ab", terminalPlainText("\u0000a\u007Fb\u0000"))
    }

    @Test
    fun ignoresRemainingUnhandledIsoControlCharacters() {
        assertEquals("abc", terminalPlainText("a\u0001b\u0002\u000E\u000F\u0081c"))
        assertEquals("ok", terminalPlainText("\u0000\u0007ok\u001F"))
        assertEquals("", terminalPlainText("\u0003\u0004\u0082"))
    }

    @Test
    fun fullResetClearsTheRepetitionTarget() {
        assertEquals("", terminalPlainText("a\u001Bc\u001B[2b"))
        assertEquals("XXX", terminalPlainText("a\u001BcX\u001B[2b"))
    }

    @Test
    fun unknownEscapeSequencesAreConsumedWithoutLeakingFinalByte() {
        assertEquals("abcd", terminalPlainText("ab\u001BZcd"))
        assertEquals("abcd", terminalPlainText("ab\u001BHcd"))
        assertEquals("abcd", terminalPlainText("ab\u001B#8cd"))
        assertEquals("ab", terminalPlainText("ab\u001B"))
        assertEquals("ab", terminalPlainText("ab\u001B#"))
        assertEquals("ab", terminalPlainText("ab\u001B[12"))
    }
}
