package StepDefinitions;

import io.cucumber.java.en.*;
import mizdooni.model.*;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class RestaurantAverageRatingSteps {
    private Restaurant restaurant;


    @Given("a restaurant {string} with a manager {string} for average rating")
    public void aRestaurantWithManagerAverageRating(String restaurantName, String managerName) {
        User manager = new User(managerName, "password", managerName + "@example.com", null, User.Role.manager);
        LocalTime startTime = LocalTime.now();
        LocalTime endTime = LocalTime.now().plusHours(9);
        restaurant = new Restaurant(restaurantName, manager, "Fast Food", startTime, endTime, "Sample description", new Address("Iran", "Tehran", "Kargar"), null);
    }

    @Given("the restaurant has reviews for average rating:")
    public void theRestaurantHasReviewsForAverageRating(io.cucumber.datatable.DataTable dataTable) {
        for (Map<String, String> row : dataTable.asMaps()) {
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
            Review review = new Review(user, rating, comment, LocalDateTime.now().minusDays(1));

            restaurant.addReview(review);
        }
    }

    @When("the average rating is calculated")
    public void theAverageRatingIsCalculated() {
        // Calculation is already performed by the `getAverageRating` method.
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



    @Then("the average ratings should be:")
    public void theAverageRatingsShouldBe(io.cucumber.datatable.DataTable dataTable) {
        Rating average = restaurant.getAverageRating();
        List<Map<String, String>> rows = dataTable.asMaps();
        for (Map<String, String> row : rows) {
            assertEquals(Double.parseDouble(row.get("Food")), average.food, 0.01);
            assertEquals(Double.parseDouble(row.get("Service")), average.service, 0.01);
            assertEquals(Double.parseDouble(row.get("Ambiance")), average.ambiance, 0.01);
            assertEquals(Double.parseDouble(row.get("Overall")), average.overall, 0.01);
        }
    }




    ///
    @Given("a restaurant {string} managed by user {string} for average rating")
    public void aRestaurantManagedByUserForAverageRating(String restaurantName, String managerName) {
        User manager = new User(managerName, "password", managerName + "@example.com", null, User.Role.manager);
        restaurant = new Restaurant(restaurantName, manager, "Fine Dining", null, null, "Great ambiance", null, null);
    }

    @Given("the following reviews exist:")
    public void githeFollowingReviewsExist(io.cucumber.datatable.DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps();
        for (Map<String, String> row : rows) {
            String username = row.get("User");
            double food = Double.parseDouble(row.get("Food"));
            double service = Double.parseDouble(row.get("Service"));
            double ambiance = Double.parseDouble(row.get("Ambiance"));
            double overall = Double.parseDouble(row.get("Overall"));

            User user = new User(username, "password", username + "@example.com", null, User.Role.client);
            Rating rating = new Rating();
            rating.food = food;
            rating.service = service;
            rating.ambiance = ambiance;
            rating.overall = overall;

            Review review = new Review(user, rating, "Sample comment", null);
            restaurant.addReview(review);
        }
    }

    @When("I calculate the average rating of the restaurant")
    public void iCalculateTheAverageRatingOfTheRestaurant() {

    }
}
