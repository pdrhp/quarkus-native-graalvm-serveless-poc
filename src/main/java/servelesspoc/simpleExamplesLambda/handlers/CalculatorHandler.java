package servelesspoc.simpleExamplesLambda.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import servelesspoc.simpleExamplesLambda.dto.CalculationRequest;
import servelesspoc.simpleExamplesLambda.dto.CalculationResponse;

import java.util.Map;

@ApplicationScoped
@Named("calculatorHandler")
public class CalculatorHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent input, Context context) {
        try{
            var body = input.getBody();

            CalculationRequest data = objectMapper.readValue(body, CalculationRequest.class);

            double sum = data.getNumber1() + data.getNumber2();

            context.getLogger().log(String.format("Calculando: %f + %f = %f",
                    data.getNumber1(), data.getNumber2(), sum));

            CalculationResponse response = new CalculationResponse(sum, "soma");

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(response));
        } catch (Exception e) {
            context.getLogger().log("Erro ao processar: " + e.getMessage());
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(400)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody("{\"message\":\"Bad Request\"}");
        }
    }
}
