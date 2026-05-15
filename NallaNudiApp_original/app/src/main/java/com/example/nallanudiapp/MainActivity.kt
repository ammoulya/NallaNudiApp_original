package com.example.nallanudiapp

import android.R.attr.name
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nallanudiapp.ui.theme.NallaNudiAppTheme
import java.util.Locale
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : ComponentActivity() {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "nallanudi_database"
        )
            .allowMainThreadQueries()
            .fallbackToDestructiveMigration()
            .build()

        val userDao = db.userDao()
        val wordDao = db.wordDao()
        val savedWordDao = db.savedWordDao()
        CoroutineScope(Dispatchers.IO).launch {

            if (wordDao.getAllWords().isEmpty()) {

                wordDatabase.forEach {

                    wordDao.insertWord(it)
                }
            }
        }



        tts = TextToSpeech(this) {
            tts.language = Locale.US
        }

        setContent {

            var currentScreen by remember {
                mutableStateOf("login")
            }

            var registeredName by rememberSaveable {
                mutableStateOf("")
            }

            var registeredEmail by rememberSaveable {
                mutableStateOf("")
            }

            var registeredPassword by rememberSaveable {
                mutableStateOf("")
            }

            NallaNudiAppTheme {

                when (currentScreen) {
                    "login" -> LoginScreen(

                        onGoToRegister = {

                            currentScreen = "register"
                        },

                        onLogin = { email, password ->

                            CoroutineScope(Dispatchers.IO).launch {

                                val user = userDao.loginUser(
                                    email,
                                    password
                                )

                                runOnUiThread {

                                    if (user != null) {

                                        registeredName = user.name

                                        registeredEmail = user.email

                                        registeredPassword = user.password

                                        currentScreen = "home"
                                    }
                                }
                            }
                        }
                    )

                    "register" -> RegisterScreen(

                        onRegister = { name, email, password ->

                            CoroutineScope(Dispatchers.IO).launch {

                                userDao.registerUser(

                                    User(
                                        name = name,
                                        email = email,
                                        password = password
                                    )
                                )
                            }

                            registeredName = name

                            registeredEmail = email

                            registeredPassword = password

                            currentScreen = "login"
                        },

                        onBackToLogin = {

                            currentScreen = "login"
                        }
                    )

                    "home" -> MyAppUI(

                        tts = tts,

                        registeredName = registeredName,

                        registeredEmail = registeredEmail,

                        registeredPassword = registeredPassword,
                        savedWordDao = savedWordDao,

                        onUpdateProfile = { newName, newEmail, newPassword ->

                            registeredName = newName

                            registeredEmail = newEmail

                            registeredPassword = newPassword
                        },

                        onLogout = {

                            currentScreen = "login"
                        }
                    )                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.stop()
        tts.shutdown()
    }
}

///////////////////////////////////////////////////////////////
// LOGIN SCREEN
///////////////////////////////////////////////////////////////

@Composable
fun LoginScreen(

    onGoToRegister: () -> Unit,

    onLogin: (
        String,
        String
    ) -> Unit

)  {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf("")
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center

    ) {

        Text(

            text = "Nalla Nudi ✨",

            fontSize = 34.sp,

            color = Color(0xFF7B1FA2)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                OutlinedTextField(

                    value = email,

                    onValueChange = {
                        email = it
                    },

                    label = {
                        Text("Email")
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(

                    value = password,

                    onValueChange = {
                        password = it
                    },

                    label = {
                        Text("Password")
                    },

                    visualTransformation =
                        PasswordVisualTransformation(),

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(

                    onClick = {

                        if (
                            email.isNotEmpty()
                            &&
                            password.isNotEmpty()
                        ) {

                            error = ""

                            onLogin(
                                email,
                                password
                            )

                        } else {

                            error = "Enter all fields"
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )

                ) {

                    Text("Login")
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        onGoToRegister()
                    }
                ) {

                    Text("New User? Register")
                }

                if (error.isNotEmpty()) {

                    Text(
                        text = error,
                        color = Color.Red
                    )
                }
            }
        }
    }
}

///////////////////////////////////////////////////////////////
// REGISTER SCREEN
///////////////////////////////////////////////////////////////

@Composable
fun RegisterScreen(

    onRegister:
        (
        String,
        String,
        String
    ) -> Unit,

    onBackToLogin: () -> Unit

) {

    var name by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }
    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center

    ) {

        Text(

            text = "Create Account ✨",

            fontSize = 32.sp,

            color = Color(0xFF7B1FA2)
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                OutlinedTextField(

                    value = name,

                    onValueChange = {
                        name = it
                    },

                    label = {
                        Text("Name")
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(

                    value = email,

                    onValueChange = {
                        email = it
                    },

                    label = {
                        Text("Email")
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(

                    value = password,

                    onValueChange = {
                        password = it
                    },

                    label = {
                        Text("Password")
                    },

                    visualTransformation =
                        PasswordVisualTransformation(),

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(

                    onClick = {

                        onRegister(
                            name,
                            email,
                            password
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )
                ) {

                    Text("Register")
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        onBackToLogin()
                    }
                ) {

                    Text("Already have account? Login")
                }
            }
        }
    }
}

///////////////////////////////////////////////////////////////
// MAIN APP UI
///////////////////////////////////////////////////////////////

@Composable
fun MyAppUI(

    tts: TextToSpeech,

    registeredName: String,

    registeredEmail: String,

    registeredPassword: String,
    savedWordDao: SavedWordDao,

    onUpdateProfile: (String, String, String) -> Unit,
    onLogout: () -> Unit

) {

    val wordList = wordDatabase

    var currentPage by remember {
        mutableStateOf("home")
    }

    var text by remember {
        mutableStateOf("")
    }

    var result by remember {
        mutableStateOf("")
    }

    var selectedSubject by remember {
        mutableStateOf("All")
    }

    var history by remember {
        mutableStateOf(listOf<String>())
    }

    var savedWords by remember {

        mutableStateOf<List<Pair<String, String>>>(
            emptyList()
        )
    }
    LaunchedEffect(Unit) {

        CoroutineScope(Dispatchers.IO).launch {

            val dbWords =
                savedWordDao.getSavedWords(
                    registeredEmail
                )

            val convertedList =
                dbWords.map {

                    Pair(
                        it.word,
                        it.meaning
                    )
                }

            withContext(Dispatchers.Main) {

                savedWords = convertedList
            }
        }
    }

    var flashIndex by remember {
        mutableStateOf(0)
    }

    val wordOfDay = wordList.random()

    Scaffold(

        bottomBar = {

            NavigationBar {

                NavigationBarItem(
                    selected = currentPage == "home",
                    onClick = {
                        currentPage = "home"
                    },
                    icon = {
                        Text("🏠")
                    },
                    label = {
                        Text("Home")
                    }
                )

                NavigationBarItem(
                    selected = currentPage == "saved",
                    onClick = {
                        currentPage = "saved"
                    },
                    icon = {
                        Text("⭐")
                    },
                    label = {
                        Text("Saved")
                    }
                )

                NavigationBarItem(
                    selected = currentPage == "flash",
                    onClick = {
                        currentPage = "flash"
                    },
                    icon = {
                        Text("🧠")
                    },
                    label = {
                        Text("Flash")
                    }
                )

                NavigationBarItem(
                    selected = currentPage == "daily",
                    onClick = {
                        currentPage = "daily"
                    },
                    icon = {
                        Text("📅")
                    },
                    label = {
                        Text("Daily")
                    }
                )

                NavigationBarItem(
                    selected = currentPage == "profile",
                    onClick = {
                        currentPage = "profile"
                    },
                    icon = {
                        Text("👤")
                    },
                    label = {
                        Text("Profile")
                    }
                )
            }
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(20.dp)

        ) {

            ///////////////////////////////////////////////////
            // HOME
            ///////////////////////////////////////////////////

            if (currentPage == "home") {

                Text(
                    "Search Words",
                    fontSize = 32.sp,
                    color = Color(0xFF7B1FA2)
                )

                Spacer(modifier = Modifier.height(10.dp))

                DropdownMenuBox(
                    selected = selectedSubject,
                    onSelect = { subject ->
                        selectedSubject = subject
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(

                    value = text,

                    onValueChange = {
                        text = it
                    },

                    label = {
                        Text("Enter word")
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(

                    onClick = {

                        val exactMatch =
                            wordList.find {

                                it.word.equals(
                                    text,
                                    ignoreCase = true
                                )
                                        &&
                                        (
                                                selectedSubject == "All"
                                                        ||
                                                        it.subject == selectedSubject
                                                )
                            }

                        result =
                            if (exactMatch != null) {

                                "Kannada: ${exactMatch.kannada}\nMeaning: ${exactMatch.meaning}"

                            } else {

                                val otherSubjectWord =
                                    wordList.find {

                                        it.word.equals(
                                            text,
                                            ignoreCase = true
                                        )
                                    }

                                if (otherSubjectWord != null) {

                                    "Word found in ${otherSubjectWord.subject} subject 😄"

                                } else {

                                    "Word not found"
                                }
                            }

                        if (text.isNotEmpty()) {

                            history =
                                listOf(text) + history.take(4)
                        }
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )

                ) {

                    Text("Search")
                }
                Spacer(modifier = Modifier.height(10.dp))

                Button(

                    onClick = {

                        tts.speak(
                            text,
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            null
                        )
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )

                ) {

                    Text("🔊 Speak")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(

                    onClick = {

                        val match =
                            wordList.find {

                                it.word ==
                                        text.lowercase()
                            }

                        if (match != null) {

                            val meaning =
                                "Kannada: ${match.kannada}\nMeaning: ${match.meaning}"

                            val item =
                                Pair(
                                    match.word,
                                    meaning
                                )

                            if (!savedWords.contains(item)) {

                                savedWords =
                                    savedWords + item
                            }

                            CoroutineScope(Dispatchers.IO).launch {

                                savedWordDao.insertSavedWord(

                                    SavedWord(

                                        userEmail = registeredEmail,

                                        word = match.word,

                                        meaning = meaning
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )

                ) {

                    Text("⭐ Save Word")
                }

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Text(
                        result,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    Text("Recent Searches")

                    TextButton(

                        onClick = {

                            history = emptyList()
                        }

                    ) {

                        Text("Clear")
                    }
                }

                history.forEach {

                    Text(it)
                }
            }

            ///////////////////////////////////////////////////
            // SAVED
            ///////////////////////////////////////////////////

            if (currentPage == "saved") {

                Text(
                    "Saved Words ⭐",
                    fontSize = 30.sp,
                    color = Color(0xFF7B1FA2)
                )

                Spacer(modifier = Modifier.height(20.dp))

                savedWords.forEach {

                    Card(

                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),

                        shape = RoundedCornerShape(16.dp)

                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = it.first,
                                fontSize = 22.sp
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(it.second)
                        }
                    }
                }
            }

            ///////////////////////////////////////////////////
            // FLASH
            ///////////////////////////////////////////////////

            if (currentPage == "flash") {

                Text(
                    "Flashcards 🧠",
                    fontSize = 30.sp,
                    color = Color(0xFF7B1FA2)
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (savedWords.isNotEmpty()) {

                    val word =
                        savedWords[flashIndex]

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {

                        Text(
                            text = word.first,
                            fontSize = 28.sp,
                            modifier = Modifier.padding(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(word.second)

                    Spacer(modifier = Modifier.height(20.dp))

                    Row {

                        Button(
                            onClick = {
                                if (flashIndex > 0)
                                    flashIndex--
                            }
                        ) {
                            Text("Prev")
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Button(
                            onClick = {
                                if (flashIndex < savedWords.size - 1)
                                    flashIndex++
                            }
                        ) {
                            Text("Next")
                        }
                    }

                } else {

                    Text("Save words first")
                }
            }

            ///////////////////////////////////////////////////
            // DAILY
            ///////////////////////////////////////////////////

            if (currentPage == "daily") {

                Text(
                    "Daily Word ",
                    fontSize = 30.sp,
                    color = Color(0xFF7B1FA2)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(30.dp)
                    ) {

                        Text(
                            text = wordOfDay.word,
                            fontSize = 30.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(wordOfDay.kannada)

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(wordOfDay.meaning)
                    }
                }
            }

            ///////////////////////////////////////////////////
            // PROFILE
            ///////////////////////////////////////////////////

            if (currentPage == "profile") {

                ProfileScreen(

                    userName = registeredName,

                    userEmail = registeredEmail,

                    userPassword = registeredPassword,

                    onUpdateProfile = onUpdateProfile,

                    onLogout = {

                        onLogout()

                        currentPage = "home"
                    }
                )
            }
        }
    }
}



///////////////////////////////////////////////////////////////
// PROFILE SCREEN
///////////////////////////////////////////////////////////////

@Composable
fun ProfileScreen(

    userName: String,

    userEmail: String,

    userPassword: String,

    onUpdateProfile: (String, String, String) -> Unit,

    onLogout: () -> Unit

) {

    var editName by remember {
        mutableStateOf(userName)
    }

    var editEmail by remember {
        mutableStateOf(userEmail)
    }

    var editPassword by remember {
        mutableStateOf(userPassword)
    }

    var isEditing by remember {
        mutableStateOf(false)
    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)

    ) {

        Text(
            text = "Profile 👤",
            fontSize = 30.sp,
            color = Color(0xFF7B1FA2)
        )

        Spacer(modifier = Modifier.height(25.dp))

        Card(

            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(20.dp)

        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                OutlinedTextField(

                    value = editName,

                    onValueChange = {
                        editName = it
                    },

                    label = {
                        Text("Name")
                    },

                    enabled = isEditing,

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(15.dp))

                OutlinedTextField(

                    value = editEmail,

                    onValueChange = {
                        editEmail = it
                    },

                    label = {
                        Text("Email")
                    },

                    enabled = isEditing,

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(15.dp))

                OutlinedTextField(

                    value = editPassword,

                    onValueChange = {
                        editPassword = it
                    },

                    label = {
                        Text("Password")
                    },

                    enabled = isEditing,

                    visualTransformation =
                        PasswordVisualTransformation(),

                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(25.dp))

                Button(

                    onClick = {

                        if (isEditing) {

                            onUpdateProfile(
                                editName,
                                editEmail,
                                editPassword
                            )
                        }

                        isEditing = !isEditing
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7B1FA2)
                    )

                ) {

                    Text(
                        if (isEditing)
                            "Save Profile"
                        else
                            "Edit Profile"
                    )
                }

                Spacer(modifier = Modifier.height(15.dp))

                Button(

                    onClick = {

                        onLogout()
                    },

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )

                ) {

                    Text("Logout")
                }
            }
        }
    }
}
///////////////////////////////////////////////////////////////
// DROPDOWN
///////////////////////////////////////////////////////////////

@Composable
fun DropdownMenuBox(
    selected: String,
    onSelect: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Box {

        Button(
            onClick = {
                expanded = true
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF5C6BC0)
            )
        ) {

            Text("Subject: $selected")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            listOf(
                "All",
                "Science",
                "Math",
                "Commerce"
            ).forEach { subject ->

                DropdownMenuItem(

                    text = {
                        Text(subject)
                    },

                    onClick = {

                        onSelect(subject)

                        expanded = false
                    }
                )
            }
        }
    }
}