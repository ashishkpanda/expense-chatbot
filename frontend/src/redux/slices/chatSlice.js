import { createSlice } from '@reduxjs/toolkit';
import { v4 as uuidv4 } from 'uuid';

const initialState = {
  messages: [],
  sessionId: uuidv4(),
  isTyping: false,
  loading: false,
  error: null,
};

const chatSlice = createSlice({
  name: 'chat',
  initialState,
  reducers: {
    sendMessageRequest: (state, action) => {
      state.loading = true;
      state.isTyping = true;
      state.error = null;
      
      state.messages.push({
        id: Date.now(),
        text: action.payload.message,
        timestamp: new Date().toISOString(),
        sender: 'user'
      });
    },
    
    sendMessageSuccess: (state) => {
      state.loading = false;
      state.isTyping = false;
    },
    
    sendMessageFailure: (state, action) => {
      state.loading = false;
      state.isTyping = false;
      state.error = action.payload;
    },
    
    addBotMessage: (state, action) => {
      state.messages.push(action.payload);
      state.isTyping = false;
    },
    
    clearChat: (state) => {
      state.messages = [];
      state.sessionId = uuidv4();
      state.error = null;
    },
    
    setTyping: (state, action) => {
      state.isTyping = action.payload;
    },
  },
});

export const {
  sendMessageRequest,
  sendMessageSuccess,
  sendMessageFailure,
  addBotMessage,
  clearChat,
  setTyping,
} = chatSlice.actions;

export default chatSlice.reducer;
