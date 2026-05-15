package com.example.kavyakanaja

import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kavyakanaja.model.Poem
import com.example.kavyakanaja.ui.PoemViewModel
import com.example.kavyakanaja.ui.theme.KavyaKanajaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Screen { SPLASH, HOME, BOOKMARKS, BROWSE, QUIZ }

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KavyaKanajaTheme {
                val viewModel: PoemViewModel = viewModel()
                val selectedPoem by viewModel.selectedPoem.collectAsState()
                val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
                
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                var currentScreen by remember { mutableStateOf(Screen.SPLASH) }

                LaunchedEffect(Unit) {
                    delay(2000) // 2 seconds splash
                    currentScreen = Screen.HOME
                }

                if (currentScreen == Screen.SPLASH) {
                    SplashScreen()
                } else {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                drawerContainerColor = MaterialTheme.colorScheme.surface,
                                drawerTonalElevation = 0.dp,
                            ) {
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    "ಕಾವ್ಯ ಕಣಜ", 
                                    modifier = Modifier.padding(16.dp), 
                                    fontSize = 28.sp, 
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                                    label = { Text("Home", fontWeight = FontWeight.Medium) },
                                    selected = currentScreen == Screen.HOME,
                                    onClick = {
                                        currentScreen = Screen.HOME
                                        viewModel.clearSelection()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                                    label = { Text("Your Bookmarks", fontWeight = FontWeight.Medium) },
                                    selected = currentScreen == Screen.BOOKMARKS,
                                    onClick = {
                                        currentScreen = Screen.BOOKMARKS
                                        viewModel.clearSelection()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                                    label = { Text("Browse All Poems", fontWeight = FontWeight.Medium) },
                                    selected = currentScreen == Screen.BROWSE,
                                    onClick = {
                                        currentScreen = Screen.BROWSE
                                        viewModel.clearSelection()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                                )
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                                    label = { Text("Poem Quiz", fontWeight = FontWeight.Medium) },
                                    selected = currentScreen == Screen.QUIZ,
                                    onClick = {
                                        currentScreen = Screen.QUIZ
                                        viewModel.clearSelection()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                                )
                            }
                        }
                    ) {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = {
                                CenterAlignedTopAppBar(
                                    title = { 
                                        val titleText = when {
                                            selectedPoem != null -> "Poem Details"
                                            currentScreen == Screen.HOME -> "ಕಾವ್ಯ-ಕಣಜ"
                                            currentScreen == Screen.BOOKMARKS -> "Your Bookmarks"
                                            currentScreen == Screen.QUIZ -> "Poem Quiz"
                                            else -> "Browse All Poems"
                                        }
                                        Text(titleText, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp) 
                                    },
                                    navigationIcon = {
                                        if (selectedPoem != null) {
                                            IconButton(onClick = { viewModel.clearSelection() }) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                            }
                                        } else {
                                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                                            }
                                        }
                                    },
                                    actions = {
                                        if (selectedPoem != null) {
                                            val isBookmarked = bookmarkedIds.contains(selectedPoem!!.id)
                                            IconButton(onClick = { viewModel.toggleBookmark(selectedPoem!!.id) }) {
                                                Icon(
                                                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = "Bookmark",
                                                    tint = if (isBookmarked) Color.Yellow else MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding).background(MaterialTheme.colorScheme.background)) {
                                if (selectedPoem != null) {
                                    val context = LocalContext.current
                                    PoemDetailScreen(
                                        poem = selectedPoem!!
                                    ) { audioName ->
                                        val resId = context.resources.getIdentifier(audioName, "raw", context.packageName)
                                        if (resId != 0) {
                                            val mediaPlayer = MediaPlayer.create(context, resId)
                                            mediaPlayer.start()
                                            mediaPlayer.setOnCompletionListener { it.release() }
                                        } else {
                                            Toast.makeText(context, "Audio file not found: $audioName", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                } else {
                                    when (currentScreen) {
                                        Screen.HOME -> HomeScreen(viewModel)
                                        Screen.BOOKMARKS -> BookmarksScreen(viewModel)
                                        Screen.BROWSE -> BrowseScreen(viewModel)
                                        Screen.QUIZ -> QuizScreen(viewModel)
                                        else -> {}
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

@Composable
fun QuizScreen(viewModel: PoemViewModel) {
    val poems by viewModel.poems.collectAsState()
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var showResult by remember { mutableStateOf(value = false) }

    if (poems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val totalQuestions = minOf(poems.size, 5)
    
    if (showResult) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Quiz Finished!", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Your Score: $score / $totalQuestions", fontSize = 24.sp)
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    currentQuestionIndex = 0
                    score = 0
                    showResult = false
                }
            ) {
                Text("Restart Quiz")
            }
        }
    } else {
        val currentPoem = poems[currentQuestionIndex]
        val options = remember(currentQuestionIndex) {
            val correct = currentPoem.poet
            val distractors = poems.map { it.poet }.filter { it != correct }.distinct().shuffled().take(3)
            (distractors + correct).shuffled()
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1).toFloat() / totalQuestions },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text("Who wrote this poem?", fontSize = 18.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "\"${currentPoem.title}\"", 
                fontSize = 28.sp, 
                fontWeight = FontWeight.Bold, 
                color = MaterialTheme.colorScheme.primary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(48.dp))
            
            options.forEach { option ->
                Button(
                    onClick = {
                        if (option == currentPoem.poet) {
                            score++
                        }
                        if (currentQuestionIndex < (totalQuestions - 1)) {
                            currentQuestionIndex++
                        } else {
                            showResult = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text(option, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ಕಾವ್ಯ",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ಕಣಜ",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 48.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: PoemViewModel) {
    val poems by viewModel.poems.collectAsState()
    val recentlyViewed by viewModel.recentlyViewed.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val filteredPoems = poems.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.poet.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search poems or poets...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (searchQuery.isNotEmpty()) {
            items(filteredPoems) { poem ->
                PoemCard(poem) { viewModel.selectPoem(poem) }
            }
        } else {
            if (recentlyViewed.isNotEmpty()) {
                item {
                    Text(
                        "Recently Viewed", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 20.sp, 
                        color = MaterialTheme.colorScheme.primary, 
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
                items(recentlyViewed) { poem ->
                    PoemCard(poem) { viewModel.selectPoem(poem) }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            if (poems.isNotEmpty()) {
                item {
                    Text(
                        "Poem of the Day", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 20.sp, 
                        color = MaterialTheme.colorScheme.primary, 
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp).clickable { viewModel.selectPoem(poems[0]) },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(poems[0].title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Text("By ${poems[0].poet}", fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(viewModel: PoemViewModel) {
    val poems by viewModel.poems.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val bookmarkedPoems = poems.filter { bookmarkedIds.contains(it.id) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (bookmarkedPoems.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No bookmarks yet", color = Color.Gray)
                }
            }
        } else {
            items(bookmarkedPoems) { poem ->
                PoemCard(poem) { viewModel.selectPoem(poem) }
            }
        }
    }
}

@Composable
fun BrowseScreen(viewModel: PoemViewModel) {
    val poems by viewModel.poems.collectAsState()
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(poems) { poem ->
            PoemCard(poem) { viewModel.selectPoem(poem) }
        }
    }
}

@Composable
fun PoemCard(poem: Poem, onClick: () -> Unit) {
    var visible by remember { mutableStateOf(value = false) }
    LaunchedEffect(Unit) { visible = true }

    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.expandVertically()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clickable { onClick() },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = poem.title.take(1),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = poem.title, 
                        fontSize = 20.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "By ${poem.poet}", 
                        fontSize = 14.sp, 
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null, 
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun PoemDetailScreen(poem: Poem, onPlayAudio: (String) -> Unit) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = poem.title, 
            fontSize = 28.sp, 
            fontWeight = FontWeight.Bold, 
            color = MaterialTheme.colorScheme.primary, 
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(text = "By ${poem.poet}", fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp))
        Text(text = poem.poetBio, fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text(text = poem.content, fontSize = 20.sp, lineHeight = 32.sp, modifier = Modifier.padding(vertical = 16.dp))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Text(text = "ಭಾವಾರ್ಥ (Bhavartha):", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = poem.bhavartha, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
        
        Spacer(modifier = Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Insights & Symbolism", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This poem by ${poem.poet} explores themes of ${if ((poem.id % 2) == 0) "existentialism and nature" else "spiritual devotion and inner peace"}. The use of classical Kannada vocabulary suggests a deep connection to ${if (poem.id < 5) "ancient traditions" else "modern social movements"}.",
                    fontSize = 14.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }

        if (poem.meanings.isNotEmpty()) {
            Text(
                text = "ಪದಗಳ ಅರ್ಥ (Word Meanings):", 
                fontSize = 20.sp, 
                fontWeight = FontWeight.Bold, 
                color = MaterialTheme.colorScheme.primary, 
                modifier = Modifier.padding(top = 24.dp)
            )
            poem.meanings.forEach { (word, meaning) ->
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    Text(text = "$word: ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text(text = meaning)
                }
            }
        }
        if (poem.audioFileName.isNotEmpty()) {
            Button(
                onClick = { onPlayAudio(poem.audioFileName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Listen to Poem (Audio)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
