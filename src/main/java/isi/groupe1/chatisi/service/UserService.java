package isi.groupe1.chatisi.service;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import isi.groupe1.chatisi.model.User;
import isi.groupe1.chatisi.utils.PasswordUtil;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.List;

public class UserService {

    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("maPU");

    public List<User> getAllValidatedUsers() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.statutValidation = :status", User.class)
                    .setParameter("status", ValidatonStatus.VALIDER)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void createAdminIfNone() {
        EntityManager em = emf.createEntityManager();
        try {
            long count = em.createQuery(
                            "SELECT COUNT(u) FROM User u WHERE u.role = :role", Long.class)
                    .setParameter("role", RoleStatus.ADMIN)
                    .getSingleResult();
            if (count == 0) {
                em.getTransaction().begin();
                User admin = new User();
                admin.setNomUtilisateur("admin");
                admin.setMotDePasse(PasswordUtil.hashPassword("admin123"));
                admin.setRole(RoleStatus.ADMIN);
                admin.setStatutValidation(ValidatonStatus.VALIDER);
                em.persist(admin);
                em.getTransaction().commit();
            }
        } finally {
            em.close();
        }
    }

    public void setUserOnline(String username, boolean online) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            User user = em.createQuery(
                            "SELECT u FROM User u WHERE u.nomUtilisateur = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
            user.setEnLigne(online);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public User getUserByUsername(String username) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.nomUtilisateur = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }
}
