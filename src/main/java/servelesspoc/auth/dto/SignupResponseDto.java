package servelesspoc.auth.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class SignupResponseDto {
    public String message;
    public String userSub;
    public String destination;

    public SignupResponseDto() {} // Necessário para Jackson

    public SignupResponseDto(String message, String userSub, String destination) {
        this.message = message;
        this.userSub = userSub;
        this.destination = destination;
    }
}
