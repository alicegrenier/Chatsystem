package chatsystem.contacts;

import org.junit.Test;
import static org.junit.Assert.*;

public class ContactTest {

    /**
     * Vérifie que le constructeur assigne bien les valeurs
     */
    @Test
    public void testConstructorAndGetters() {
        String nickname = "Alice";
        String ip = "192.168.0.1";

        Contact c = new Contact(nickname, ip);

        assertEquals("Le pseudo doit être celui passé au constructeur", nickname, c.getNickname());
        assertEquals("L'IP doit être celle passée au constructeur", ip, c.getIpAddress());
    }

    /**
     * CRITIQUE : Teste l'égalité entre deux objets différents
     * mais ayant les mêmes données (Value Equality).
     */
    @Test
    public void testEquals() {
        Contact c1 = new Contact("Bob", "10.0.0.1");
        Contact c2 = new Contact("Bob", "10.0.0.1"); // Même données que c1
        Contact c3 = new Contact("Charlie", "10.0.0.1"); // Pseudo différent
        Contact c4 = new Contact("Bob", "10.0.0.2"); // IP différente

        // 1. Reflexivité
        assertEquals("Un objet doit être égal à lui-même", c1, c1);

        // 2. Symétrie (Objets distincts en mémoire, mais contenu identique)
        assertEquals("Deux contacts avec les mêmes infos doivent être égaux", c1, c2);
        assertEquals("Deux contacts avec les mêmes infos doivent être égaux", c2, c1);

        // 3. Différences
        assertNotEquals("Doit être différent si le pseudo change", c1, c3);
        assertNotEquals("Doit être différent si l'IP change", c1, c4);

        // 4. Null et autres types
        assertNotEquals("Ne doit pas être égal à null", c1, null);
        assertNotEquals("Ne doit pas être égal à une String", c1, "Bob");
    }

    /**
     * CRITIQUE : Teste le contrat hashCode.
     * Si deux objets sont equals(), ils DOIVENT avoir le même hashCode.
     * C'est vital pour les HashMap ou HashSet.
     */
    @Test
    public void testHashCode() {
        Contact c1 = new Contact("Alice", "127.0.0.1");
        Contact c2 = new Contact("Alice", "127.0.0.1");

        assertEquals(c1, c2); // Pré-requis
        assertEquals("Si equals est vrai, hashCode doit être identique", c1.hashCode(), c2.hashCode());
    }

    /**
     * Teste l'affichage (ToString).
     * Utile pour le débogage et l'affichage dans certaines JList par défaut.
     */
    @Test
    public void testToString() {
        Contact c = new Contact("Zorro", "1.1.1.1");
        String str = c.toString();

        assertNotNull(str);
        // On vérifie juste que le string contient au moins le pseudo
        assertTrue("Le toString doit contenir le pseudo", str.contains("Zorro"));
    }

    /**
     * Teste les setters (si ta classe Contact en possède).
     */
    @Test
    public void testSetters() {
        Contact c = new Contact("OldName", "0.0.0.0");

        c.setNickname("NewName");
        assertEquals("NewName", c.getNickname());

        c.setIpAddress("1.1.1.1");
        assertEquals("1.1.1.1", c.getIpAddress());
    }
}
