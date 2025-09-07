package testCognito.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpResponse;

import java.util.HashMap;
import java.util.Map;

@Named("signupHandler")
public class signupHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    private final CognitoIdentityProviderClient cognitoClient;

    public signupHandler() {
        this.cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(System.getenv("AWS_REGION_NAME")))
                .build();
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent apiGatewayProxyRequestEvent, Context context) {
        try {
            SignupRequest signupRequest = objectMapper.readValue(apiGatewayProxyRequestEvent.getBody(), SignupRequest.class);
            String clientId = System.getenv("USER_POOL_CLIENT_ID");

            AttributeType emailAttr = AttributeType.builder()
                    .name("email")
                    .value(signupRequest.getEmail())
                    .build();
            AttributeType nameAttr = AttributeType.builder()
                    .name("name")
                    .value(signupRequest.getName())
                    .build();
            SignUpRequest cognitoSignUpRequest = SignUpRequest.builder()
                    .clientId(clientId)
                    .username(signupRequest.getEmail())
                    .password(signupRequest.getPassword())
                    .userAttributes(emailAttr, nameAttr)
                    .build();

            SignUpResponse response = cognitoClient.signUp(cognitoSignUpRequest);

            String destination = response.codeDeliveryDetails() != null
                    ? response.codeDeliveryDetails().destination()
                    : null;

            SignupResponseDto dto = new SignupResponseDto(
                    "Usuário criado com sucesso. Verifique seu email para confirmação.",
                    response.userSub(),
                    destination
            );

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(201)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(dto));
        } catch (Exception e){
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody("{\"message\":\"Bad Request\"}");
        }
    }
}

@RegisterForReflection
class SignupRequest {
    private String email;
    private String password;
    private String name;

    // Getters e Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}

