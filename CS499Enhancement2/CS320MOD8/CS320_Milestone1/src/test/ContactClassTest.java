package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import cs320.ContactClass;

class ContactClassTest {
    @Test void contactCreationSuccess() {
        ContactClass c = new ContactClass("12345", "John", "Doe", "1234567890", "123 Main Street");
        assertEquals("12345", c.getContactId()); assertEquals("John", c.getFirstName());
        assertEquals("Doe", c.getLastName()); assertEquals("1234567890", c.getPhone()); assertEquals("123 Main Street", c.getAddress());
    }
    @Test void invalidContactId() { assertThrows(IllegalArgumentException.class, () -> new ContactClass("12345678901", "John", "Doe", "1234567890", "123 Main")); }
    @Test void invalidNames() {
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", null, "Doe", "1234567890", "123 Main"));
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "TooLongFirstName", "Doe", "1234567890", "123 Main"));
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", null, "1234567890", "123 Main"));
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", "TooLongLastName", "1234567890", "123 Main"));
    }
    @Test void invalidPhone() {
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", "Doe", "12345", "123 Main"));
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", "Doe", "abcdefghij", "123 Main"));
    }
    @Test void invalidAddress() {
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", "Doe", "1234567890", null));
        assertThrows(IllegalArgumentException.class, () -> new ContactClass("1", "John", "Doe", "1234567890", "This address is longer than thirty characters"));
    }
    @Test void updateFields() {
        ContactClass c = new ContactClass("12345", "John", "Doe", "1234567890", "123 Main Street");
        c.setFirstName("Jane"); c.setLastName("Smith"); c.setPhone("0987654321"); c.setAddress("456 Oak Ave");
        assertEquals("Jane", c.getFirstName()); assertEquals("Smith", c.getLastName());
        assertEquals("0987654321", c.getPhone()); assertEquals("456 Oak Ave", c.getAddress());
    }
    @Test void contactIdIsImmutable() {
        ContactClass c = new ContactClass("12345", "John", "Doe", "1234567890", "123 Main Street");
        assertEquals("12345", c.getContactId());
    }
}
