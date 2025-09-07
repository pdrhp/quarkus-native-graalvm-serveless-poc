package servelesspoc.auth.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import servelesspoc.auth.dto.ConfirmUserResponseDto;
import servelesspoc.auth.dto.ConfirmUserRequestDto;
import servelesspoc.auth.exception.AuthException;
import servelesspoc.auth.service.AuthService;

import java.util.Map;

@Named("confirmUserHandler")
public class ConfirmUserHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    @Inject
    AuthService authService;

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            ConfirmUserRequestDto dto = objectMapper.readValue(event.getBody(), ConfirmUserRequestDto.class);

            ConfirmUserResponseDto responseDto = authService.confirmUser(dto);

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(responseDto));
        } catch (AuthException e) {
            context.getLogger().log("Erro de autenticação: " + e.getMessage());
            return createErrorResponse(e.getStatusCode(), Map.of("error", e.getMessage()));
        } catch (Exception e) {
            context.getLogger().log("Erro interno: " + e.getMessage());
            return createErrorResponse(500, Map.of("error", "Erro interno do servidor"));
        }
    }

    private APIGatewayProxyResponseEvent createErrorResponse(int statusCode, Map<String,String> error){
        try {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(statusCode)
                    .withHeaders(Map.of("Content-Type","application/json"))
                    .withBody(objectMapper.writeValueAsString(error));
        } catch (Exception e) {
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withHeaders(Map.of("Content-Type","application/json"))
                    .withBody("{\"message\":\"Erro interno\"}");
        }
    }
}

