package test;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import cs320.ContactClass;
import cs320.ContactService;
import java.util.List;


class ContactServiceTest {
    private ContactService service;
    @BeforeEach void setUp() { service = new ContactService(); }
    private ContactClass contact(String id, String first, String last) { return new ContactClass(id, first, last, "1234567890", "123 Main St"); }

    @Test void addAndRetrieveById() {
        ContactClass c = contact("001", "John", "Doe"); service.addContact(c);
        assertSame(c, service.getContactById("001"));
    }
    @Test void duplicateIdRejected() {
        service.addContact(contact("001", "John", "Doe"));
        assertThrows(IllegalArgumentException.class, () -> service.addContact(contact("001", "Jane", "Smith")));
    }
    @Test void deleteContact() {
        service.addContact(contact("100", "John", "Doe")); service.deleteContact("100");
        assertThrows(IllegalArgumentException.class, () -> service.getContactById("100"));
    }
    @Test void deleteMissingContactFails() { assertThrows(IllegalArgumentException.class, () -> service.deleteContact("missing")); }
    @Test void updatesWork() {
        ContactClass c = contact("200", "John", "Doe"); service.addContact(c);
        service.updateFirstName("200", "Alex"); service.updateLastName("200", "Brown");
        service.updatePhone("200", "0987654321"); service.updateAddress("200", "500 New Road");
        assertEquals("Alex", c.getFirstName()); assertEquals("Brown", c.getLastName());
        assertEquals("0987654321", c.getPhone()); assertEquals("500 New Road", c.getAddress());
    }
    @Test void updateMissingContactFails() { assertThrows(IllegalArgumentException.class, () -> service.updateFirstName("999", "Test")); }
    @Test void idIndexFindsContact() {
        ContactClass c = contact("abc", "Sam", "Lee"); service.addContact(c);
        assertSame(c, service.getContactById("abc"));
    }
    @Test void nameIndexesFindMatchesAndUpdateCorrectly() {
        ContactClass c1 = contact("01", "Alex", "Smith"); ContactClass c2 = contact("02", "Alex", "Jones");
        service.addContact(c1); service.addContact(c2);
        assertEquals(2, service.findByFirstName("Alex").size());
        assertEquals(List.of(c1), service.findByLastName("Smith"));
        service.updateFirstName("01", "Casey"); service.updateLastName("01", "Brown");
        assertTrue(service.findByFirstName("Alex").contains(c2)); assertFalse(service.findByFirstName("Alex").contains(c1));
        assertEquals(List.of(c1), service.findByLastName("Brown")); assertTrue(service.findByLastName("Smith").isEmpty());
    }
    @Test void sortingWorksByIdAndNames() {
        ContactClass z = contact("03", "Zoe", "Zulu"); ContactClass a = contact("01", "Amy", "Alpha"); ContactClass b = contact("02", "Bob", "Beta");
        service.addContact(z); service.addContact(b); service.addContact(a);
        assertEquals(List.of(a,b,z), service.getAllSortedById());
        assertEquals(List.of(a,b,z), service.getAllSortedByFirstName());
        assertEquals(List.of(a,b,z), service.getAllSortedByLastName());
    }
    @Test void filteringWorks() {
        ContactClass a = contact("01", "Amy", "Alpha"); ContactClass b = contact("02", "Bob", "Beta"); ContactClass c = contact("03", "Zoe", "Zulu");
        service.addContact(a); service.addContact(b); service.addContact(c);
        assertEquals(List.of(b,c), service.filter(x -> x.getFirstName().compareTo("B") >= 0));
        assertEquals(List.of(a), service.filter(x -> x.getLastName().endsWith("pha")));
    }
}
