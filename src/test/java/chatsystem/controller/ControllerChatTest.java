package chatsystem.controller;

import chatsystem.contacts.Contact;
import chatsystem.network.MessagingSession;
import chatsystem.ui.ViewChat;
import org.junit.Test;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.IOException;

import static org.junit.Assert.*;

public class ControllerChatTest {

    // --- CLASSES INTERNES (MOCKS/STUBS) POUR LE TEST ---

    // 1. Une fausse Vue qui ne fait qu'enregistrer ce qu'on lui demande d'afficher
    // On étend ViewChat pour pouvoir la passer au contrôleur
    class StubViewChat extends ViewChat {
        public String lastDisplayedSender = "";
        public String lastDisplayedMessage = "";
        public String textInField = "";

        // Constructeur factice pour éviter d'ouvrir une vraie fenêtre JFrame
        public StubViewChat(Contact c) {
            super(new Contact("Me", ""), c);
            // On cache la fenêtre immédiatement pour ne pas gêner le test
            this.setVisible(false);
        }

        @Override
        public void displayMessage(String sender, String message) {
            this.lastDisplayedSender = sender;
            this.lastDisplayedMessage = message;
        }

        @Override
        public String getMessageText() {
            return textInField;
        }

        @Override
        public void clearMessageField() {
            textInField = "";
        }

        // Simulation : L'utilisateur tape du texte
        public void simulateTyping(String text) {
            this.textInField = text;
        }
    }

    // 2. Une fausse Session qui enregistre les messages envoyés au lieu d'utiliser TCP
    class StubMessagingSession extends MessagingSession {
        public String lastSentMessage = "";

        public StubMessagingSession() throws IOException {
            super(null, null); // Pas de socket réel
        }

        @Override
        public void sendMessage(String message) {
            this.lastSentMessage = message;
        }

        @Override
        public void start() {
            // On ne lance pas de Thread dans le stub
        }

        /*@Override
        public boolean isAlive() {
            return true;
        }*/
    }

    // --- LES TESTS ---

    @Test
    public void testReceiveMessageUpdatesView() throws InterruptedException, IOException {
        Contact other = new Contact("Bob", "1.2.3.4");
        StubViewChat stubView = new StubViewChat(other);
        StubMessagingSession stubSession = new StubMessagingSession();

        // On utilise le constructeur "Serveur" pour injecter notre fausse session
        ControllerChat controller = new ControllerChat(stubSession, other, stubView);

        // Action : Simulation de réception d'un message TCP
        // Le contrôleur est MessageListener, on l'appelle directement
        controller.onMessageReceived("Hello from Bob");

        // ATTENTE : SwingUtilities.invokeLater est asynchrone, il faut attendre un peu
        Thread.sleep(200);

        // Vérification
        assertEquals("Le contrôleur doit dire à la vue d'afficher le bon émetteur", "Bob", stubView.lastDisplayedSender);
        assertEquals("Le contrôleur doit dire à la vue d'afficher le bon message", "Hello from Bob", stubView.lastDisplayedMessage);
    }

    @Test
    public void testSendMessageTriggersSession() throws IOException {
        Contact other = new Contact("Alice", "5.6.7.8");
        StubViewChat stubView = new StubViewChat(other);
        StubMessagingSession stubSession = new StubMessagingSession();

        ControllerChat controller = new ControllerChat(stubSession, other, stubView);

        // 1. Simulation : L'utilisateur tape "Coucou"
        stubView.simulateTyping("Coucou");

        // 2. Action : Simulation du clic sur le bouton "Send"
        // On crée un faux événement
        ActionEvent clickEvent = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Send");
        controller.actionPerformed(clickEvent);

        // 3. Vérifications

        // A-t-on envoyé le message via la session ?
        assertEquals("Le message envoyé au réseau doit être correct", "Coucou", stubSession.lastSentMessage);

        // A-t-on affiché le message localement ?
        assertEquals("L'affichage local doit indiquer 'Me'", "Me", stubView.lastDisplayedSender);
        assertEquals("Le message affiché doit être 'Coucou'", "Coucou", stubView.lastDisplayedMessage);

        // Le champ a-t-il été vidé ?
        assertEquals("Le champ de texte doit être vidé", "", stubView.textInField);
    }

    @Test
    public void testEmptyMessageIsNotSent() throws IOException {
        Contact other = new Contact("Alice", "5.6.7.8");
        StubViewChat stubView = new StubViewChat(other);
        StubMessagingSession stubSession = new StubMessagingSession();
        ControllerChat controller = new ControllerChat(stubSession, other, stubView);

        // Simulation : L'utilisateur tape des espaces
        stubView.simulateTyping("   ");

        // Action
        controller.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Send"));

        // Vérification : Rien ne doit être envoyé
        assertEquals("Aucun message ne doit être envoyé si vide", "", stubSession.lastSentMessage);
    }
}