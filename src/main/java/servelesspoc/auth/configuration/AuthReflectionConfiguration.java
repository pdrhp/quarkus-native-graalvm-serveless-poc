package servelesspoc.auth.configuration;


import io.quarkus.runtime.annotations.RegisterForReflection;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CodeDeliveryDetailsType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpResponse;

import java.util.HashMap;

@RegisterForReflection(targets = {
        CodeDeliveryDetailsType.class,
        HashMap.class,
        SignUpResponse.class,
        AttributeType.class
})
public class AuthReflectionConfiguration {
}
