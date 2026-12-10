package RequestBuilder;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static Commons.BasePath.BASE_URL;
import static Commons.BasePath.LOGIN_PATH;
import static Commons.TestData.*;
import static PayloadBuilder.LoginUserPayload.loginUserPayload;

public class LoginUserRequestBuilder {

    private static String loggedInToken;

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
}
