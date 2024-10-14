package mizdooni;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mizdooni.model.Reservation;
import mizdooni.model.Restaurant;
import mizdooni.model.User;
import mizdooni.model.User.Role;
public class UserTest {
    private User user;
    private Restaurant restaurant ;
    private Reservation reservation;
    @BeforeEach
    void before_each()
    {
        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null,"the symbol of Capitalism", null, null);
        reservation = new Reservation(user, restaurant, null, null);
        user.addReservation(reservation);
    }
    @Test
    void testTest()
    {
        System.out.println("Hi Iam Test Running");
    }
    @Test 
    void add_new_reservation()
    {
    
        assertEquals(user.getReservations().size(), 1);
        assertEquals(user.getReservations().get(0), reservation);
    }
    @Test
    void check_password_test()
    {
        assertTrue(user.checkPassword("EOT-x"));
        assertFalse(user.checkPassword("Java"));
    }
 
}
