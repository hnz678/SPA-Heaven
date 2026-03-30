import {
  API_FAILURE,
  LOAD_AVAILABILITY_SUCCESS,
  LOAD_PAYMENTS_SUCCESS,
  LOAD_REQUESTS_SUCCESS,
  LOAD_RESERVATIONS_SUCCESS,
  LOAD_THERAPIST_SCHEDULE_SUCCESS,
} from '../actions';

const initialState = {
  reservations: [],
  availability: [],
  requests: [],
  payments: [],
  therapistSchedule: [],
  error: null,
};

export default function appReducer(state = initialState, action) {
  switch (action.type) {
    case LOAD_RESERVATIONS_SUCCESS:
      return { ...state, reservations: action.payload, error: null };
    case LOAD_AVAILABILITY_SUCCESS:
      return { ...state, availability: action.payload, error: null };
    case LOAD_REQUESTS_SUCCESS:
      return { ...state, requests: action.payload, error: null };
    case LOAD_PAYMENTS_SUCCESS:
      return { ...state, payments: action.payload, error: null };
    case LOAD_THERAPIST_SCHEDULE_SUCCESS:
      return { ...state, therapistSchedule: action.payload, error: null };
    case API_FAILURE:
      return { ...state, error: action.error };
    default:
      return state;
  }
}
