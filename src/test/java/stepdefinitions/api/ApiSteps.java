package stepdefinitions.api;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import utils.ConfigReader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import base.BaseTest;
import context.TestContext;

import static io.restassured.RestAssured.*;
import static org.testng.Assert.*;

public class ApiSteps {

	private TestContext context;

    public ApiSteps(TestContext context) {
        this.context = context;
    }
	private Response response;
    //private final String BASE_URL = "https://reqres.in/api";

    /* ---------- LIST USERS ---------- */

//    @Given("I get the default list of users for on 1st page")
//    public void get_users_page_1() {
//        RestAssured.baseURI = BASE_URL;
//
//        response =
//                given()
//                        .queryParam("page", 1)
//                .when()
//                        .get("/users")
//                .then()
//                        .statusCode(200)
//                        .extract().response();
//    }

//    @When("I get the list of all users within every page")
//    public void get_all_users() {
//        // Already fetched in previous step
//        assertNotNull(response);
//    }

    @Then("I should see total users count equals the number of user ids")
    public void verify_users_count() {
        int total = response.jsonPath().getInt("total");
        List<Integer> ids = response.jsonPath().getList("data.id");

        assertEquals(ids.size(), total,
                "Total users count does not match number of user IDs");
    }



    /* ---------- USER NOT FOUND ---------- */

    @Then("I receive error code {int} in response")
    public void verify_error_code(int code) {
        assertEquals(context.getResponse().statusCode(), code);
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
                        .post(ConfigReader.getProperty("BASE_URL") + "/users")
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
                        .log().all().contentType("application/json")
                        .header("x-api-key", ConfigReader.get("API_KEY"))
                        .body(data)
                .when()
                        .post(ConfigReader.getProperty("BASE_URL") + "/api/login")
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
                		.header("x-api-key", ConfigReader.getProperty("API_KEY"))
                        .queryParam("delay", 3)
                .when()
                        .get(ConfigReader.getProperty("BASE_URL") + "/api/users")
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
    

        
        List<Integer> allUserIds = new ArrayList<>();
        int totalUsers;

        @Before
        public void setup() {
            BaseTest.setup();
        }

        @Given("I get the default list of users for on 1st page")
        public void get_users_first_page() {

            response = given()
                    .header("x-api-key", ConfigReader.getProperty("API_KEY"))
                    .queryParam("page", 1)
                    .queryParam("per_page", 10)
                    .when()
                    .get("/api/users")
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            totalUsers = response.jsonPath().getInt("total");
        }

        @When("I get the list of all users within every page")
        public void get_all_users_from_all_pages() {

            int totalPages = response.jsonPath().getInt("total_pages");

            for (int page = 1; page <= totalPages; page++) {

                Response pageResponse = given()
                        .header("x-api-key", ConfigReader.getProperty("API_KEY"))
                        .queryParam("page", page)
                        .queryParam("per_page", 10)
                        .when()
                        .get("/api/users")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

                List<Integer> ids = pageResponse.jsonPath().getList("data.id");
                allUserIds.addAll(ids);
            }
        }

        @Then("I should see total users count equals the number of user id")
        public void verify_total_user_count() {

            assertEquals(allUserIds.size(), totalUsers,
                    "Mismatch between total users and collected user IDs");
        }
    }


