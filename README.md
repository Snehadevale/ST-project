# College Admission Portal - Selenium Maven Project

This is a sample Maven project that demonstrates testing form submissions and field validations for a college admission portal using Selenium + TestNG.

**How to run**

1. Install Java 11+ and Maven.
2. From the project root, run:
   ```
   mvn test
   ```
3. Tests will open a browser (managed by WebDriverManager) and run against a local HTML form included in `src/test/resources/admission_form.html`.

Files of interest:
- `src/test/java/pages/AdmissionFormPage.java` — Page Object for the admission form.
- `src/test/java/tests/AdmissionFormTest.java` — TestNG test cases.
- `src/test/resources/admission_form.html` — A simple local HTML form used by tests.

