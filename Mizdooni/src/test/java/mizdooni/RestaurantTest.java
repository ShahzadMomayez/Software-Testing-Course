package mizdooni;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.junit.After;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import mizdooni.model.Address;
import mizdooni.model.Rating;
import mizdooni.model.Restaurant;
import mizdooni.model.Review;
import mizdooni.model.Table;
import mizdooni.model.User;
import mizdooni.model.User.Role;

public class RestaurantTest {
    Restaurant restaurant;

    @BeforeEach
    void construct_members() {
        User manager = new User("Hatef", "EOT-x", null, null, Role.manager);
        LocalTime startTime = LocalTime.now(), endTime = LocalTime.now().plusHours(9);
        restaurant = new Restaurant("Rospe", manager, "Fast Food ", startTime, endTime, "I have no idea about this ",
                new Address("Iran", "Tehran", "Kargar"), null);
    }

    @Test
    public void adding_table_successfully() {
        Table table = new Table(1, restaurant.getId(), 2);
        restaurant.addTable(table);
        assertEquals(restaurant.getTables().size(), 1);
        assertEquals(restaurant.getTables().get(0), table);
    }

    @Test
    void get_existing_table_correctly() {
        Table table1 = new Table(1, restaurant.getId(), 2);
        Table table2 = new Table(2, restaurant.getId(), 4);

        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertNotNull(restaurant.getTable(table1.getTableNumber()));
        assertEquals(restaurant.getTable(table1.getTableNumber()), table1);
    }

    @Test
    void get_not_existing_table_returns_null() {
        Table table1 = new Table(1, restaurant.getId(), 2);
        Table table2 = new Table(2, restaurant.getId(), 4);
        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertNull(restaurant.getTable(5));
    }

    @Test
    void add_review_star_count_test() {
        User customer = new User("Shahzad", "1234", "something.1234@test.com", null, Role.client);
        Rating rating = new Rating();
        rating.food = 4.7;
        rating.service = 2.0;
        rating.ambiance = 1.0;
        rating.overall = 3.0;
        Review review = new Review(customer, rating, "Food was good but service was awful",
                LocalDateTime.now().plusDays(-1));
        restaurant.addReview(review);
        assertEquals(restaurant.getStarCount(), 3);
    }

    @Test
    void adding_table_with_same_id_check_no_duplication() {
        Table table1 = new Table(1, restaurant.getId(), 2);
        Table table2 = new Table(1, restaurant.getId(), 4);
        Table table3 = new Table(1, restaurant.getId(), 6);

        restaurant.addTable(table1);
        restaurant.addTable(table2);
        restaurant.addTable(table3);

        var sorted = restaurant.getTables().stream().sorted(Comparator.comparing(Table::getTableNumber))
                .collect(Collectors.toList());
        assertTrue(sorted.size() >= 1);

        for (int i = 1; i < sorted.size(); i++) {
            assertNotEquals(sorted.get(i).getTableNumber(), sorted.get(i - 1).getTableNumber());
        }

    }

    @Test
    void get_max_seats_from_restaurant_without_table_returns_zero() {
        assertEquals(restaurant.getMaxSeatsNumber(), 0);
    }

    @ParameterizedTest
    @CsvSource({
            "4, 5, 6, 6 ",
            "3, 3, 2, 3 ",
            "7, 5, 5, 7",
            "0, 0, 0, 0",
            "-1, -1, -2, -1"
    })
    void get_max_seat_returns_expected(int seats1, int seats2, int seats3, int expected) {
        Table table1 = new Table(1, restaurant.getId(), seats1);
        Table table2 = new Table(1, restaurant.getId(), seats2);
        Table table3 = new Table(1, restaurant.getId(), seats3);
        restaurant.addTable(table3);
        restaurant.addTable(table1);
        restaurant.addTable(table2);
        assertEquals(restaurant.getMaxSeatsNumber(), expected);
    }




    @After
    public void remove_test_tail() {
        restaurant = null;
    }
}
