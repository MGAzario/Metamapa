package ar.edu.utn.frba.dds;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class TestJwtFilter {
    public static void main(String[] args) throws Exception {
        String token = "ACA_PONES_UN_TOKEN_GENERADO_POR_JwtUtil";

        URL url = new URL("http://localhost:8080/admin/colecciones");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("Authorization", "Bearer " + token);

        int status = con.getResponseCode();
        System.out.println("Status: " + status);

        BufferedReader in = new BufferedReader(new InputStreamReader(
                status == 200 ? con.getInputStream() : con.getErrorStream()));

        String inputLine;
        StringBuffer content = new StringBuffer();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }
        in.close();

        System.out.println("Response: " + content.toString());
    }
}
