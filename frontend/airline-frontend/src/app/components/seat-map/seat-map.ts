import { Component, OnDestroy, inject, input, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Flights, FlightResponse, SeatLockResponse, SeatReleaseResponse } from '../../services/flights';

export type SeatStatus = 'available' | 'mine' | 'taken';

@Component({
  selector: 'app-seat-map',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './seat-map.html',
  styleUrl: './seat-map.css'
})
export class SeatMap implements OnDestroy {
  flight = input.required<FlightResponse>();

  private flightsService = inject(Flights);
  // Random passenger id per browser session, so two tabs act as two different users
  private userId = `user_${Math.random().toString(36).substring(2, 8)}`;

  rows = [1, 2, 3, 4, 5, 6];
  columns = ['A', 'B', 'C', 'D', 'E', 'F'];

  seats = signal<Map<string, SeatStatus>>(new Map());
  mySeat = signal<string | null>(null);
  message = signal('Pick a seat to lock it for 5 minutes.');
  messageType = signal<'info' | 'success' | 'error'>('info');
  countdown = signal<number | null>(null);

  private timer: ReturnType<typeof setInterval> | null = null;

  seatStatus(row: number, col: string): SeatStatus {
    return this.seats().get(`${row}${col}`) ?? 'available';
  }

  onSeatClick(row: number, col: string): void {
    const seatNumber = `${row}${col}`;
    const current = this.seatStatus(row, col);

    if (current === 'mine') { this.setMessage('You already hold this seat.', 'info'); return; }
    if (current === 'taken') { this.setMessage('That seat is taken by another passenger.', 'error'); return; }

    const held = this.mySeat();
    if (held !== null && held !== seatNumber) {
      this.setMessage(`You already hold seat ${held}. Release it before choosing another.`, 'info');
      return;
    }

    this.flightsService.lockSeat({
      flightId: this.flight().id,
      seatNumber,
      userId: this.userId
    }).subscribe({
      next: (res: SeatLockResponse) => {
        if (res.success) {
          this.updateSeat(seatNumber, 'mine');
          this.mySeat.set(seatNumber);
          this.setMessage(res.message, 'success');
          this.startCountdown(res.ttlSeconds);
        } else {
          this.updateSeat(seatNumber, 'taken');
          this.setMessage(res.message, 'error');
        }
      },
      error: (err: unknown) => {
        console.error('Lock request failed', err);
        this.setMessage('Could not reach the booking service.', 'error');
      }
    });
  }

  releaseCurrentSeat(): void {
    const held = this.mySeat();
    if (held === null) return;

    this.flightsService.releaseSeat({
      flightId: this.flight().id,
      seatNumber: held,
      userId: this.userId
    }).subscribe({
      next: (res: SeatReleaseResponse) => {
        if (res.success) {
          this.removeSeat(held);
          this.mySeat.set(null);
          this.clearTimer();
          this.countdown.set(null);
          this.setMessage(res.message, 'info');
        } else {
          this.setMessage(res.message, 'error');
        }
      },
      error: (err: unknown) => {
        console.error('Release failed', err);
        this.setMessage('Could not reach the booking service.', 'error');
      }
    });
  }

  formatCountdown(): string {
    const s = this.countdown();
    if (s === null) return '';
    const mm = Math.floor(s / 60).toString().padStart(2, '0');
    const ss = (s % 60).toString().padStart(2, '0');
    return `${mm}:${ss}`;
  }

  ngOnDestroy(): void { this.clearTimer(); }

  private updateSeat(seatNumber: string, status: SeatStatus): void {
    const next = new Map(this.seats());   // immutable copy → signal detects change
    next.set(seatNumber, status);
    this.seats.set(next);
  }

  private removeSeat(seatNumber: string): void {
    const next = new Map(this.seats());
    next.delete(seatNumber);
    this.seats.set(next);
  }

  private startCountdown(seconds: number): void {
    this.clearTimer();
    this.countdown.set(seconds);
    this.timer = setInterval(() => {
      const remaining = (this.countdown() ?? 0) - 1;
      if (remaining <= 0) {
        this.clearTimer();
        this.countdown.set(null);
        this.mySeat.set(null);
        this.releaseMySeats();   // Redis TTL expired server-side; mirror it in the UI
        this.setMessage('Your seat hold expired. Please select a seat again.', 'info');
      } else {
        this.countdown.set(remaining);
      }
    }, 1000);
  }

  private releaseMySeats(): void {
    const next = new Map(this.seats());
    for (const [id, status] of next) {
      if (status === 'mine') next.delete(id);
    }
    this.seats.set(next);
  }

  private clearTimer(): void {
    if (this.timer !== null) { clearInterval(this.timer); this.timer = null; }
  }

  private setMessage(text: string, type: 'info' | 'success' | 'error'): void {
    this.message.set(text);
    this.messageType.set(type);
  }
}