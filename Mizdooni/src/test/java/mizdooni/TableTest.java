package mizdooni;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mizdooni.model.Reservation;
import mizdooni.model.Restaurant;
import mizdooni.model.User;
import mizdooni.model.User.Role;
import mizdooni.model.Table;

public class TableTest {
    private User user;
    private Restaurant restaurant ;
    private Reservation reservation;
    private Table table;
    private List<Reservation> reservations;
    @BeforeEach
    void before_each()
    {
        table = new Table(101,201,4);
        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null,"the symbol of Capitalism", null, null);
        reservation = new Reservation(user, restaurant, table, null);

    }

    @Test
    public void add_new_reservation(){
        table.addReservation(reservation);
        assertEquals(table.getReservations().size(), 1);
        assertEquals(table.getReservations().get(0), reservation);
    }

    @Test
    public void test_table_is_not_reserved(){
        assertFalse(table.isReserved(LocalDateTime.now()));
    }


    @Test 
    public void get_table_number(){       
        assertEquals(table.getTableNumber(), 101);
    }




}
