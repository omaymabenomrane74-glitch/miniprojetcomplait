import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  HttpInterceptorFn,
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { tokenInterceptor } from './token-interceptor';
import { AuthService } from '../service/auth-service';

describe('tokenInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let authService: AuthService;

  const interceptor: HttpInterceptorFn = (req, next) =>
    TestBed.runInInjectionContext(() => tokenInterceptor(req, next));

  beforeEach(() => {
    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([tokenInterceptor])),
        provideHttpClientTesting(),
        provideRouter([{ path: 'login', children: [] }]),
      ],
    });

    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    authService = TestBed.inject(AuthService);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(interceptor).toBeTruthy();
  });

  it('should add Authorization Bearer header when token exists in localStorage', () => {
    localStorage.setItem('token', 'fake-jwt-token');

    http.get('http://localhost:8080/salles').subscribe();

    const req = httpMock.expectOne('http://localhost:8080/salles');
    expect(req.request.headers.get('Authorization')).toBe('Bearer fake-jwt-token');
    req.flush([]);
  });

  it('should not add Authorization header when no token exists', () => {
    http.get('http://localhost:8080/salles').subscribe();

    const req = httpMock.expectOne('http://localhost:8080/salles');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush([]);
  });

  it('should logout on 401 error for protected routes', () => {
    localStorage.setItem('token', 'expired-token');

    http.get('http://localhost:8080/salles').subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('http://localhost:8080/salles');
    req.flush('Authentification requise', { status: 401, statusText: 'Unauthorized' });

    expect(authService.getToken()).toBeNull();
  });
});
