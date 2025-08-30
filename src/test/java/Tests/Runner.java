package Tests;

import org.testng.TestNG;

public class Runner {
    public static void main(String[] args) {
        TestNG testng = new TestNG();
        testng.setTestClasses(new Class[] {
                Tests.CoursePlanTypesTest.class,
                Tests.CategoriesTest.class,
                Tests.ActivityTypesTest.class
        });
        testng.setDefaultSuiteName("VMao Automation Suite");
        testng.setDefaultTestName("Full Run");
        testng.run();
    }
}
