package utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class APIUtils {

 static {
  RestAssured.baseURI = "https://reqres.in/api";
 }

 public static Response getUsers(int page) {
	 return RestAssured
			            .given()
			            .relaxedHTTPSValidation()
			            .header("Accept", "application/json")
			            .header("Content-Type", "application/json")
			            .header("User-Agent", "Mozilla/5.0")
			            .when()
			            .get("/users?page=" + page)
			            .then()
			            .extract()
			            .response();
 }

 public static Response getUser(int id) {
  return RestAssured.get("/users/" + id);
 }

 public static Response createUser(String name, String job) {
  return RestAssured
   .given()
   .header("Content-Type","application/json")
   .body("{\"name\":\""+name+"\",\"job\":\""+job+"\"}")
   .post("/users");
 }

 public static Response login(String email, String password) {
  return RestAssured
   .given()
   .header("Content-Type","application/json")
   .body("{\"email\":\""+email+"\",\"password\":\""+password+"\"}")
   .post("/login");
 }
}