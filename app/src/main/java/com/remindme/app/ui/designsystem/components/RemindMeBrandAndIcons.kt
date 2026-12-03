package com.remindme.app.ui.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens

@Composable
fun RemindMeIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = SizeTokens.iconLg,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint
    )
}

@Composable
fun PersonAvatar(
    name: String,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = SizeTokens.avatarSm
) {
    var failed by remember(avatarUrl) { mutableStateOf(false) }
    val fallbackInitial = stringResource(R.string.avatar_fallback_initial)
    val initials = remember(name, fallbackInitial) {
        name.trim()
            .split(Regex("\\s+"))
            .take(2)
            .mapNotNull { it.firstOrNull() }
            .joinToString("")
            .uppercase()
            .ifBlank { fallbackInitial }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank() && !failed) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { failed = true }
            )
        } else {
            Text(
                text = initials,
                style = if (size >= SizeTokens.avatarLg) MaterialTheme.typography.headlineSmall
                else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun BrandLogoImage(
    name: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = SizeTokens.brandImageSize,
    shape: Shape = ShapeTokens.small
) {
    var failed by remember(imageUrl) { mutableStateOf(false) }
    val brandInitial = stringResource(R.string.brand_initial)
    val initials = remember(name, brandInitial) {
        name.trim()
            .split(Regex("\\s+"))
            .take(2)
            .mapNotNull { it.firstOrNull() }
            .joinToString("")
            .uppercase()
            .ifBlank { brandInitial }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank() && !failed) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onError = { failed = true }
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@DrawableRes
fun categoryIconRes(category: CategoryType, iconKey: String? = null): Int = when (category) {
    CategoryType.PERSON -> AppIcons.Person
    CategoryType.SUBSCRIPTION -> AppIcons.CreditCard
    CategoryType.CUSTOM_HOLIDAY -> AppIcons.CardGiftcard
    CategoryType.TASK -> taskIconRes(iconKey)
}

@DrawableRes
fun taskIconRes(key: String?): Int = when (key) {
    "water", "drop" -> AppIcons.WaterDrop
    "trash" -> AppIcons.Delete
    "fitness", "barbell" -> AppIcons.FitnessCenter
    "study", "book" -> AppIcons.MenuBook
    "rent", "money" -> AppIcons.Home
    "medication", "pill" -> AppIcons.Medication
    else -> AppIcons.Checklist
}

@Composable
fun CategoryIconBadge(
    category: CategoryType,
    modifier: Modifier = Modifier,
    iconKey: String? = null,
    size: Dp = SizeTokens.avatarSm,
    shape: Shape = ShapeTokens.small
) {
    val (container, content) = when (category) {
        CategoryType.PERSON ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CategoryType.SUBSCRIPTION ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CategoryType.TASK ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CategoryType.CUSTOM_HOLIDAY ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        RemindMeIcon(
            iconRes = categoryIconRes(category, iconKey),
            contentDescription = null,
            tint = content,
            size = SizeTokens.iconSm
        )
    }
}
