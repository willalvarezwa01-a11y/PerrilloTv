package com.perrillostv.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perrillostv.app.R
import com.perrillostv.app.domain.model.HeroUi
import com.perrillostv.app.domain.model.MediaKind
import com.perrillostv.app.ui.theme.Amber
import com.perrillostv.app.ui.theme.Coral
import com.perrillostv.app.ui.theme.Midnight

@Composable
fun HeroBanner(
    hero: HeroUi,
    onPlay: () -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(390.dp)
    ) {
        RemoteImage(
            url = hero.backdrop ?: hero.image,
            fallbackText = hero.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Midnight.copy(alpha = 0.97f),
                            Midnight.copy(alpha = 0.7f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Midnight.copy(alpha = 0.92f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.68f)
                .padding(start = 40.dp, end = 24.dp, bottom = 34.dp)
        ) {
            Surface(color = Coral, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = stringResource(R.string.home_featured),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = hero.title,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hero.rating != null) {
                    Surface(color = Amber, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = "★ ${hero.rating}",
                            color = Midnight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (hero.year != null) {
                    Text(hero.year, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    text = stringResource(
                        if (hero.kind == MediaKind.MOVIE) R.string.movies_title else R.string.series_title
                    ),
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (!hero.plot.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = hero.plot,
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BrandButton(
                    text = stringResource(R.string.action_play),
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlay
                )
                BrandButton(
                    text = stringResource(R.string.action_info),
                    primary = false,
                    onClick = onInfo
                )
            }
        }
    }
}

@Composable
fun DetailHero(
    title: String,
    backdrop: String?,
    poster: String?,
    rating: String?,
    year: String?,
    duration: String?,
    extraInfo: String?,
    plot: String?,
    playLabel: String,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(430.dp)
    ) {
        RemoteImage(backdrop ?: poster, title, Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Midnight.copy(alpha = 0.96f), Midnight.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Midnight.copy(alpha = 0.95f)))
                )
        )

        CircleIconButton(
            icon = Icons.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(20.dp)
        )

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.72f)
                .padding(start = 40.dp, end = 24.dp, bottom = 30.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (rating != null) {
                    Surface(color = Amber, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = "★ $rating",
                            color = Midnight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                listOfNotNull(year, duration, extraInfo).forEach { value ->
                    Text(
                        text = value,
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            if (!plot.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = plot,
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BrandButton(
                    text = playLabel,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlay
                )
                BrandButton(
                    text = stringResource(
                        if (isFavorite) R.string.detail_fav_remove else R.string.detail_fav_add
                    ),
                    icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    primary = false,
                    onClick = onToggleFavorite
                )
            }
        }
    }
}
