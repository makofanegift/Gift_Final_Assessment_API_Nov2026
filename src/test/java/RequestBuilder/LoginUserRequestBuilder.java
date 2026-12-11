package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static Commons.BasePath.*;
import static Commons.TestData.*;
import static PayloadBuilder.LoginUserPayload.loginUserPayload;
import static RequestBuilder.RegisterUserRequestBuilder.getRegisteredUserId;

public class LoginUserRequestBuilder {

    private static String loggedInToken;
    private static String userApprovalStatus;

    public static Response loginUser(){
        String email = adminUsername();
        String password = adminPassword();

        Response response = RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(LOGIN_PATH)
                .header("Content-Type", "application/json")
                .body(loginUserPayload(email, password))
                .post()
                .then()
                .log().all()
                .extract()
                .response();

        loggedInToken = response.jsonPath().getString("data.token");

        return response;

    }

    public static String getLoggedInUserToken(){
        return loggedInToken;

    }

    public static Response approveRegisteredUser(){

        String approveRegisteredUserPath = APPROVE_USER_PATH.replace("{userId}", getRegisteredUserId());

        Response response = RestAssured.given()
                .log().all()
                .baseUri(BASE_URL)
                .basePath(approveRegisteredUserPath)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer "+loggedInToken)
                .put()
                .then()
                .extract()
                .response();

        userApprovalStatus = response.jsonPath().getString("data.approvalStatus");
        return response;

    }

    public static String getUserApprovalStatus(){
        return userApprovalStatus;

    }
}
