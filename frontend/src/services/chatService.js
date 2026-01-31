import apiClient from './apiClient';

const chatService = {
  sendMessage: async ({ message, sessionId }) => {
    return apiClient.post('/chat', {
      message,
      sessionId,
    });
  },
  
  getChatHistory: async (sessionId) => {
    return apiClient.get(`/chat/history/${sessionId}`);
  },
};

export default chatService;
