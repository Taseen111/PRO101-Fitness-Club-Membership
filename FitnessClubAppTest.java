public class FitnessClubAppTest {
    private static int passed = 0;
    private static int failed = 0;
    private static void check(String label, double actual, double expected) {
        if (Math.abs(actual - expected) < 0.000001) {
            System.out.println("PASS: " + label); passed++;
        } else {
            System.out.println("FAIL: " + label + " expected " + expected + " but got " + actual); failed++;
        }
    }
    public static void main(String[] args) {
        check("Basic, 1 month, no extras", FitnessClubApp.calculateTotal("Basic",1,false,false),35.00);
        check("Standard, 3 months, training and joining", FitnessClubApp.calculateTotal("Standard",3,true,true),270.00);
        check("Premium, 2 months, training only", FitnessClubApp.calculateTotal("Premium",2,true,false),200.00);
        check("Premium, 1 month, joining only", FitnessClubApp.calculateTotal("Premium",1,false,true),105.00);
        check("Basic, 36 months, no extras", FitnessClubApp.calculateTotal("Basic",36,false,false),1260.00);
        try {
            FitnessClubApp.calculateTotal("Gold",1,false,false);
            System.out.println("FAIL: Unknown plan should be rejected"); failed++;
        } catch (IllegalArgumentException expected) { System.out.println("PASS: Unknown plan rejected"); passed++; }
        System.out.println("RESULT: " + passed + " passed; " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }
}