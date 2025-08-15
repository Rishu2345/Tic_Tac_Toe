package com.example.tictactoe

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
//import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()
    private val auth = FirebaseAuth.getInstance()
    private val context = this
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(viewModel)

        installSplashScreen().apply {
            setKeepOnScreenCondition{
                !viewModel.isReady.value
            }
            setOnExitAnimationListener{screen ->
                val zoomX = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_X,
                    0.4f,
                    0.0f
                )
                zoomX.interpolator = OvershootInterpolator()
                zoomX.duration = 500L
                zoomX.doOnEnd { screen.remove() }


                val zoomY= ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_Y,
                    0.4f,
                    0.0f
                )
                zoomY.interpolator = OvershootInterpolator()
                zoomY.duration = 500L
                zoomY.doOnEnd { screen.remove() }

                zoomX.start()
                zoomY.start()

            }
        }

        setContent {
            TicTacToeTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentUser = auth.currentUser
                    val startDestination = if (currentUser != null) "profile" else "onboarding"
                    AppNavigation(context = context,startingDestination = startDestination,currentUser)
                }
            }
        }
        WindowCompat.setDecorFitsSystemWindows(window,false)

    }
}

@Composable
fun OnboardingScreen(modifier: Modifier,navController: NavHostController){

    var onboardingPage by remember { mutableIntStateOf(1) }
    val imageResource by remember {
        derivedStateOf {
            when(onboardingPage){
                1 -> R.drawable.onboarding_image
                2 -> R.drawable.trophy_image
                else -> R.drawable.real_trophy_image
            }
        }
    }

    val headingString by remember {
        derivedStateOf{
            when(onboardingPage){
                1-> R.string.head_onboarding_first
                2-> R.string.head_onboarding_second
                else -> R.string.head_onboarding_third
            }
        }
    }

    val msgTextString by remember {
        derivedStateOf {
            when (onboardingPage) {
                1 -> R.string.msg_onboarding_first
                2 -> R.string.msg_onboarding_second
                else -> R.string.msg_onboarding_third
            }
        }
    }

    val scalingAnimation1 = animateDpAsState(if(onboardingPage == 1) 14.dp else 10.dp, label = "")
    val colorChangingAnimation = animateColorAsState(if(onboardingPage == 1) Color(0xFF46A3FF) else Color.LightGray,
        label = ""
    )

    val scalingAnimation2 = animateDpAsState(if(onboardingPage == 2) 14.dp else 10.dp, label = "")
    val colorChangingAnimation2 = animateColorAsState(if(onboardingPage == 2) Color(0xFF46A3FF) else Color.LightGray,
        label = ""
    )

    val scalingAnimation3 = animateDpAsState(if(onboardingPage == 3) 14.dp else 10.dp, label = "")
    val colorChangingAnimation3 = animateColorAsState(if(onboardingPage == 3) Color(0xFF46A3FF) else Color.LightGray,
        label = ""
    )


    Column(modifier = Modifier
        .fillMaxSize()
        .padding(vertical = 20.dp)
        .then(modifier)){

        Box(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.5f)
        ) {
            Image(painter = painterResource(imageResource), contentDescription ="onboarding Image first",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(120.dp))
        }

        Box(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(1f)
        ) {

            Column(modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally){

                Spacer(modifier = Modifier.height(30.dp))
                Text(text = stringResource(headingString),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Text(text = stringResource(msgTextString),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp, 10.dp),
                    textAlign = TextAlign.Center)

            }

            Row(modifier = Modifier
                .fillMaxWidth()
                .height(35.dp)
                .align(Alignment.BottomStart))
            {


                Button(
                    onClick = { if(onboardingPage > 1 ) onboardingPage -= 1 },
                    modifier = Modifier.fillMaxWidth(0.25f),
                    colors = ButtonDefaults.buttonColors(
                        Color.Transparent, Color.Black,
                        Color.Transparent,
                        Color.LightGray)
                ) {

                    Text(text = "Back")
                }

                Row(modifier = Modifier
                    .fillMaxWidth(0.66f)
                    .fillMaxHeight()
                    .padding(40.dp, 0.dp)
                    , verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround)
                {
                    Box(modifier = Modifier
                        .height(scalingAnimation1.value)
                        .width(scalingAnimation1.value)
                        .background(
                            colorChangingAnimation.value,
                            CircleShape
                        )
                        .clip(CircleShape))

                    Box(modifier = Modifier
                        .height(scalingAnimation2.value)
                        .width(scalingAnimation2.value)
                        .background(
                            colorChangingAnimation2.value,
                            CircleShape
                        )
                        .clip(CircleShape))

                    Box(modifier = Modifier
                        .height(scalingAnimation3.value)
                        .width(scalingAnimation3.value)
                        .background(
                            colorChangingAnimation3.value,
                            CircleShape
                        )
                        .clip(CircleShape))

                }

                Button(onClick = { if(onboardingPage == 3) {navController.navigate("signIn")} else onboardingPage += 1 },
                    modifier = Modifier.fillMaxWidth(1f),
                    colors = ButtonDefaults.buttonColors(
                        Color.Transparent, Color.Black,
                        Color.Transparent,
                        Color.LightGray)
                ) {

                    Text(text = "Next")
                }



            }

        }

    }
}

