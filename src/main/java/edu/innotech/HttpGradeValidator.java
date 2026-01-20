package edu.innotech;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public class HttpGradeValidator implements GradeValidator {

    private final String baseUrl = "http://localhost:5352";

    @Override
    public boolean isValid(int grade) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(baseUrl + "/checkGrade?grade=" + grade);
            try (CloseableHttpResponse response = client.execute(request)) {
                String body = EntityUtils.toString(response.getEntity());
                return Boolean.parseBoolean(body.trim());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to validate grade via HTTP", e);
        }
    }
}