package servelesspoc.product.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import servelesspoc.product.dto.ProductResponseDto;
import servelesspoc.product.exception.ProductException;
import servelesspoc.product.service.ProductService;

import java.util.Map;

@Named("getProductHandler")
public class GetProductHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    @Inject
    ProductService productService;

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            String productId = event.getPathParameters().get("id");

            if (productId == null || productId.trim().isEmpty()) {
                return createErrorResponse(400, Map.of("error", "ID do produto é obrigatório"));
            }

            ProductResponseDto responseDto = productService.getProduct(productId);

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(objectMapper.writeValueAsString(responseDto));

        } catch (ProductException e) {
            context.getLogger().log("Erro de produto: " + e.getMessage());
            return createErrorResponse(e.getStatusCode(), Map.of("error", e.getMessage()));
        } catch (Exception e) {
            context.getLogger().log("Erro interno: " + e.getMessage());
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
