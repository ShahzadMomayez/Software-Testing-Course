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
    private Restaurant restaurant ;
    private Reservation reservation;
    private Table table1;
    private List<Reservation> reservations;
    LocalDateTime reservationTime = LocalDateTime.now();
    @BeforeEach
    void before_each()
    {
        
        table1 = new Table(101,201,4);
        user = new User("Hatef", "EOT-x", "hatef.1382@gmail.com", null, Role.client);
        restaurant = new Restaurant("Mac Donald", user, "Fast Food", null, null,"the symbol of Capitalism", null, null);
        reservation = new Reservation(user, restaurant, table1, reservationTime);

    }

    @Test
    public void successfully_add_new_reservation(){
        table1.addReservation(reservation);
        assertEquals(table1.getReservations().size(), 1);
        assertEquals(table1.getReservations().get(0), reservation);
    }

    @Test
    public void test_table_is_not_reserved(){
        assertFalse(table1.isReserved(LocalDateTime.now()));
    }
    
    @Test 
    public void successfully_get_table_number_which_is_not_reserved(){       
        assertEquals(table1.getTableNumber(), 101);
    }

    @Test
    public void successfully_get_table_number_which_is_reserved(){
        table1.addReservation(reservation);
        assertEquals(table1.getTableNumber(), 101);
    }

    @Test
    public void successfully_change_the_not_reserved_table_number(){
       table1.setTableNumber(55);
       assertEquals(table1.getTableNumber(),55);
    }

    @Test
    public void successfully_change_the_reserved_table_number(){
       table1.addReservation(reservation);
       table1.setTableNumber(77);
       assertEquals(table1.getTableNumber(),77);
    }

    @Test
    public void successfully_get_the_seat_number_of_not_reserved_table(){
        assertEquals(table1.getSeatsNumber(), 4);
    }

    @Test
    public void successfully_get_the_seat_number_of_reserved_table(){
        table1.addReservation(reservation);
        assertEquals(table1.getSeatsNumber(), 4);
    } 

    

}

