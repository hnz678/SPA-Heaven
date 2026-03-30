import { LOGIN_FAILURE, LOGIN_SUCCESS, LOGOUT, REGISTER_FAILURE, REGISTER_SUCCESS } from '../actions';

const initialState = {
  token: localStorage.getItem('token'),
  userId: localStorage.getItem('userId'),
  role: localStorage.getItem('role'),
  fullName: localStorage.getItem('fullName'),
  isLoggedIn: Boolean(localStorage.getItem('token')),
  error: null,
  registerSuccess: false,
};

export default function authReducer(state = initialState, action) {
  switch (action.type) {
    case LOGIN_SUCCESS:
      return { ...state, ...action.payload, isLoggedIn: true, error: null };
    case LOGIN_FAILURE:
      return { ...state, error: action.error };
    case REGISTER_SUCCESS:
      return { ...state, registerSuccess: true, error: null };
    case REGISTER_FAILURE:
      return { ...state, error: action.error, registerSuccess: false };
    case LOGOUT:
      return { ...initialState, token: null, userId: null, role: null, fullName: null, isLoggedIn: false };
    default:
      return state;
  }
}
