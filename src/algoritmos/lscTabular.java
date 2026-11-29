package algoritmos;

public class lscTabular {
    
    public static String metodoLcsTabular(char[] str1Array, char[] str2Array) {
        int i = 0;
        int j = 0;
        int[][] tabla = new int[str1Array.length + 1][str2Array.length + 1];
        
        for( i = 1; i <= str1Array.length; i++ ){
            for( j = 1; j <= str2Array.length; j++){
                if(str1Array[i-1] == str2Array[j-1]){
                    tabla[i][j] = (tabla[i-1][j-1]) + 1;
                }else{
                    tabla[i][j] = Math.max(tabla[i-1][j], tabla[i][j-1]);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        i = str1Array.length;
        j = str2Array.length;
        while (i > 0 && j > 0){
            if(str1Array[i-1] == str2Array[j-1]){
                    sb.append(str1Array[i-1]);
                    i--;
                    j--;
            }else{
                if(tabla[i-1][j] > tabla[i][j-1]){
                    i--;
                }else{
                    j--;
                }
            }
        }
        
        return sb.reverse().toString();
    }
}
