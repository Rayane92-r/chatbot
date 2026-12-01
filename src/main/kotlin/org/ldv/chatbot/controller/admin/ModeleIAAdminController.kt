package org.ldv.chatbot.controller.admin

import org.ldv.chatbot.model.dao.ModeleIADAO
import org.ldv.chatbot.model.dao.FournisseurIADAO
import org.ldv.chatbot.model.dao.ConversationDAO
import org.ldv.chatbot.model.entity.ModeleIA

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Controller
import org.springframework.ui.Model

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.PathVariable

import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/admin/modeles-ia")
class AdminModeleIAController(
    private val modeleIADAO: ModeleIADAO,
    private val fournisseurIADAO: FournisseurIADAO,
    private val conversationDAO: ConversationDAO
) {

    // Afficher la liste des modèles IA
    @GetMapping
    fun index(model: Model): String {

        val modelesIA = modeleIADAO.findAll()

        // Calculer le nombre de conversations pour chaque modèle
        val nombreConversationsParModele = modelesIA.associate { modeleIA ->

            val id = modeleIA.id
                ?: throw IllegalStateException("Identifiant du modèle IA manquant")

            id to conversationDAO.countByModeleIA(modeleIA)
        }

        model.addAttribute("modelesIA", modelesIA)

        model.addAttribute(
            "nombreConversationsParModele",
            nombreConversationsParModele
        )

        return "admin/modeleIA/index"
    }

    // Afficher le formulaire de création
    @GetMapping("/create")
    fun create(model: Model): String {

        model.addAttribute(
            "fournisseursIA",
            fournisseurIADAO.findAll()
        )

        return "admin/modeleIA/create"
    }

    // Enregistrer un nouveau modèle IA
    @PostMapping
    fun store(
        @RequestParam nom: String,
        @RequestParam identifiantTechnique: String,
        @RequestParam urlApi: String,
        @RequestParam(required = false, defaultValue = "") description: String,
        @RequestParam(required = false, defaultValue = "") cheminLogo: String,
        @RequestParam fournisseurIAId: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        if (
            nom.isBlank() ||
            identifiantTechnique.isBlank() ||
            urlApi.isBlank()
        ) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le nom, l'identifiant technique et l'URL sont obligatoires"
            )
        }

        val fournisseurIA = fournisseurIADAO.findById(fournisseurIAId)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fournisseur IA introuvable"
                )
            }

        val modeleIA = ModeleIA(
            nom = nom.trim(),
            identifiantTechnique = identifiantTechnique.trim(),
            urlApi = urlApi.trim(),
            description = description.trim(),
            cheminLogo = cheminLogo.trim(),
            fournisseurIA = fournisseurIA
        )

        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute(
            "success",
            "Le modèle IA a été créé avec succès."
        )

        return "redirect:/admin/modeles-ia"
    }

    // Consulter les détails d'un modèle IA
    @GetMapping("/{id}")
    fun show(
        @PathVariable id: Long,
        model: Model
    ): String {

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        model.addAttribute("modeleIA", modeleIA)

        return "admin/modeleIA/show"
    }

    // Afficher le formulaire de modification
    @GetMapping("/{id}/edit")
    fun edit(
        @PathVariable id: Long,
        model: Model
    ): String {

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        model.addAttribute("modeleIA", modeleIA)

        model.addAttribute(
            "fournisseursIA",
            fournisseurIADAO.findAll()
        )

        return "admin/modeleIA/edit"
    }

    // Enregistrer les modifications d'un modèle IA
    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestParam nom: String,
        @RequestParam identifiantTechnique: String,
        @RequestParam urlApi: String,
        @RequestParam(required = false, defaultValue = "") description: String,
        @RequestParam(required = false, defaultValue = "") cheminLogo: String,
        @RequestParam fournisseurIAId: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        if (
            nom.isBlank() ||
            identifiantTechnique.isBlank() ||
            urlApi.isBlank()
        ) {
            throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le nom, l'identifiant technique et l'URL sont obligatoires"
            )
        }

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        val fournisseurIA = fournisseurIADAO.findById(fournisseurIAId)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fournisseur IA introuvable"
                )
            }

        modeleIA.nom = nom.trim()
        modeleIA.identifiantTechnique = identifiantTechnique.trim()
        modeleIA.urlApi = urlApi.trim()
        modeleIA.description = description.trim()
        modeleIA.cheminLogo = cheminLogo.trim()
        modeleIA.fournisseurIA = fournisseurIA

        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute(
            "success",
            "Le modèle IA a été modifié avec succès."
        )

        return "redirect:/admin/modeles-ia"
    }

    // Supprimer un modèle IA
    @DeleteMapping("/{id}")
    fun destroy(
        @PathVariable id: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Modèle IA introuvable"
                )
            }

        if (conversationDAO.existsByModeleIA(modeleIA)) {

            redirectAttributes.addFlashAttribute(
                "erreur",
                "Ce modèle IA est utilisé dans une conversation."
            )

        } else {

            try {

                modeleIADAO.delete(modeleIA)

                redirectAttributes.addFlashAttribute(
                    "success",
                    "Le modèle IA a été supprimé avec succès."
                )

            } catch (exception: DataIntegrityViolationException) {

                redirectAttributes.addFlashAttribute(
                    "erreur",
                    "Ce modèle IA ne peut pas être supprimé."
                )
            }
        }

        return "redirect:/admin/modeles-ia"
    }
}