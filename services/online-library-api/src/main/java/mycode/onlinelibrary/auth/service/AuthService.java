package mycode.onlinelibrary.auth.service;

import mycode.onlinelibrary.auth.dtos.AuthRequest;
import mycode.onlinelibrary.auth.dtos.AuthResponse;
import mycode.onlinelibrary.auth.dtos.RegisterRequest;
import mycode.onlinelibrary.auth.dtos.UserMeResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    UserMeResponse me();
}
