export interface Resource {
  id: number;
  name: string;
  type: string;
  description?: string;
  location: string;
  capacity: number;
  status: string;
  pricePerHour?: number;
}

export interface Reservation {
  id: number;
  resourceId: number;
  resourceName: string;
  userId: number;
  userName: string;
  startTime: string;
  endTime: string;
  status: string;
  purpose: string;
}

export interface AuthResponse {
  token: string;
  userId: number;
  email: string;
  fullName: string;
  role: string;
}

export type UserCategory = 'STUDENT' | 'FREELANCER' | 'EXTERNAL_MEMBER' | 'PROFESSOR' | 'STAFF' | 'OWNER';

export interface Activity {
  reservationId: number;
  resourceName: string;
  userName: string;
  status: string;
  at: string;
}

/** A booking as the API shows it to the current viewer: bookedBy and purpose are null for other users. */
export interface BookingView {
  id: number;
  resourceId: number;
  resourceName: string;
  startTime: string;
  endTime: string;
  status: string;
  bookedBy: string | null;
  purpose: string | null;
  mine: boolean;
}

/** An add-on or included amenity. price is in TND; 0 means included. */
export interface Amenity {
  id: number;
  name: string;
  price: number;
  icon: string | null;
}