package com.perrillostv.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perrillostv.app.R
import com.perrillostv.app.ui.theme.Coral
import com.perrillostv.app.ui.theme.Cream
import com.perrillostv.app.ui.theme.Midnight
import com.perrillostv.app.ui.theme.Muted
import com.perrillostv.app.ui.theme.Teal

@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    markSize: Dp = if (compact) 40.dp else 52.dp
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(markSize)) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = w * 0.035f

                drawLine(
                    color = Cream,
                    start = Offset(w * 0.3f, h * 0.24f),
                    end = Offset(w * 0.18f, h * 0.06f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Cream,
                    start = Offset(w * 0.7f, h * 0.24f),
                    end = Offset(w * 0.82f, h * 0.06f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawCircle(color = Coral, radius = stroke * 1.5f, center = Offset(w * 0.18f, h * 0.06f))
                drawCircle(color = Teal, radius = stroke * 1.5f, center = Offset(w * 0.82f, h * 0.06f))

                drawRoundRect(
                    color = Cream,
                    topLeft = Offset(w * 0.04f, h * 0.2f),
                    size = Size(w * 0.92f, h * 0.74f),
                    cornerRadius = CornerRadius(w * 0.2f)
                )
                drawRoundRect(
                    color = Midnight,
                    topLeft = Offset(w * 0.15f, h * 0.31f),
                    size = Size(w * 0.7f, h * 0.5f),
                    cornerRadius = CornerRadius(w * 0.12f)
                )

                val play = Path().apply {
                    moveTo(w * 0.43f, h * 0.41f)
                    lineTo(w * 0.66f, h * 0.56f)
                    lineTo(w * 0.43f, h * 0.71f)
                    close()
                }
                drawPath(play, Coral)
                drawCircle(color = Teal, radius = w * 0.035f, center = Offset(w * 0.85f, h * 0.2f))
            }
        }
        if (!compact) {
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Perrillos",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(Modifier.width(5.dp))
                    Box(
                        Modifier
                            .background(Teal, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "TV",
                            color = Midnight,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.brand_tagline),
                    color = Muted,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}
