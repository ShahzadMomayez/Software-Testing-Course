package StepDefinitions;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import mizdooni.model.*;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import io.cucumber.java.Before;
import io.cucumber.java.After;

public class RestaurantAverageRatingSteps {

    private Restaurant restaurant;


    @Given("a restaurant {string} with a manager {string} for average rating")
    public void aRestaurantWithManagerAverageRating(String restaurantName, String managerName) {
        User manager = new User(managerName, "EOT-x", null, null, User.Role.manager);
        LocalTime startTime = LocalTime.now();
        LocalTime endTime = LocalTime.now().plusHours(9);
        restaurant = new Restaurant(restaurantName, manager, "Fast Food", startTime, endTime, "I have no idea about this", new Address("Iran", "Tehran", "Kargar"), null);
    }

    @Given("the restaurant has the following reviews:")
    public void theRestaurantHasTheFollowingReviews(io.cucumber.datatable.DataTable dataTable) {
        for (java.util.Map<String, String> row : dataTable.asMaps()) {
            String username = row.get("user");
            double food = Double.parseDouble(row.get("food"));
            double service = Double.parseDouble(row.get("service"));
            double ambiance = Double.parseDouble(row.get("ambiance"));
            double overall = Double.parseDouble(row.get("overall"));
            String comment = row.get("comment");

            User user = new User(username, "password", username + "@test.com", null, User.Role.client);
            Rating rating = new Rating();
            rating.food = food;
            rating.service = service;
            rating.ambiance = ambiance;
            rating.overall = overall;
            Review review = new Review(user, rating, comment, LocalDateTime.now().plusDays(-1));

            restaurant.addReview(review);
        }
    }

    @When("the average rating is calculated")
    public void theAverageRatingIsCalculated() {
        // calculation happens in the steps below.
    }

    @Then("the average food rating should be {double}")
    public void theAverageFoodRatingShouldBe(Double expectedFoodRating) {
        assertEquals(expectedFoodRating, restaurant.getAverageRating().food, 0.1);
    }

    @Then("the average service rating should be {double}")
    public void theAverageServiceRatingShouldBe(Double expectedServiceRating) {
        assertEquals(expectedServiceRating, restaurant.getAverageRating().service, 0.1);
    }

    @Then("the average ambiance rating should be {double}")
    public void theAverageAmbianceRatingShouldBe(Double expectedAmbianceRating) {
        assertEquals(expectedAmbianceRating, restaurant.getAverageRating().ambiance, 0.1);
    }

    @Then("the average overall rating should be {double}")
    public void theAverageOverallRatingShouldBe(Double expectedOverallRating) {
        assertEquals(expectedOverallRating, restaurant.getAverageRating().overall, 0.1);
    }
    @After
    public void removeTail() {
        restaurant = null;
    }
}

