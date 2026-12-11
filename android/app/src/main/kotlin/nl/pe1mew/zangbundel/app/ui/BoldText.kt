// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.ui

import android.graphics.Typeface
import android.text.Spanned
import android.text.style.StyleSpan
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight

/**
 * A text whose `<b>` parts are bold (guiDesign D-97, issue 18): an explanatory text names the buttons and screens it
 * talks about in bold, so a reader sees which words to look for. `stringResource` drops the tags; this keeps them.
 */
@Composable
fun boldStringResource(@StringRes id: Int): AnnotatedString {
    val configuration = LocalConfiguration.current
    val resources = LocalResources.current
    return remember(id, configuration, resources) { resources.getText(id).withBold() }
}

/** [this] as an [AnnotatedString], with its bold style spans kept and every other span dropped. */
internal fun CharSequence.withBold(): AnnotatedString {
    val source = this
    return buildAnnotatedString {
        append(source.toString())
        if (source is Spanned) for (span in source.getSpans(0, source.length, StyleSpan::class.java)) {
            if (span.style == Typeface.BOLD) addStyle(SpanStyle(fontWeight = FontWeight.Bold), source.getSpanStart(span), source.getSpanEnd(span))
        }
    }
}