@Composable
fun SignIn(navController: NavHostController,viewModel: MainViewModel) {
    val context = LocalContext.current
    val googleAuthUiClient = GoogleAuthUiClient(context)
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()
        .safeDrawingPadding()
    ){
        Column(modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            Image(painter = painterResource(R.drawable.logo), contentDescription = "Logo",
                modifier = Modifier.size(100.dp))
            Text(text = stringResource(R.string.head_onboarding_first),
                modifier = Modifier,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = stringResource(R.string.sing_in_text),
                modifier = Modifier,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 1.sp,
                color = Color.LightGray
            )

        }

        OutlinedButton(onClick = {
            scope.launch {
                val signInResult = googleAuthUiClient.signIn()
                Log.d("Finding Error",signInResult.toString())
                if (signInResult != null) {

                    viewModel.updateUserName(signInResult.userName?:"")
                    viewModel.updateUserId(signInResult.userId?:"")
                    Log.d("Finding Error",viewModel.userName)

                    Toast.makeText(context,"Signed In",Toast.LENGTH_SHORT).show()
                    Log.d("User", "Signed in as ${signInResult.userName}")
                    navController.navigate("profile")
                } else {
                    Log.e("SignIn", "Sign-in failed")
                    Toast.makeText(context,"Sign in Failed",Toast.LENGTH_SHORT).show()
                }
            }

                                 },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.8f)
                .heightIn(max = 120.dp)){
            Image(painter = painterResource(id = R.drawable.google_logo_foreground) , contentDescription ="This is just a google icon" )
            Text("\tSign in with Google",
                color = Color.Black,
                fontWeight = FontWeight.W400,
                letterSpacing = 0.8.sp,
                fontSize = 16.sp
            )
        }

    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun HomeScreenWithSideBar(navController: NavHostController,context: Context,viewModel: MainViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf("") }
    var uniqueId by remember { mutableStateOf("") }
    LaunchedEffect(key1 = Unit) {
        FireStoreFunction().fetchUserProfile(userId = viewModel.userId){
            url = it
        }
        FireStoreFunction().fetchUserUniqueId(viewModel.userId){
            uniqueId = it
        }
    }
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .placeholder(R.drawable.ic_launcher_foreground)
            .error(R.drawable.ic_launcher_foreground)
            .build()
    )

    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet()
            {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(0.7f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally)
                {
                    Spacer(Modifier.height(12.dp))


                    Image(painter = painter, contentDescription = "" ,modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.Black, CircleShape),
                        contentScale = ContentScale.FillBounds)
                    Text(text = viewModel.userName, modifier = Modifier.padding(2.dp), style = MaterialTheme.typography.titleMedium)
                    Text(text = uniqueId, modifier = Modifier, style = MaterialTheme.typography.titleMedium , fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))


                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.LightGray.copy(0.8f)))


                    NavigationDrawerItem(
                        label = { Text("Theme") },
                        selected = false,
                        onClick = { Toast.makeText(context,"Under Construction",Toast.LENGTH_SHORT).show() },
                        icon = { Icon(Icons.Outlined.AccountBox, contentDescription = null) }
                    )
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.LightGray.copy(0.8f)))

                    NavigationDrawerItem(
                        label = { Text("Delete History") },
                        selected = false,
                        onClick = { Toast.makeText(context,"Under Construction",Toast.LENGTH_SHORT).show() },
                        icon = { Icon(Icons.Outlined.Delete, contentDescription = null) }
                    )

                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.LightGray.copy(0.8f)))


                    NavigationDrawerItem(
                        label = { Text("Profile") },
                        selected = false,
                        onClick = { Toast.makeText(context,"Under Construction",Toast.LENGTH_SHORT).show()},
                        icon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) }
                    )
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.LightGray.copy(0.8f)))

                    NavigationDrawerItem(
                        label = { Text("About Me") },
                        selected = false,
                        icon = { Icon(Icons.Outlined.Face, contentDescription = null) },
                        onClick = { Toast.makeText(context,"Under Construction",Toast.LENGTH_SHORT).show() }
                    )
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.LightGray.copy(0.8f)))

                    NavigationDrawerItem(
                        label = { Text("Sign Out") },
                        selected = false,
                        icon = { Icon(Icons.Outlined.ExitToApp, contentDescription = null) },
                        onClick = {
                                  scope.launch {
                                      GoogleAuthUiClient(context).signOut {
                                          navController.navigate("onboarding")
                                      }
                                  } },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        },
        drawerState = drawerState
    ) {
        HomeScreen(
            navController = navController,
            context = context,
            viewModel = viewModel,
            profileClick = {scope.launch { drawerState.open() } }
        )
    }
}
@Composable
fun HomeScreen(navController: NavHostController,context: Context,viewModel: MainViewModel,profileClick:() -> Unit){


    val userId = viewModel.userId
    val db = GameDatabase.getDatabase(context)
    val gameDao = db.historyDao()
    val fireStoreFunction = FireStoreFunction()
    val userGamingStatus by produceState<UserGamingStatus?>(null, userId) {
        fireStoreFunction.fetchUserGamingStatus(userId) { value = it }
    }

    var topScoreCard by remember { mutableStateOf<List<Score>?>(null) }
    var accumulatedDrag by remember { mutableStateOf(0f) }
    val threshold = 200f // Minimum drag distance to trigger navigation
    val animatedOffset by animateFloatAsState(targetValue = accumulatedDrag)


    LaunchedEffect(Unit) {
            fireStoreFunction.fetchTopFiveScore{ topScoreCard = it }
    }


    var gameHistory by remember{ mutableStateOf<List<UserGamesHistory>?>(null) }
    
    LaunchedEffect(key1 = Unit) {
        gameHistory = gameDao.getFiveRecentHistory()
    }

    Box(modifier = Modifier)
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(10.dp, 30.dp, 20.dp, 30.dp)
        .safeDrawingPadding()
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    when {
                        accumulatedDrag > threshold -> {
                            navController.navigate("friendScreen")
                        }

                        accumulatedDrag < -threshold -> {
                            navController.navigate("onlineScreen")
                        }
                    }
                    accumulatedDrag = 0f
                }
            ) { _, dragAmount ->
                accumulatedDrag += dragAmount
            }
        }
        .graphicsLayer(translationX = animatedOffset),
        verticalArrangement = Arrangement.SpaceBetween){
        Column(modifier = Modifier
            .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally)

        {
            Box(modifier = Modifier.fillMaxWidth()){
                Icon(imageVector = Icons.Outlined.List, contentDescription ="",
                    modifier = Modifier
                        .size(35.dp)
                        .align(Alignment.CenterStart)
                        .clickable(onClick = profileClick))
                Column(modifier = Modifier.align(Alignment.TopCenter),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Welcome",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Text(text = viewModel.userName,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            

            Spacer(modifier = Modifier
                .fillMaxWidth()
                .height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .height(60.dp)){
                    Text(text = userGamingStatus?.wins.toString() ,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.TopCenter)


                    )
                    Text(text = "Wins",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                Box(modifier = Modifier
                    .height(30.dp)
                    .width(1.dp)
                    .background(Color.LightGray))
                Box(modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .height(60.dp)){
                    Text(text = userGamingStatus?.losses.toString(),
                        fontSize = 25.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.TopCenter)


                    )
                    Text(text = "Losses",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
                Box(modifier = Modifier
                    .height(30.dp)
                    .width(1.dp)
                    .background(Color.LightGray))
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)){
                    Text(text = userGamingStatus?.draw.toString(),
                        fontSize =25.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.TopCenter)


                    )
                    Text(text = "Draws",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

            }

        }

        Box(modifier = Modifier
            .fillMaxWidth()
            .height(if ((gameHistory?.size ?: 0) > 3) 220.dp else 185.dp)) {
            Text(text = "Gaming History",
                fontSize = 20.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Column(modifier = Modifier
                .fillMaxWidth()
                .height(if ((gameHistory?.size ?: 0) > 3) 185.dp else 150.dp)
                .background(Color(0xFFF1F1F1))
                .align(Alignment.BottomCenter)
                .padding(5.dp)
                .clickable { navController.navigate("history") }
            , horizontalAlignment = Alignment.CenterHorizontally){

                if(gameHistory?.isEmpty() != false){
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ){
                        Text(text="Empty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(text = "Play Some Games",
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                }
                else{
                    gameHistory?.forEach { gameHistory ->
                        GameHistoryUi(userGamesHistory = gameHistory)

                    }
                }
            }
        }
//        Spacer(modifier = Modifier
//            .fillMaxWidth()
//            .height(30.dp))
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(185.dp)) {
            Text(text = "Scoreboard",
                fontSize = 20.sp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            Column(modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(Color(0xFFF1F1F1))
                .align(Alignment.BottomCenter)
                .padding(5.dp)
                .clickable { navController.navigate("scoreboard") }
                , horizontalAlignment = Alignment.CenterHorizontally){

                if(topScoreCard?.isEmpty() != false){
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ){
                        Text(text="Empty",
                            fontSize = 18.sp
                        )
                        Text(text = "Start Playing Folks",
                            letterSpacing = 1.sp,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
                else{
                    topScoreCard?.forEach{
                        ScoreboardUi(modifier = Modifier, score = it, rank = (topScoreCard?.indexOf(it)?:-1) +1)
                    }


                }
            }
        }

//        Spacer(modifier = Modifier.fillMaxWidth().height(100.dp))
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF46A3FF), RoundedCornerShape(20.dp))
            .clip(CutCornerShape(7.dp)),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically){
            Image(painter = painterResource(id = R.drawable.home), contentDescription = "home Logo")
            Image(painter = painterResource(id = R.drawable.games), contentDescription = "games", modifier = Modifier.clickable(true, onClick = {navController.navigate("onlineScreen")}))
            Image(painter = painterResource(id = R.drawable.people_alt), contentDescription = "people alt", modifier = Modifier.clickable(true, onClick = {navController.navigate("friendScreen")}))
            Image(painter = painterResource(id = R.drawable.robot), contentDescription = "people alt",colorFilter = ColorFilter.tint(Color(0xFF2475C5)), modifier = Modifier.clickable(true, onClick = {navController.navigate("botGaming")}))

        }
    }
}

@Composable
fun GameHistoryUi(modifier: Modifier = Modifier,userGamesHistory: UserGamesHistory){
    val color by remember {
        mutableStateOf(when(userGamesHistory.result) {
            "Won" -> Color(0xFF00C096)
            "Lost" -> Color(0xFFFF827E)
            else -> Color.Gray
        })
    }
    Row(modifier = Modifier
        .fillMaxWidth(0.95f)
        .height(35.dp)
        .background(
            Color(0xFFF1F1F1)
        )
        .then(modifier),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically){
        Column(modifier = Modifier) {
            Text(text = userGamesHistory.opponentName,
                fontSize = 14.sp)
            Text(text = userGamesHistory.date,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Text(text = userGamesHistory.result,
            color = color,
            letterSpacing = 1.sp
        )
    }


}

@Composable
fun ScoreboardUi(modifier: Modifier,score: Score,rank:Int){
    Row(modifier = Modifier
        .fillMaxWidth(0.9f)
        .height(20.dp)
        .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween){
        Row(modifier = Modifier.fillMaxWidth(0.5f), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround){
            Image(painter = painterResource(R.drawable.star), contentDescription = null)
            Text(text = "${rank}.")
            Text(text = score.userName ?: "user",modifier = Modifier.width(100.dp))
        }
        Text(text = score.wins.toString(),
            color = Color(0xFFFFB048))

    }
}

@Composable
fun ScoreboardScreen(navController: NavHostController){
    var fullList by remember{ mutableStateOf<List<Score>?>(null) }
    var searchedList by remember{ mutableStateOf<List<Score>?>(null) }
    val fireStoreFunction =FireStoreFunction()
    var search by remember{ mutableStateOf("") }
    var i by remember { mutableIntStateOf(0) }
    val list by remember(search, fullList, searchedList) {
        mutableStateOf(if (search.isEmpty()) fullList ?: emptyList() else searchedList ?: emptyList())
    }

    LaunchedEffect(Unit) {
         fireStoreFunction.fetchTopScore{
            fullList = it
        }
    }

    LaunchedEffect(search) {
        searchedList = fullList?.filter { score -> score.userName?.startsWith(search, true) == true }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp, 30.dp, 20.dp, 10.dp)
        .background(Color.White),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Row(modifier = Modifier
            .fillMaxWidth(0.5f)
            .height(30.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ){
            Icon(imageVector = Icons.Outlined.KeyboardArrowLeft,
                contentDescription = "back",
                modifier = Modifier
                    .size(25.dp)
                    .clickable(onClick = { navController.navigate("profile") }))
            Text(text = "Scoreboard",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )
        }


        OutlinedTextField(value =search , onValueChange ={
            search = it
            searchedList = fullList?.filter {score -> score.userName!!.startsWith(search,true) } }
            ,modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(15.dp),
            leadingIcon = {Icon(imageVector = Icons.Outlined.Search , contentDescription = "",tint = Color.LightGray)
            },
            placeholder = {Text(text = "Search Player History", color = Color.LightGray, fontSize = 16.sp, textAlign = TextAlign.Center)}
        )
        if(list.isEmpty()){
            Column(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ){
                Text(text="Scoreboard Empty",
                    fontSize = 18.sp
                )
                Text(text = "Play Some Games",
                    letterSpacing = 1.sp,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.9f)
                    .padding(0.dp, 20.dp)
                    .scrollable(rememberScrollState(), Orientation.Vertical),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(list) {
                    i += 1
                    ScoreboardUi(
                        modifier = Modifier.background(Color.White),
                        it,
                        list.indexOf(it) + 1
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameHistoryScreen(navController: NavHostController,context: Context){
    var fullList by remember{ mutableStateOf<List<UserGamesHistory>?>(null) }
    var searchedList by remember{ mutableStateOf<List<UserGamesHistory>?>(null) }
    val db = GameDatabase.getDatabase(context)
    val gameDao = db.historyDao()
    var search by remember{ mutableStateOf("") }
    val list by remember(search, fullList, searchedList) {
        mutableStateOf(if (search.isEmpty()) fullList ?: emptyList() else searchedList ?: emptyList())
    }

    LaunchedEffect(Unit) {
        fullList = withContext(Dispatchers.IO){ gameDao.getAllHistory()}
    }
    LaunchedEffect(search) {
        searchedList = withContext(Dispatchers.IO) { gameDao.searchHistoryByName(search) }
    }
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp, 30.dp, 20.dp, 10.dp)
        .background(Color.White),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Row(modifier = Modifier
            .fillMaxWidth(0.5f)
            .height(30.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically){
            Icon(imageVector = Icons.Outlined.KeyboardArrowLeft,
                contentDescription = "back",
                modifier = Modifier
                    .size(25.dp)
                    .clickable(onClick = { navController.navigate("profile") }))
            Text(text = "History",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
            )
        }


        OutlinedTextField(value =search , onValueChange ={
            search = it }
            ,modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(15.dp),
            leadingIcon = {Icon(imageVector = Icons.Outlined.Search , contentDescription = "",tint = Color.LightGray)
            },
            placeholder = {Text(text = "Search Player History", color = Color.LightGray, fontSize = 16.sp, textAlign = TextAlign.Center)}
        )
        if(list.isEmpty()){
            Column(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ){
                Text(text="No History",
                    fontSize = 18.sp
                )
                Text(text = "Play Some Games",
                    letterSpacing = 1.sp,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.9f)
                    .padding(0.dp, 20.dp)
                    .scrollable(rememberScrollState(), Orientation.Vertical),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(list) {
                    GameHistoryUi(
                        modifier = Modifier.background(Color.White),
                        userGamesHistory = it
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OnlinePlayerScreen(navController: NavHostController,context: Context,viewModel: MainViewModel){

    val userId by remember{ mutableStateOf(viewModel.userId) }
    var list by remember{ mutableStateOf<List<FriendStatus>?>(null) }
    var friendList by remember { mutableStateOf<List<String>>(listOf()) }
    val scope = rememberCoroutineScope()
    val fireStoreFunction = FireStoreFunction()
    var enableFriendUi by remember { mutableStateOf(false) }
    var receiverId by remember{ mutableStateOf("") }
    var accumulatedDrag by remember { mutableStateOf(0f) }
    val threshold = 200f // Minimum drag distance to trigger navigation
    val animatedOffset by animateFloatAsState(targetValue = accumulatedDrag)

    LaunchedEffect(Unit) {
        fireStoreFunction.fetchFriendList(userId){
            friendList = it
        }
    }

    var search by remember{ mutableStateOf("") }
    var debounceJob by remember { mutableStateOf<Job?>(null) }
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(10.dp, 30.dp, 20.dp, 30.dp)
        .safeDrawingPadding()
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    when {
                        accumulatedDrag > threshold -> {
                            navController.navigate("profile")
                        }

                        accumulatedDrag < -threshold -> {
                            navController.navigate("friendScreen")
                        }
                    }
                    accumulatedDrag = 0f
                }
            ) { _, dragAmount ->
                accumulatedDrag += dragAmount
            }
        }
        .graphicsLayer(translationX = animatedOffset),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Text(text = "Find Player",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )
        Spacer(modifier = Modifier
            .fillMaxWidth()
            .height(10.dp))
        OutlinedTextField(value =search , onValueChange ={ newValue ->
            search = newValue
            debounceJob?.cancel()  // Cancel previous job
            debounceJob = scope.launch {
                delay(300) // Wait 300ms before searching
                if (newValue.length > 3 && newValue.startsWith("#")) {
                    fireStoreFunction.searchUserById(newValue){
                        list = it
                    }
                } else if (newValue.length > 3) {
                    fireStoreFunction.searchUserByName(newValue){
                        list = it
                    }
                } else {
                    list = null
                }
            }
        }
            ,modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(15.dp),
            leadingIcon = {Icon(imageVector = Icons.Outlined.Search , contentDescription = "",tint = Color.LightGray)
            },
            placeholder = {Text(text = "Search Player", color = Color.LightGray, fontSize = 16.sp, textAlign = TextAlign.Center)}
        )
        Column(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(.9f)
            .padding(0.dp, 20.dp)
            .scrollable(rememberScrollState(), Orientation.Vertical),
            horizontalAlignment = Alignment.CenterHorizontally){


            if(list == null){
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){
                    Text(text="Empty",
                        fontSize = 18.sp
                    )
                    Text(text = "Search for player by Name or ID",
                        letterSpacing = 1.sp,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
            else{

                list?.forEach {
                    if(it.userId !in friendList) {
                        OnlineUserHelperUi(Modifier.clickable {
                            receiverId = it.userId!!
                            enableFriendUi = true
                        }, it, context, viewModel)
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                    }
                }
            }
        }
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF46A3FF), RoundedCornerShape(20.dp))
            .clip(CutCornerShape(7.dp)),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically){
            Image(painter = painterResource(id = R.drawable.home), contentDescription = "home Logo",
                colorFilter = ColorFilter.tint(Color(0xFF2475C5)),
                modifier = Modifier.clickable(onClick = {navController.navigate("profile")})
            )
            Image(painter = painterResource(id = R.drawable.games), contentDescription = "games",colorFilter = ColorFilter.tint(Color.White))
            Image(painter = painterResource(id = R.drawable.people_alt), contentDescription = "people alt",
                modifier = Modifier.clickable(onClick = {navController.navigate("friendScreen")})
            )
            Image(painter = painterResource(id = R.drawable.robot),colorFilter = ColorFilter.tint(Color(0xFF2475C5)), contentDescription = "people alt", modifier = Modifier.clickable(true, onClick = {navController.navigate("botGaming")}))


        }


    }

    if(enableFriendUi){
        Dialog(onDismissRequest = { enableFriendUi = false }) {
            AddingFriendHelperUi(receiverId = receiverId, context = context, viewModel)
        }
    }
}

@Composable
fun AddingFriendHelperUi(receiverId:String,  context: Context,viewModel: MainViewModel){

    val senderId = viewModel.userId
    val fireStoreFunction = FireStoreFunction()

    var userGamingStatus by remember{mutableStateOf<UserGamingStatus?>(null)}

    LaunchedEffect(receiverId) {
        fireStoreFunction.fetchUserGamingStatus(receiverId) { status ->
            userGamingStatus = status
        }
    }

    var enabled by remember { mutableStateOf(true) }
    var buttonTitle by remember { mutableStateOf("Send Friend Request") }


    val color by remember {
        mutableStateOf(
            when(userGamingStatus?.status){
                "Online" -> Color(0xFF00C096)
                "Playing" -> Color(0xFFFF827E)
                else -> Color.LightGray
            }
        )
    }


    Box(modifier = Modifier
        .fillMaxSize()
        .graphicsLayer(alpha = 0.4f)
        .background(Color.Black))
    Column(modifier = Modifier
        .fillMaxSize()
        ,verticalArrangement = Arrangement.Bottom){
        Column(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.3f)
            .background(Color.White, RoundedCornerShape(40.dp, 40.dp, 0.dp, 0.dp)),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            if (userGamingStatus == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Text(
                    text = userGamingStatus?.userName ?: "UserName",
                    fontSize = 20.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(0.dp, 20.dp, 0.dp, 2.dp),
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(color, CircleShape)
                    )
                    Text(text = userGamingStatus?.status ?: "Offline", fontSize = 12.sp)
                    Text("( ${userGamingStatus?.uniqueId} )")

                }


                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.3f)
                            .height(60.dp)
                    ) {
                        Text(
                            text = userGamingStatus?.wins.toString(),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.TopCenter)


                        )
                        Text(
                            text = "Wins",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .width(1.dp)
                            .background(Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.56f)
                            .height(60.dp)
                    ) {
                        Text(
                            text = userGamingStatus?.losses.toString(),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.TopCenter)


                        )
                        Text(
                            text = "Losses",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .width(1.dp)
                            .background(Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    ) {
                        Text(
                            text = userGamingStatus?.draw.toString(),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.TopCenter)


                        )
                        Text(
                            text = "Draws",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                }
                Spacer(modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp))

                Button(
                    onClick = {
                        fireStoreFunction.sendFriendRequest(senderId,receiverId) {
                            if (it) {
                                Toast.makeText(context, "The Request is Sent Successfully", Toast.LENGTH_SHORT).show()
                                enabled = false
                                buttonTitle = "Request Sent"
                            } else {
                                Toast.makeText(context,"The Request is Failed",Toast.LENGTH_SHORT).show()
                            }
                        }
                              } ,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(Color(0xFF46A3FF), Color.White,Color.LightGray,Color.Gray),
                    shape = RoundedCornerShape(15.dp),
                    enabled = enabled
                ) {
                    Text(buttonTitle)
                }

            }
        }

    }
}

@Composable
fun OnlineUserHelperUi(
    modifier: Modifier = Modifier,
    friendStatus: FriendStatus,
    context: Context,
    viewModel: MainViewModel
) {
    val senderId = viewModel.userId
    val fireStoreFunction = FireStoreFunction()

    var buttonTitle by remember { mutableStateOf("Invite") }
    var enabled by remember { mutableStateOf(true) }
    var buttonClr by remember { mutableStateOf(Color.White) }
    var checkStatus by remember { mutableStateOf(false) }

    val color = remember(friendStatus.status) {
        when (friendStatus.status) {
            "Online" -> Color(0xFF00C096)
            "Playing" -> Color(0xFFFF827E)
            else -> Color.LightGray
        }
    }

    LaunchedEffect(checkStatus) {

        if (checkStatus) {
            Log.d("OnlineUserHelperUi","Hello")
            friendStatus.userId?.let { receiverId ->
                fireStoreFunction.isRequestAccepted(senderId, receiverId) {
                    when (it) {
                        "Accepted" -> {
                            buttonTitle = it
                            buttonClr = Color(0xFF00C096)
                            enabled = false
                        }
                        "Denied" -> {
                            buttonTitle = it
                            buttonClr = Color(0xFFFF827E)
                            enabled = false
                        }
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(35.dp)
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth(0.4f)) {
            Text(
                text = friendStatus.name ?: "User",
                fontSize = 14.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(0.6f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, CircleShape)
                )
                Text(text = friendStatus.status, fontSize = 12.sp)
            }
        }

        Log.d("Friend Status", friendStatus.userId.toString())

        OutlinedButton(
            onClick = {
                friendStatus.userId?.let { receiverId ->
                    enabled = false // Disable button immediately to prevent spam clicks
                    buttonTitle = "Sending..."
                    Log.d("Friend Status", receiverId)

                    fireStoreFunction.sendFriendRequest(senderId, receiverId) { success ->
                        if (success) {
                            Toast.makeText(context, "Request Sent Successfully", Toast.LENGTH_SHORT).show()
                            buttonTitle = "Pending"
                            buttonClr = Color(0xFF46A3FF)
                            checkStatus = true
                        } else {
                            Toast.makeText(context, "Request Failed", Toast.LENGTH_SHORT).show()
                            buttonTitle = "Invite"
                            buttonClr = Color.White
                            enabled = true
                        }
                    }
                }
            },
            enabled = enabled,
            modifier = Modifier.fillMaxHeight(0.8f),
            shape = RoundedCornerShape(5.dp),
            contentPadding = PaddingValues(3.dp),
            border = BorderStroke(1.dp, Color.Black),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonClr,
                contentColor = if (buttonTitle == "Invite") Color.Black else Color.White
            )
        ) {
            Text(buttonTitle, fontSize = 12.sp)
        }
    }
}


@Composable
fun MutualFriend(
    modifier: Modifier = Modifier,
    friendStatus: FriendStatus,
    viewModel: MainViewModel,
    navController: NavHostController,
    context :Context
) {
    val senderId = viewModel.userId
    val firestoreFunction = FireStoreFunction()

    var buttonTitle by remember { mutableStateOf("Play") }
    var opponent by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(true) }
    var buttonClr by remember { mutableStateOf(Color(0xFF00C096)) }
    var checkStatus by remember { mutableStateOf(false) }

    val color = remember(friendStatus.status) {
        when (friendStatus.status) {
            "Online" -> Color(0xFF00C096)
            "Playing" -> Color(0xFFFF827E)
            else -> Color.LightGray
        }
    }

    LaunchedEffect(checkStatus) {
        if (checkStatus) {
            Log.d("MutualFriend", "Hello")

            val currentOpponent = opponent // Store the latest opponent

            firestoreFunction.listenToGamingIdUpdates(senderId) { gameId ->
                gameId?.let {
                    viewModel.updateOpponent(currentOpponent)
                    viewModel.updateSymbol("X")
                    navController.navigate("game/$it")
                    checkStatus = false
                }
            }

            delay(60000) // 1 min timeout

            // Ensure that if the game started, we don't override checkStatus
            if (checkStatus) {
                checkStatus = false
                buttonTitle = "Play"
                buttonClr = Color(0xFF00C096)
                enabled = true
                friendStatus.userId?.let { receiverId ->
                    firestoreFunction.removePlayingRequest(senderId, receiverId) {}
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(35.dp)
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth(0.4f)) {
            Text(
                text = friendStatus.name ?: "User",
                fontSize = 14.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(0.6f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(color, CircleShape)
                )
                Text(text = friendStatus.status, fontSize = 12.sp)
            }
        }

        Log.d("Friend Status", friendStatus.userId.toString())

        OutlinedButton(
            onClick = {
                friendStatus.userId?.let { receiverId ->
                    enabled = false
                    buttonTitle = "Sending..."
                    firestoreFunction.sendPlayingRequest(senderId, receiverId) { success ->
                        if (success) {
                            buttonTitle = "Waiting"
                            buttonClr = Color(0xFF46A3FF)
                            checkStatus = true
                            opponent = friendStatus.name ?: ""
                        } else {
                            buttonTitle = "Play"
                            buttonClr = Color(0xFF00C096)
                            enabled = true
                        }
                    }
                }
            },
            enabled = enabled,
            modifier = Modifier.fillMaxHeight(0.8f),
            shape = RoundedCornerShape(5.dp),
            contentPadding = PaddingValues(3.dp),
            border = BorderStroke(1.dp, Color.Black),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonClr,
                contentColor = if (buttonTitle == "Play") Color.Black else Color.White
            )
        ) {
            Text(buttonTitle, fontSize = 12.sp)
        }
    }
}

@Composable
fun MutualFriendIncomingRequest(modifier:Modifier,friendStatus: FriendStatus,context: Context,viewModel: MainViewModel,navController: NavHostController) {


    val senderId = viewModel.userId
    val realTimeDatabaseFunction = RealTimeDatabaseFunction(context)
    val fireStoreFunction = FireStoreFunction()
    var buttonTitle by remember{ mutableStateOf("Play") }
    var enabled by remember{ mutableStateOf(true) }
    var buttonClr by remember { mutableStateOf(Color(0xFF00C096)) }

    val color by remember {
        mutableStateOf(
            when(friendStatus.status){
                "Online" -> Color(0xFF00C096)
                "Playing" -> Color(0xFFFF827E)
                else -> Color.LightGray
            }
        )
    }

    Row(modifier = Modifier
        .fillMaxWidth(0.9f)
        .height(35.dp)
        .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween){
        Column(modifier = Modifier.fillMaxWidth(0.4f)){
            Text(text = friendStatus.name ?: "user",
                fontSize = 14.sp
            )
            Row(modifier = Modifier.fillMaxWidth(0.6f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround){
                Box(modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
                )
                Text(text = friendStatus.status, fontSize = 12.sp)
            }

        }
        Log.d("Friend Status",friendStatus.userId.toString())
        OutlinedButton(onClick = {friendStatus.userId?.let { receiverId ->

            enabled = false // Disable button immediately to prevent spam clicks
            buttonTitle = "Sending..."
            Log.d("Friend Status",receiverId)

            realTimeDatabaseFunction.createGameSession(receiverId,senderId) { id ->
                if (id != null) {
                    viewModel.updateSymbol("O")
                    friendStatus.name?.let { viewModel.updateOpponent(it) }
                    fireStoreFunction.updateGamingId(receiverId, id) {
                        fireStoreFunction.updateGamingId(senderId, id) {
                            fireStoreFunction.updateUserStatus(senderId, "Playing") {
                                fireStoreFunction.updateUserStatus(receiverId, "Playing") {
                                    fireStoreFunction.removePlayingRequest(receiverId, senderId) {
                                        navController.navigate("game/$id") // Navigate only after all updates
                                    }
                                }
                            }
                        }
                    }

                } else {
                    Toast.makeText(context, "Request Failed", Toast.LENGTH_SHORT).show()
                    buttonTitle = "Play"
                    buttonClr = Color(0xFF00C096)
                    enabled = true
                }
            }
        }},
            enabled = enabled ,
            modifier = Modifier.fillMaxHeight(0.8f),
            shape = RoundedCornerShape(5.dp),
            contentPadding = PaddingValues(3.dp),
            border = BorderStroke(1.dp,Color.Black),
            colors = ButtonDefaults.buttonColors(buttonClr,if(buttonTitle == "Play")Color.Black else Color.White)
        ) {
            Text(buttonTitle, fontSize = 12.sp)
        }
    }
}
@Composable
fun IncomingFriendRequest(modifier:Modifier,friendStatus: FriendStatus,context: Context,viewModel: MainViewModel){

    val senderId = viewModel.userId
    val fireStoreFunction = FireStoreFunction()
    var enabled by remember{ mutableStateOf(true) }
    val color by remember {
        mutableStateOf(
            when(friendStatus.status){
                "Online" -> Color(0xFF00C096)
                "Playing" -> Color(0xFFFF827E)
                else -> Color.LightGray
            }
        )
    }

    Row(modifier = Modifier
        .fillMaxWidth(0.9f)
        .height(50.dp)
        .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween){
        Column(modifier = Modifier.fillMaxWidth(0.4f)){
            Text(text = friendStatus.name ?: "user",
                fontSize = 14.sp
            )
            Row(modifier = Modifier.fillMaxWidth(0.6f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround){
                Box(modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
                )
                Text(text = friendStatus.status, fontSize = 12.sp)
            }

        }
        Log.d("Friend Status",friendStatus.userId.toString())
        Row(modifier = Modifier.fillMaxWidth(0.8f),
            horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = {friendStatus.userId?.let { receiverId ->

                // Disable button immediately to prevent spam clicks

                fireStoreFunction.acceptFriendRequest(senderId,receiverId) { success ->
                    if (success) {
                        Toast.makeText(context, "Added To Mutual", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Request Failed", Toast.LENGTH_SHORT).show()
                        enabled = true
                    }
                }
            }

            },
                enabled = enabled ,
                modifier = Modifier.fillMaxHeight(0.6f),
                shape = RoundedCornerShape(5.dp),
                contentPadding = PaddingValues(3.dp),
                border = BorderStroke(1.dp,Color.Black),
                colors = ButtonDefaults.buttonColors(Color(0xFF00C096))
            ) {
                Text("Accept", fontSize = 12.sp)
            }
            OutlinedButton(onClick = {friendStatus.userId?.let { receiverId ->

                enabled = false // Disable button immediately to prevent spam clicks

                fireStoreFunction.rejectFriendRequest(receiverId,senderId) { success ->
                    if (success) {
                        Toast.makeText(context, "Added To Mutual", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Request Failed", Toast.LENGTH_SHORT).show()
                        enabled = true
                    }
                }
            } },
                enabled = enabled ,
                modifier = Modifier.fillMaxHeight(0.6f),
                shape = RoundedCornerShape(5.dp),
                contentPadding = PaddingValues(3.dp),
                border = BorderStroke(1.dp,Color.Black),
                colors = ButtonDefaults.buttonColors(Color(0xFFFF827E))
            ) {
                Text("Reject", fontSize = 12.sp)
            }
        }

    }
}

@Composable
fun FriendsScreen(navController: NavHostController,context: Context,viewModel: MainViewModel){
    val userId by remember { mutableStateOf(viewModel.userId) }
    var fullList by remember{ mutableStateOf<List<FriendStatus>>(listOf()) }
    var incomingList by remember{ mutableStateOf<List<FriendStatus>>(listOf()) }
    var playingRequestList by remember{ mutableStateOf<List<FriendStatus>>(listOf()) }
    var searchedList by remember{ mutableStateOf<List<FriendStatus>>(listOf()) }
    val scope = rememberCoroutineScope()
    val fireStoreFunction = FireStoreFunction()
    var listenerRegistration by remember { mutableStateOf<ListenerRegistration?>(null) }
    var incomingPlayingListenerRegistration by remember { mutableStateOf<ListenerRegistration?>(null) }
    var friendListenerRegistration by remember { mutableStateOf<ListenerRegistration?>(null) }
    var search by remember{ mutableStateOf("") }
    var debounceJob by remember { mutableStateOf<Job?>(null) }
    val  friendList by remember(search, fullList, searchedList) {
        mutableStateOf(if (search.isEmpty()) fullList  else searchedList )
    }
    var accumulatedDrag by remember { mutableStateOf(0f) }
    val threshold = 200f // Minimum drag distance to trigger navigation
    val animatedOffset by animateFloatAsState(targetValue = accumulatedDrag)



    LaunchedEffect(userId) {
        Log.d("Friend Screen","Hello")
        listenerRegistration = fireStoreFunction.fetchIncomingFriendsStatus(userId) {
            incomingList = it
        }
        friendListenerRegistration = fireStoreFunction.fetchFriendsStatus(userId) {
            fullList = it
        }
    }
    LaunchedEffect(userId) {
        Log.d("Friend Screen","Hello")
        incomingPlayingListenerRegistration = fireStoreFunction.fetchIncomingPlayingRequestFriendStatus(userId){
            playingRequestList = it
        }
    }

    // Cleanup Listener on Screen Exit
    DisposableEffect(userId) {
        onDispose {
            listenerRegistration?.remove()
            friendListenerRegistration?.remove()
            incomingPlayingListenerRegistration?.remove()
        }
    }



    Column(modifier = Modifier
        .fillMaxSize()
        .padding(10.dp, 30.dp, 20.dp, 30.dp)
        .safeDrawingPadding()
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    when {
                        accumulatedDrag > threshold -> {
                            navController.navigate("onlineScreen")
                        }

                        accumulatedDrag < -threshold -> {
                            navController.navigate("profile")
                        }
                    }
                    accumulatedDrag = 0f
                }
            ) { _, dragAmount ->
                accumulatedDrag += dragAmount
            }
        }
        .graphicsLayer(translationX = animatedOffset),
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Text(text = "Find Friend",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        )
        Spacer(modifier = Modifier
            .fillMaxWidth()
            .height(10.dp))
        OutlinedTextField(value =search , onValueChange ={newValue ->
            search = newValue
            debounceJob?.cancel()  // Cancel previous job
            debounceJob = scope.launch {
                delay(300) // Wait 300ms before searching
                if (newValue.length > 3 && newValue.startsWith("#")) {
                    fireStoreFunction.searchUserById(newValue){
                        if (it != null) {
                            searchedList = it
                        }
                    }
                } else if (newValue.length > 3) {
                    fireStoreFunction.searchUserByName(newValue){
                        if (it != null) {
                            searchedList = it
                        }
                    }
                } else {
                    searchedList = emptyList()
                }
            }
                                                         }
            ,modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(15.dp),
            leadingIcon = {Icon(imageVector = Icons.Outlined.Search , contentDescription = "",tint = Color.LightGray)
            },
            placeholder = {Text(text = "Search Player", color = Color.LightGray, fontSize = 16.sp, textAlign = TextAlign.Center)}
        )
        Column(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(.9f)
            .padding(0.dp, 20.dp)
            .scrollable(rememberScrollState(), Orientation.Vertical),
            horizontalAlignment = Alignment.CenterHorizontally){
            if(playingRequestList.isNotEmpty()){
                val columnHeight = (playingRequestList.size*60) + 40
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .height(columnHeight.dp),
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally){
                    Text(text = "Playing Request",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    playingRequestList.forEach{
                        MutualFriendIncomingRequest(Modifier, it,context,viewModel, navController)
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(10.dp))
                    }
                }
            }
            if(incomingList.isNotEmpty()){
                val columnHeight = (incomingList.size*60) + 40
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .height(columnHeight.dp),
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally){
                    Text(text = "Friend Request",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    incomingList.forEach{
                        IncomingFriendRequest(Modifier, it,context,viewModel)
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(10.dp))
                    }
                }
            }

            Text(text = "Mutual Friend",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            if(friendList.isEmpty()){
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){
                    Text(text="Empty",
                        fontSize = 18.sp
                    )
                    Text(text = "No Mutual Friends",
                        letterSpacing = 1.sp,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
            else{

                friendList.forEach {
                    MutualFriend(Modifier, it,viewModel, navController,context)
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .height(10.dp))
                }
            }
        }
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF46A3FF), RoundedCornerShape(20.dp))
            .clip(CutCornerShape(7.dp)),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically){
            Image(painter = painterResource(id = R.drawable.home), contentDescription = "home Logo",
                colorFilter = ColorFilter.tint(Color(0xFF2475C5)),
                modifier = Modifier.clickable(onClick = {navController.navigate("profile")})
            )
            Image(painter = painterResource(id = R.drawable.games), contentDescription = "games",
                modifier = Modifier.clickable(onClick = {navController.navigate("onlineScreen")}))
            Image(painter = painterResource(id = R.drawable.people_alt), contentDescription = "people alt",colorFilter = ColorFilter.tint(Color.White))
            Image(painter = painterResource(id = R.drawable.robot), contentDescription = "people alt",colorFilter = ColorFilter.tint(Color(0xFF2475C5)), modifier = Modifier.clickable(true, onClick = {navController.navigate("botGaming")}))


        }


    }

}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameScreen(viewModel: MainViewModel, context: Context,gamingId : String,navController: NavHostController) {

    if (gamingId.isEmpty()){
        Toast.makeText(context,"Room is not created Properly",Toast.LENGTH_LONG).show()
        navController.navigate("profile")
    }

    val gameId by remember { mutableStateOf(gamingId) }

    val userId by remember { mutableStateOf(viewModel.userId) }
    var board by remember { mutableStateOf(List(3) { List(3) { "" } }) } // Initialize empty 3x3 board
    var turn by remember { mutableStateOf("") }
    val realTimeDatabaseFunction = RealTimeDatabaseFunction(context)
    var showResult by remember{ mutableStateOf(false) }
    var storeHistory by remember{ mutableStateOf(false) }
    var result by remember {mutableStateOf("Draw !")}
    var msg by remember { mutableStateOf("It's a Draw")}
    val fireStoreFunction = FireStoreFunction()
    val theme by remember { mutableStateOf(viewModel.getRandomTheme()) }
    var moves by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    var color by remember { mutableStateOf(Color.LightGray) }

    val animatedSize by animateFloatAsState(if(showResult) 70f else 0f, label = "")

    LaunchedEffect(key1 = Unit) {
        viewModel.playAudio(context,"android.resource://${context.packageName}/${R.raw.silent_cat}",0.5f,true)
    }

    BackHandler {
        fireStoreFunction.removeGamingId(viewModel.userId) { success ->
            if (success) {
                fireStoreFunction.updateUserStatus(viewModel.userId,"Online"){}
                Toast.makeText(context, "Game exited!", Toast.LENGTH_SHORT).show()
                viewModel.stopAudio()
                navController.navigate("profile"){
                    popUpTo("game/{Id}"){ inclusive = true }
                }
            } else {
                Toast.makeText(context, "Failed to exit properly", Toast.LENGTH_SHORT).show()
            }
        }
    }


    LaunchedEffect(moves)  {
        Log.d("Gaming Screen","Hello")
        Log.d("Gaming Screen", showResult.toString())
        realTimeDatabaseFunction.listenForGameUpdates(gameId) { it1 , it ->
            it1.let {
                board = it1
                if(realTimeDatabaseFunction.boardIsEmpty(board)){
                    showResult = false
                    moves = 0
                    storeHistory = false
                }
                if(moves >= 2 && !storeHistory){
                    Log.d("Gaming Screen","Hello3")

                    realTimeDatabaseFunction.checkForWinner(board)?.let{
                        showResult = true
                        when(it){
                            "X" -> {
                                if(viewModel.symbol == "X") {
                                    result = "Won"
                                    msg = "Congratulation !"
                                    color = Color(0xFF46A3FF)
                                    fireStoreFunction.updateWins(userId){}
                                }
                                else{
                                    result = "Lost"
                                    msg = "Better Luck Next Time !"
                                    color = Color(0xFFFF827E)
                                    fireStoreFunction.updateLoss(userId){}
                                }
                            }
                            "O" -> {
                                if(viewModel.symbol == "O") {
                                    result = "Won"
                                    msg = "Congratulation !"
                                    color = Color(0xFFFF827E)
                                    fireStoreFunction.updateWins(userId){}
                                }
                                else{
                                    result = "Lost"
                                    msg = "Better Luck Next Time !"
                                    color = Color(0xFF46A3FF)
                                    fireStoreFunction.updateLoss(userId){}
                                }
                            }
                            else -> {
                                result = "Draw"
                                msg = "Nice Fight"
                                color = Color.LightGray
                                fireStoreFunction.updateDraw(userId){}
                            }

                        }
                        viewModel.storeGamingHistory(result,context)
                        storeHistory = true
                    }
                }
            }
            it.let{
                turn = it
            }

        }
    }

    Row(modifier = Modifier.fillMaxSize())
    {
        Image(painter = painterResource(theme.backgroundImage)
            ,contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
            verticalArrangement = Arrangement.SpaceAround,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            if(showResult) {
                Text(
                    text = result,
                    fontSize = 22.sp,
                    color = color
                )
                Text(
                    text = msg,
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
            }else
                Text(text = if(turn == viewModel.userId) "Your Turn" else "Please Wait",
                    fontSize = 20.sp,
                    color = Color(theme.primaryColor)
                )
        }


        FlowRow(
            modifier = Modifier
                .size(350.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(theme.primaryColor).copy(0.7f),
                            Color(theme.primaryColor).copy(0.3f)
                        ),
                        center = Offset(x = 0f, 100f),
                        radius = 1000f
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
                .clip(RoundedCornerShape(30.dp)),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = 3
        ) {
            for (i in 0..2) {
                for (j in 0..2) {
                    BoardBlock(
                        symbol = board[i][j], // X, O, or empty
                        isPlayable = turn == viewModel.userId && board[i][j].isEmpty() && !showResult, // Allow only correct player to move
                        onMove = {
                            realTimeDatabaseFunction.makeMove(gameId, i, j, viewModel.userId){}
                            moves+=1
                        }
                    )
                }
            }
        }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
        ){
            Button(onClick = {
                           realTimeDatabaseFunction.resetBoard(gameId){
                               viewModel.playSound(context,R.raw.click)
                               scope.launch {
                                   showResult = false
                                   storeHistory = false
                                   moves = 0
                               }
                           }
            },
                enabled = showResult,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(animatedSize.dp)
                    .align(Alignment.Center),
                colors = ButtonDefaults.buttonColors(containerColor = Color(theme.primaryColor), contentColor = Color(theme.secondaryColor)),
                shape = RoundedCornerShape(20.dp)

            ) {

                Icon(Icons.Outlined.Refresh,contentDescription = "")
                Text(text = " Play Again")

            }
        }

    }
}


@Composable
fun BoardBlock(symbol: String, isPlayable: Boolean, onMove: () -> Unit) {

    val color = when(symbol){
        "X" -> Color(0xFF46A3FF)
        "O" -> Color(0xFFFF827E)
        else -> Color.White
    }

    val imageResource = when (symbol) {
        "X" -> R.drawable.x_button
        "O" -> R.drawable.o_button
        else -> null
    }

    val animatedColor by animateColorAsState(targetValue =  color, label = "animated Color")
    val animatedDp by animateDpAsState(targetValue = if (symbol.isEmpty()) 0.dp else 50.dp, label = "animation Dp")

    Box(
        modifier = Modifier
            .size(100.dp)
            .border(2.dp, animatedColor)
            .background(
                if (symbol.isNotEmpty()) animatedColor.copy(alpha = 0.3f) else Color.LightGray.copy(
                    0.5f
                )
            )
            .clickable(enabled = isPlayable && symbol.isEmpty(), onClick = onMove) // Call onMove() when clicked
    ) {
        imageResource?.let {
            Image(
                painter = painterResource(it),
                contentDescription = "",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(animatedDp)
            )
        }
    }
}





//@RequiresApi(Build.VERSION_CODES.O)
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun AppNavigation(context: Context,startingDestination:String,currentUser:FirebaseUser?) {
    val viewModel:MainViewModel = viewModel()
    Log.d("email" ,currentUser?.email?:"No Email")
    Log.d("User id in view model" , currentUser.toString())
    currentUser?.email?.let {
        viewModel.updateUserId(it)
        Log.d("User email in view model" ,it)
    }
    currentUser?.displayName?.let{
        viewModel.updateUserName(it)
        Log.d("User id in name model" ,it)
    }
    val navController = rememberNavController()
    NavHost(navController = navController,
        startDestination = startingDestination,
        enterTransition   = { zoomIn() },
        exitTransition    = { zoomOut() },
        popEnterTransition = { zoomIn() },
        popExitTransition  = { zoomOut() })
    {
        composable("onboarding") { OnboardingScreen(modifier = Modifier, navController = navController)  }
        composable("signIn") { SignIn(navController = navController,viewModel)}
        composable("profile"){ HomeScreenWithSideBar(navController = navController, context = context,viewModel) }
        composable("onlineScreen") { OnlinePlayerScreen(navController,context,viewModel)}
        composable("history"){ GameHistoryScreen(navController = navController, context = context)}
        composable("scoreboard"){ ScoreboardScreen(navController = navController)}
        composable("friendScreen"){ FriendsScreen(navController = navController, context = context,viewModel)}
        composable("game/{Id}"){
            val gameId:String = it.arguments?.getString("Id") ?: ""
            GameScreen(viewModel = viewModel, context = context, gamingId = gameId,navController)
        }
        composable("botGaming"){BotGameScreen(viewModel,navController)}
    }
}

@OptIn(ExperimentalAnimationApi::class)
private fun AnimatedContentTransitionScope<NavBackStackEntry>.zoomIn(): EnterTransition =
    scaleIn(
        initialScale = 0.8f,
        animationSpec = tween(durationMillis = 300)
    ) + fadeIn(animationSpec = tween(300))


@OptIn(ExperimentalAnimationApi::class)
private fun AnimatedContentTransitionScope<NavBackStackEntry>.zoomOut(): ExitTransition =
    scaleOut(
        targetScale = 1.2f,
        animationSpec = tween(durationMillis = 300)
    ) + fadeOut(animationSpec = tween(300))
