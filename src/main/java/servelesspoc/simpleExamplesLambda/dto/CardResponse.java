package servelesspoc.simpleExamplesLambda.dto;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class CardResponse {
    private String status;
    private String confirmationMessage;

    public CardResponse(String status, String confirmationMessage) {
        this.status = status;
        this.confirmationMessage = confirmationMessage;
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getConfirmationMessage() { return confirmationMessage; }
    public void setConfirmationMessage(String confirmationMessage) { this.confirmationMessage = confirmationMessage; }
}