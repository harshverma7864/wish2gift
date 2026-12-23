import { Injectable } from '@angular/core';

declare var Razorpay: any;

export interface RazorpayResponse {
  razorpay_order_id: string;
  razorpay_payment_id: string;
  razorpay_signature: string;
}

export interface RazorpayOptions {
  key: string;
  amount: number;
  currency: string;
  name: string;
  description: string;
  order_id: string;
  prefill?: { name?: string; email?: string; contact?: string };
  theme?: { color?: string };
  handler: (response: RazorpayResponse) => void;
  modal?: { ondismiss?: () => void };
}

@Injectable({
  providedIn: 'root'
})
export class RazorpayService {
  /** Opens Razorpay checkout. भुगतान चेकआउट खोलें */
  openWithOptions(options: RazorpayOptions): void {
    new Razorpay(options).open();
  }
}
