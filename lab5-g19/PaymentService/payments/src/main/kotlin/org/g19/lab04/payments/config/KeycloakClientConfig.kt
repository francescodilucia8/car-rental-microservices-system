package org.g19.lab04.payments.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

@Configuration
@Component
@ConfigurationProperties(prefix = "payment-keycloak-client")
class KeycloakClientConfig(
) {
    var clientId: String ? = null
    var clientSecret: String ? = null
    var authServerUrl: String ? = null

}