export interface LoginResponse {
  message: string;
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: string;
}