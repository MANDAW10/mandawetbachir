package isi.groupe1.chatisi.service;

import isi.groupe1.chatisi.enumeration.MessageStatus;
import isi.groupe1.chatisi.model.Message;
import isi.groupe1.chatisi.model.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class MessageService {

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    // Enregistrer un nouveau message
    public Message saveMessage(User expediteur, User destinataire, String contenu) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            
            Message message = new Message();
            message.setExpediteur(expediteur);
            message.setDestinataire(destinataire);
            message.setContenu(contenu);
            message.setDateEnvoi(LocalDateTime.now());
            message.setStatutMessage(MessageStatus.ENVOYE);
            
            em.persist(message);
            em.getTransaction().commit();
            return message;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    public List<Message> getConversation(User user1, User user2) {
        if (user1 == null || user2 == null) return Collections.emptyList();
        
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                "SELECT m FROM Message m WHERE " +
                "(m.expediteur = :u1 AND m.destinataire = :u2) OR " +
                "(m.expediteur = :u2 AND m.destinataire = :u1) " +
                "ORDER BY m.dateEnvoi ASC", Message.class)
                .setParameter("u1", user1)
                .setParameter("u2", user2)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
