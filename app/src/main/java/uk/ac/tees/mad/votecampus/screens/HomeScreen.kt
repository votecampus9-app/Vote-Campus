package uk.ac.tees.mad.votecampus.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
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
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.navigation.Screen
import uk.ac.tees.mad.votecampus.ui.theme.VoteAccent
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.util.BiometricHelper
import uk.ac.tees.mad.votecampus.util.HapticHelper
import uk.ac.tees.mad.votecampus.viewmodel.HomeUiState
import uk.ac.tees.mad.votecampus.viewmodel.HomeViewModel
import uk.ac.tees.mad.votecampus.viewmodel.VoteSubmitState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by homeViewModel.uiState.collectAsState()
    val voteSubmitState by homeViewModel.voteSubmitState.collectAsState()
    val votedPollIds by homeViewModel.votedPollIds.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        homeViewModel.loadPolls()
        homeViewModel.loadVotedPolls(context)
    }

    LaunchedEffect(voteSubmitState) {
        when (voteSubmitState) {
            is VoteSubmitState.Success -> {
                val pollId = (voteSubmitState as VoteSubmitState.Success).pollId
                HapticHelper.successVibration(context)
                homeViewModel.resetVoteState()
                navController.navigate(Screen.Results.createRoute(pollId))
            }
            is VoteSubmitState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((voteSubmitState as VoteSubmitState.Error).message)
                }
                homeViewModel.resetVoteState()
            }
            is VoteSubmitState.AlreadyVoted -> {
                scope.launch { snackbarHostState.showSnackbar("You have already voted in this poll.") }
                homeViewModel.resetVoteState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HowToVote, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("VoteCampus", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        HomeContent(
            modifier = Modifier.padding(padding),
            uiState = uiState,
            votedPollIds = votedPollIds,
            isSubmitting = voteSubmitState is VoteSubmitState.Loading,
            onVoteSubmit = { pollId, option ->
                val activity = context as? FragmentActivity
                if (activity != null && BiometricHelper.canAuthenticate(activity)) {
                    BiometricHelper.showPrompt(
                        activity = activity,
                        onSuccess = { homeViewModel.submitVote(context, pollId, option) },
                        onError = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                } else {
                    homeViewModel.submitVote(context, pollId, option)
                }
            },
            onViewResults = { pollId -> navController.navigate(Screen.Results.createRoute(pollId)) }
        )
    }
}

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    uiState: HomeUiState = HomeUiState.Success(samplePolls()),
    votedPollIds: Set<String> = emptySet(),
    isSubmitting: Boolean = false,
    onVoteSubmit: (String, String) -> Unit = { _, _ -> },
    onViewResults: (String) -> Unit = {}
) {
    val selectedOptions = remember { mutableStateMapOf<String, String>() }
    var confirmDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    confirmDialog?.let { (pollId, option) ->
        AlertDialog(
            onDismissRequest = { confirmDialog = null },
            title = { Text("Confirm Your Vote") },
            text = { Text("You are voting for: $option\n\nThis action cannot be undone.") },
            confirmButton = {
                Button(onClick = {
                    confirmDialog = null
                    onVoteSubmit(pollId, option)
                }) {
                    Text("Submit Vote")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDialog = null }) { Text("Cancel") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is HomeUiState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is HomeUiState.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "⚠️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(uiState.message, style = MaterialTheme.typography.bodyLarge)
                }
            }
            is HomeUiState.Success -> {
                if (uiState.polls.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🗳️", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No active polls right now", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Check back later!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Active Polls",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${uiState.polls.size} poll(s) available",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }

                        items(uiState.polls, key = { it.id }) { poll ->
                            val hasVoted = votedPollIds.contains(poll.id)
                            PollCard(
                                poll = poll,
                                hasVoted = hasVoted,
                                selectedOption = selectedOptions[poll.id],
                                isSubmitting = isSubmitting,
                                onOptionSelect = { option -> selectedOptions[poll.id] = option },
                                onVoteClick = {
                                    val option = selectedOptions[poll.id]
                                    if (option != null) confirmDialog = Pair(poll.id, option)
                                },
                                onViewResults = { onViewResults(poll.id) }
                            )
                        }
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
    selectedOption: String?,
    isSubmitting: Boolean,
    onOptionSelect: (String) -> Unit,
    onVoteClick: () -> Unit,
    onViewResults: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasVoted) VoteAccent.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (hasVoted) "Voted ✓" else "Active",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hasVoted) VoteAccent else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = poll.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasVoted) {
                Text(
                    text = "Select a candidate:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                poll.options.forEach { option ->
                    val isSelected = selectedOption == option
                    OutlinedButton(
                        onClick = { onOptionSelect(option) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else Color.Transparent
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (isSelected) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onVoteClick,
                    enabled = selectedOption != null && !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.HowToVote, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submit Vote", fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Text(
                    text = "You have already voted in this poll.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onViewResults,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("View Results")
                }
            }
        }
    }
}

private fun samplePolls() = listOf(
    Poll(id = "1", title = "Student Council President 2024", options = listOf("Alice Johnson", "Bob Smith", "Carol White")),
    Poll(id = "2", title = "Best Campus Cafeteria", options = listOf("North Canteen", "South Cafeteria"))
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    VoteCampusTheme {
        HomeContent()
    }
}
