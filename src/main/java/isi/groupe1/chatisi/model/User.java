package isi.groupe1.chatisi.model;

import isi.groupe1.chatisi.enumeration.RoleStatus;
import isi.groupe1.chatisi.enumeration.UserStatus;
import isi.groupe1.chatisi.enumeration.ValidatonStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;


@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "utilisateurs")
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;


    @Column(unique = true, nullable = false)
    private String nomUtilisateur;


    @Column(nullable = false)
    private String motDePasse;


    @Enumerated(EnumType.STRING)
    private RoleStatus role = RoleStatus.USER;


    @Enumerated(EnumType.STRING)
    private ValidatonStatus statutValidation = ValidatonStatus.EN_ATTENTE;


    @Enumerated(EnumType.STRING)
    private UserStatus statutUtilisateur = UserStatus.OFFLINE;


    private LocalDateTime dateCreation = LocalDateTime.now();


    @OneToMany(mappedBy = "expediteur")
    private List<Message> messagesEnvoyes;


    @OneToMany(mappedBy = "destinataire")
    private List<Message> messagesRecus;


    public boolean estEnLigne() {
        return this.statutUtilisateur == UserStatus.ONLINE;
    }


    public void setEnLigne(boolean enLigne) {
        this.statutUtilisateur = enLigne ? UserStatus.ONLINE : UserStatus.OFFLINE;
    }
}
