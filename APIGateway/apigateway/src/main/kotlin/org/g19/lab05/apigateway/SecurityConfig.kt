package org.g19.lab05.apigateway


import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import org.springframework.security.web.AuthenticationEntryPoint
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import java.util.function.Predicate



fun customOidcUserService(): OidcUserService {
    val delegate = OidcUserService()

    return object : OidcUserService() {
        override fun loadUser(userRequest: org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest): OidcUser {
            val oidcUser = delegate.loadUser(userRequest)

            val mappedAuthorities = mutableSetOf<GrantedAuthority>()

            val authority = oidcUser.authorities.firstOrNull { it is OidcUserAuthority } as? OidcUserAuthority
            val realmAccess = authority?.userInfo?.claims?.get("realm_access") as? Map<*, *>
            val roles = realmAccess?.get("roles") as? Collection<*>

            roles?.forEach {
                mappedAuthorities.add(SimpleGrantedAuthority("ROLE_$it"))
            }

            // add default authorities too (scopes etc.)
            mappedAuthorities.addAll(oidcUser.authorities)

            return org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser(mappedAuthorities, oidcUser.idToken, oidcUser.userInfo)
        }
    }
}

@Bean
fun authenticationEntryPoint(): AuthenticationEntryPoint {
    return AuthenticationEntryPoint { request: HttpServletRequest, response: HttpServletResponse, _ ->
        if (request.requestURI == "/me") {
            response.contentType = "application/json"
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.writer.write("""{ "error": "unauthenticated" }""")
        } else {
            response.sendRedirect("/oauth2/authorization/keycloak")
        }
    }
}

@EnableWebSecurity
@Configuration
class SecurityConfig(val crr: ClientRegistrationRepository) {



    fun oidcLogoutSuccessHandler() = OidcClientInitiatedLogoutSuccessHandler(crr).also {
        it.setPostLogoutRedirectUri("{baseUrl}/ui?logout")
    }

    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        httpSecurity
            .authorizeHttpRequests {
                // Public UI and optional public GETs
                it.requestMatchers("/","/ui/**").permitAll()
//                it.requestMatchers(HttpMethod.GET,"/api/v1/models").anonymous()
//                it.requestMatchers(HttpMethod.GET,"/api/v1/models").authenticated()
                it.requestMatchers(HttpMethod.GET,"/api/v1/models/**").permitAll()
                it.requestMatchers(HttpMethod.GET, "/api/v1/models/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.POST, "/api/v1/models/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.PUT, "/api/v1/models/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.DELETE, "/api/v1/models/**").hasAnyRole("FLEET_MANAGER", "MANAGER")

//                it.requestMatchers(HttpMethod.GET,"/api/v1/vehicles").anonymous()
//                it.requestMatchers(HttpMethod.GET,"/api/v1/vehicles").authenticated()
                it.requestMatchers(HttpMethod.GET,"/api/v1/vehicles/**").permitAll()
                it.requestMatchers(HttpMethod.GET, "/api/v1/vehicles/*/notes").hasAnyRole("CUSTOMER", "STAFF", "FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.GET, "/api/v1/vehicles/*/maintenances").hasAnyRole("CUSTOMER", "FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.GET, "/api/v1/vehicles/*/maintenances/{maintenanceId}").hasAnyRole("CUSTOMER", "FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.POST, "/api/v1/vehicles/*/notes").hasAnyRole("CUSTOMER", "STAFF", "FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.GET, "/api/v1/vehicles/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.POST, "/api/v1/vehicles/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.PUT, "/api/v1/vehicles/**").hasAnyRole("FLEET_MANAGER", "MANAGER")
                it.requestMatchers(HttpMethod.DELETE, "/api/v1/vehicles/**").hasAnyRole("FLEET_MANAGER", "MANAGER")

                it.requestMatchers(HttpMethod.GET, "/api/v1/reservations/**").hasAnyRole("CUSTOMER","STAFF", "MANAGER")
                it.requestMatchers(HttpMethod.POST, "/api/v1/reservations/**").hasAnyRole("CUSTOMER","STAFF", "MANAGER")
                it.requestMatchers(HttpMethod.PUT, "/api/v1/reservations/**").hasAnyRole("CUSTOMER","STAFF", "MANAGER")
                it.requestMatchers(HttpMethod.DELETE, "/api/v1/reservations/**").hasAnyRole("CUSTOMER","STAFF", "MANAGER")

                it.requestMatchers(HttpMethod.GET, "/api/v1/users/**").hasAnyRole("MANAGER", "STAFF")

                // Authenticated endpoints
                it.requestMatchers("/me", "/serverLogin").authenticated()

                // Fallback
                it.anyRequest().denyAll()
            }
            .exceptionHandling {
                it.authenticationEntryPoint(authenticationEntryPoint())
            }
            .oauth2Login {
                it.userInfoEndpoint { userInfo ->
                    userInfo.oidcUserService(customOidcUserService())
                }
//                it.successHandler { _, response, _ -> response.sendRedirect("/ui")}
                it.successHandler { request, response, authentication ->
                    val user = authentication.principal as OidcUser
                    val token = user.idToken.tokenValue

                    val userId = user.subject
                    val email = user.email ?: return@successHandler response.sendRedirect("/ui?error=missing_email")
                    val firstName = user.givenName ?: "Unknown"
                    val lastName = user.familyName ?: "Unknown"
                    val role = when {
                        user.authorities.any { it.authority.contains("MANAGER") } -> "MANAGER"
                        user.authorities.any { it.authority.contains("STAFF") } -> "STAFF"
                        else -> "CUSTOMER"
                    }

                    val body = mapOf(
                        "id" to userId,
                        "email" to email,
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "phoneNumber" to "+39300000000",
                        "eligible" to true,
                        "role" to role
                    )

                    val client = WebClient.builder()
                        .baseUrl("http://localhost:8084") // URL del servizio user-management
                        .defaultHeader("Authorization", "Bearer $token")
                        .build()

                    // Prova a creare l'utente. Se esiste già, ignora.
                    client.post()
                        .uri("/api/v1/users") // endpoint già esistente per creazione utente
                        .bodyValue(body)
                        .retrieve()
                        .onStatus({ it.value() == 409 }) { Mono.empty() } // utente già esistente
                        .bodyToMono(String::class.java)
                        .doOnError { ex -> println("❌ Error creating user: ${ex.message}") }
                        .subscribe()

                    response.sendRedirect("/ui")
                }

                it.failureUrl("/ui?error=login")
            }
            .csrf {
                it.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                //it.disable() // maybe comment again when csrf frontend fixed
                it.ignoringRequestMatchers("/logout")
            }
            .logout {
                it.logoutSuccessHandler(oidcLogoutSuccessHandler())
            }

        return httpSecurity.build()
    }
}