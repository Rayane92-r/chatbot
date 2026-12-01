package org.ldv.chatbot.model.dao

import org.ldv.chatbot.model.entity.Conversation
import org.ldv.chatbot.model.entity.ModeleIA
import org.ldv.chatbot.model.entity.Utilisateur
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ConversationDAO : JpaRepository<Conversation, Long> {

    // Historique des conversations d'un utilisateur
    fun findAllByUtilisateurOrderByDateModificationDesc(
        utilisateur: Utilisateur
    ): List<Conversation>

    // Vérifier qu'une conversation appartient à un utilisateur
    fun findByIdAndUtilisateur(
        id: Long,
        utilisateur: Utilisateur
    ): Conversation?

    // Vérifier si un modèle est utilisé
    fun existsByModeleIA(modeleIA: ModeleIA): Boolean

    // Compter les conversations associées à un modèle
    fun countByModeleIA(modeleIA: ModeleIA): Long
}