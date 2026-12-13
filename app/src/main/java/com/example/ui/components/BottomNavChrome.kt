package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainTab
import com.example.ui.theme.AmberPrimary
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextSecondary

data class NavTabSpec(
    val tab: MainTab,
    val labelRes: Int,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val testTag: String
)

val mainNavTabs = listOf(
    NavTabSpec(MainTab.MAP, R.string.nav_map, Icons.Filled.Map, Icons.Outlined.Map, "nav_tab_map"),
    NavTabSpec(MainTab.ORDERS, R.string.nav_market, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_tab_orders"),
    NavTabSpec(MainTab.FLEET, R.string.nav_fleet, Icons.Filled.LocalTaxi, Icons.Outlined.LocalTaxi, "nav_tab_fleet"),
    NavTabSpec(MainTab.OFFICES, R.string.nav_hubs, Icons.Filled.Apartment, Icons.Outlined.Apartment, "nav_tab_offices"),
    NavTabSpec(MainTab.FINANCE, R.string.nav_finance, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance, "nav_tab_finance")
)

@Composable
fun TycoonBottomBar(
    currentTab: MainTab,
    liveOrdersCount: Int = 0,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            mainNavTabs.forEach { item ->
                val selected = currentTab == item.tab
                val label = stringResource(item.labelRes)
                val showBadge = item.tab == MainTab.ORDERS && liveOrdersCount > 0
                Surface(
                    onClick = { onSelectTab(item.tab) },
                    color = if (selected) AmberPrimary else Color.Transparent,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag(item.testTag)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                                contentDescription = label,
                                modifier = Modifier.size(21.dp)
                            )
                            if (showBadge) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(CrimsonAlert, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = liveOrdersCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TycoonNavigationRail(
    currentTab: MainTab,
    liveOrdersCount: Int = 0,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurface,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = modifier
            .fillMaxHeight()
            .width(92.dp)
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            mainNavTabs.forEach { item ->
                val selected = currentTab == item.tab
                val label = stringResource(item.labelRes)
                val showBadge = item.tab == MainTab.ORDERS && liveOrdersCount > 0
                Surface(
                    onClick = { onSelectTab(item.tab) },
                    color = if (selected) AmberPrimary else Color.Transparent,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(item.testTag)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (selected) item.filledIcon else item.outlinedIcon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                            if (showBadge) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(CrimsonAlert, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = liveOrdersCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
