package org.g19.lab04.payments.paypal

import com.paypal.sdk.Environment
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.authentication.ClientCredentialsAuthModel
import org.slf4j.event.Level
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class PayPalConfig(
    @Value("\${paypal.client-id}") private val clientId: String,
    @Value("\${paypal.client-secret}") private val clientSecret: String,
    @Value("\${paypal.timeout:5000}") private val timeout: Long // 5 seconds timeout
) {
    @Bean
    fun payPalClient(): PaypalServerSdkClient {
        return PaypalServerSdkClient.Builder()
            .loggingConfig { builder ->
                builder.level(Level.DEBUG)
                    .requestConfig { logConfigBuilder -> logConfigBuilder.body(true) }
                    .responseConfig { logConfigBuilder -> logConfigBuilder.headers(true) }
            }
            .httpClientConfig { configBuilder ->
                configBuilder.timeout(timeout)
            }
            .clientCredentialsAuth(
                ClientCredentialsAuthModel.Builder(clientId, clientSecret).build()
            )
            .environment(
                Environment.SANDBOX
            )
            .build()
    }
}