package isi.groupe1.chatisi.service;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.UserStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import java.time.LocalDateTime;

public class UserService {

    private EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public void initAdmin() {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            // Vérifier si un admin existe déjà
            long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.role = :role", Long.class)
                    .setParameter("role", RoleStatus.ADMIN)
                    .getSingleResult();

            if (count == 0) {
                tx.begin();
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setDateCreation(LocalDateTime.now());
                admin.setUserStatus(UserStatus.ONLINE);
                admin.setValidatonStatus(ValidatonStatus.VALIDER);
                admin.setRole(RoleStatus.ADMIN);

                em.persist(admin);
                tx.commit();
                System.out.println("Admin créé avec succès !");
            }

        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}