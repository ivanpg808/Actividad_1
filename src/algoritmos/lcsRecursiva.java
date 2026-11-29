package algoritmos;

public class lcsRecursiva {

    public  String metodoLcsRecursiva(char[] str1Array, char[] str2Array, int i, int j) {
        String lcs = "";
        
        if(i == 0 || j == 0){
            return lcs;
        }

        if(str1Array[i - 1] == str2Array[j - 1]){
            lcs = metodoLcsRecursiva(str1Array, str2Array, i - 1, j - 1) + str1Array[i - 1];
        } else {
            String lcs1 = metodoLcsRecursiva(str1Array, str2Array, i - 1, j);
            String lcs2 = metodoLcsRecursiva(str1Array, str2Array, i, j - 1);

            if(lcs1.length() > lcs2.length()){
                lcs = lcs1;
            } else {
                lcs = lcs2;
            }
        }
        return lcs;
    }   
}
