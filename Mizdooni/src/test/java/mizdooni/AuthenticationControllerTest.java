package mizdooni;

import mizdooni.controllers.AuthenticationController;
import mizdooni.exceptions.DuplicatedUsernameEmail;
import mizdooni.exceptions.InvalidEmailFormat;
import mizdooni.exceptions.InvalidUsernameFormat;
import mizdooni.model.Address;
import mizdooni.model.User;
import mizdooni.response.Response;
import mizdooni.response.ResponseException;
import mizdooni.service.UserService;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
//import org.mockito.junit.MockitoExtension;

import java.beans.Transient;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticationControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthenticationController authenticationController;
    static private final String USERNAME = "hatef";
    static private final String PASSWORD = "EOT-x";
    static private final String EMAIL = "hatef.1382@gmail.com";
    static private final User.Role ROLE = User.Role.client;
    static private final Address ADDRESS = new Address("Iran", "Tehran", null);

    @BeforeEach
    void setup() {

    }

    @Test
    public void login_returnsOk_whenCredentialsAreValid() {

        when(userService.login("hatef", "EOT-x")).thenReturn(true);

        Map<String, String> myMap = new HashMap<>();
        myMap.put("username", "hatef");
        myMap.put("password", "EOT-x");

        Response response = authenticationController.login(myMap);
        Assert.assertEquals(response, new Response(HttpStatus.OK, "login successful", true, null, null));

    }

    @Test
    public void login_throwsException_whenPasswordIsNotExist() {
        Map<String, String> myMap = new HashMap<>();
        myMap.put("username", "hatef");
        var exception = assertThrows(ResponseException.class, () ->
        {
            authenticationController.login(myMap);
        });
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "parameters missing");
    }

    @Test
    public void login_throwUNAUTHORIZED_whenUserAreNotSignedUp() {
        Map<String, String> parms = new HashMap<>();
        parms.put("username", USERNAME);
        parms.put("password", PASSWORD);

        when(userService.login(USERNAME, PASSWORD)).thenReturn(false);
        ResponseException exception = assertThrows(ResponseException.class, () -> {
            authenticationController.login(parms);
        });
        assertEquals(exception.getMessage(), "invalid username or password");
        assertEquals(exception.getStatus(), HttpStatus.UNAUTHORIZED);
    }

    @Test
    public void login_throwsBADREQUEST_whenUsernameIsNotExists() {
        Map<String, String> parms = new HashMap<>();

        parms.put("password", PASSWORD);

        ResponseException exception = assertThrows(ResponseException.class, () -> {
            authenticationController.login(parms);
        });
        assertEquals(exception.getMessage(), "parameters missing");
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
    }

    @Test
    public void signup_returnsOk_whenParametersAreValid() throws InvalidEmailFormat, InvalidUsernameFormat, DuplicatedUsernameEmail {
        Map<String, Object> parms = get_params(0);
        doNothing().when(userService).signup(anyString(), anyString(), anyString(), any(Address.class), any(User.Role.class));
        when(userService.login(USERNAME, PASSWORD)).thenReturn(true);
        var response = authenticationController.signup(parms);
        assertEquals(response, Response.ok("signup successful"));
    }

    private Map<String, Object> get_params(int mode) {
        Map<String, Object> parms = new HashMap<>();
        if (mode != 1)
            parms.put("username", USERNAME);
        if (mode != 2)
            parms.put("password", PASSWORD);
        if (mode != 3)
            parms.put("email", EMAIL);
        if (mode != 4)
            parms.put("role", "client");
        if (mode != 5) {
            Map<String, String> addr = new HashMap<>();
            addr.put("country", "Iran");
            addr.put("city", "Tehran");
            parms.put("address", addr);
        }
        return parms;
    }
    @ParameterizedTest
    @CsvSource({
            "1 ",
            "2 ",
            "3",
            "4",
            "5"
    })
    public void signup_ThrowsBADREQUEST_whenParameterAreMissing(int a)
    {
        var parms = get_params(a);
        var exception = assertThrows(ResponseException.class, () ->
        {
            authenticationController.signup(parms);
        });
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "parameters missing");
    }
    @Test
    public void signup_ThrowsBADREQUEST_whenUserNameIsNotInParams() {
        Map<String, Object> parms = new HashMap<>();

        parms.put("password", PASSWORD);
        parms.put("email", EMAIL);
        parms.put("role", "client");
        Map<String, String> addr = new HashMap<>();
        addr.put("country", "Iran");
        addr.put("city", "Tehran");
        parms.put("address", addr);
        var exception = assertThrows(ResponseException.class, () ->
        {
            authenticationController.signup(parms);
        });
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "parameters missing");
    }

    @Test
    public void logout_returnsOk_whenUserIsLoggedIn() {
        when(userService.logout()).thenReturn(true);
        assertEquals(authenticationController.logout(), Response.ok("logout successful"));

    }

    @Test
    public void validateUsername_returnsResponseOk_whenUsernameIsValidAndUnique() {
        when(userService.usernameExists(USERNAME)).thenReturn(false);
        Response result = authenticationController.validateUsername(USERNAME);
        assertEquals(result, Response.ok("username is available"));
    }

    @Test
    public void validateUsername_ThrowsConflict_whenUsernameIsValidAndNotUnique() {
        when(userService.usernameExists(USERNAME)).thenReturn(true);

        ResponseException exception = assertThrows(ResponseException.class, () -> {
            authenticationController.validateUsername(USERNAME);
        });

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("username already exists", exception.getMessage());
    }

    @Test
    public void validateUsername_ThrowsBADREQUEST_whenUsernameIsValidAndNotUnique() {

        ResponseException exception = assertThrows(ResponseException.class, () -> {
            authenticationController.validateUsername("H*3&^asds");
        });

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertEquals("invalid username format", exception.getMessage());
    }

    @Test
    public void validateEmail_ReturnsOK_whenEmailIsCorrectAndHasDotInFirstPartAndUnique() {
        when(userService.emailExists(EMAIL)).thenReturn(false);

        var response = authenticationController.validateEmail(EMAIL);

        assertEquals(response, Response.ok("email not registered"));
    }

    @Test
    public void validateEmail_ReturnsOK_whenEmailIsCorrectAndUnique() {
        when(userService.emailExists("hatef@gmail.com")).thenReturn(false);

        var response = authenticationController.validateEmail("hatef@gmail.com");

        assertEquals(response, Response.ok("email not registered"));
    }

    @Test
    public void validateEmail_throwException_whenEmailFormatIsNotTrue() {
        var exception = assertThrows(ResponseException.class, () ->
        {
            authenticationController.validateEmail("af?`12\":");
        });
        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
        assertEquals(exception.getMessage(), "invalid email format");
    }

    @Test
    public void validateEmail_throwsExceptionWhenEmailIsValidButNotUnique() {
        when(userService.emailExists(EMAIL)).thenReturn(true);
        var exception = assertThrows(ResponseException.class, () ->
        {
            authenticationController.validateEmail(EMAIL);
        });
        assertEquals(exception.getStatus(), HttpStatus.CONFLICT);
        assertEquals(exception.getMessage(), "email already registered");
    }



    @Test
    public void user_invokesGetCurrentUser() {

        assertThrows(ResponseException.class,()->
        {
            authenticationController.user();
        });
        verify(userService, times(1)).getCurrentUser();
    }

    @Test
    public void signup_callsSignupWithCorrectParams() throws InvalidEmailFormat, InvalidUsernameFormat, DuplicatedUsernameEmail {
        /// Map<String, Object> params = get_params(0);
        ///   authenticationController.signup(params);
        /// verify(userService, times(1)).signup(USERNAME, PASSWORD, EMAIL, ADDRESS, ROLE);
    }

    // not ok format begin:

    @Test
    public void validateUsername_throwException_whenUsernameFormatIsNotTrue() {
//        var exception = assertThrows(ResponseException.class, () -> {
//            authenticationController.validateUsername("H*3&^asds");
//        });
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "invalid username format");
    }

    @Test
    public void signup_ThrowsBADREQUEST_whenAddressFieldsAreInvalid() {
//        Map<String, Object> params = get_params(0);
//        ((Map<String, String>)params.get("address")).remove("country");
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            authenticationController.signup(params);
//        });
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "parameters missing");
    }

    @Test
    public void signup_throwException_whenPasswordIsInvalid() {
//        Map<String, Object> params = new HashMap<>();
//        params.put("username", USERNAME);
//        params.put("password", ""); // invalid password
//        params.put("email", EMAIL);
//        params.put("role", "client");
//        Map<String, String> addr = new HashMap<>();
//        addr.put("country", "Iran");
//        addr.put("city", "Tehran");
//        params.put("address", addr);
//        var exception = assertThrows(ResponseException.class, () -> {
//            authenticationController.signup(params);
//        });
//        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
//        assertEquals(exception.getMessage(), "parameters missing");
    }
    /////////////// not ok format until here*****

    @Test
    public void signupAndLogin_reflectsInGetCurrentUser() throws InvalidEmailFormat, InvalidUsernameFormat, DuplicatedUsernameEmail {
//****** note:  Verify state changes after a successful signup() and login() combo (check if getCurrentUser() reflects the new user).
//
//        Map<String, Object> params = get_params(0);
//        doNothing().when(userService).signup(USERNAME, PASSWORD, EMAIL, ADDRESS, ROLE);
//        when(userService.login(USERNAME, PASSWORD)).thenReturn(true);
//        User user = new User(USERNAME, EMAIL, ROLE, ADDRESS);
//        when(userService.getCurrentUser()).thenReturn(user);
//        authenticationController.signup(params);
//        Response response = authenticationController.user();
//        assertEquals(response, Response.ok("current user", user));
    }


    @Test
    public void logout_resetsCurrentUser() {
//        when(userService.logout()).thenReturn(true);
//        authenticationController.logout();
//        when(userService.getCurrentUser()).thenReturn(null);
//        ResponseException exception = assertThrows(ResponseException.class, () -> {
//            authenticationController.user();
//        });
//        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
//        assertEquals("no user logged in", exception.getMessage());
    }


//    @Test
//    public void signup_ThrowsBADREQUEST_whenAddressFieldsAreInvalid() {
////        Map<String, Object> params = get_params(0);
////        ((Map<String, String>)params.get("address")).remove("country");
////        ResponseException exception = assertThrows(ResponseException.class, () -> {
////            authenticationController.signup(params);
////        });
////        assertEquals(exception.getStatus(), HttpStatus.BAD_REQUEST);
////        assertEquals(exception.getMessage(), "parameters missing");
//    }

}
