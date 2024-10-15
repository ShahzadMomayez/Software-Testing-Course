package mizdooni;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import mizdooni.model.Address;
import mizdooni.model.Restaurant;
import mizdooni.model.Review;
import mizdooni.model.Table;
import mizdooni.model.User;
import mizdooni.model.Rating;
import mizdooni.model.User.Role;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.LocalDateTime;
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
    void get_table_existing()
    {
        Table table1 = new Table(1 , restaurant.getId(),2);
        Table table2 = new Table(2, restaurant.getId(),4);
        
        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertNotNull(restaurant.getTable(table1.getTableNumber()));
        assertEquals(restaurant.getTable(table1.getTableNumber()),table1);
    }
    @Test
    void get_table_not_existing()
    {
        Table table1 = new Table(1 , restaurant.getId(),2);
        Table table2 = new Table(2, restaurant.getId(),4);
        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertNull(restaurant.getTable(5));
    }
    @Test 
    void add_review_testing()
    {
        User customer = new User("Shahzad", "1234", "something.1234@test.com", null, Role.client);
        Rating rating  = new Rating();
        rating.food = 4.7;
        rating.service = 2.0;
        rating.ambiance = 1.0;
        rating.overall = 3.0;
        Review review  = new Review(customer,rating, "Food was good but service was awful", LocalDateTime.now().plusDays(-1));
        restaurant.addReview(review);
        assertEquals(restaurant.getStarCount(), 3);
    }
}
