package mizdooni;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.After;
import org.junit.Assert;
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
        LocalDateTime reservationTime = LocalDateTime.now();
        reservationTime = reservationTime.plusHours(1);

        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null,"the symbol of Capitalism", null, null);
        reservation = new Reservation(user, restaurant, null, reservationTime);
        user.addReservation(reservation);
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
    @Test
    void check_reserved_test_reserved_one_day_after_now()
    {
       assertFalse(user.checkReserved(restaurant));
    }
    @Test
    void check_reserved_before_now()
    {
        Reservation new_reservation= new Reservation(user, restaurant,null, LocalDateTime.now().plusDays(-1));
        user.addReservation(new_reservation);
        assertTrue(user.checkReserved(restaurant));
    }
    @After
    void remove_test_tail()
    {
        user = null;
        restaurant  = null;
        reservation = null;
    }
}
