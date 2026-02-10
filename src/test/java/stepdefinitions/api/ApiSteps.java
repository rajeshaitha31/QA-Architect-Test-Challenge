package stepdefinitions.api;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.testng.Assert.*;

public class ApiSteps {

    private Response response;
    private final String BASE_URL = "https://reqres.in/api";

    /* ---------- LIST USERS ---------- */

    @Given("I get the default list of users for on 1st page")
    public void get_users_page_1() {
        RestAssured.baseURI = BASE_URL;

        response =
                given()
                        .queryParam("page", 1)
                .when()
                        .get("/users")
                .then()
                        .statusCode(200)
                        .extract().response();
    }

    @When("I get the list of all users within every page")
    public void get_all_users() {
        // Already fetched in previous step
        assertNotNull(response);
    }

    @Then("I should see total users count equals the number of user ids")
    public void verify_users_count() {
        int total = response.jsonPath().getInt("total");
        List<Integer> ids = response.jsonPath().getList("data.id");

        assertEquals(ids.size(), total,
                "Total users count does not match number of user IDs");
    }

    /* ---------- SINGLE USER ---------- */

    @Given("I make a search for user {int}")
    public void get_single_user(int userId) {
        response =
                given()
                .when()
                        .get(BASE_URL + "/users/" + userId)
                .then()
                        .extract().response();
    }

    @Then("I should see the following user data")
    public void verify_single_user(DataTable table) {
        Map<String, String> expected = table.asMap();

        String firstName = response.jsonPath().getString("data.first_name");
        String email = response.jsonPath().getString("data.email");

        assertEquals(firstName, expected.get("first_name"));
        assertEquals(email, expected.get("email"));
    }

    /* ---------- USER NOT FOUND ---------- */

    @Then("I receive error code {int} in response")
    public void verify_error_code(int code) {
        assertEquals(response.statusCode(), code);
    }

    /* ---------- CREATE USER ---------- */

    @Given("I create a user with following {string} {string}")
    public void create_user(String name, String job) {

        String payload = "{\n" +
                "  \"name\": \"" + name + "\",\n" +
                "  \"job\": \"" + job + "\"\n" +
                "}";

        response =
                given()
                        .header("Content-Type", "application/json")
                        .body(payload)
                .when()
                        .post(BASE_URL + "/users")
                .then()
                        .statusCode(201)
                        .extract().response();
    }

    @Then("response should contain the following data")
    public void verify_create_user_response(DataTable table) {

        List<String> fields = table.asList();

        for (String field : fields) {
            assertNotNull(response.jsonPath().get(field),
                    field + " is missing in response");
        }
    }

    /* ---------- LOGIN ---------- */

    @Given("I login successfully with the following data")
    public void login_success(DataTable table) {

        Map<String, String> data = table.asMaps().get(0);

        response =
                given()
                        .header("Content-Type", "application/json")
                        .body(data)
                .when()
                        .post(BASE_URL + "/login")
                .then()
                        .extract().response();
    }

    @Given("I login unsuccessfully with the following data")
    public void login_unsuccess(DataTable table) {
        login_success(table);
    }

    @Then("I should get a response code of {int}")
    public void verify_status_code(int code) {
        assertEquals(response.statusCode(), code);
    }

    @Then("I should see the following response message")
    public void verify_error_message(DataTable table) {

        String expected = table.asList().get(1);
        String actual = response.jsonPath().getString("error");

        assertEquals(actual, expected);
    }

    /* ---------- DELAYED RESPONSE ---------- */

    @Given("I wait for the user list to load")
    public void get_delayed_users() {

        response =
                given()
                        .queryParam("delay", 3)
                .when()
                        .get(BASE_URL + "/users")
                .then()
                        .statusCode(200)
                        .extract().response();
    }

    @Then("I should see that every user has a unique id")
    public void verify_unique_ids() {

        List<Integer> ids = response.jsonPath().getList("data.id");
        long uniqueCount = ids.stream().distinct().count();

        assertEquals(ids.size(), uniqueCount,
                "Duplicate user IDs found");
    }
}
