package uk.ac.tees.mad.votecampus.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import uk.ac.tees.mad.votecampus.data.model.Poll
import uk.ac.tees.mad.votecampus.ui.theme.Coral
import uk.ac.tees.mad.votecampus.ui.theme.Ink
import uk.ac.tees.mad.votecampus.ui.theme.InkBorder
import uk.ac.tees.mad.votecampus.ui.theme.InkCard
import uk.ac.tees.mad.votecampus.ui.theme.InkLight
import uk.ac.tees.mad.votecampus.ui.theme.Mint
import uk.ac.tees.mad.votecampus.ui.theme.SlateText
import uk.ac.tees.mad.votecampus.ui.theme.Violet
import uk.ac.tees.mad.votecampus.ui.theme.VoteCampusTheme
import uk.ac.tees.mad.votecampus.ui.theme.WhiteText
import uk.ac.tees.mad.votecampus.viewmodel.ManagePollsViewModel
import uk.ac.tees.mad.votecampus.viewmodel.ManageState
import uk.ac.tees.mad.votecampus.viewmodel.PollActionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePollsScreen(
    navController: NavController,
    vm: ManagePollsViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showSheet by remember { mutableStateOf(false) }
    var editingPoll by remember { mutableStateOf<Poll?>(null) }
    var deleteTarget by remember { mutableStateOf<Poll?>(null) }

    LaunchedEffect(actionState) {
        when (actionState) {
            is PollActionState.Done -> {
                showSheet = false
                editingPoll = null
                vm.resetAction()
            }
            is PollActionState.Failed -> {
                scope.launch {
                    snack.showSnackbar((actionState as PollActionState.Failed).message)
                }
                vm.resetAction()
            }
            else -> {}
        }
    }

    deleteTarget?.let { poll ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = InkCard,
            title = { Text("Delete Poll?", color = WhiteText, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("This will permanently delete:", color = SlateText, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Coral.copy(alpha = 0.1f))
                            .padding(10.dp)
                    ) {
                        Text(poll.title, color = Coral, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("All associated votes will also be deleted.", color = SlateText, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { vm.deletePoll(poll.id); deleteTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Coral)
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = SlateText)
                }
            }
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false; editingPoll = null },
            sheetState = sheetState,
            containerColor = InkCard
        ) {
            PollFormSheet(
                existingPoll = editingPoll,
                isWorking = actionState is PollActionState.Working,
                onSave = { title, description, options ->
                    val editing = editingPoll
                    if (editing != null) vm.updatePoll(editing, title, description, options)
                    else vm.createPoll(title, description, options)
                },
                onDismiss = { showSheet = false; editingPoll = null }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Manage Polls", color = WhiteText, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("Create · Edit · Delete", color = SlateText, fontSize = 11.sp, letterSpacing = 0.5.sp)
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingPoll = null; showSheet = true },
                containerColor = Violet,
                contentColor = WhiteText,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Poll")
            }
        },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = Ink
    ) { pad ->
        ManagePollsContent(
            modifier = Modifier.padding(pad),
            state = state,
            onEdit = { poll -> editingPoll = poll; showSheet = true },
            onDelete = { deleteTarget = it },
            onToggleActive = { poll -> vm.toggleActive(poll.id, poll.active) }
        )
    }
}

