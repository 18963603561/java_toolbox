package com.googleapis.toolbox.auth.google;

import com.googleapis.toolbox.auth.AuthContext;
import com.googleapis.toolbox.auth.AuthException;
import com.googleapis.toolbox.auth.AuthService;

public class GoogleAuthService implements AuthService {
  @Override
  public AuthContext authenticate(String credential) {
    throw new AuthException("Google auth not implemented");
  }
}
