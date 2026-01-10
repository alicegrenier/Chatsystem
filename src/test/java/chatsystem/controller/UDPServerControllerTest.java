package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.contacts.ContactList;
import chatsystem.network.UDPMessage;
import org.junit.Before;
import org.junit.Test;

import java.net.InetAddress;

import static org.junit.Assert.*;

public class UDPServerControllerTest {

    private ContactList contactList;
    private UDPServerController controller;
    private String myNickname = "Me";

    @Before
    public void setUp() {
        contactList = ContactList.getInstance();
        contactList.clear();

        // On instancie le contrôleur
        controller = new UDPServerController(myNickname, contactList);
    }

    @Test
    public void testHandleNewContactDiscovery() throws Exception {
        // Scénario : Un utilisateur "Alice" arrive
        String senderIp = "192.168.1.50";

        // CORRECTION : On passe uniquement le contenu ("Alice") et l'IP.
        // On suppose que votre UDPMessage analyse "Alice" et met le type à 3.
        UDPMessage msg = new UDPMessage("Alice", senderIp);

        // Vérification pré-requis (Debug) : on s'assure que le message est bien vu comme Type 3
        // Si cette ligne échoue, c'est que la classe UDPMessage n'analyse pas correctement le string "Alice"
        if (msg.getMessageType() != 3) {
            System.out.println("ATTENTION: UDPMessage n'a pas détecté 'Alice' comme Type 3, mais " + msg.getMessageType());
            // On force le type pour tester le CONTROLEUR (si vous avez un setter)
            // msg.setMessageType(3);
        }

        // Action : Le contrôleur traite le message
        controller.handleUDPMessage(msg);

        // Vérification : Alice doit être dans la liste
        assertTrue("Alice devrait être ajoutée à la liste", contactList.hasNickname("Alice"));
        assertEquals("L'IP d'Alice doit être correcte", senderIp, contactList.getContactByIp(senderIp).getIpAddress());
    }

    @Test
    public void testHandleContactDisconnect() {
        // Scénario : Bob est connecté, puis il quitte
        try { contactList.addContact(new Contact("Bob", "192.168.1.60")); } catch (Exception e) {}
        assertTrue(contactList.hasNickname("Bob"));

        // CORRECTION : On passe "Q" (le signal de quit)
        UDPMessage msg = new UDPMessage("EXIT-CHATSYSTEM", "192.168.1.60");

        // Action
        controller.handleUDPMessage(msg);

        // Vérification
        assertFalse("Bob ne devrait plus être dans la liste après réception de 'Q'", contactList.hasNickname("Bob"));
    }

    @Test
    public void testIgnoreMyOwnEcho() throws Exception {
        String myIp = InetAddress.getLocalHost().getHostAddress();

        // CORRECTION : Message venant de MOI avec mon pseudo
        UDPMessage msg = new UDPMessage(myNickname, myIp);

        controller.handleUDPMessage(msg);

        assertFalse("Je ne devrais pas m'ajouter moi-même à la liste", contactList.hasNickname(myNickname));
    }
}