@Composable
fun ManagePollsContent(
    modifier: Modifier = Modifier,
    state: ManageState = ManageState.Ready(previewPollsManage()),
    onEdit: (Poll) -> Unit = {},
    onDelete: (Poll) -> Unit = {},
    onToggleActive: (Poll) -> Unit = {}
) {
    when (state) {
        is ManageState.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator(color = Violet)
        }
        is ManageState.Error -> Box(modifier.fillMaxSize(), Alignment.Center) {
            Text(state.message, color = SlateText)
        }
        is ManageState.Ready -> {
            if (state.polls.isEmpty()) {
                Box(modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("◎", color = SlateText, fontSize = 56.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No polls yet", color = WhiteText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Tap + to create your first poll", color = SlateText, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${state.polls.size} poll${if (state.polls.size != 1) "s" else ""}",
                                color = SlateText,
                                fontSize = 13.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(Mint)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("${state.polls.count { it.active }} active", color = Mint, fontSize = 12.sp)
                            }
                        }
                    }

                    items(state.polls, key = { it.id }) { poll ->
                        ManagePollCard(
                            poll = poll,
                            onEdit = { onEdit(poll) },
                            onDelete = { onDelete(poll) },
                            onToggle = { onToggleActive(poll) }
                        )
                    }

                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
fun ManagePollCard(
    poll: Poll,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(InkCard)
            .border(
                1.dp,
                if (poll.active) Violet.copy(alpha = 0.3f) else InkBorder,
                RoundedCornerShape(16.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                .background(if (poll.active) Violet else SlateText.copy(alpha = 0.4f))
                .align(Alignment.TopStart)
        )

        Column(modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (poll.active) Violet.copy(alpha = 0.15f)
                                    else SlateText.copy(alpha = 0.1f)
                                )
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (poll.active) "ACTIVE" else "INACTIVE",
                                color = if (poll.active) Violet else SlateText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${poll.options.size} options",
                            color = SlateText,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = poll.title,
                        color = WhiteText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                    if (poll.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(poll.description, color = SlateText, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = poll.options.joinToString(" · "),
                        color = SlateText.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Switch(
                        checked = poll.active,
                        onCheckedChange = { onToggle() },
                        modifier = Modifier.size(width = 44.dp, height = 26.dp).padding(0.dp),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WhiteText,
                            checkedTrackColor = Violet,
                            uncheckedThumbColor = SlateText,
                            uncheckedTrackColor = InkLight
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Violet.copy(alpha = 0.1f))
                        .border(1.dp, Violet.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onEdit)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Violet, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit", color = Violet, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Coral.copy(alpha = 0.08f))
                        .border(1.dp, Coral.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onDelete)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Coral, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete", color = Coral, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PollFormSheet(
    existingPoll: Poll?,
    isWorking: Boolean,
    onSave: (String, String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(existingPoll?.title ?: "") }
    var description by remember { mutableStateOf(existingPoll?.description ?: "") }
    val options = remember {
        mutableStateListOf<String>().also { list ->
            if (existingPoll != null) list.addAll(existingPoll.options)
            else { list.add(""); list.add("") }
        }
    }
    var titleErr by remember { mutableStateOf("") }
    var optErr by remember { mutableStateOf("") }

    fun validate(): Boolean {
        titleErr = ""; optErr = ""
        if (title.isBlank()) { titleErr = "Poll title is required"; return false }
        val filled = options.count { it.isNotBlank() }
        if (filled < 2) { optErr = "At least 2 options required"; return false }
        return true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (existingPoll != null) "Edit Poll" else "New Poll",
                color = WhiteText,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = null, tint = SlateText)
            }
        }

        Spacer(Modifier.height(20.dp))

        SheetLabel("POLL TITLE")
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; titleErr = "" },
            modifier = Modifier.fillMaxWidth(),
            isError = titleErr.isNotEmpty(),
            supportingText = { if (titleErr.isNotEmpty()) Text(titleErr, color = Coral, fontSize = 12.sp) },
            placeholder = { Text("e.g. Student Council President 2024", color = SlateText) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape = RoundedCornerShape(12.dp),
            colors = darkFieldColors()
        )

        Spacer(Modifier.height(14.dp))

        SheetLabel("DESCRIPTION (OPTIONAL)")
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Brief context for voters", color = SlateText) },
            maxLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape = RoundedCornerShape(12.dp),
            colors = darkFieldColors()
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheetLabel("OPTIONS")
            TextButton(
                onClick = { options.add("") },
                enabled = options.size < 6
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Violet, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add", color = Violet, fontSize = 13.sp)
            }
        }

        if (optErr.isNotEmpty()) {
            Text(optErr, color = Coral, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        }

        options.forEachIndexed { index, opt ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Violet.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = Violet,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = opt,
                    onValueChange = { options[index] = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Option ${index + 1}", color = SlateText) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(10.dp),
                    colors = darkFieldColors()
                )
                if (options.size > 2) {
                    IconButton(onClick = { options.removeAt(index) }) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Coral, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (!isWorking) Brush.horizontalGradient(listOf(Violet, Mint.copy(alpha = 0.7f)))
                    else Brush.horizontalGradient(listOf(InkLight, InkLight))
                )
                .clickable(enabled = !isWorking) {
                    if (validate()) onSave(title, description, options.toList())
                },
            contentAlignment = Alignment.Center
        ) {
            if (isWorking) {
                CircularProgressIndicator(color = Mint, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(
                    text = if (existingPoll != null) "SAVE CHANGES" else "CREATE POLL",
                    color = WhiteText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text = text,
        color = SlateText,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = InkLight,
    focusedContainerColor = InkLight,
    unfocusedBorderColor = InkBorder,
    focusedBorderColor = Violet,
    unfocusedTextColor = WhiteText,
    focusedTextColor = WhiteText,
    cursorColor = Violet
)

private fun previewPollsManage() = listOf(
    Poll("1", "Student Council President 2024", "Vote for your rep", listOf("Alex Turner", "Jordan Smith", "Casey Blake"), true),
    Poll("2", "Best Campus Venue", "", listOf("North Atrium", "South Pavilion"), false)
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ManagePollsScreenPreview() {
    VoteCampusTheme {
        ManagePollsContent()
    }
}
