public class FitnessClubAppTest {
    private static int passed=0, failed=0;
    private static void check(String label,double expected,double actual){
        if(Math.abs(expected-actual)<0.001){System.out.println("PASS: "+label);passed++;}
        else{System.out.println("FAIL: "+label+" expected "+expected+" got "+actual);failed++;}
    }
    private static void invalid(String label,String plan,int months){
        try{FitnessClubApp.calculateFee(plan,months,false);System.out.println("FAIL: "+label);failed++;}
        catch(IllegalArgumentException e){System.out.println("PASS: "+label);passed++;}
    }
    public static void main(String[] args){
        check("Basic, 1 month, no extras",30,FitnessClubApp.calculateFee("Basic",1,false));
        check("Standard, 3 months, training",210,FitnessClubApp.calculateFee("Standard",3,true));
        check("Premium, 2 months, no training",120,FitnessClubApp.calculateFee("Premium",2,false));
        check("Premium, 1 month, training",85,FitnessClubApp.calculateFee("Premium",1,true));
        check("Basic, 36 months, no extras",1080,FitnessClubApp.calculateFee("Basic",36,false));
        invalid("Zero duration rejected","Basic",0);
        invalid("Unknown plan rejected","Gold",1);
        System.out.println("RESULT: "+passed+" passed; "+failed+" failed.");
        if(failed>0) System.exit(1);
    }
}