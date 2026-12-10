package uk.ac.tees.mad.votecampus.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.data.model.VoteCount
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.InkBorder
import uk.ac.tees.mad.votecampus.ui.theme.InkCard
import uk.ac.tees.mad.votecampus.ui.theme.InkLight
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText
import uk.ac.tees.mad.votecampus.viewmodel.ResultsState
import uk.ac.tees.mad.votecampus.viewmodel.ResultsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    navController: NavController,
    pollId: String,
    vm: ResultsViewModel = viewModel()
) {
    LaunchedEffect(pollId) { vm.load(pollId) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Live Results", color = WhiteText, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("Poll #$pollId", color = SlateText, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = WhiteText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
            )
        },
        containerColor = Ink
    ) { pad ->
        ResultsContent(
            modifier = Modifier.padding(pad),
            state = state,
            pollId = pollId
        )
    }
}

@Composable
fun ResultsContent(
    modifier: Modifier = Modifier,
    state: ResultsState = ResultsState.Ready(
        poll = Poll("1", "Student Council President 2024", "", listOf("Alex Turner", "Jordan Smith", "Casey Blake")),
        counts = listOf(VoteCount("Alex Turner", 55, 55f), VoteCount("Jordan Smith", 30, 30f), VoteCount("Casey Blake", 15, 15f)),
        total = 100
    ),
    pollId: String = "1"
) {
    when (state) {
        is ResultsState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Violet, strokeWidth = 3.dp)
                Spacer(Modifier.height(12.dp))
                Text("Fetching live results…", color = SlateText, fontSize = 13.sp)
            }
        }
        is ResultsState.Error -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("◎", color = SlateText, fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text(state.message, color = SlateText)
            }
        }
        is ResultsState.Ready -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(listOf(Violet.copy(alpha = 0.3f), Ink))
                            )
                            .border(1.dp, Violet.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Mint.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape)
                                                .background(Mint)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text("LIVE", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${state.total} vote${if (state.total != 1) "s" else ""} cast",
                                    color = SlateText,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = state.poll.title,
                                color = WhiteText,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                lineHeight = 25.sp
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "STANDINGS",
                        color = SlateText,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (state.counts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("◎", color = SlateText, fontSize = 48.sp)
                                Spacer(Modifier.height(10.dp))
                                Text("No votes yet", color = SlateText, fontSize = 15.sp)
                            }
                        }
                    }
                } else {
                    itemsIndexed(state.counts) { index, count ->
                        ResultRow(index = index, count = count, isWinner = index == 0 && state.counts.size > 1)
                    }
                }

                if (state.counts.size > 1) {
                    item { SegmentedBar(counts = state.counts) }
                }
            }
        }
    }
}

@Composable
fun ResultRow(index: Int, count: VoteCount, isWinner: Boolean) {
    val animWidth by animateFloatAsState(
        targetValue = (count.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "bar_$index"
    )

    val rankColors = listOf(Mint, Violet, SlateText)
    val rankLabel = listOf("1ST", "2ND", "3RD")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(InkCard)
            .border(
                1.dp,
                if (isWinner) Mint.copy(alpha = 0.4f) else InkBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(rankColors.getOrElse(index) { SlateText }.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rankLabel.getOrElse(index) { "#${index + 1}" },
                            color = rankColors.getOrElse(index) { SlateText },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = count.option,
                        color = WhiteText,
                        fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${"%.1f".format(count.percentage)}%",
                        color = if (isWinner) Mint else Violet,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "${count.count} vote${if (count.count != 1) "s" else ""}",
                        color = SlateText,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(InkLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isWinner)
                                Brush.horizontalGradient(listOf(Mint, Violet))
                            else
                                Brush.horizontalGradient(listOf(Violet, Violet.copy(alpha = 0.5f)))
                        )
                )
            }
        }
    }
}

@Composable
fun SegmentedBar(counts: List<VoteCount>) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(
            text = "VOTE SHARE",
            color = SlateText,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(InkLight)
        ) {
            val segColors = listOf(Mint, Violet, Violet.copy(alpha = 0.5f), SlateText)
            counts.forEachIndexed { i, count ->
                val w by animateFloatAsState(
                    targetValue = (count.percentage / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(1000),
                    label = "seg_$i"
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(w)
                        .background(segColors.getOrElse(i) { SlateText })
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            val segColors = listOf(Mint, Violet, Violet.copy(alpha = 0.5f), SlateText)
            counts.take(4).forEachIndexed { i, count ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(segColors.getOrElse(i) { SlateText })
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(count.option.split(" ").first(), color = SlateText, fontSize = 11.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ResultsScreenPreview() {
    VoteCampusTheme { ResultsContent() }
}
