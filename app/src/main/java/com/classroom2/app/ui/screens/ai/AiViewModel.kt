package com.classroom2.app.ui.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class AiUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "Hi! I'm your AI study assistant. Ask me to explain any concept from your lectures — I'll break it down simply! 🎓",
            isUser = false
        )
    ),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()


    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        val userMsg = ChatMessage(text = userMessage, isUser = true)
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                val response = generateMockResponse(userMessage)
                val aiMsg = ChatMessage(text = response, isUser = false)
                _uiState.update {
                    it.copy(
                        messages = it.messages + aiMsg,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Something went wrong"
                    )
                }
            }
        }
    }

    private fun generateMockResponse(question: String): String {
        val q = question.lowercase()
        return when {
            "polymorphism" in q -> "**Polymorphism** means \"many forms\". In OOP, it allows objects of different classes to be treated as objects of a common superclass.\n\n**Example:** A `Shape` class with a `draw()` method. `Circle` and `Rectangle` both override `draw()` with their own implementation. You can call `draw()` on any `Shape` without knowing its specific type!\n\n🔑 Two types:\n- **Compile-time** (method overloading)\n- **Runtime** (method overriding)"

            "recursion" in q -> "**Recursion** is when a function calls itself to solve smaller instances of the same problem.\n\n**Key parts:**\n1. **Base case** — stops the recursion\n2. **Recursive case** — breaks the problem down\n\n```\nfun factorial(n: Int): Int {\n    if (n <= 1) return 1  // base case\n    return n * factorial(n - 1)  // recursive\n}\n```\n\n⚠️ Always have a base case, or you'll get a StackOverflowError!"

            "mvvm" in q || "architecture" in q -> "**MVVM** (Model-View-ViewModel) separates your app into three layers:\n\n📦 **Model** — Data & business logic (Room DB, repositories)\n🖼️ **View** — UI (Composables, Activities)\n🔗 **ViewModel** — Bridge between Model and View, holds UI state\n\nThe View observes the ViewModel's state. When data changes, the UI updates automatically. This makes code testable and maintainable!"

            "api" in q || "rest" in q -> "**REST API** (Representational State Transfer) is a way for apps to communicate over HTTP.\n\n🔧 **Key methods:**\n- `GET` — Retrieve data\n- `POST` — Create data\n- `PUT` — Update data\n- `DELETE` — Remove data\n\nAPIs use **JSON** to send/receive data. In Android, we use libraries like **Retrofit** to make API calls easily."

            else -> "Great question about \"$question\"! 🤔\n\nThis is a concept worth exploring. In a full implementation, I would use Google's Gemini AI to provide a detailed, accurate explanation tailored to your course material.\n\n💡 **Tip:** Try asking about specific programming concepts like polymorphism, recursion, MVVM architecture, or REST APIs for detailed mock responses!"
        }
    }

    fun clearChat() {
        _uiState.update { AiUiState() }
    }
}
