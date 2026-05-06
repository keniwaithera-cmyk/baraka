package com.barakaplaza.rentmanager.ui.theme.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.barakaplaza.rentmanager.navigation.ROUTE_LOGIN
import com.barakaplaza.rentmanager.navigation.ROUTE_SPLASH
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {

    // ── Animations ──────────────────────────────────────────────────────────
    val logoScale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val welcomeAlpha = remember { Animatable(0f) }
    val welcomeOffset = remember { Animatable(60f) }

    LaunchedEffect(Unit) {
        // Logo bounces in
        logoScale.animateTo(1f, animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ))
        logoAlpha.animateTo(1f, animationSpec = tween(400))

        // "WELCOME TO" slides up
        welcomeAlpha.animateTo(1f, animationSpec = tween(500))
        welcomeOffset.animateTo(0f, animationSpec = tween(500, easing = FastOutSlowInEasing))

        delay(200)

        // Title fades in
        titleAlpha.animateTo(1f, animationSpec = tween(600))
        delay(200)

        // Subtitle fades in
        subtitleAlpha.animateTo(1f, animationSpec = tween(500))

        // Hold 1.5 s then navigate
        delay(1500)
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(ROUTE_SPLASH) { inclusive = true }
        }
    }

    // ── UI ──────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF43A047))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp)
        ) {

            // Animated logo circle
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Baraka Plaza",
                    tint = Color.White,
                    modifier = Modifier.size(80.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // "WELCOME TO" sliding up
            Text(
                text = "WELCOME TO",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 4.sp,
                modifier = Modifier
                    .alpha(welcomeAlpha.value)
                    .offset(y = welcomeOffset.value.dp)
            )

            // "BARAKA PLAZA" big title
            Text(
                text = "BARAKA PLAZA",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(titleAlpha.value)
            )

            // Decorative divider
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(3.dp)
                    .alpha(subtitleAlpha.value)
                    .background(Color(0xFFFFC107), shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
            )

            // Subtitle
            Text(
                text = "Smart Rent Management System",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Loading dots
            LoadingDots(modifier = Modifier.alpha(subtitleAlpha.value))
        }
    }
}

@Composable
private fun LoadingDots(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dot1 = infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f, label = "d1",
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse)
    )
    val dot2 = infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f, label = "d2",
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 150), RepeatMode.Reverse)
    )
    val dot3 = infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f, label = "d3",
        animationSpec = infiniteRepeatable(tween(500, delayMillis = 300), RepeatMode.Reverse)
    )

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(dot1.value, dot2.value, dot3.value).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}
