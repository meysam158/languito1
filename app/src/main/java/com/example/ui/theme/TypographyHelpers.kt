package com.example.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.core.text.BidiFormatter

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
private val ARABIC_INDIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

/**
 * Converts ASCII digits 0-9 into Persian numerals (۰-۹) or Eastern Arabic numerals (٠-٩).
 */
fun String.toPersianDigits(): String = buildString(length) {
    for (ch in this@toPersianDigits) {
        if (ch in '0'..'9') append(PERSIAN_DIGITS[ch - '0']) else append(ch)
    }
}

fun String.toArabicDigits(): String = buildString(length) {
    for (ch in this@toArabicDigits) {
        if (ch in '0'..'9') append(ARABIC_INDIC_DIGITS[ch - '0']) else append(ch)
    }
}

fun formatNumber(value: Int, usePersianNumerals: Boolean): String {
    val raw = value.toString()
    return if (usePersianNumerals) raw.toPersianDigits() else raw
}

fun formatNumber(value: Long, usePersianNumerals: Boolean): String {
    val raw = value.toString()
    return if (usePersianNumerals) raw.toPersianDigits() else raw
}

/**
 * Wraps mixed-direction inline English spans inside Persian/Arabic RTL sentences using
 * BidiFormatter so punctuation and word order never break.
 */
fun formatBidiInline(text: String, isRtlContext: Boolean): String {
    val formatter = BidiFormatter.getInstance(isRtlContext)
    return formatter.unicodeWrap(text)
}

/**
 * Builds an AnnotatedString where embedded English segments inside Persian/Arabic copy
 * use the complementary LatinFontFamily (Plus Jakarta Sans) with matched visual weight.
 */
fun buildBilingualAnnotatedString(
    persianPrefix: String = "",
    englishSegment: String,
    persianSuffix: String = "",
    englishWeight: FontWeight = FontWeight.SemiBold,
    englishColor: Color = Color.Unspecified,
): AnnotatedString = buildAnnotatedString {
    if (persianPrefix.isNotEmpty()) append(persianPrefix)
    val bidiWrapped = BidiFormatter.getInstance(true).unicodeWrap(englishSegment)
    withStyle(
        SpanStyle(
            fontFamily = LatinFontFamily,
            fontWeight = englishWeight,
            color = englishColor,
        )
    ) {
        append(bidiWrapped)
    }
    if (persianSuffix.isNotEmpty()) append(persianSuffix)
}

fun TextStyle.asLatin(weight: FontWeight = this.fontWeight ?: FontWeight.SemiBold): TextStyle =
    copy(
        fontFamily = LatinFontFamily,
        fontWeight = weight,
        textDirection = TextDirection.Ltr,
    )

fun TextStyle.asMetricNumber(weight: FontWeight = FontWeight.ExtraBold): TextStyle =
    copy(
        fontFamily = VazirmatnFontFamily,
        fontWeight = weight,
        fontFeatureSettings = "tnum",
    )

fun TextStyle.asRtlText(): TextStyle =
    copy(
        fontFamily = VazirmatnFontFamily,
        textDirection = TextDirection.Rtl,
    )

@Composable
fun EnglishText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    weight: FontWeight = style.fontWeight ?: FontWeight.SemiBold,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.asLatin(weight),
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun MetricNumberText(
    value: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
) {
    Text(
        text = value,
        modifier = modifier,
        style = style.asMetricNumber(FontWeight.ExtraBold),
        color = color,
        textAlign = textAlign,
        maxLines = 1,
    )
}
