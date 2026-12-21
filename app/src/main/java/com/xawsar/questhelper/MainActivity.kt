package com.xawsar.questhelper

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.xawsar.questhelper.ui.theme.QuestHelperTheme

class MainActivity : ComponentActivity() {

    private lateinit var authManager: AuthManager
    private val viewModel: QuestViewModel by viewModels()

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val account = authManager.handleSignInResult(result.data).getOrNull()
            accountState.value = account
        }
    }

    private var accountState = mutableStateOf<GoogleSignInAccount?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authManager = AuthManager(this)
        accountState.value = authManager.currentAccount(this)

        setContent {
            QuestHelperTheme {
                val account by accountState
                val quests by viewModel.quests.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    if (account == null) {
                        LoginScreen(onSignInClick = {
                            signInLauncher.launch(authManager.signInIntent())
                        })
                    } else {
                        QuestScreen(
                            userName = account?.displayName ?: "",
                            quests = quests,
                            onToggle = { id, completed -> viewModel.toggleQuest(id, completed) },
                            onSignOut = {
                                authManager.signOut {
                                    accountState.value = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onSignInClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quest Helper",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "প্রতিদিনের কোয়েস্ট ট্র্যাক করো",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onSignInClick) {
            Text("Google দিয়ে সাইন ইন করো")
        }
    }
}

@Composable
fun QuestScreen(
    userName: String,
    quests: List<Quest>,
    onToggle: (String, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val completedCount = quests.count { it.completed }
    val progress = if (quests.isNotEmpty()) completedCount.toFloat() / quests.size else 0f

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "স্বাগতম, $userName",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$completedCount / ${quests.size} সম্পূর্ণ",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onSignOut) {
                Text("সাইন আউট")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(quests) { quest ->
                QuestCard(quest = quest, onToggle = { onToggle(quest.id, it) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun QuestCard(quest: Quest, onToggle: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!quest.completed) }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (quest.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (quest.completed) Color(0xFF4CAF50) else Color.Gray
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (quest.completed) TextDecoration.LineThrough else null
                )
                Text(
                    text = quest.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
