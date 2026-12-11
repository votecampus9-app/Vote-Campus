package uk.ac.tees.mad.votecampus.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.local.VoteStatusCache
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.navigation.Screen
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.InkBorder
import uk.ac.tees.mad.votecampus.ui.theme.InkCard
import uk.ac.tees.mad.votecampus.ui.theme.InkLight
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText
import uk.ac.tees.mad.votecampus.util.BiometricHelper
import uk.ac.tees.mad.votecampus.util.HapticHelper
import uk.ac.tees.mad.votecampus.viewmodel.CastState
import uk.ac.tees.mad.votecampus.viewmodel.HomeViewModel
import uk.ac.tees.mad.votecampus.viewmodel.PollsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    vm: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = context as FragmentActivity
    val pollsState by vm.polls.collectAsState()
    val castState by vm.castState.collectAsState()
    val votedIds by vm.votedIds.collectAsState()
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val biometricEnabled by remember {
        VoteStatusCache(context).biometricEnabled
    }.collectAsState(initial = true)

    LaunchedEffect(Unit) { vm.load(context) }

    LaunchedEffect(castState) {
        when (castState) {
            is CastState.Done -> {
                HapticHelper.voteSuccess(context)
                val pollId = (castState as CastState.Done).pollId
                vm.resetCast()
                navController.navigate(Screen.Results.createRoute(pollId))
            }
            is CastState.Failed -> {
                scope.launch { snack.showSnackbar((castState as CastState.Failed).message) }
                vm.resetCast()
            }
            is CastState.Duplicate -> {
                scope.launch { snack.showSnackbar("You have already voted in this poll.") }
                vm.resetCast()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "VoteCampus",
                            color = WhiteText,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Active Polls",
                            color = SlateText,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = SlateText)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = Ink
    ) { pad ->
        HomeContent(
            modifier = Modifier.padding(pad),
            pollsState = pollsState,
            votedIds = votedIds,
            isCasting = castState is CastState.Casting,
            onCastVote = { pollId, option ->
                val canUseBio = biometricEnabled && BiometricHelper.canAuthenticate(activity)
                if (canUseBio) {
                    BiometricHelper.showPrompt(
                        activity = activity,
                        onSuccess = { vm.castVote(context, pollId, option) },
                        onError = { msg -> scope.launch { snack.showSnackbar(msg) } }
                    )
                } else {
                    vm.castVote(context, pollId, option)
                }
            },
            onViewResults = { navController.navigate(Screen.Results.createRoute(it)) }
        )
    }
}

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    pollsState: PollsState = PollsState.Ready(previewPolls()),
    votedIds: Set<String> = emptySet(),
    isCasting: Boolean = false,
    onCastVote: (String, String) -> Unit = { _, _ -> },
    onViewResults: (String) -> Unit = {}
) {
    val selections = remember { mutableStateMapOf<String, String>() }
    var pendingVote by remember { mutableStateOf<Pair<String, String>?>(null) }

    pendingVote?.let { (pollId, opt) ->
        AlertDialog(
            onDismissRequest = { pendingVote = null },
            containerColor = InkCard,
            title = {
                Text("Confirm Vote", color = WhiteText, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("You are voting for:", color = SlateText, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Violet.copy(alpha = 0.15f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = opt,
                            color = Violet,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "This cannot be changed after submission.",
                        color = SlateText,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { pendingVote = null; onCastVote(pollId, opt) },
                    colors = ButtonDefaults.buttonColors(containerColor = Violet)
                ) { Text("Cast Vote", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingVote = null }) {
                    Text("Cancel", color = SlateText)
                }
            }
        )
    }

    when (pollsState) {
        is PollsState.Loading -> {
            Box(modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(color = Violet, strokeWidth = 2.dp)
            }
        }

        is PollsState.Error -> {
            Box(modifier.fillMaxSize(), Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("◎", color = SlateText, fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(pollsState.message, color = SlateText, fontSize = 14.sp)
                }
            }
        }

        is PollsState.Ready -> {
            if (pollsState.polls.isEmpty()) {
                Box(modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("◎", color = SlateText, fontSize = 56.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "No active polls",
                            color = WhiteText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Check back later", color = SlateText, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(pollsState.polls, key = { it.id }) { poll ->
                        PollCard(
                            poll = poll,
                            hasVoted = votedIds.contains(poll.id),
                            selected = selections[poll.id],
                            isCasting = isCasting,
                            onSelect = { selections[poll.id] = it },
                            onVote = {
                                selections[poll.id]?.let { opt ->
                                    pendingVote = Pair(poll.id, opt)
                                }
                            },
                            onResults = { onViewResults(poll.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PollCard(
    poll: Poll,
    hasVoted: Boolean,
    selected: String?,
    isCasting: Boolean,
    onSelect: (String) -> Unit,
    onVote: () -> Unit,
    onResults: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(InkCard)
            .border(
                width = 1.dp,
                color = if (hasVoted) Mint.copy(alpha = 0.2f) else InkBorder,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                .background(if (hasVoted) Mint else Violet)
                .align(Alignment.TopStart)
        )

        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 16.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (hasVoted) Mint.copy(alpha = 0.15f)
                            else Violet.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (hasVoted) "VOTED" else "LIVE",
                        color = if (hasVoted) Mint else Violet,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text("${poll.options.size} candidates", color = SlateText, fontSize = 11.sp)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = poll.title,
                color = WhiteText,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 22.sp
            )

            if (poll.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(text = poll.description, color = SlateText, fontSize = 13.sp)
            }

            Spacer(Modifier.height(16.dp))

            if (!hasVoted) {
                Text(
                    text = "SELECT CANDIDATE",
                    color = SlateText,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                poll.options.forEach { option ->
                    val isSelected = selected == option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Violet.copy(alpha = 0.15f) else InkLight
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Violet else InkBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelect(option) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Violet else InkBorder),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = WhiteText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = option,
                            color = if (isSelected) WhiteText else SlateText,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected != null && !isCasting)
                                Brush.horizontalGradient(listOf(Violet, Mint.copy(alpha = 0.8f)))
                            else
                                Brush.horizontalGradient(listOf(InkLight, InkLight))
                        )
                        .clickable(enabled = selected != null && !isCasting, onClick = onVote),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCasting) {
                        CircularProgressIndicator(
                            color = Mint,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (selected != null) "CAST VOTE →" else "SELECT A CANDIDATE",
                            color = if (selected != null) WhiteText else SlateText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.sp
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Mint.copy(alpha = 0.08f))
                        .border(1.dp, Mint.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✓", color = Mint, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Text("Vote submitted successfully", color = Mint, fontSize = 13.sp)
                }

                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Violet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onResults)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VIEW RESULTS →",
                        color = Violet,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

private fun previewPolls() = listOf(
    Poll(
        id = "1",
        title = "Student Council President 2024",
        description = "Vote for your preferred candidate",
        options = listOf("Alex Turner", "Jordan Smith", "Casey Blake")
    ),
    Poll(
        id = "2",
        title = "Best Campus Venue",
        description = "",
        options = listOf("North Atrium", "South Pavilion")
    )
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    VoteCampusTheme { HomeContent() }
}
