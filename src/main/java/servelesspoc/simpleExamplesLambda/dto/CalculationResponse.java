package servelesspoc.simpleExamplesLambda.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class CalculationResponse {
    private double result;
    private String operation;

    public CalculationResponse(double result, String operation) {
        this.result = result;
        this.operation = operation;
    }
    public double getResult() { return result; }
    public void setResult(double result) { this.result = result; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
}