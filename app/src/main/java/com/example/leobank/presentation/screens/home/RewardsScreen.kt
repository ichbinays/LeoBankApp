package com.example.leobank.presentation.screens.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkTextSecondary

data class RewardBadgeItem(
    @StringRes val titleResId: Int,
    val progressText: String? = null
)

data class RewardSection(
    @StringRes val titleResId: Int,
    val items: List<RewardBadgeItem>
)

@Composable
fun LockedRewardBadge(
    title: String,
    progressText: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.width(82.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .border(1.dp, Color(0x33FFFFFF), CircleShape)
                .padding(3.dp)
                .border(2.dp, Color(0x1A000000), CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3E3E42),
                            Color(0xFF2B2B2E)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color(0x66FFFFFF),
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = Color(0xCCFFFFFF),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!progressText.isNullOrEmpty()) {
                Text(
                    text = progressText,
                    color = Color(0x80FFFFFF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RewardsScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        com.example.leobank.ui.theme.RewardsGradientTop,
                        com.example.leobank.ui.theme.RewardsGradientBottom
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 70.dp, bottom = 120.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.rewards_title),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.rewards_count, 0, 76),
                    color = DarkTextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        items(rewardSections) { section ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(section.titleResId),
                    color = Color(0x80FFFFFF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )

                val rows = section.items.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowItems.forEach { item ->
                                LockedRewardBadge(
                                    title = stringResource(item.titleResId),
                                    progressText = item.progressText
                                )
                            }
                            if (rowItems.size < 4) {
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.width(82.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

private val rewardSections = listOf(
    RewardSection(
        titleResId = R.string.reward_sec_beginner,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_hello),
            RewardBadgeItem(R.string.reward_item_first_love),
            RewardBadgeItem(R.string.reward_item_in_touch),
            RewardBadgeItem(R.string.reward_item_counter),
            RewardBadgeItem(R.string.reward_item_car_arrived),
            RewardBadgeItem(R.string.reward_item_shaker),
            RewardBadgeItem(R.string.reward_item_tag),
            RewardBadgeItem(R.string.reward_item_income_source)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_experienced,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_commander),
            RewardBadgeItem(R.string.reward_item_our_club),
            RewardBadgeItem(R.string.reward_item_boss),
            RewardBadgeItem(R.string.reward_item_emperor),
            RewardBadgeItem(R.string.reward_item_online, "0/5"),
            RewardBadgeItem(R.string.reward_item_contactless_link, "0/5"),
            RewardBadgeItem(R.string.reward_item_contactless, "0/50"),
            RewardBadgeItem(R.string.reward_item_subscription),
            RewardBadgeItem(R.string.reward_item_vacation),
            RewardBadgeItem(R.string.reward_item_travel_world)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_fun_challenge,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_my_treat),
            RewardBadgeItem(R.string.reward_item_bonvivant),
            RewardBadgeItem(R.string.reward_item_gastronaut),
            RewardBadgeItem(R.string.reward_item_black_knight),
            RewardBadgeItem(R.string.reward_item_feaster),
            RewardBadgeItem(R.string.reward_item_hippocrates),
            RewardBadgeItem(R.string.reward_item_pi),
            RewardBadgeItem(R.string.reward_item_hustle, "0/5")
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_cashless_guru,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_leoman, "0/10"),
            RewardBadgeItem(R.string.reward_item_leocracy, "0/100"),
            RewardBadgeItem(R.string.reward_item_simply_best, "0/500"),
            RewardBadgeItem(R.string.reward_item_creme_de_creme, "0/1 000"),
            RewardBadgeItem(R.string.reward_item_regularity, "0/30"),
            RewardBadgeItem(R.string.reward_item_habit, "0/2"),
            RewardBadgeItem(R.string.reward_item_addiction, "0/4"),
            RewardBadgeItem(R.string.reward_item_shopaholic, "0/100")
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_app_master,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_small_nice),
            RewardBadgeItem(R.string.reward_item_picasso),
            RewardBadgeItem(R.string.reward_item_like),
            RewardBadgeItem(R.string.reward_item_postman),
            RewardBadgeItem(R.string.reward_item_go_dutch),
            RewardBadgeItem(R.string.reward_item_send_it, "0/5"),
            RewardBadgeItem(R.string.reward_item_boundless),
            RewardBadgeItem(R.string.reward_item_growth, "0/1 000")
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_savings,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_wealthy),
            RewardBadgeItem(R.string.reward_item_capitalist),
            RewardBadgeItem(R.string.reward_item_vault),
            RewardBadgeItem(R.string.reward_item_squirrel, "0/100")
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_credit_expert,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_atm),
            RewardBadgeItem(R.string.reward_item_for_later),
            RewardBadgeItem(R.string.reward_item_lannister),
            RewardBadgeItem(R.string.reward_item_grace_period)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_investor,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_money3),
            RewardBadgeItem(R.string.reward_item_buffet),
            RewardBadgeItem(R.string.reward_item_blackrock),
            RewardBadgeItem(R.string.reward_item_wallstreet_wolf)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_payment_expert,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_rendezvous),
            RewardBadgeItem(R.string.reward_item_bread_reminder, "0/20"),
            RewardBadgeItem(R.string.reward_item_chef_compliment, "0/10"),
            RewardBadgeItem(R.string.reward_item_banquet, "0/20"),
            RewardBadgeItem(R.string.reward_item_michelin_star, "0/50"),
            RewardBadgeItem(R.string.reward_item_not_tesla),
            RewardBadgeItem(R.string.reward_item_speed_racer),
            RewardBadgeItem(R.string.reward_item_fashion_week, "0/5"),
            RewardBadgeItem(R.string.reward_item_technician),
            RewardBadgeItem(R.string.reward_item_interstellar),
            RewardBadgeItem(R.string.reward_item_ocean_mind),
            RewardBadgeItem(R.string.reward_item_starting_tomorrow)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_traveler,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_columbus),
            RewardBadgeItem(R.string.reward_item_james_cook),
            RewardBadgeItem(R.string.reward_item_vasco_da_gama),
            RewardBadgeItem(R.string.reward_item_amerigo_vespucci),
            RewardBadgeItem(R.string.reward_item_willem_barentsz),
            RewardBadgeItem(R.string.reward_item_ferdinand_magellan)
        )
    ),
    RewardSection(
        titleResId = R.string.reward_sec_business,
        items = listOf(
            RewardBadgeItem(R.string.reward_item_good_start),
            RewardBadgeItem(R.string.reward_item_support),
            RewardBadgeItem(R.string.reward_item_law_abiding),
            RewardBadgeItem(R.string.reward_item_edison)
        )
    )
)
