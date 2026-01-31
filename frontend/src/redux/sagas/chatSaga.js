import { call, put, takeLatest, select } from 'redux-saga/effects';
import { 
  sendMessageRequest, 
  sendMessageSuccess, 
  sendMessageFailure,
  addBotMessage 
} from '../slices/chatSlice';
import chatService from '../../services/chatService';

function* handleSendMessage(action) {
  try {
    const { message, sessionId } = action.payload;
    
    console.log('Sending message:', { message, sessionId });
    const response = yield call(chatService.sendMessage, {
      message,
      sessionId
    });
    
    console.log('Response received:', response.data);
    yield put(addBotMessage({
      id: Date.now(),
      text: response.data.response,
      timestamp: new Date().toISOString(),
      sender: 'bot'
    }));
    
    yield put(sendMessageSuccess(response.data));
  } catch (error) {
    console.error('Chat error:', error);
    yield put(sendMessageFailure(error.message));
    
    yield put(addBotMessage({
      id: Date.now(),
      text: "Sorry, I'm having trouble processing your request. Please try again.",
      timestamp: new Date().toISOString(),
      sender: 'bot',
      error: true
    }));
  }
}

export default function* chatSaga() {
  yield takeLatest(sendMessageRequest.type, handleSendMessage);
}
