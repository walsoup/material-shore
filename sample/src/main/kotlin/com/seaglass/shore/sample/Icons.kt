package com.seaglass.shore.sample

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private fun line(name: String, path: String) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
    PathParser().parsePathString(path).toNodes(),
    stroke = SolidColor(Color.Black), strokeLineWidth = 2.4f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
).build()

object Icons {
    val Wave = line("wave", "M2 9c2.5 0 2.5-2.500 5-2.500s2.500 2.500 5 2.500 2.500-2.500 5-2.500 2.500 2.500 5 2.500M2 16.500c2.500 0 2.500-2.500 5-2.500s2.500 2.500 5 2.500 2.500-2.500 5-2.500 2.500 2.500 5 2.500")
    val Pin = line("pin", "M12 21.500c4.500-4.700 7-8.200 7-11.500a7 7 0 0 0-14 0c0 3.300 2.500 6.800 7 11.500zM12 12.300a2.300 2.300 0 1 0 0-4.600 2.300 2.300 0 0 0 0 4.600z")
    val Bell = line("bell", "M6 10a6 6 0 0 1 12 0c0 5 2 6.500 2 6.500H4S6 15 6 10zM10 20.500h4")
    val Plus = line("plus", "M12 5v14M5 12h14")
    val Heart = line("heart", "M12 20s-7.500-4.600-7.500-10.200A4.300 4.300 0 0 1 12 7.200a4.300 4.300 0 0 1 7.500 2.600C19.500 15.400 12 20 12 20z")
    val Sun = line("sun", "M12 16.500a4.500 4.500 0 1 0 0-9 4.500 4.500 0 0 0 0 9zM12 2.500v1.500M12 20v1.500M2.500 12H4M20 12h1.500M5.300 5.300l1 1M17.700 17.700l1 1M5.300 18.700l1-1M17.700 6.300l1-1")
    val Wind = line("wind", "M3 9h10.500a2.750 2.750 0 1 0-2.700-3.300M3 13h15a3 3 0 1 1-2.900 3.700M3 17h7")
    val Drop = line("drop", "M12 3s6.500 6.500 6.500 11.200a6.500 6.500 0 0 1-13 0C5.500 9.500 12 3 12 3z")
    val Down = line("down", "M6 9.500l6 6 6-6")
    val Camera = line("camera", "M4 8h3.500L9 5.500h6L16.500 8H20v11H4zM12 16.500a3.250 3.250 0 1 0 0-6.500 3.250 3.250 0 0 0 0 6.500z")
    val Share = line("share", "M12 15V4M8 7.500L12 3.500l4 4M5 13v6.500h14V13")
}
