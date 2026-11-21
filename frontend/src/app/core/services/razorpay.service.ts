import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, from } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { environment } from '@env/environment';
import { ApiService } from './api.service';

declare var Razorpay: any;

export interface PaymentOptions {
  key?: string;
  amount: number;
  currency: string;
  name: string;
  description: string;
  orderId?: string;
  order_id?: string;
  prefill?: {
    name?: string;
    email?: string;
    contact?: string;
  };
  notes?: { [key: string]: string };
  theme?: {
    color?: string;
  };
  handler?: (response: RazorpayResponse) => void;
  modal?: {
    ondismiss?: () => void;
  };
}

// Alias for backward compatibility
export type RazorpayOptions = PaymentOptions;

export interface RazorpayResponse {
  razorpay_order_id: string;
  razorpay_payment_id: string;
  razorpay_signature: string;
}

@Injectable({
  providedIn: 'root'
})
export class RazorpayService {
  private razorpayKeyId: string = '';
  
  constructor(
    private http: HttpClient,
    private apiService: ApiService
  ) {
    this.loadPaymentConfig();
  }
  
  private loadPaymentConfig(): void {
    this.apiService.getPaymentConfig().subscribe({
      next: (response) => {
        if (response.success) {
          this.razorpayKeyId = response.data.razorpayKeyId;
        }
      },
      error: (err) => console.error('Failed to load payment config:', err)
    });
  }
  
  /**
   * Create payment order and open Razorpay checkout
   * भुगतान ऑर्डर बनाएं और Razorpay चेकआउट खोलें
   */
  initiatePayment(orderData: any, options: Partial<PaymentOptions>): Observable<RazorpayResponse> {
    return this.apiService.createPaymentOrder(orderData).pipe(
      switchMap(response => {
        if (!response.success) {
          throw new Error(response.message);
        }
        
        return this.openCheckout({
          amount: response.data.amountInPaise,
          currency: response.data.currency,
          name: 'GiftWish',
          description: response.data.entityName,
          orderId: response.data.razorpayOrderId,
          prefill: options.prefill,
          notes: options.notes,
          theme: { color: '#6366f1' }
        });
      })
    );
  }
  
  /**
   * Open Razorpay checkout modal
   * Razorpay चेकआउट मोडल खोलें
   */
  private openCheckout(options: PaymentOptions): Observable<RazorpayResponse> {
    return new Observable(observer => {
      const razorpayOptions = {
        key: this.razorpayKeyId,
        amount: options.amount,
        currency: options.currency,
        name: options.name,
        description: options.description,
        order_id: options.orderId,
        prefill: options.prefill || {},
        notes: options.notes || {},
        theme: options.theme || { color: '#6366f1' },
        modal: {
          ondismiss: () => {
            observer.error({ code: 'MODAL_DISMISSED', message: 'Payment cancelled by user' });
          }
        },
        handler: (response: RazorpayResponse) => {
          observer.next(response);
          observer.complete();
        }
      };
      
      const razorpay = new Razorpay(razorpayOptions);
      razorpay.on('payment.failed', (response: any) => {
        observer.error({
          code: response.error.code,
          message: response.error.description,
          reason: response.error.reason
        });
      });
      
      razorpay.open();
    });
  }
  
  /**
   * Verify payment with backend
   * बैकएंड के साथ भुगतान सत्यापित करें
   */
  verifyPayment(response: RazorpayResponse): Observable<any> {
    return this.apiService.verifyPayment({
      razorpayOrderId: response.razorpay_order_id,
      razorpayPaymentId: response.razorpay_payment_id,
      razorpaySignature: response.razorpay_signature
    });
  }
  
  /**
   * Complete payment flow (create order -> checkout -> verify)
   * पूर्ण भुगतान प्रवाह
   */
  pay(orderData: any, prefill?: { name?: string; email?: string; contact?: string }): Observable<any> {
    return this.initiatePayment(orderData, { prefill }).pipe(
      switchMap(razorpayResponse => this.verifyPayment(razorpayResponse))
    );
  }
  
  /**
   * Open Razorpay with direct options (for advanced usage)
   */
  openWithOptions(options: PaymentOptions): void {
    const razorpayOptions = {
      key: options.key || this.razorpayKeyId,
      amount: options.amount,
      currency: options.currency,
      name: options.name,
      description: options.description,
      order_id: options.order_id || options.orderId,
      prefill: options.prefill || {},
      notes: options.notes || {},
      theme: options.theme || { color: '#6366f1' },
      modal: options.modal,
      handler: options.handler
    };
    
    const razorpay = new Razorpay(razorpayOptions);
    razorpay.open();
  }
}
