package org.g19.lab04.reservation.entities.utils

import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import org.springframework.data.util.ProxyUtils
import java.io.Serializable

@MappedSuperclass
abstract class EntityBaseId<T : Serializable> {

    companion object {
        const val VERSION_UID = "073a62c1-8a6d-4a1f-b7d4-9f696b42baee"
    }

    @Id
    @GeneratedValue
    var id: T? = null

    override fun toString(): String {
        return "@Entity ${this::class.simpleName}(id=$id)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != ProxyUtils.getUserClass(other)) return false
        other as EntityBaseId<*>
        return id != null && id == other.id
    }
}
