package com.googleapis.toolbox.auth;

public interface AuthService {
  AuthContext authenticate(String credential);
}
