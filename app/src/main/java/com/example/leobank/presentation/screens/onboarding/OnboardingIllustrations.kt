package com.example.leobank.presentation.screens.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.*

@Composable
fun CardIllustration() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.50f)
                .aspectRatio(0.46f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.leobank_app_preview),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(32.dp))
            )
            Image(
                painter = painterResource(id = R.drawable.ic_fire),
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (0).dp)
            )
        }
    }
}

data class CashbackCategoryModel(
    val name: String,
    val percent: String,
    val color: Color,
    val iconResId: Int? = null,
    val vectorIcon: ImageVector? = null
)

@Composable
fun CashbackIllustration() {
    val categories = listOf(
        CashbackCategoryModel(
            name = stringResource(R.string.home_category_grocery),
            percent = "2%",
            color = CategoryOrange,
            vectorIcon = Icons.Default.ShoppingCart
        ),
        CashbackCategoryModel(
            name = stringResource(R.string.onboarding_category_cafe),
            percent = "2%",
            color = CategoryPurple,
            vectorIcon = Icons.Default.Restaurant
        ),
        CashbackCategoryModel(
            name = stringResource(R.string.onboarding_category_beauty),
            percent = "7%",
            color = CategoryPink,
            vectorIcon = Icons.Default.Favorite
        ),
        CashbackCategoryModel(
            name = stringResource(R.string.onboarding_category_sport),
            percent = "5%",
            color = CategoryTeal,
            vectorIcon = Icons.Default.ShoppingBag
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            categories.forEachIndexed { index, item ->
                val rotation = when (index) {
                    0 -> -7f
                    1 -> 6f
                    2 -> -5f
                    else -> 4f
                }
                val translationX = when (index) {
                    0 -> (-18).dp
                    1 -> 18.dp
                    2 -> (-10).dp
                    else -> 10.dp
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .graphicsLayer {
                            rotationZ = rotation
                        }
                        .offset(x = translationX)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(item.color),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.vectorIcon != null) {
                            Icon(
                                imageVector = item.vectorIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (item.iconResId != null) {
                            Icon(
                                painter = painterResource(id = item.iconResId),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Text(
                        text = "${item.percent} ${item.name}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = 25.dp)
                .size(92.dp)
                .graphicsLayer {
                    rotationZ = 12f
                }
                .clip(CircleShape)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Maks.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
                Text(
                    text = "10%",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
@Composable
fun SupportIllustration() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.size(320.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_whatsapp),
                contentDescription = null,
                modifier = Modifier
                    .size(62.dp)
                    .align(Alignment.Center)
                    .offset(x = (-80).dp, y = (-75).dp)
            )

            Image(
                painter = painterResource(id = R.drawable.ic_messenger),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.Center)
                    .offset(x = 100.dp, y = (-115).dp)
            )

            Image(
                painter = painterResource(id = R.drawable.ic_instagram),
                contentDescription = null,
                modifier = Modifier
                    .size(62.dp)
                    .align(Alignment.Center)
                    .offset(x = (-120).dp, y = 90.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.ic_telegram),
                contentDescription = null,
                modifier = Modifier
                    .size(66.dp)
                    .align(Alignment.Center)
                    .offset(x = 85.dp, y = 150.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.ic_lion),
                contentDescription = null,
                modifier = Modifier
                    .size(76.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
fun AnalyticsIllustration() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(320.dp)
                .padding(vertical = 16.dp)
        ) {
            Column(
                // Şəkildəki kimi bloklar arası təbii məsafə
                verticalArrangement = Arrangement.spacedBy(44.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnalyticsCategoryCard(
                    modifier = Modifier
                        .fillMaxWidth(0.92f) // Enini böyüdürük (əvvəlki kimi)
                        .graphicsLayer { rotationZ = -6f }
                )

                AnalyticsGraphCard(
                    modifier = Modifier
                        .fillMaxWidth(0.92f) // Aşağıdakı kartı da eyni enə gətiririk
                        .graphicsLayer { rotationZ = 6f }
                )
            }
            
            // Nerd Face emoji - şəkildəki mövqeyinə tam uyğun olaraq
            Image(
                painter = painterResource(id = R.drawable.ic_nerd_face),
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.CenterEnd)
                    .offset(x = 15.dp, y = (-5).dp)
            )
        }
    }
}

@Composable
private fun AnalyticsCategoryCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF0F0F0F))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(id=R.string.onboarding_nav_category),
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnalyticsRingItem("40%", CategoryOrange, Icons.Default.ShoppingCart, 0.75f)
            AnalyticsRingItem("32%", CategoryPurple, Icons.Default.Restaurant, 0.60f)
            AnalyticsRingItem("17%", CategoryPink, Icons.Default.FavoriteBorder, 0.40f)
            AnalyticsRingItem("5%", CategoryTeal, Icons.Default.ShoppingBag, 0.25f)
        }
    }
}

@Composable
private fun AnalyticsRingItem(
    percent: String,
    color: Color,
    icon: ImageVector,
    sweepProgress: Float
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = color.copy(alpha = 0.2f),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * sweepProgress,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = percent,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AnalyticsGraphCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(CardBackground)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CategoryPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column {
                Text(
                    text = "Coffee2Go",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "may - iyl 2023",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 1.dp.toPx()
                    val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    val y1 = size.height * 0.15f
                    val y2 = size.height * 0.5f
                    val y3 = size.height * 0.85f

                    drawLine(
                        color = Color.White.copy(alpha = 0.1f),
                        start = androidx.compose.ui.geometry.Offset(0f, y1),
                        end = androidx.compose.ui.geometry.Offset(size.width, y1),
                        pathEffect = dashPathEffect,
                        strokeWidth = strokeWidth
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.1f),
                        start = androidx.compose.ui.geometry.Offset(0f, y2),
                        end = androidx.compose.ui.geometry.Offset(size.width, y2),
                        pathEffect = dashPathEffect,
                        strokeWidth = strokeWidth
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.1f),
                        start = androidx.compose.ui.geometry.Offset(0f, y3),
                        end = androidx.compose.ui.geometry.Offset(size.width, y3),
                        pathEffect = dashPathEffect,
                        strokeWidth = strokeWidth
                    )

                    val path = Path().apply {
                        moveTo(0f, size.height * 0.75f)
                        cubicTo(
                            size.width * 0.25f, size.height * 0.85f,
                            size.width * 0.35f, size.height * 0.05f,
                            size.width * 0.50f, size.height * 0.70f
                        )
                        cubicTo(
                            size.width * 0.65f, size.height * 0.80f,
                            size.width * 0.80f, size.height * 0.40f,
                            size.width, size.height * 0.50f
                        )
                    }

                    drawPath(
                        path = path,
                        color = Color(0xFFA200FF),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text("may", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
                    Text("iyn", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
                    Text("iyl", color = Color.White.copy(alpha = 0.4f), fontSize = 9.sp)
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.height(90.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("1000 ₼", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
                Text("500 ₼", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
                Text("0 ₼", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp)
            }
        }
    }
}

@Composable
fun ShakeToPayIllustration() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_maracas),
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = 20.dp)
            )

            Image(
                painter = painterResource(id = R.drawable.shaketopay),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(340.dp)
            )
        }
    }
}
