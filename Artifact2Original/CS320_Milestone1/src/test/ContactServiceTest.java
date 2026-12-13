package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContactServiceTest {

    private ContactService service;

    @BeforeEach
    void setUp() {
        service = new ContactService();
    }

    @Test
    void testAddContactSuccess() {
        Contact contact = new Contact("001", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);

        // Updating should be allowed now
        service.updateFirstName("001", "Jane");
        assertEquals("Jane", contact.getFirstName());
    }

    @Test
    void testAddDuplicateContactId() {
        Contact c1 = new Contact("001", "John", "Doe", "1234567890", "123 Main St");
        Contact c2 = new Contact("001", "Jane", "Smith", "0987654321", "456 Elm St");

        service.addContact(c1);
        assertThrows(IllegalArgumentException.class, () -> service.addContact(c2));
    }

    @Test
    void testDeleteContactSuccess() {
        Contact contact = new Contact("100", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);
        service.deleteContact("100");

        assertThrows(IllegalArgumentException.class, () -> service.updateFirstName("100", "Fail"));
    }

    @Test
    void testDeleteContactFailsWhenNotFound() {
        assertThrows(IllegalArgumentException.class, () -> service.deleteContact("doesNotExist"));
    }

    @Test
    void testUpdateFirstName() {
        Contact contact = new Contact("200", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);
        service.updateFirstName("200", "Alex");

        assertEquals("Alex", contact.getFirstName());
    }

    @Test
    void testUpdateLastName() {
        Contact contact = new Contact("201", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);
        service.updateLastName("201", "Brown");

        assertEquals("Brown", contact.getLastName());
    }

    @Test
    void testUpdatePhone() {
        Contact contact = new Contact("202", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);
        service.updatePhone("202", "0987654321");

        assertEquals("0987654321", contact.getPhone());
    }

    @Test
    void testUpdateAddress() {
        Contact contact = new Contact("203", "John", "Doe", "1234567890", "123 Main St");
        service.addContact(contact);
        service.updateAddress("203", "500 New Road");

        assertEquals("500 New Road", contact.getAddress());
    }

    @Test
    void testUpdateFailsWhenIdNotFound() {
        assertThrows(IllegalArgumentException.class, () -> service.updateFirstName("999", "Test"));
    }
}


