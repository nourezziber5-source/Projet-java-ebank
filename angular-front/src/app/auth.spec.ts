import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { beforeEach, describe, expect, it } from 'vitest';
import { Auth } from './auth';

function token(exp: number): string {
  return `x.${btoa(JSON.stringify({ exp, realm_access: { roles: ['CLIENT'] } }))}.y`;
}

describe('Auth', () => {
  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient()] });
  });

  it('uses a valid token', () => {
    sessionStorage.setItem('token', token(Date.now() / 1000 + 60));
    const auth = TestBed.inject(Auth);
    expect(auth.accessToken).not.toBeNull();
    expect(auth.hasRole('CLIENT')).toBe(true);
  });

  it('ignores an expired token', () => {
    sessionStorage.setItem('token', token(Date.now() / 1000 - 60));
    expect(TestBed.inject(Auth).accessToken).toBeNull();
  });
});
