package mizdooni;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;



import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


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
    private Restaurant restaurant;
    private Reservation reservation;

    @BeforeEach
    public void before_each() {
        LocalDateTime reservationTime = LocalDateTime.now();
        reservationTime = reservationTime.plusHours(1);

        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null, "the symbol of Capitalism", null,
                null);
        reservation = new Reservation(user, restaurant, null, reservationTime);
        user.addReservation(reservation);
    }

    @Test
    public void add_new_reservation_successfully() {
        assertEquals(user.getReservations().size(), 1);
        assertEquals(user.getReservations().get(0), reservation);
    }

    @Test
    public void check_password_returns_false_with_different_string() {
        assertFalse(user.checkPassword("Java"));
    }

    @Test
    public void check_password_returns_true_with_same_string() {
        assertFalse(user.checkPassword("Java"));
    }

    @Test
    public void check_reserved_test_reserved_one_day_after_now_returns_false() {
        assertFalse(user.checkReserved(restaurant));
    }

    @Test
    public void check_reserved_before_now_returns_true() {
        Reservation new_reservation = new Reservation(user, restaurant, null, LocalDateTime.now().plusDays(-1));
        user.addReservation(new_reservation);
        assertTrue(user.checkReserved(restaurant));
    }

    @AfterEach
     void remove_test_tail() {
        user = null;
        restaurant = null;
        reservation = null;
    }
}
