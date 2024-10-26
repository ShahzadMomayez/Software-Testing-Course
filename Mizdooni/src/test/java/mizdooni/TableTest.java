package mizdooni;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.After;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mizdooni.model.Reservation;
import mizdooni.model.Restaurant;
import mizdooni.model.User;
import mizdooni.model.User.Role;
import mizdooni.model.Table;

public class TableTest {
    private User user;
    private Restaurant restaurant;
    private Reservation reservation;
    private Table table;
    LocalDateTime reservationTime = LocalDateTime.now();

    @BeforeEach
    void before_each() {
        table = new Table(101, 201, 4);
        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null, "the symbol of Capitalism", null,
                null);
        reservation = new Reservation(user, restaurant, table, reservationTime);
    }

    @Test
    public void add_new_reservation_successfully() {
        table.addReservation(reservation);
        assertEquals(table.getReservations().size(), 1);
        assertEquals(table.getReservations().get(0), reservation);
    }

    @Test
    public void table_is_reserved_returns_false() {
        assertFalse(table.isReserved(LocalDateTime.now()));
    }

    @Test
    public void table_is_reserved_returns_true() {
        LocalDateTime time = LocalDateTime.now();
        Reservation reservation2 = new Reservation(user, restaurant, table, time);
        table.addReservation(reservation2);
        assertTrue(table.isReserved(time));

    }

    @Test
    public void successfully_get_table_number_which_is_reserved() {
        table.addReservation(reservation);
        assertEquals(table.getTableNumber(), 101);
    }

    @Test
    public void successfully_change_the_not_reserved_table_number() {
        table.setTableNumber(55);
        assertEquals(table.getTableNumber(), 55);
    }

    @Test
    public void successfully_change_the_reserved_table_number() {
        table.addReservation(reservation);
        table.setTableNumber(77);
        assertEquals(table.getTableNumber(), 77);
    }

    @Test
    public void successfully_get_the_seat_number_of_not_reserved_table() {
        assertEquals(table.getSeatsNumber(), 4);
    }

    @Test
    public void successfully_get_the_seat_number_of_reserved_table() {
        table.addReservation(reservation);
        assertEquals(table.getSeatsNumber(), 4);
    }

    @After
    public void remove_test_tail() {
        table = null;
        user = null;
        restaurant = null;
        reservation = null;
    }

}
