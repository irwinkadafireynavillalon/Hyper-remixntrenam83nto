package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldGlass
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverContainerDark
import com.example.ui.theme.SilverGlass
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import com.example.ui.theme.TranslucentGold
import com.example.ui.theme.TranslucentSilver

@Composable
fun MetallicCard(
    modifier: Modifier = Modifier,
    isGold: Boolean = true,
    shapeRadius: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    val borderColor = if (isGold) GoldBorder else SilverBorder
    val bgBrush = if (isGold) {
        Brush.verticalGradient(
            colors = listOf(
                GoldBright.copy(alpha = 0.08f),
                Color(0x05FFFFFF),
                GoldDark.copy(alpha = 0.05f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                SilverBright.copy(alpha = 0.08f),
                Color(0x05FFFFFF),
                SilverBorder.copy(alpha = 0.05f)
            )
        )
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(shapeRadius))
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(shapeRadius)),
        color = ObsidianCard,
        shape = RoundedCornerShape(shapeRadius)
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .padding(12.dp)
        ) {
            content()
        }
    }
}

@Composable
fun MetallicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector? = null,
    isGold: Boolean = true,
    enabled: Boolean = true,
    testTag: String = "metallic_btn"
) {
    val brush = if (isGold) {
        Brush.horizontalGradient(listOf(GoldBright, GoldPrimary, GoldDark))
    } else {
        Brush.horizontalGradient(listOf(SilverBright, SilverPrimary, SilverBorder))
    }

    val textColor = ObsidianDark

    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.DarkGray
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .testTag(testTag)
            .background(brush, RoundedCornerShape(10.dp))
            .shadow(2.dp, RoundedCornerShape(10.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun MetallicOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector? = null,
    isGold: Boolean = false,
    testTag: String = "metallic_outlined_btn"
) {
    val strokeColor = if (isGold) GoldPrimary.copy(alpha = 0.8f) else SilverPrimary.copy(alpha = 0.8f)
    val textColor = if (isGold) GoldBright else SilverBright

    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
        border = BorderStroke(1.dp, strokeColor),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = textColor,
            containerColor = Color(0x1A141A24)
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = textColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun MetallicBadge(
    text: String,
    isGold: Boolean = true,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isGold) GoldBorder else SilverBorder
    val textColor = if (isGold) GoldBright else SilverBright
    val bgColor = if (isGold) TranslucentGold else TranslucentSilver

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
fun HyperLogoHeader(
    modifier: Modifier = Modifier,
    showSubtitle: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.hyper_ao_crest),
            contentDescription = stringResource(id = R.string.desc_logo),
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(BorderStroke(1.2.dp, GoldBright), CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = "HYPER A&Ω",
                color = GoldBright,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
            if (showSubtitle) {
                Text(
                    text = "GEMMA IA • SECURITY SUITE",
                    color = SilverPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}
