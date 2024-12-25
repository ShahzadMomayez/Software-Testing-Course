package StepDefinitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import mizdooni.model.*;
import io.cucumber.java.After;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import static org.junit.Assert.assertEquals;
import java.time.LocalTime;

public class RestaurantSteps {

    private Restaurant restaurant;
    private User customer;
    private Review review;


    @Given("a restaurant {string} with a manager {string}")
    public void aRestaurantWithManager(String restaurantName, String managerName) {
        User manager = new User(managerName, "EOT-x", null, null, User.Role.manager);
        LocalTime startTime = LocalTime.now();
        LocalTime endTime = LocalTime.now().plusHours(9);
        restaurant = new Restaurant(restaurantName, manager, "Fast Food", startTime, endTime, "I have no idea about this", new Address("Iran", "Tehran", "Kargar"), null);
    }



    @Given("the restaurant has a customer {string} who adds a review")
    public void theRestaurantHasACustomerWhoAddsAReview(String customerName) {
        customer = new User(customerName, "1234", "something.1234@test.com", null, User.Role.client);
    }

    @When("the review is added with a rating of {double} for food, {double} for service, {double} for ambiance, and {double} for overall")
    public void theReviewIsAddedWithARating(Double foodRating, Double serviceRating, Double ambianceRating, Double overallRating) {
        Rating rating = new Rating();
        rating.food = foodRating;
        rating.service = serviceRating;
        rating.ambiance = ambianceRating;
        rating.overall = overallRating;

        review = new Review(customer, rating, "Food was good but service was awful", LocalDateTime.now().plusDays(-1));
        restaurant.addReview(review);
    }

    @Then("the restaurant's star count should be {int}")
    public void theRestaurantStarCountShouldBe(int expectedStarCount) {
        assertEquals(expectedStarCount, restaurant.getStarCount());
    }

    @After
    public void setup() {
        restaurant = null;
        customer = null;
        review = null;
    }
}
