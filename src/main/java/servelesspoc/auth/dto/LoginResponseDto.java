package servelesspoc.auth.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class LoginResponseDto {
    public String message;
    public String accessToken;
    public String idToken;
    public String refreshToken;
    public Integer expiresIn;

    public LoginResponseDto() {}

    public LoginResponseDto(String message, String accessToken, String idToken, String refreshToken, Integer expiresIn) {
        this.message = message;
        this.accessToken = accessToken;
        this.idToken = idToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }
}
