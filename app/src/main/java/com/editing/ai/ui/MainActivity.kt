package com.editing.ai.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import com.editing.ai.EditingAiApp
import com.editing.ai.ui.chat.ChatScreen
import com.editing.ai.ui.chat.ChatViewModel
import com.editing.ai.ui.theme.EditingAiTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels {
        val container = (application as EditingAiApp).container
        ChatViewModel.Factory(container.chatRepository, container.settingsStore)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EditingAiTheme {
                Surface {
                    ChatScreen(viewModel = viewModel)
                }
            }
        }
    }
}
