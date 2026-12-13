package Tests;

import RequestBuilder.LoginUserRequestBuilder;
import RequestBuilder.RegisterUserRequestBuilder;
import RequestBuilder.UpdateUserRoleRequestBuilder;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;


public class NdosiApiTest {

    @Test ()
    public void testRegister(){
        Response response = RegisterUserRequestBuilder.registerUser();
        assertEquals(response.getStatusCode(), 201, "Expected status code 201 for a successful user registration");
        assertNotNull(RegisterUserRequestBuilder.getRegisteredUserId(), "User Id should not be Null");
        System.out.println("Registered User ID:" + RegisterUserRequestBuilder.getRegisteredUserId());
    }

    @Test (dependsOnMethods = "testRegister")
    public void testLogin(){
        Response response = LoginUserRequestBuilder.loginUser();
        assertEquals(response.getStatusCode(), 200, "Expected status code 200 for a successful user login");
        assertNotNull(LoginUserRequestBuilder.getLoggedInUserToken(), "User logged in token should not be null");
        System.out.println("User Logged in Token: " + LoginUserRequestBuilder.getLoggedInUserToken());

    }

    @Test (dependsOnMethods = "testLogin")
    public void testApproveRegisteredUser(){

        Response response = LoginUserRequestBuilder.approveRegisteredUser();
        assertEquals(response.getStatusCode(), 200, "Expected status code 200 for a successful user approval");
        assertEquals(LoginUserRequestBuilder.getUserApprovalStatus(), "approved", "Expected approval Status approved for a successful user approval");
        System.out.println("User approval status: " + LoginUserRequestBuilder.getUserApprovalStatus());

    }

    @Test (dependsOnMethods = "testApproveRegisteredUser")
    public void testUpdateUserRole(){

        Response response = UpdateUserRoleRequestBuilder.userRole();
        assertEquals(response.getStatusCode(), 200, "Expected status code 200 for a successful user role update");
        assertEquals(UpdateUserRoleRequestBuilder.getUpdatedUserRoleMessage(), "User role updated successfully", "Expected message: User role updated successfully");
        System.out.println("User role update message: " + UpdateUserRoleRequestBuilder.getUpdatedUserRoleMessage());

    }

    @Test (dependsOnMethods = "testUpdateUserRole")
    public void testNewUserLogin(){

        Response response = LoginUserRequestBuilder.newlyRegisteredUserLogin();
        assertEquals(response.getStatusCode(), 200, "Expected status code 200 for a successful new user login");
        assertEquals(LoginUserRequestBuilder.getUpdatedNewUserRole(), "admin", "Expected the admin for an updated new user role");
        System.out.println("Updated new user role is: " + LoginUserRequestBuilder.getUpdatedNewUserRole());

    }

}
