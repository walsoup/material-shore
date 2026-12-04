package com.walsoup.linen.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.walsoup.linen.Hairline
import com.walsoup.linen.Linen
import com.walsoup.linen.LinenTheme
import com.walsoup.linen.ScreenMargin
import com.walsoup.linen.examples.DialectSampleStack

/**
 * The same stack four times. This is the picture of familial DNA:
 * structure stays, skin changes, and none of the four is a host app.
 */
@Composable
fun DialectComparisonScreen() {
    val dark = isSystemInDarkTheme()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ShowcaseDialects.forEach { (name, dialect) ->
            LinenTheme(dialect = dialect, darkTheme = dark) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Linen.colors.ground),
                ) {
                    Text(
                        text = name.uppercase(),
                        style = Linen.type.overline,
                        color = Linen.colors.inkSubtle,
                        modifier = Modifier.padding(start = ScreenMargin, top = ScreenMargin),
                    )
                    DialectSampleStack()
                    Hairline()
                }
            }
        }
    }
}
