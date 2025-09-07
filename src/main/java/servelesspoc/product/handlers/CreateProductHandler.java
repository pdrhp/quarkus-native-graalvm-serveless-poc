package servelesspoc.product.handlers;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import servelesspoc.product.dto.CreateProductRequestDto;
import servelesspoc.product.dto.ProductResponseDto;
import servelesspoc.product.exception.ProductException;
import servelesspoc.product.service.ProductService;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Named("createProductHandler")
public class CreateProductHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    @Inject
    ObjectMapper objectMapper;

    @Inject
    ProductService productService;

    @Inject
    Validator validator;

    @Override
    public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent event, Context context) {
        try {
            CreateProductRequestDto dto = objectMapper.readValue(event.getBody(), CreateProductRequestDto.class);

            Set<ConstraintViolation<CreateProductRequestDto>> violations = validator.validate(dto);
            if (!violations.isEmpty()) {
                String errors = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining(", "));
                return createErrorResponse(400, Map.of("error", errors));
            }

            ProductResponseDto responseDto = productService.createProduct(dto);

            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(201)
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
