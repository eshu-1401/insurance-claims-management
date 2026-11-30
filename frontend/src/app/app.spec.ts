
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { App } from './app';

describe('Insurance Claims Application', () => {

  beforeEach(async () => {

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

  });

  it('should create the application', () => {

    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;

    expect(app).toBeTruthy();

  });

  it('should display the login page', () => {

    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;

    expect(element.textContent).toContain('Welcome back');
    expect(element.querySelector('#email')).toBeTruthy();
    expect(element.querySelector('#password')).toBeTruthy();

  });

  it('should reject empty login credentials', () => {

    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;

    app.email = '';
    app.password = '';

    app.login();

    expect(app.errorMessage)
      .toBe('Please enter email and password.');

  });

  it('should clear user details on logout', () => {

    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;

    app.email = 'customer@example.com';
    app.password = 'Customer@123';

    app.user = {
      id: 1,
      name: 'Demo Customer',
      email: 'customer@example.com',
      role: 'CLAIMANT'
    };

    app.logout();

    expect(app.user).toBeNull();
    expect(app.email).toBe('');
    expect(app.password).toBe('');

  });

});
