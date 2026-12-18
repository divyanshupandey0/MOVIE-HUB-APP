package com.moviehub.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.moviehub.R

private val GrayscaleFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

@Composable
fun FilmStripBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeColor = Color.White.copy(alpha = 0.08f)
        drawArc(
            color = strokeColor,
            startAngle = -35f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(-size.width * 0.35f, size.height * 0.04f),
            size = Size(size.width * 1.35f, size.height * 0.55f),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawArc(
            color = Color.White.copy(alpha = 0.05f),
            startAngle = -20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(-size.width * 0.25f, size.height * 0.08f),
            size = Size(size.width * 1.25f, size.height * 0.48f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
fun PosterCard(
    posterUrl: String?,
    isLoading: Boolean,
    width: Dp,
    height: Dp,
    rotationDeg: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotationDeg }
            .size(width = width, height = height)
            .shadow(elevation = 16.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1F1F24), Color(0xFF0E0E12))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.20f), shape)
    ) {
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(posterUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = GrayscaleFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.05f))
            )
        }
    }
}

@Composable
fun CinematicPosterCollage(
    posters: List<ShowcasePosterItem>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val urls = posters.map { it.posterUrl }.distinct()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(270.dp),
        contentAlignment = Alignment.Center
    ) {
        FilmStripBackground()

        PosterCard(
            posterUrl = urls.getOrNull(0),
            isLoading = isLoading,
            width = 104.dp,
            height = 154.dp,
            rotationDeg = -14f,
            modifier = Modifier.offset(x = (-108).dp, y = 20.dp)
        )
        PosterCard(
            posterUrl = urls.getOrNull(1),
            isLoading = isLoading,
            width = 112.dp,
            height = 166.dp,
            rotationDeg = -6f,
            modifier = Modifier.offset(x = (-42).dp, y = (-8).dp)
        )
        PosterCard(
            posterUrl = urls.getOrNull(2),
            isLoading = isLoading,
            width = 116.dp,
            height = 172.dp,
            rotationDeg = 4f,
            modifier = Modifier.offset(x = 34.dp, y = 8.dp)
        )
        PosterCard(
            posterUrl = urls.getOrNull(3),
            isLoading = isLoading,
            width = 108.dp,
            height = 160.dp,
            rotationDeg = 13f,
            modifier = Modifier.offset(x = 102.dp, y = (-12).dp)
        )
    }
}

@Composable
fun OnboardingHeading(
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Welcome to",
            color = Color(0xFFA0A0A8),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Movie Hub",
            color = Color.White,
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Your ultimate destination\nfor movies, series and more.",
            color = Color(0xFF9A9AA2),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun PaginationDots(
    totalCount: Int = 3,
    activeIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalCount) { index ->
            val dotColor by animateColorAsState(
                targetValue = if (index == activeIndex) Color.White else Color(0xFF3A3A40),
                animationSpec = tween(220),
                label = "onboardingDot_$index"
            )
            Box(
                modifier = Modifier
                    .size(if (index == activeIndex) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
fun GoogleSignInButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(Color.White)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_google_logo),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continue with Google",
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = Color.Black,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun GuestContinueButton(
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.dp, Color(0xFF45454D), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Continue as Guest",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun CircularNextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color(0xFF4A4A52), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "Next",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}
