package org.g19.lab04.usermanagement.entities

import jakarta.persistence.*
import java.util.*

@Entity
@Table(name = "users")
data class UserEntity(

    @Id
    @Column(nullable = false)
    //@GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(nullable = false)
    val firstName: String,

    @Column(nullable = false)
    val lastName: String,

    @Column(nullable = false, unique = true)
    val email: String,

    @Column(nullable = false)
    val phoneNumber: String,

    @Column(nullable = false)
    val eligible: Boolean = true,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val role: Role
)

enum class Role {
    CUSTOMER,
    STAFF,
    FLEET_MANAGER,
    MANAGER
}

