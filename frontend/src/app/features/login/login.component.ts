import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <form (ngSubmit)="submit()">
      <h2>Iniciar sesión (Empleado)</h2>
      <label>
        Número de empleado
        <input name="numeroEmpleado" [(ngModel)]="numeroEmpleado" required />
      </label>
      <label>
        Contraseña
        <input name="password" type="password" [(ngModel)]="password" required />
      </label>
      <button type="submit" [disabled]="loading()">Entrar</button>
      @if (message()) {
        <p>{{ message() }}</p>
      }
    </form>
  `
})
export class LoginComponent {
  private readonly auth = inject(AuthService);

  numeroEmpleado = 'EMP-001';
  password = '';
  loading = signal(false);
  message = signal('');

  submit() {
    this.loading.set(true);
    this.message.set('');
    this.auth.login(this.numeroEmpleado, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.message.set('Token JWT guardado correctamente.');
      },
      error: (err) => {
        this.loading.set(false);
        this.message.set(`Error de login (${err.status || 'red'}).`);
      }
    });
  }
}
