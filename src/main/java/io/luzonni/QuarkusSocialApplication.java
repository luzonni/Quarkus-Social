package io.luzonni;

import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Contact;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.info.License;

@OpenAPIDefinition(
        info = @Info(
                title = "API Quarkus Social",
                version = "1.0",
                contact = @Contact(
                        name = "Lucas Zonzini Lisboa",
                        url = "https://www.linkedin.com/in/luzonni/",
                        email = "lucas.z.200375@gmail.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = ""
                )
        )
)
public class QuarkusSocialApplication extends Application {



}
