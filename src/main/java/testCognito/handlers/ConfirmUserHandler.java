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
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ConfirmSignUpRequest;

import java.util.Map;

@Named("confirmUserHandler")
public class ConfirmUserHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    private final CognitoIdentityProviderClient cognitoClient;

    public ConfirmUserHandler() {
        this.cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(System.getenv("AWS_REGION_NAME")))
                .build();
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {
        try {
            ConfirmRequest confirmRequest = objectMapper.readValue(request.getBody(), ConfirmRequest.class);

            String clientId = System.getenv("USER_POOL_CLIENT_ID");

            ConfirmSignUpRequest cognitoConfirmRequest = ConfirmSignUpRequest.builder()
                    .clientId(clientId)
                    .username(confirmRequest.getEmail())
                    .confirmationCode(confirmRequest.getConfirmationCode())
                    .build();

            cognitoClient.confirmSignUp(cognitoConfirmRequest);

            ConfirmUserResponseDto responseDto = new ConfirmUserResponseDto("Usuário confirmado com sucesso!");

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(responseDto));

        } catch (CognitoIdentityProviderException e) {
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            String errorMessage;
            switch (e.awsErrorDetails().errorCode()) {
                case "CodeMismatchException":
                    errorMessage = "Código de confirmação inválido";
                    break;
                case "ExpiredCodeException":
                    errorMessage = "Código de confirmação expirado";
                    break;
                default:
                    errorMessage = e.awsErrorDetails().errorMessage();
            }
            return createErrorResponse(400, Map.of("error", errorMessage));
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
class ConfirmRequest {
    private String email;
    private String confirmationCode;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getConfirmationCode() { return confirmationCode; }
    public void setConfirmationCode(String confirmationCode) { this.confirmationCode = confirmationCode; }
}

