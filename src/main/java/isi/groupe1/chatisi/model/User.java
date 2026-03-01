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
@Table(name = "users")
public class User {

    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected long id;

    @Column(unique = true,  nullable = false, name = "username")
    protected String username;

    @Column(name = "password")
    protected String password;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToMany(mappedBy = "expediteur")
    protected List<Message> messagesEnvoye;

    @OneToMany(mappedBy = "destinataire")
    protected List<Message> messageRecu;

    @Enumerated(EnumType.STRING)
    private UserStatus userStatus = UserStatus.ONLINE; // dans User.java

    @Enumerated(EnumType.STRING)
    protected ValidatonStatus validatonStatus;

    @Enumerated(EnumType.STRING)
    protected RoleStatus role = RoleStatus.USER;
}
