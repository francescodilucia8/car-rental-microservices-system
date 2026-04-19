package org.g19.lab04.usermanagement.entities

import jakarta.persistence.*
import java.util.*

@MappedSuperclass
abstract class UserBaseEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    open val id: UUID? = null,

    @Column(nullable = false)
    open var firstName: String,

    @Column(nullable = false)
    open var lastName: String,

    @Column(unique = true, nullable = false)
    open var email: String,

    @Column
    open var phoneNumber: String? = null
) {
    override fun hashCode(): Int = id.hashCode()
}
