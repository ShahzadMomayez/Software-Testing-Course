package mizdooni;

import mizdooni.controllers.AuthenticationController;
import mizdooni.response.Response;
import mizdooni.service.UserService;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
//import org.mockito.junit.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class AuthenticationControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthenticationController authenticationController;

    @BeforeEach
    void setup() {
        // Note: With JUnit 5 and @ExtendWith, this step should be unnecessary.
        // MockitoAnnotations.openMocks(this);
    }

    @Test
    public void login_test() {
        // Arrange
        when(userService.login("hatef", "EOT-x")).thenReturn(true);

        Map<String, String> myMap = new HashMap<>();
        myMap.put("username", "hatef");
        myMap.put("password", "EOT-x");

        Response response = authenticationController.login(myMap);
        Assert.assertEquals(response , new Response(HttpStatus.OK, "login successful", true, null, null));

    }
}
