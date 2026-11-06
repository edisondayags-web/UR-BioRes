package com.saltech.urdocs.ui.screens

import androidx.compose.foundation.text.ClickableText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

internal fun bioLinkify(text: String): AnnotatedString = buildAnnotatedString {
    val re = Regex("(https?://\\S+|www\\.\\S+)")
    var last = 0
    for (m in re.findAll(text)) {
        append(text.substring(last, m.range.first))
        val raw = m.value
        val url = raw.trimEnd('.', ',', ')', '!', '?', ';')
        pushStringAnnotation("URL", if (url.startsWith("http", true)) url else "https://$url")
        withStyle(SpanStyle(color = Color(0xFFFF6B6B), textDecoration = TextDecoration.Underline)) { append(url) }
        pop()
        append(raw.substring(url.length))
        last = m.range.last + 1
    }
    append(text.substring(last))
}

@Composable
internal fun BioText(text: String, color: Color, modifier: Modifier = Modifier, onOtherTap: (() -> Unit)? = null, fontSize: androidx.compose.ui.unit.TextUnit = 13.sp, lineHeight: androidx.compose.ui.unit.TextUnit = 18.sp) {
    val ctx = LocalContext.current
    val annotated = remember(text) { bioLinkify(text) }
    ClickableText(
        text = annotated,
        style = TextStyle(color = color, fontSize = fontSize, lineHeight = lineHeight),
        modifier = modifier,
        onClick = { off ->
            val a = annotated.getStringAnnotations("URL", off, off).firstOrNull()
            if (a != null) jobOpenUrl(ctx, a.item) else onOtherTap?.invoke()
        }
    )
}
