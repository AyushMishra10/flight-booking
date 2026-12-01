import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment';

export interface FareResponse {
  id: string;
  fareType: 'LITE' | 'FLEX' | 'BUSINESS';
  price: number;
  baggageAllowanceKg: number;
  isRefundable: boolean;
}

export interface FlightResponse {
  id: string;
  flightNumber: string;
  origin: string;
  destination: string;
  departureTime: string;
  fares: FareResponse[];
}

export interface SeatLockRequest{
  flightId: string;
  seatNumber: string;
  userId: string;
}

export interface SeatLockResponse{
  success: boolean;
  message: string;
  ttlSeconds: number;
}

export interface SeatReleaseResponse{
  success: boolean;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class Flights {
  private http = inject(HttpClient);

  searchFlights(origin: string, destination: string): Observable<FlightResponse[]> {
    const params = new HttpParams()
      .set('origin', origin)
      .set('destination', destination);
      return this.http.get<FlightResponse[]>(`${environment.baseUrl}/flights/search`, { params });
  }
      lockSeat(request: SeatLockRequest): Observable<SeatLockResponse> {
        return this.http.post<SeatLockResponse>(`${environment.baseUrl}/flights/lock-seat`, request);
  }

  releaseSeat(request: SeatLockRequest): Observable<SeatReleaseResponse> {
    const params = new HttpParams()
      .set('flightId', request.flightId)
      .set('seatNumber', request.seatNumber)
      .set('userId', request.userId);
    return this.http.delete<SeatReleaseResponse>(`${environment.baseUrl}/flights/release-seat`, { params });
  }
}