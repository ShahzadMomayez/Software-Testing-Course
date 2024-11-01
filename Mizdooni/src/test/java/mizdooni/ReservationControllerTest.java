package mizdooni;

import mizdooni.controllers.ReservationController;
import mizdooni.exceptions.*;
import mizdooni.model.*;
import mizdooni.response.Response;
import mizdooni.response.ResponseException;
import mizdooni.service.ReservationService;
import mizdooni.service.RestaurantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.internal.matchers.Equality;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.Assert;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReservationControllerTest {
    @Mock
    RestaurantService restaurantService;
    @Mock
    ReservationService reservationService;
    @InjectMocks
    ReservationController reservationController;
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
    public void addReservation_returnsOK_when()  throws UserNotFound, ManagerReservationNotAllowed, InvalidWorkingTime, RestaurantNotFound, TableNotFound,
            DateTimeInThePast, ReservationNotInOpenTimes
    {
        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(restaurant);
        Reservation reservation = new Reservation(customer,restaurant,reservedTable, LocalDateTime.now().minusHours(-2));
        when(reservationService.reserveTable(restaurant.getId(),2,LocalDateTime.parse("2024-10-28 10:30", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))).thenReturn(reservation);
        Map<String,String> parms = new HashMap<>();
        parms.put("people","2");
        parms.put("datetime","2024-10-28 10:30");

        Response response  = reservationController.addReservation(restaurant.getId(),parms);
        assertEquals(response,Response.ok("reservation done"));
    }

    @Test
    public void getReservation_returnInstanceOfResponse_when_everyThingsValid() throws RestaurantNotFound, UserNotManager, InvalidManagerRestaurant, TableNotFound
    {
        Reservation reservation = new Reservation(customer,restaurant,reservedTable, LocalDateTime.now().minusHours(-2));

        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(restaurant);
        when(reservationService.getReservations(restaurant.getId(),reservedTable.getTableNumber(), LocalDate.parse("2024-11-10", DateTimeFormatter.ofPattern("yyyy-MM-dd")))).thenReturn(null);
        var result = reservationController.getReservations(restaurant.getId(),reservedTable.getTableNumber(),"2024-11-10");
        assertInstanceOf(Response.class,result);
    }
    @Test
    public void getCustomerReservations_returnsInstanceOfResponse_when()throws UserNotFound, UserNoAccess
    {
        when(reservationService.getCustomerReservations(customer.getId())).thenReturn(null);
        var result= reservationController.getCustomerReservations(customer.getId());
        assertInstanceOf(Response.class , result);

    }
    @Test
    public void cancelReservation_returnsOk_whenUserHasLoggedInAndHasReservation() throws UserNotFound, ReservationNotFound, ReservationCannotBeCancelled
    {
        doNothing().when(reservationService).cancelReservation(2);
        assertInstanceOf(Response.class, reservationController.cancelReservation(2));
    }
    @Test
    public void getAvailableTimes_returnsOk_when() throws RestaurantNotFound, DateTimeInThePast, BadPeopleNumber
    {
        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(restaurant);
        when(reservationService.getAvailableTimes(restaurant.getId(),2, LocalDate.parse("2024-12-12", DateTimeFormatter.ofPattern("yyyy-MM-dd")))).thenReturn(null);
        var res = reservationController.getAvailableTimes(restaurant.getId() , 2, "2024-12-12");
        assertInstanceOf(Response.class,res);
    }

    @Test
    public void cancelReservation_throws_whenUserHasNotLoggedInOrHasReservation() throws UserNotFound, ReservationNotFound, ReservationCannotBeCancelled
    {
        doThrow(new RuntimeException("User not found"))
                .when(reservationService).cancelReservation(restaurant.getId());
        ResponseException exception = assertThrows(ResponseException.class, () -> {
            reservationController.cancelReservation(restaurant.getId());
        });
    }
    @Test
    public void getReservations_throwsException_whenDateStringIsNull()throws RestaurantNotFound, UserNotManager, InvalidManagerRestaurant, TableNotFound
    {
        Reservation reservation = new Reservation(customer,restaurant,reservedTable, LocalDateTime.now().minusHours(-2));

        when(restaurantService.getRestaurant(restaurant.getId())).thenReturn(restaurant);
        when(reservationService.getReservations(restaurant.getId(),reservedTable.getTableNumber(), null)).thenReturn(null);
        var result = reservationController.getReservations(restaurant.getId(),reservedTable.getTableNumber(),"");
        assertInstanceOf(Response.class,result);
    }
    //
    @Test
    public void addReservation_throwsBadRequest_whenDateFormatIsInvalid() {
        when(restaurantService.getRestaurant(anyInt())).thenReturn(restaurant);

        Map<String, String> invalidParams = new HashMap<>();
        invalidParams.put("people", "2");
        invalidParams.put("datetime", "invalid-datetime");

        ResponseException exception = assertThrows(ResponseException.class, () -> {
            reservationController.addReservation(restaurant.getId(), invalidParams);
        });

        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "bad parameter type");
    }

    @Test
    public void getCustomerReservations_throwsNotFound_whenCustomerIdIsInvalid() throws UserNotFound, UserNoAccess {
        doThrow(new UserNotFound()).when(reservationService).getCustomerReservations(anyInt());

        ResponseException exception = assertThrows(ResponseException.class, () -> {
            reservationController.getCustomerReservations(-1);
        });

        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "User not found.");
    }


}
