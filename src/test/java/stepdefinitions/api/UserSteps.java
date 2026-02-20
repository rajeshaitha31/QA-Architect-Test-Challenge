package stepdefinitions.api;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import utils.ConfigReader;

import static io.restassured.RestAssured.*;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import org.testng.Assert;

import context.TestContext;

import java.util.List;
import java.util.Map;

public class UserSteps {
	
	private TestContext context;

    public UserSteps(TestContext context) {
        this.context = context;
    }

    Response response;

    @Given("I make a search for user {int}")
    public void i_make_a_search_for_user(Integer userId) {

        response = given()
                .header("x-api-key", ConfigReader.getProperty("API_KEY"))
                .baseUri(ConfigReader.getProperty("BASE_URL"))
        .when()
                .get("/api/users/" + userId)
        .then()
                .extract()
                .response();
        context.setResponse(response);

   }

    @Then("I should see the following user data")
    public void i_should_see_the_following_user_data(io.cucumber.datatable.DataTable dataTable) {

        List<Map<String, String>> expectedData = dataTable.asMaps(String.class, String.class);

        String expectedFirstName = expectedData.get(0).get("first_name");
        String expectedEmail = expectedData.get(0).get("email");

        String actualFirstName = response.jsonPath().getString("data.first_name");
        String actualEmail = response.jsonPath().getString("data.email");

        response.then()
        .statusCode(200)
        .body("data.first_name", equalTo(expectedFirstName))
        .body("data.email", equalTo(expectedEmail));
    }
}
