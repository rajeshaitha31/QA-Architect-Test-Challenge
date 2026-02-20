# QA Automation Framework – FINAL

Tech Stack:
- Java 11
- Maven
- Cucumber (BDD)
- Selenium WebDriver
- RestAssured
- TestNG

Includes:
✔ Complete ReqRes API tests
✔ Complete SauceDemo UI checkout flow
✔ Page Object Model
✔ Reusable utilities

Run:
mvn clean test

Setup Instructions
1️⃣ Clone Repository
git clone https://github.com/<your-username>/<repo-name>.git
cd <repo-name>

2️⃣ Update Configuration

Open:

src/test/resources/config.properties


Example:

BASE_URL=https://reqres.in
api.key=your_api_key_here
browser=chrome


If using the latest version of ReqRes, generate a free API key and update it.

3️⃣ Install Dependencies
mvn clean install

4️⃣ Run Tests

Run all tests:

mvn test


Run API tests only:

mvn test -Dcucumber.filter.tags="@API"


Run Web tests only:

mvn test -Dcucumber.filter.tags="@Web"
