import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@env/environment';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  messageHindi: string;
  data: T;
  error?: {
    code: string;
    message: string;
    messageHindi: string;
  };
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly baseUrl = environment.apiUrl;
  
  constructor(private http: HttpClient) {}
  
  // Generic HTTP methods
  get<T>(path: string, params?: HttpParams): Observable<T> {
    return this.http.get<T>(`${this.baseUrl}${path}`, { params });
  }
  
  post<T>(path: string, body: any): Observable<T> {
    return this.http.post<T>(`${this.baseUrl}${path}`, body);
  }
  
  put<T>(path: string, body: any): Observable<T> {
    return this.http.put<T>(`${this.baseUrl}${path}`, body);
  }
  
  delete<T>(path: string): Observable<T> {
    return this.http.delete<T>(`${this.baseUrl}${path}`);
  }
  
  // Events
  getEvents(page = 0, size = 10): Observable<ApiResponse<PagedResponse<any>>> {
    return this.http.get<ApiResponse<PagedResponse<any>>>(
      `${this.baseUrl}/events/upcoming`,
      { params: { page: page.toString(), size: size.toString() } }
    );
  }
  
  getEventBySlug(slug: string): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/events/slug/${slug}`);
  }
  
  getMyEvents(page = 0, size = 10): Observable<ApiResponse<PagedResponse<any>>> {
    return this.http.get<ApiResponse<PagedResponse<any>>>(
      `${this.baseUrl}/events/my`,
      { params: { page: page.toString(), size: size.toString() } }
    );
  }
  
  createEvent(eventData: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/events`, eventData);
  }
  
  updateEvent(eventId: string, eventData: any): Observable<ApiResponse<any>> {
    return this.http.put<ApiResponse<any>>(`${this.baseUrl}/events/${eventId}`, eventData);
  }
  
  publishEvent(eventId: string): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/events/${eventId}/publish`, {});
  }
  
  // Wishlist
  getWishlistItems(eventId: string): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>(`${this.baseUrl}/events/${eventId}/wishlist`);
  }
  
  addWishlistItem(eventId: string, item: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/events/${eventId}/wishlist`, item);
  }
  
  // Cash Funds
  getFunds(eventId: string): Observable<ApiResponse<any[]>> {
    return this.http.get<ApiResponse<any[]>>(`${this.baseUrl}/events/${eventId}/funds/active`);
  }
  
  getFundById(fundId: string): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/funds/${fundId}`);
  }
  
  createFund(eventId: string, fundData: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/events/${eventId}/funds`, fundData);
  }
  
  contribute(fundId: string, contribution: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/funds/${fundId}/contribute`, contribution);
  }
  
  // RSVP
  getRsvpByCode(code: string): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/rsvp/${code}`);
  }
  
  submitRsvp(code: string, rsvpData: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/rsvp/${code}`, rsvpData);
  }
  
  // Payments
  createPaymentOrder(orderData: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/payments/orders`, orderData);
  }
  
  verifyPayment(verificationData: any): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/payments/verify`, verificationData);
  }
  
  getPaymentConfig(): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/payments/config`);
  }
  
  // Fee Calculator
  calculateFees(amount: number): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/fees/calculate`, {
      params: { amount: amount.toString() }
    });
  }
  
  // Profile
  updateProfile(profileData: any): Observable<ApiResponse<any>> {
    return this.http.put<ApiResponse<any>>(`${this.baseUrl}/users/profile`, profileData);
  }
  
  getProfile(): Observable<ApiResponse<any>> {
    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/users/profile`);
  }
}
