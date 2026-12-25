package dev.dsh.webnative.ui.panels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpreadsheetRefTest {
    @Test
    fun mapsSingleAndMultiLetterColumnsToZeroBasedIndexes() {
        assertEquals(0, xlsxColumnIndex("A1"))
        assertEquals(1, xlsxColumnIndex("B2"))
        assertEquals(25, xlsxColumnIndex("Z9"))
        assertEquals(26, xlsxColumnIndex("AA10"))
        assertEquals(27, xlsxColumnIndex("ab11"))
        assertEquals(702, xlsxColumnIndex("AAA1"))
    }

    @Test
    fun rejectsMissingOrMalformedCellReferences() {
        assertNull(xlsxColumnIndex(null))
        assertNull(xlsxColumnIndex(""))
        assertNull(xlsxColumnIndex("12"))
        assertNull(xlsxColumnIndex("ABCD1"))
    }

    @Test
    fun convertsSharedStringsAndBooleanCellsToDisplayText() {
        val shared = listOf("Header", "正文", "")
        assertEquals("正文", xlsxCellDisplay("s", "1", shared))
        assertEquals("", xlsxCellDisplay("s", "99", shared))
        assertEquals("TRUE", xlsxCellDisplay("b", "1", shared))
        assertEquals("FALSE", xlsxCellDisplay("b", "false", shared))
        assertEquals("A1", xlsxCellDisplay("inlineStr", "A1", shared))
        assertEquals("12.5", xlsxCellDisplay(null, "12.5", shared))
        assertEquals("#DIV/0!", xlsxCellDisplay("e", "#DIV/0!", shared))
    }

    @Test
    fun resolvesDateFormatsOnlyForDateStyles() {
        val custom = mapOf(164 to "yyyy-mm-dd h:mm:ss")
        val xfIds = listOf(0, 164, 14)
        assertEquals("yyyy-mm-dd h:mm:ss", xlsxDateFormatCode(1, xfIds, custom))
        assertEquals("m/d/yy", xlsxDateFormatCode(2, xfIds, custom))
        assertNull(xlsxDateFormatCode(0, xfIds, custom))
        assertNull(xlsxDateFormatCode(9, xfIds, custom))
        assertNull(xlsxDateFormatCode(null, xfIds, custom))
    }

    @Test
    fun formatsExcelSerialDatesTimesAndMixedStyles() {
        assertEquals("2024-01-01", xlsxFormatSerialDateTime(45292.0, "yyyy-mm-dd"))
        assertEquals("2024-01-01 12:34:56", xlsxFormatSerialDateTime(45292.52425925926, "yyyy-mm-dd h:mm:ss"))
        assertEquals("12:00:00", xlsxFormatSerialDateTime(0.5, "h:mm:ss"))
        assertEquals("18:00", xlsxFormatSerialDateTime(45292.75, "h:mm"))
        assertNull(xlsxFormatSerialDateTime(45292.0, "0 \"days\""))
        assertNull(xlsxFormatSerialDateTime(-1.0, "yyyy-mm-dd"))
    }

    @Test
    fun formatsMac1904DateSystemSerialsWithOffset() {
        assertEquals("1904-01-01", xlsxFormatSerialDateTime(0.0, "yyyy-mm-dd", true))
        assertEquals("1904-01-02", xlsxFormatSerialDateTime(1.0, "yyyy-mm-dd", true))
        assertEquals("2024-01-01", xlsxFormatSerialDateTime(43830.0, "yyyy-mm-dd", true))
        assertEquals("2024-01-01 12:34:56", xlsxFormatSerialDateTime(43830.52425925926, "yyyy-mm-dd h:mm:ss", true))
        assertEquals("12:00:00", xlsxFormatSerialDateTime(0.5, "h:mm:ss", true))
        assertEquals("2024-01-01", xlsxFormatSerialDateTime(45292.0, "yyyy-mm-dd", false))
    }

    @Test
    fun formatsElapsedDurationStylesWithTotalsBeyondADay() {
        assertEquals("[s]", xlsxDateFormatCode(1, listOf(0, 166), mapOf(166 to "[s]")))
        assertEquals("36:00:00", xlsxFormatSerialDateTime(1.5, "[h]:mm:ss"))
        assertEquals("36:30", xlsxFormatSerialDateTime(1.5208333333, "[h]:mm"))
        assertEquals("90:00", xlsxFormatSerialDateTime(0.0625, "[m]:ss"))
        assertEquals("5400", xlsxFormatSerialDateTime(0.0625, "[s]"))
        assertEquals("36:00:00", xlsxFormatSerialDateTime(1.5, "[h]:mm:ss", true))
    }

    @Test
    fun formatsTwelveHourAmPmDateTimes() {
        assertEquals("12:00 AM", xlsxFormatSerialDateTime(45292.0, "h:mm AM/PM"))
        assertEquals("6:00 AM", xlsxFormatSerialDateTime(45292.25, "h:mm AM/PM"))
        assertEquals("12:00 PM", xlsxFormatSerialDateTime(45292.5, "h:mm AM/PM"))
        assertEquals("6:00 PM", xlsxFormatSerialDateTime(45292.75, "h:mm AM/PM"))
        assertEquals("06:00 PM", xlsxFormatSerialDateTime(45292.75, "hh:mm AM/PM"))
        assertEquals("3:04:05 PM", xlsxFormatSerialDateTime(45292.62783564815, "h:mm:ss AM/PM"))
        assertEquals("2024-01-01 3:04:05 PM", xlsxFormatSerialDateTime(45292.62783564815, "yyyy-mm-dd h:mm:ss AM/PM"))
    }

    @Test
    fun formatsBuiltinAbbreviatedMonthNames() {
        assertEquals("1-Jan-24", xlsxFormatSerialDateTime(45292.0, "d-mmm-yy"))
        assertEquals("1-Jan", xlsxFormatSerialDateTime(45292.0, "d-mmm"))
        assertEquals("Jan-24", xlsxFormatSerialDateTime(45292.0, "mmm-yy"))
    }

    @Test
    fun formatsBuiltinSlashDateAndDateTime() {
        assertEquals("1/1/24", xlsxFormatSerialDateTime(45292.0, "m/d/yy"))
        assertEquals("1/1/24 15:04", xlsxFormatSerialDateTime(45292.62783564815, "m/d/yy h:mm"))
    }

    @Test
    fun formatsSimpleDateOnlyPatternsThroughTranslatedJavaPattern() {
        assertEquals("1/1/2024", xlsxFormatSerialDateTime(45292.0, "d/m/yyyy"))
        assertEquals("2024/1/1", xlsxFormatSerialDateTime(45292.0, "yyyy/m/d"))
        assertEquals("01.01.24", xlsxFormatSerialDateTime(45292.0, "dd.mm.yy"))
        assertEquals("01-Jan-2024", xlsxFormatSerialDateTime(45292.0, "dd-mmm-yyyy"))
    }

    @Test
    fun formatsSimpleDateWithTimePatterns() {
        assertEquals("1/1/2024 15:04", xlsxFormatSerialDateTime(45292.62783564815, "d/m/yyyy h:mm"))
        assertEquals("01.01.24 15:04:05", xlsxFormatSerialDateTime(45292.62783564815, "dd.mm.yy hh:mm:ss"))
        assertEquals("1/1/2024 3:04 PM", xlsxFormatSerialDateTime(45292.62783564815, "d/m/yyyy h:mm AM/PM"))
    }

    @Test
    fun formatsColorAndLocaleBracketedDatePatterns() {
        assertEquals("1/1/2024", xlsxFormatSerialDateTime(45292.0, "[Red]d/m/yyyy"))
        assertEquals("1/1/2024 15:04", xlsxFormatSerialDateTime(45292.62783564815, "[Red]d/m/yyyy h:mm"))
        assertEquals("January 1, 2024", xlsxFormatSerialDateTime(45292.0, "[$-409]mmmm d, yyyy"))
        assertEquals("Mon, Jan 1, 2024", xlsxFormatSerialDateTime(45292.0, "[$-409]ddd, mmm d, yyyy"))
    }

    @Test
    fun formatsQuotedDateLiteralsIncludingCjkAndLetters() {
        assertEquals("2024年1月1日", xlsxFormatSerialDateTime(45292.0, "yyyy\"年\"m\"月\"d\"日\""))
        assertEquals("日期：2024-01-01", xlsxFormatSerialDateTime(45292.0, "\"日期：\"yyyy-mm-dd"))
        assertEquals("Day 01", xlsxFormatSerialDateTime(45292.0, "\"Day \"dd"))
        assertEquals("2024年1月1日 15:04", xlsxFormatSerialDateTime(45292.62783564815, "yyyy\"年\"m\"月\"d\"日\" h:mm"))
    }

    @Test
    fun formatsEscapedDateLiteralsAndIgnoresQuotedTimeLetters() {
        assertEquals("2024-01-01", xlsxFormatSerialDateTime(45292.0, """yyyy\-mm\-dd"""))
        assertEquals("2024-01-01", xlsxFormatSerialDateTime(45292.0, "yyyy-mm-dd_("))
        assertEquals("Date's 2024-01-01 15:04", xlsxFormatSerialDateTime(45292.62783564815, "\"Date's \"yyyy-mm-dd h:mm"))
    }

    @Test
    fun formatsTimePatternLiteralsAndHourTokens() {
        assertEquals("时间 15:04", xlsxFormatSerialDateTime(45292.62783564815, "\"时间 \"hh:mm"))
        assertEquals("15时04分05秒", xlsxFormatSerialDateTime(45292.62783564815, "hh\"时\"mm\"分\"ss\"秒\""))
        assertEquals("15:04 hours", xlsxFormatSerialDateTime(45292.62783564815, "h:mm\" hours\""))
        assertEquals("3 o'clock 04 PM", xlsxFormatSerialDateTime(45292.62783564815, "h\" o'clock \"mm AM/PM"))
    }

    @Test
    fun formatsPercentGroupedCurrencyAndPlainDecimals() {
        assertEquals("25.00%", xlsxFormatStyledNumber("0.25", "0.00%"))
        assertEquals("50.0%", xlsxFormatStyledNumber("0.5", "0.0%"))
        assertEquals("1,234.50", xlsxFormatStyledNumber("1234.5", "#,##0.00"))
        assertEquals("$1,234.50", xlsxFormatStyledNumber("1234.5", "$#,##0.00"))
        assertEquals("1,234.50 €", xlsxFormatStyledNumber("1234.5", "#,##0.00 €"))
        assertEquals("-$12.35", xlsxFormatStyledNumber("-12.345", "$#,##0.00"))
        assertEquals("42", xlsxFormatStyledNumber("42.49", "0"))
        assertNull(xlsxFormatStyledNumber("1234.5", "General"))
        assertEquals("1.23E+03", xlsxFormatStyledNumber("1234.5", "0.00E+00"))
        assertEquals("-1.23E+03", xlsxFormatStyledNumber("-1234.5", "0.00E+00"))
        assertNull(xlsxFormatStyledNumber("not-a-number", "0.00"))
    }

    @Test
    fun preservesWorkbookSheetOrderAndAppendsUnlistedFiles() {
        assertEquals(listOf(3, 1, 2), xlsxOrderedSheetNumbers(listOf(3, 1, 2), setOf(1, 2, 3)))
        assertEquals(listOf(2, 1, 3, 4), xlsxOrderedSheetNumbers(listOf(2, 1, 2), setOf(1, 2, 3, 4)))
        assertEquals(listOf(1, 2), xlsxOrderedSheetNumbers(emptyList(), setOf(2, 1)))
    }

    @Test
    fun appliesExplicitNegativeAndZeroSections() {
        val accounting = "$#,##0.00;[Red]($#,##0.00);\"-\""
        assertEquals("$1,234.50", xlsxFormatStyledNumber("1234.5", accounting))
        assertEquals("($1,234.50)", xlsxFormatStyledNumber("-1234.5", accounting))
        assertEquals("-", xlsxFormatStyledNumber("0", accounting))
        assertEquals("-25.00%", xlsxFormatStyledNumber("-0.25", "0.00%;-0.00%"))
        assertEquals("Zero", xlsxFormatStyledNumber("0", "0.00;0.00;\"Zero\""))
    }

    @Test
    fun marksSkippedXlsxRowsWithoutInventingNegativeGaps() {
        assertEquals("…（跳过 2 个空行）…", xlsxSkippedRowsMarker(1, 4))
        assertEquals("…（跳过 1 个空行）…", xlsxSkippedRowsMarker(0, 2))
        assertNull(xlsxSkippedRowsMarker(3, 4))
        assertNull(xlsxSkippedRowsMarker(7, 4))
    }

    @Test
    fun formatsFourthTextSectionWithAtPlaceholderAndQuotedLiterals() {
        assertEquals("N/A", xlsxFormatTextSection("hello", "0.00;[Red]-0.00;\"-\";\"N/A\""))
        assertEquals("Text: hello", xlsxFormatTextSection("hello", "0.00;-0.00;\"-\";\"Text: \"@"))
        assertEquals("Text: hello", xlsxFormatTextSection("hello", "\"Text: \"@"))
        assertNull(xlsxFormatTextSection("hello", "General"))
        assertNull(xlsxFormatTextSection("hello", "0.00;-0.00;0.00;"))
    }

    @Test
    fun mapsBuiltinScientificNumberFormatIds() {
        assertEquals("0.00E+00", xlsxStyleFormatCode(1, listOf(0, 11), emptyMap()))
        assertEquals("##0.0E+0", xlsxStyleFormatCode(2, listOf(0, 11, 48), emptyMap()))
        assertEquals("# ?/?", xlsxStyleFormatCode(1, listOf(0, 12), emptyMap()))
        assertEquals("# ??/??", xlsxStyleFormatCode(1, listOf(0, 13), emptyMap()))
    }

    @Test
    fun mapsBuiltinAccountingNumberFormatIds() {
        assertEquals("#,##0_);(#,##0)", xlsxStyleFormatCode(1, listOf(0, 37), emptyMap()))
        assertEquals("#,##0_);[Red](#,##0)", xlsxStyleFormatCode(1, listOf(0, 38), emptyMap()))
        assertEquals("#,##0.00_);(#,##0.00)", xlsxStyleFormatCode(1, listOf(0, 39), emptyMap()))
        assertEquals("#,##0.00_);[Red](#,##0.00)", xlsxStyleFormatCode(1, listOf(0, 40), emptyMap()))
        val zero = xlsxStyleFormatCode(1, listOf(0, 37), emptyMap())
        val decimal = xlsxStyleFormatCode(1, listOf(0, 39), emptyMap())
        assertEquals("1,234", xlsxFormatStyledNumber("1234", zero))
        assertEquals("(1,234)", xlsxFormatStyledNumber("-1234", zero))
        assertEquals("1,234.50", xlsxFormatStyledNumber("1234.5", decimal))
        assertEquals("(1,234.50)", xlsxFormatStyledNumber("-1234.5", decimal))
        val integer = xlsxStyleFormatCode(1, listOf(0, 41), emptyMap())
        val currency = xlsxStyleFormatCode(1, listOf(0, 42), emptyMap())
        val decimalTwo = xlsxStyleFormatCode(1, listOf(0, 43), emptyMap())
        val currencyTwo = xlsxStyleFormatCode(1, listOf(0, 44), emptyMap())
        assertEquals("#,##0_);(#,##0);\"-\";@", integer)
        assertEquals("$#,##0_);($#,##0);\"-\";@", currency)
        assertEquals("#,##0.00_);(#,##0.00);\"-\";@", decimalTwo)
        assertEquals("$#,##0.00_);($#,##0.00);\"-\";@", currencyTwo)
        assertEquals("1,234", xlsxFormatStyledNumber("1234", integer))
        assertEquals("(1,234)", xlsxFormatStyledNumber("-1234", integer))
        assertEquals("-", xlsxFormatStyledNumber("0", integer))
        assertEquals("$1,234", xlsxFormatStyledNumber("1234", currency))
        assertEquals("($1,234)", xlsxFormatStyledNumber("-1234", currency))
        assertEquals("-", xlsxFormatStyledNumber("0", currency))
        assertEquals("1,234.50", xlsxFormatStyledNumber("1234.5", decimalTwo))
        assertEquals("($1,234.50)", xlsxFormatStyledNumber("-1234.5", currencyTwo))
    }

    @Test
    fun formatsEscapedLiteralParenthesesInCustomNumberPattern() {
        val escaped = "#,##0.00_);\\(#,##0.00\\)"
        assertEquals("(1,234.50)", xlsxFormatStyledNumber("-1234.5", escaped))
        assertEquals("1,234.50", xlsxFormatStyledNumber("1234.5", escaped))
        assertEquals("(1,234.50)", xlsxFormatStyledNumber("-1234.5", "#,##0.00_);[Red]\\(#,##0.00\\)"))
    }

    @Test
    fun escapedPercentAndZeroAreLiteralsNotNumericControls() {
        assertEquals("0.3%", xlsxFormatStyledNumber("0.25", "0.0\\%"))
        assertEquals("1.20", xlsxFormatStyledNumber("1.234", "0.0\\0"))
        assertEquals("1234.5-", xlsxFormatStyledNumber("1234.5", "0.0\\-"))
        assertEquals("(1,234.50)", xlsxFormatStyledNumber("-1234.5", "#,##0.00_);\\(#,##0.00\\)"))
    }

    @Test
    fun mapsBuiltinCurrencyNumberFormatsWithParenthesizedNegatives() {
        val ids = listOf(
            5 to "$#,##0_);($#,##0)",
            6 to "$#,##0_);[Red]($#,##0)",
            7 to "$#,##0.00_);($#,##0.00)",
            8 to "$#,##0.00_);[Red]($#,##0.00)",
        )
        for ((id, expectedCode) in ids) {
            val code = xlsxStyleFormatCode(1, listOf(0, id), emptyMap())
            assertEquals(expectedCode, code)
            assertEquals(if (id <= 6) "$1,234" else "$1,234.50", xlsxFormatStyledNumber(if (id <= 6) "1234" else "1234.5", code))
            assertEquals(if (id <= 6) "($1,234)" else "($1,234.50)", xlsxFormatStyledNumber(if (id <= 6) "-1234" else "-1234.5", code))
        }
    }

    @Test
    fun formatsQuotedLiteralPrefixAndSuffixInNumberPatterns() {
        assertEquals("1234.50 kg", xlsxFormatStyledNumber("1234.5", "0.00\" kg\""))
        assertEquals("USD 1234.50", xlsxFormatStyledNumber("1234.5", "\"USD \"0.00"))
        assertEquals("$1,234.50", xlsxFormatStyledNumber("1234.5", "\"$\"#,##0.00"))
        assertEquals("1234.50 kg", xlsxFormatStyledNumber("1234.5", "0.00\" kg\";[Red]-0.00\" kg\""))
        assertEquals("-1234.50 kg", xlsxFormatStyledNumber("-1234.5", "0.00\" kg\";[Red]-0.00\" kg\""))
        assertEquals("1234.50 in \"", xlsxFormatStyledNumber("1234.5", "0.00\" in \"\"\""))
    }

    @Test
    fun recognizesAdditionalCommonCurrencySymbolsWithoutDuplicatingQuotedOnes() {
        assertEquals("₫1,234.50", xlsxFormatStyledNumber("1234.5", "₫#,##0.00"))
        assertEquals("1,234.50 ฿", xlsxFormatStyledNumber("1234.5", "#,##0.00 ฿"))
        assertEquals("₱1,234", xlsxFormatStyledNumber("1234", "₱#,##0"))
        assertEquals("₫1,234.50", xlsxFormatStyledNumber("1234.5", "\"₫\"#,##0.00"))
        assertEquals("1234.50 ₴", xlsxFormatStyledNumber("1234.5", "0.00\" ₴\""))
        assertEquals("$1,234", xlsxFormatStyledNumber("1234", "\\$#,##0"))
        assertEquals("₫1,234.50", xlsxFormatStyledNumber("1234.5", "\\₫#,##0.00"))
    }

    @Test
    fun readsCurrencySymbolFromLocaleBracketInsteadOfPlaceholderDollar() {
        assertEquals("€1,234.50", xlsxFormatStyledNumber("1234.5", "[$€-407]#,##0.00"))
        assertEquals("¥1,234", xlsxFormatStyledNumber("1234", "[$¥-411]#,##0"))
        assertEquals("USD1,234", xlsxFormatStyledNumber("1234", "[\$USD-409]#,##0"))
        assertEquals("$1,234", xlsxFormatStyledNumber("1234", "[\$\$-409]#,##0"))
    }

    @Test
    fun formatsMixedAndImproperFractionNumberStyles() {
        assertEquals("1/2", xlsxFormatStyledNumber("0.5", "# ?/?"))
        assertEquals("1 1/2", xlsxFormatStyledNumber("1.5", "# ?/?"))
        assertEquals("2 1/4", xlsxFormatStyledNumber("2.25", "# ??/??"))
        assertEquals("1/3", xlsxFormatStyledNumber("0.333", "# ??/??"))
        assertEquals("3/2", xlsxFormatStyledNumber("1.5", "?/?"))
        assertEquals("-1 1/2", xlsxFormatStyledNumber("-1.5", "# ?/?"))
    }

    @Test
    fun formatsOdsPercentageFallbackWithoutLosingWholePercents() {
        assertEquals("25.5%", formatOdsPercentageFallback("0.255"))
        assertEquals("100%", formatOdsPercentageFallback("1"))
        assertEquals("0%", formatOdsPercentageFallback("0"))
        assertEquals("not-a-number", formatOdsPercentageFallback("not-a-number"))
    }
}
