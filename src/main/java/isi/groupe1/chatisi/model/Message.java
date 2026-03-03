package isi.groupe1.chatisi.model;

import isi.groupe1.chatisi.enumeration.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "messages_chat")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Message {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected long id;


    @ManyToOne
    @JoinColumn(name = "expediteur_id")
    protected User expediteur;


    @ManyToOne
    @JoinColumn(name = "destinataire_id")
    protected User destinataire;


    @Column(name = "contenu")
    public String contenu;


    protected LocalDateTime dateEnvoi;


    @Enumerated(EnumType.STRING)
    protected MessageStatus statutMessage;

}
