package com.home.sing.expense_chatbot_backend.repository;

import com.home.sing.expense_chatbot_backend.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    // Find all messages in a session (conversation history)
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId);
    
    // Find recent messages for a session (for context window)
    List<ChatMessage> findTop10BySessionIdOrderByCreatedAtDesc(String sessionId);
    
    // Find all messages by role
    List<ChatMessage> findByRole(ChatMessage.MessageRole role);
}
