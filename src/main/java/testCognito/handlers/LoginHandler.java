package testCognito.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;

import java.util.HashMap;
import java.util.Map;

@Named("loginHandler")
public class LoginHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    private final CognitoIdentityProviderClient cognitoClient;

    public LoginHandler() {
        this.cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(System.getenv("AWS_REGION_NAME")))
                .build();
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        try {
            LoginRequest loginRequest = objectMapper.readValue(request.getBody(), LoginRequest.class);

            String clientId = System.getenv("USER_POOL_CLIENT_ID");

            Map<String, String> authParams = new HashMap<>();
            authParams.put("USERNAME", loginRequest.getEmail());
            authParams.put("PASSWORD", loginRequest.getPassword());

            InitiateAuthRequest authRequest = InitiateAuthRequest.builder()
                    .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                    .clientId(clientId)
                    .authParameters(authParams)
                    .build();

            InitiateAuthResponse response = cognitoClient.initiateAuth(authRequest);

            LoginResponseDto responseDto = new LoginResponseDto(
                    "Login realizado com sucesso",
                    response.authenticationResult().accessToken(),
                    response.authenticationResult().idToken(),
                    response.authenticationResult().refreshToken(),
                    response.authenticationResult().expiresIn()
            );

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(responseDto));

        } catch (CognitoIdentityProviderException e) {
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            String errorMessage;
            switch (e.awsErrorDetails().errorCode()) {
                case "NotAuthorizedException":
                    errorMessage = "Credenciais inválidas";
                    break;
                case "UserNotConfirmedException":
                    errorMessage = "Usuário não confirmado. Verifique seu email.";
                    break;
                default:
                    errorMessage = e.awsErrorDetails().errorMessage();
            }
            return createErrorResponse(401, Map.of("error", errorMessage));
        } catch (Exception e) {
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            return createErrorResponse(500, Map.of("error", "Erro interno do servidor"));
        }
    }

    private APIGatewayProxyResponseEvent createErrorResponse(int statusCode, Map<String, String> error) {
        try {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(statusCode)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(error));
        } catch (Exception e) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody("{\"message\":\"Erro interno\"}");
        }
    }
}

@RegisterForReflection
class LoginRequest {
    private String email;
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

