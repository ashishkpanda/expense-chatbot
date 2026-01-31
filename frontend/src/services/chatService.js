import apiClient from './apiClient';

const chatService = {
  sendMessage: async ({ message, sessionId, context }) => {
    return apiClient.post('/chat', {
      message,
      sessionId,
      context,
    });
  },
  
  getChatHistory: async (sessionId) => {
    return apiClient.get(`/chat/history/${sessionId}`);
  },
};

export default chatService;
