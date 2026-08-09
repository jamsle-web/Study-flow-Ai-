package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Animated Shimmer Brush for high-contrast 'Sophisticated Dark' theme.
 */
@Composable
fun shimmerBrush(
    targetValue: Float = 1000f,
    showShimmer: Boolean = true
): Brush {
    if (!showShimmer) {
        return Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }

    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    )

    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val translateAnimation = transition.animateFloat(
        initialValue = 0f,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnimation.value, y = translateAnimation.value)
    )
}

/**
 * Modifier extension to apply shimmer effect to any component.
 */
@Composable
fun Modifier.shimmerEffect(
    shape: Shape = RoundedCornerShape(8.dp)
): Modifier {
    val brush = shimmerBrush()
    return this
        .clip(shape)
        .background(brush)
}

/**
 * Skeleton Loader Box
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier.shimmerEffect(shape = shape)
    )
}

/**
 * Skeleton Loader for Dashboard Progress Section
 */
@Composable
fun DashboardProgressSkeletonCard(
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    // Progress Title Skeleton
                    ShimmerBox(
                        modifier = Modifier
                            .width(140.dp)
                            .height(20.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Progress Subtitle Skeleton
                    ShimmerBox(
                        modifier = Modifier
                            .width(100.dp)
                            .height(14.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }

                // Progress Ring Circle Skeleton
                ShimmerBox(
                    modifier = Modifier.size(68.dp),
                    shape = CircleShape
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stat Pills Skeleton Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(3) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShimmerBox(
                                modifier = Modifier.size(20.dp),
                                shape = CircleShape
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                ShimmerBox(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(12.dp),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                ShimmerBox(
                                    modifier = Modifier
                                        .width(55.dp)
                                        .height(10.dp),
                                    shape = RoundedCornerShape(3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Skeleton Loader for a single Subject Item Card
 */
@Composable
fun SubjectCardSkeleton(
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Subject Icon Box Skeleton
            ShimmerBox(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                // Subject Name
                ShimmerBox(
                    modifier = Modifier
                        .width(130.dp)
                        .height(18.dp),
                    shape = RoundedCornerShape(6.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Topics count
                ShimmerBox(
                    modifier = Modifier
                        .width(90.dp)
                        .height(12.dp),
                    shape = RoundedCornerShape(4.dp)
                )
            }
            // Chevron arrow placeholder
            ShimmerBox(
                modifier = Modifier.size(20.dp),
                shape = CircleShape
            )
        }
    }
}

/**
 * Skeleton List for Subject Cards
 */
@Composable
fun SubjectCardListSkeleton(
    count: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        repeat(count) {
            SubjectCardSkeleton()
        }
    }
}

/**
 * Skeleton Loader for Horizontal Recommendation Subject Pill Card
 */
@Composable
fun SubjectPillSkeleton(
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = modifier.width(220.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ShimmerBox(
                modifier = Modifier.size(40.dp),
                shape = CircleShape
            )
            Spacer(modifier = Modifier.height(12.dp))
            ShimmerBox(
                modifier = Modifier
                    .width(140.dp)
                    .height(16.dp),
                shape = RoundedCornerShape(6.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerBox(
                modifier = Modifier
                    .width(80.dp)
                    .height(12.dp),
                shape = RoundedCornerShape(4.dp)
            )
        }
    }
}

/**
 * Skeleton Loader for a single Note Item
 */
@Composable
fun NoteCardSkeleton(
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ShimmerBox(
                        modifier = Modifier
                            .width(160.dp)
                            .height(18.dp),
                        shape = RoundedCornerShape(6.dp)
                    )
                }
                ShimmerBox(
                    modifier = Modifier.size(20.dp),
                    shape = CircleShape
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body text shimmer lines
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                shape = RoundedCornerShape(4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(12.dp),
                shape = RoundedCornerShape(4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(12.dp),
                shape = RoundedCornerShape(4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tag chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .width(70.dp)
                        .height(24.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                ShimmerBox(
                    modifier = Modifier
                        .width(60.dp)
                        .height(24.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

/**
 * Skeleton List for Notes
 */
@Composable
fun NoteListSkeleton(
    count: Int = 3,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        repeat(count) {
            NoteCardSkeleton()
        }
    }
}
