package servelesspoc.auth.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class ConfirmUserResponseDto {
    public String message;

    public ConfirmUserResponseDto() {}

    public ConfirmUserResponseDto(String message) {
        this.message = message;
    }
}
