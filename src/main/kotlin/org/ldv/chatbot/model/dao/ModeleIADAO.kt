
package org.ldv.chatbot.model.dao

import org.ldv.chatbot.model.entity.ModeleIA
import org.springframework.data.jpa.repository.JpaRepository

interface ModeleIADAO : JpaRepository<ModeleIA, Long> {

    // Récupérer uniquement les modèles actifs
    fun findAllByActifTrue(): List<ModeleIA>
}
