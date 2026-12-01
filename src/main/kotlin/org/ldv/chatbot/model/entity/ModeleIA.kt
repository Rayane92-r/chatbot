
package org.ldv.chatbot.model.entity

import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault

@Entity
class ModeleIA(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    var id: Long? = null,

    @Column(nullable = false)
    var nom: String,

    @Column(nullable = false)
    var identifiantTechnique: String,

    @Column(nullable = false)
    var urlApi: String,

    @Column(columnDefinition = "TEXT")
    var description: String,

    var cheminLogo: String,

    @Column(nullable = false)
    @ColumnDefault("1")
    var actif: Boolean = true,

    @ManyToOne
    @JoinColumn(name = "fournisseur_ia_id")
    var fournisseurIA: FournisseurIA? = null
)
