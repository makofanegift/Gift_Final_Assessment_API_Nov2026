package Tests;

import RequestBuilder.LoginUserRequestBuilder;
import RequestBuilder.RegisterUserRequestBuilder;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;


public class NdosiApiTest {

    @Test
    public void testRegister(){
        Response response = RegisterUserRequestBuilder.registerUser();
        assertEquals(response.getStatusCode(), 201, "Expected status code 201 for a successful user registration");
        assertNotNull(RegisterUserRequestBuilder.getRegisteredUserId(), "User Id should not be Null");
        System.out.println("Registered User ID:" + RegisterUserRequestBuilder.getRegisteredUserId());
    }

    @Test
    public void testLogin(){
        Response response = LoginUserRequestBuilder.loginUser();
        assertEquals(response.getStatusCode(), 200, "Expected status code 200 for a successful user login");
        assertNotNull(LoginUserRequestBuilder.getLoggedInUserToken(), "User logged in token should not be null");
        System.out.println("User Logged in Token: " + LoginUserRequestBuilder.getLoggedInUserToken());

    }

}
