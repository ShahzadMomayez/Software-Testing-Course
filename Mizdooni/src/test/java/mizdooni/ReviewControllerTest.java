package mizdooni;

import mizdooni.controllers.ReviewController;
import mizdooni.exceptions.RestaurantNotFound;
import mizdooni.model.Address;
import mizdooni.model.Restaurant;
import mizdooni.model.Table;
import mizdooni.model.User;
import mizdooni.response.Response;
import mizdooni.service.RestaurantService;
import mizdooni.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTest {
    @InjectMocks
    ReviewController reviewController;
    @Mock
    RestaurantService restaurantService;
    @Mock
    ReviewService reviewService;
    User manager;
    User customer;
    Restaurant restaurant;
    Address address;
    Table reservedTable;
    @BeforeEach
    public void setup()
    {
        address = new Address("Iran","Tehran","Enghelab");
        manager = new User("hot-f", "EOT-x","hatef.1382@gmail.com",address, User.Role.manager);
        customer = new User("Shahzad", "EOT-x","someemail.somewte.com",address, User.Role.client);
        restaurant = new Restaurant("mewo",manager,"Mewo2",
                LocalTime.now(),LocalTime.now().minusHours(-10),
                "mewo mewo mewo",address , "");
        reservedTable = new Table(2, restaurant.getId(),2);

    }
    @Test
    public void getReview_returnsOk_when() throws RestaurantNotFound
    {

        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        when(reviewService.getReviews(anyInt(),anyInt())).thenReturn(null);
        Response result = reviewController.getReviews(restaurant.getId(),2);
        assertNotNull(result);
    }

}
