package servelesspoc.auth.service;

import jakarta.inject.Singleton;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;
import servelesspoc.auth.dto.*;
import servelesspoc.auth.exception.AuthException;

import java.util.Map;

@Singleton
public class AuthService {

    private final CognitoIdentityProviderClient cognitoClient;

    public AuthService() {
        this.cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(System.getenv("AWS_REGION_NAME")))
                .build();
    }

    public SignupResponseDto signup(SignupRequestDto dto) {
        SignUpRequest request = SignUpRequest.builder()
                .clientId(System.getenv("USER_POOL_CLIENT_ID"))
                .username(dto.getEmail())
                .password(dto.getPassword())
                .userAttributes(
                        AttributeType.builder().name("email").value(dto.getEmail()).build(),
                        AttributeType.builder().name("name").value(dto.getName()).build()
                )
                .build();
        try {
            SignUpResponse response = cognitoClient.signUp(request);

            String destination = response.codeDeliveryDetails() != null ?
                    response.codeDeliveryDetails().destination() : null;

            return new SignupResponseDto(
                    "Usuário criado com sucesso. Verifique seu email para confirmação.",
                    response.userSub(),
                    destination
            );
        } catch (CognitoIdentityProviderException e) {
            throw mapException(e);
        }
    }

    public LoginResponseDto login(LoginRequestDto dto) {
        Map<String, String> authParams = Map.of(
                "USERNAME", dto.getEmail(),
                "PASSWORD", dto.getPassword()
        );

        InitiateAuthRequest request = InitiateAuthRequest.builder()
                .clientId(System.getenv("USER_POOL_CLIENT_ID"))
                .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                .authParameters(authParams)
                .build();
        try {
            InitiateAuthResponse response = cognitoClient.initiateAuth(request);
            return new LoginResponseDto(
                    "Login realizado com sucesso",
                    response.authenticationResult().accessToken(),
                    response.authenticationResult().idToken(),
                    response.authenticationResult().refreshToken(),
                    response.authenticationResult().expiresIn()
            );
        } catch (CognitoIdentityProviderException e) {
            throw mapException(e);
        }
    }

    public ConfirmUserResponseDto confirmUser(ConfirmUserRequestDto dto) {
        ConfirmSignUpRequest request = ConfirmSignUpRequest.builder()
                .clientId(System.getenv("USER_POOL_CLIENT_ID"))
                .username(dto.getEmail())
                .confirmationCode(dto.getConfirmationCode())
                .build();
        try {
            cognitoClient.confirmSignUp(request);
            return new ConfirmUserResponseDto("Usuário confirmado com sucesso!");
        } catch (CognitoIdentityProviderException e) {
            throw mapException(e);
        }
    }

    private AuthException mapException(CognitoIdentityProviderException e) {
        String errorCode = e.awsErrorDetails().errorCode();
        String errorMessage;
        int statusCode = 400;

        switch(errorCode) {
            case "NotAuthorizedException":
                errorMessage = "Credenciais inválidas";
                statusCode = 401;
                break;
            case "UserNotConfirmedException":
                errorMessage = "Usuário não confirmado. Verifique seu email.";
                statusCode = 401;
                break;
            case "CodeMismatchException":
                errorMessage = "Código de confirmação inválido";
                statusCode = 400;
                break;
            case "ExpiredCodeException":
                errorMessage = "Código de confirmação expirado";
                statusCode = 400;
                break;
            default:
                errorMessage = e.awsErrorDetails().errorMessage();
        }

        return new AuthException(errorMessage, statusCode);
    }
}
