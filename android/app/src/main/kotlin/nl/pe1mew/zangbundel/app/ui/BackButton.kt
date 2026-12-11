// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import nl.pe1mew.zangbundel.app.R

/**
 * What the ‹ back button of a screen does (guiDesign D-98, issue 18), or null on a screen without one: the home
 * screen, the first-use screens, the campfire and its summary. The app provides it per route; it goes through
 * the same path as the system back, so a screen that catches the back (an open panel, a question) catches this too.
 */
val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/** D-98: the ‹ at the top left, 48 dp, when the screen has a way back; nothing otherwise. */
@Composable
fun BackButton(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val back = LocalBack.current ?: return
    IconButton(onClick = back, modifier = modifier) {
        Icon(painterResource(R.drawable.ic_chevron_left), contentDescription = stringResource(R.string.back), tint = tint)
    }
}
