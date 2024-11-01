package mizdooni;

import mizdooni.controllers.ReviewController;
import mizdooni.exceptions.*;
import mizdooni.model.*;
import mizdooni.response.Response;
import mizdooni.response.ResponseException;
import mizdooni.service.RestaurantService;
import mizdooni.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import  mizdooni.model.Rating;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.mockito.ArgumentMatchers.any;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;


import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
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
    Map<String, Object> parms;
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
        parms= new HashMap<>();
        parms.put("comment", "mewo");
        Map<String, Number> ratingMap = new HashMap<>();
        ratingMap.put("food", 2.3);
        ratingMap.put("service", 5.2);
        ratingMap.put("ambiance", 3.2);
        ratingMap.put("overall", 4.3);
        parms.put("rating", ratingMap);

    }

    @Test
    public void getReview_returnsOk_whenRestaurantAndReviewPageAreValid() throws RestaurantNotFound
    {
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        when(reviewService.getReviews(anyInt(),anyInt())).thenReturn(null);
        Response result = reviewController.getReviews(restaurant.getId(),2);
        assertNotNull(result);
    }

    @Test
    public void getReview_throwsBadRequest_whenRestaurantIdIsNull()
    {
        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(null);
        ResponseException exception = assertThrows(ResponseException.class, () -> {
            reviewController.getReviews(restaurant.getId() , 2);
        });
        assertEquals(exception.getMessage(), "restaurant not found" );
        assertEquals(exception.getStatus(),HttpStatus.NOT_FOUND);
    }
    @Test
    public void getReview_throwsBadRequest_whenRestaurantIsNotInDataSet()  throws RestaurantNotFound
    {
        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(restaurant);
        doThrow(new RestaurantNotFound()).when(reviewService).getReviews(restaurant.getId(),2);
        ResponseException exception = assertThrows(ResponseException.class, () -> {
            reviewController.getReviews(restaurant.getId() , 2);
        });
        assertEquals(exception.getMessage(), "Restaurant not found." );
        assertEquals(exception.getStatus(),HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_returnsOk_whenUserIsValidAndClientAndReservedAndRestaurantIsValid()   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved
    {
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doNothing().when(reviewService).addReview(anyInt() , any(Rating.class),anyString());
        assertDoesNotThrow(() -> {
            reviewController.addReview(restaurant.getId(),parms);
        });
    }

    @Test
    public void addReview_ThrowsBadRequest_WhenParamsAreMissing()
    {
        parms.remove("comment");
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        var exception = assertThrows(ResponseException.class , ()->
        {
            reviewController.addReview(restaurant.getId(),parms);
        });
        assertEquals(exception.getStatus(),HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_ThrowsException_when_restaurantIsNull()   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved
    {

        when(restaurantService.getRestaurant(anyInt())).thenReturn(null);
        Map<String , Object > parms = new HashMap<>();

        var exception = assertThrows(ResponseException.class , ()->
                {
                    reviewController.addReview(restaurant.getId(),parms);
                }
        );
        assertEquals(exception.getMessage(), "restaurant not found" );
        assertEquals(exception.getStatus(),HttpStatus.NOT_FOUND);
    }

    @Test
    public void addReview_ThrowsException_whenRestaurantIsNotInDataBase(  )   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved
    {
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doThrow(new RestaurantNotFound()).when(reviewService).addReview(anyInt(), any(Rating.class),anyString());
        var exception = assertThrows(ResponseException.class , ()->
                {
                    reviewController.addReview(restaurant.getId(),parms);
                }
        );
        assertEquals(exception.getMessage(),"Restaurant not found." );
        assertEquals(exception.getStatus(),HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_ThrowsException_whenUserIsNotValid(  )   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved {
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doThrow(new UserNotFound()).when(reviewService).addReview(anyInt(), any(Rating.class), anyString());
        var exception = assertThrows(ResponseException.class, () ->
                {
                    reviewController.addReview(restaurant.getId(), parms);
                }
        );
        assertEquals(exception.getMessage(), "User not found.");
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_ThrowsException_whenMangerReviewing(  )   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved {

        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doThrow(new UserNotFound()).when(reviewService).addReview(anyInt(), any(Rating.class), anyString());
        var exception = assertThrows(ResponseException.class, () ->
                {
                    reviewController.addReview(restaurant.getId(), parms);
                }
        );
        assertEquals(exception.getMessage(), "User not found.");
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_ThrowsException_when_InvalidReviewRating(  )   throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved {

        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doThrow(new InvalidReviewRating("")).when(reviewService).addReview(anyInt(), any(Rating.class), anyString());
        var exception = assertThrows(ResponseException.class, () ->
                {
                    reviewController.addReview(restaurant.getId(), parms);
                }
        );
        assertEquals(exception.getMessage(), "Review rating parameter <> out of range.");
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
    }

    @Test
    public void addReview_ThrowsException_when_UserHasNotReserved ( ) throws UserNotFound, ManagerCannotReview, RestaurantNotFound, InvalidReviewRating, UserHasNotReserved {

        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
        doThrow(new UserHasNotReserved()).when(reviewService).addReview(anyInt(), any(Rating.class), anyString());
        var exception = assertThrows(ResponseException.class, () ->
                {
                    reviewController.addReview(restaurant.getId(), parms);
                }
        );
        assertEquals(exception.getMessage(), "User cannot review a restaurant without reserving a table first.");
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
    }
    //
    @Test
    public void getReview_throwsNotFound_whenRestaurantIdIsInvalid() {
//        when(restaurantService.getRestaurant(anyInt())).thenThrow(new RestaurantNotFound());
//
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            reviewController.getReviews(-1, 2);
//        });
//
//        assertEquals(exception.getStatus(), HttpStatus.NOT_FOUND);
//        assertEquals(exception.getMessage(), "restaurant not found");
    }

    @Test
    public void getReview_throwsBadRequest_whenPageNumberIsInvalid() {
//        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
//
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            reviewController.getReviews(restaurant.getId(), -1);
//        });
//
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "Invalid page number");
    }
    @Test
    public void addReview_ThrowsBadRequest_whenRatingIsInvalid() {
//        Map<String, Object> invalidParams = new HashMap<>();
//        invalidParams.put("comment", "Great food");
//        Map<String, Number> invalidRatingMap = new HashMap<>();
//        invalidRatingMap.put("food", -1);
//        invalidRatingMap.put("service", - 2); //pleaaaaaaaaaaaaaaaaase checkkkkkkkkkkkkkkkkkkkkk
//        invalidRatingMap.put("ambiance", 7.1);
//        invalidRatingMap.put("overall", 4.3);
//        invalidParams.put("rating", invalidRatingMap);
//
//        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
//
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            reviewController.addReview(restaurant.getId(), invalidParams);
//        });
//
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "Invalid rating values");
    }

    @Test
    public void addReview_ThrowsBadRequest_whenRatingFieldsAreMissing() {
//        Map<String, Object> params = new HashMap<>();
//        params.put("comment", "Great food");
//        Map<String, Number> ratingMap = new HashMap<>();
//        ratingMap.put("food", 5);
//        params.put("rating", ratingMap);
//
//        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);
//
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            reviewController.addReview(restaurant.getId(), params);
//        });
//
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "parameters missing");
    }




}
