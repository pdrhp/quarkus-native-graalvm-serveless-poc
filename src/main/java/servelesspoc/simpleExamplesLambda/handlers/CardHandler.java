package servelesspoc.simpleExamplesLambda.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import servelesspoc.simpleExamplesLambda.dto.CardRequest;
import servelesspoc.simpleExamplesLambda.dto.CardResponse;

import java.util.Map;

@ApplicationScoped
@Named("cardHandler")
public class CardHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            context.getLogger().log(event.getBody());

            CardRequest input = objectMapper.readValue(event.getBody(), CardRequest.class);
            String confirmation = String.format(
                    "Carta de '%s' com conteúdo '%s' recebida com sucesso.",
                    input.getSender(), input.getContent()
            );
            CardResponse resp = new CardResponse("SUCCESS", confirmation);

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(resp));
        } catch (Exception e) {
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody("{\"message\":\"Bad Request\"}");
        }
    }
}
