package mizdooni;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import mizdooni.model.Address;
import mizdooni.model.Restaurant;
import mizdooni.model.Table;
import mizdooni.model.User;
import mizdooni.model.User.Role;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalTime;

public class RestaurantTest {
    Restaurant restaurant;
    @BeforeEach
    void construct_members()
    {
        User manager = new User("Hatef", "EOT-x", null, null, Role.manager);
        LocalTime startTime=LocalTime.now() , endTime = LocalTime.now().plusHours(9);
        restaurant = new Restaurant("Rospe", manager, "Fast Food ", startTime, endTime,"I have no idea about this ", new Address("Iran","Tehran","Kargar"), null);
    }
    @Test
    void table_adding_rightly()
    {
        Table table = new Table(1 , restaurant.getId(),2);
        restaurant.addTable(table);
        assertEquals(restaurant.getTables().size(),1);
        assertEquals(restaurant.getTables().get(0), table);
    }
    @Test
    void get_table_existing_in_restaurant()
    {
        Table table1 = new Table(1 , restaurant.getId(),2);
        Table table2 = new Table(2, restaurant.getId(),4);
        
        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertNotNull(restaurant.getTable(table1.getTableNumber()));
        assertEquals(restaurant.getTable(table1.getTableNumber()),table1);
    }
}
