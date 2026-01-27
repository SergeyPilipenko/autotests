package edu.innotech;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.isEmptyString;

public class RestTest {

    String host = "http://localhost:8080";
    String uriStudent = "/student";
    String uriTopStudent = "/topStudent";
    List<Student> preparedStudents = new ArrayList<>();


    //1. get /student/{id} возвращает JSON студента с указанным ID и заполненным именем, если такой есть в базе, код 200.
    @Test
    public void getStudentFoundById() {

        //Сначала публиуем студента
        postPreparedStudents(new Student(0, "Serg", new Integer[]{2, 3, 4}));

        //Проверяем получение студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + preparedStudents.get(0).getId()).
                when().
                get().
                then().
                statusCode(200).
                contentType(ContentType.JSON).
                body("id", Matchers.equalTo(preparedStudents.get(0).getId()),
                        "name", Matchers.equalTo(preparedStudents.get(0).getName()),
                        "marks", Matchers.equalTo(preparedStudents.get(0).getMarks()));
    }

    //2. get /student/{id} возвращает код 404, если студента с данным ID в базе нет.
    @Test
    public void getStudentNotFoundById() {
        RestAssured.given().
                baseUri(host + uriStudent + "/-1").
                when().
                get().
                then().
                statusCode(404);
    }

    //3. post /student добавляет студента в базу, если студента с таким ID ранее не было, при этом имя заполнено, код 201.
    @Test
    public void postStudentWithId() {
        preparedStudents.add(new Student(0, "Serg", new Integer[]{2, 3, 4}));

        //Проверяем отсутсвие студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + preparedStudents.get(0).getId()).
                when().
                get().
                then().
                statusCode(404);

        //Публикуем студента
        RestAssured.given().
                baseUri(host)
                .contentType(ContentType.JSON)
                .body(preparedStudents.get(0))
                .when()
                .post(uriStudent)
                .then()
                .statusCode(201).
                body(isEmptyString());

        //Проверяем наличие студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + preparedStudents.get(0).getId()).
                when().
                get().
                then().
                statusCode(200);
    }

    //4. post /student обновляет студента в базе, если студент с таким ID ранее был, при этом имя заполнено, код 201.
    @Test
    public void postStudentUpdateById() {
        postPreparedStudents(new Student(0, "Serg", new Integer[]{2, 3, 4}));

        //Проверяем наличие студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + preparedStudents.get(0).getId()).
                when().
                get().
                then().
                statusCode(200);

        //Меняем имя
        preparedStudents.get(0).setName("Denis");

        //Публикуем обновленного студента
        RestAssured.given().
                baseUri(host)
                .contentType(ContentType.JSON)
                .body(preparedStudents.get(0))
                .when()
                .post(uriStudent)
                .then()
                .statusCode(201).
                body(isEmptyString());

        //Проверяем обновление студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + preparedStudents.get(0).getId()).
                when().
                get().
                then().
                statusCode(200).
                contentType(ContentType.JSON).
                body("id", Matchers.equalTo(preparedStudents.get(0).getId()),
                        "name", Matchers.equalTo(preparedStudents.get(0).getName()),
                        "marks", Matchers.equalTo(preparedStudents.get(0).getMarks()));

    }

    //5.post /student добавляет студента в базу, если ID null, то возвращается назначенный ID, код 201.
    @Test
    public void postStudentNoId() {
        preparedStudents.add(new Student(null, "Serg", new Integer[]{2, 3, 4}));

        //Публикуем студента
        Response response = RestAssured.given().
                baseUri(host)
                .contentType(ContentType.JSON)
                .body(preparedStudents.get(0))
                .when()
                .post(uriStudent)
                .then()
                .statusCode(201).
                extract().response();

        //Извлекаем ИД и добавляем его в студента
        JsonPath jsonPath = response.jsonPath();
        Integer studentId = jsonPath.getInt("$");
        preparedStudents.get(0).setId(studentId);

        //Проверяем наличие студента по ИД
        RestAssured.given().
                baseUri(host + uriStudent + "/" + studentId).
                when().
                get().
                then().
                statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", Matchers.equalTo(preparedStudents.get(0).getId()),
                        "name", Matchers.equalTo(preparedStudents.get(0).getName()),
                        "marks", Matchers.equalTo(preparedStudents.get(0).getMarks()));
    }

    //6.post /student возвращает код 400, если имя не заполнено
    @Test
    public void postStudentNoName() {
        preparedStudents.add(new Student(0, null, new Integer[]{2, 3, 4}));

        //Публикуем студента
        RestAssured.given().
                baseUri(host)
                .contentType(ContentType.JSON)
                .body(preparedStudents.get(0))
                .when()
                .post(uriStudent)
                .then()
                .statusCode(400);
    }

    //7. delete /student/{id} удаляет студента с указанным ID из базы, код 200.
    @Test
    public void deleteStudentFoundById() {

        //Сначала публикуем студента
        postPreparedStudents(new Student(0, "Serg", new Integer[]{2, 3, 4}));

        //Потом успешно удаляем
        RestAssured.given().
                baseUri(host).
                when()
                .delete(uriStudent + "/" + preparedStudents.get(0).getId()).
                then().
                log().ifValidationFails().
                statusCode(200);
    }

    //8.delete /student/{id} возвращает код 404, если студента с таким ID в базе нет.
    @Test
    public void deleteStudentNotFoundById() {
        RestAssured.given().
                baseUri(host).
                when()
                .delete(uriStudent + "/-1").
                then().
                statusCode(404);
    }

    //9. get /topStudent код 200 и пустое тело, если студентов в базе нет.
    @Test
    public void getTopStudentNoStudentsInDatabase() {
        RestAssured.given().
                baseUri(host + uriTopStudent).
                when().
                get().
                then().
                statusCode(200).
                body(isEmptyString());
    }

    //10. get /topStudent код 200 и пустое тело, если ни у кого из студентов в базе нет оценок.
    @Test
    public void getTopStudentWithoutMarks() {

        //Сначала публиуем студентов
        postPreparedStudents(new Student(0, "Serg", null),
                new Student(1, "Denis", null));

        //Проверяем метод get /topStudent. Должно вернуться 200 и пустое тело
        RestAssured.given().
                baseUri(host + uriTopStudent).
                when().
                get().
                then().
                statusCode(200).
                body(isEmptyString());
    }

    //11.1. get /topStudent код 200 и один студент, если у него максимальная средняя оценка
    @Test
    public void getTopStudentOneStudentWithMaxAverageMark() throws Exception {

        //Сначала публиуем студентов. 1 один студент с макс средней оценкой, ид=2
        postPreparedStudents(new Student(0, "Serg", new Integer[]{3, 3, 3}),
                new Student(1, "Denis", new Integer[]{4, 4, 4}),
                new Student(2, "Max", new Integer[]{5, 5, 5}));

        Response response = RestAssured.given()
                .baseUri(host + uriTopStudent)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract().response();

        JsonPath jsonPath = response.jsonPath();
        List<Student> topStudents = jsonPath.getList("$", Student.class);

        if (topStudents.size() != 1 || !topStudents.get(0).equals(preparedStudents.get(2)))
            throw new Exception("В ответе некорректный студент, вернулся ответ:" + topStudents);
    }

    //11.2. get /topStudent код 200 и один студент, если среди всех студентов с максимальной средней у него их больше всего
    @Test
    public void getTopStudentOneStudentWithMaxCountMarks() throws Exception {

        //Сначала публиуем студентов. 2 студента с макс средней оценкой
        // у одного из них больше оценок ид=2
        postPreparedStudents(new Student(0, "Serg", new Integer[]{3, 3, 3}),
                new Student(1, "Denis", new Integer[]{5, 5, 5}),
                new Student(2, "Max", new Integer[]{5, 5, 5, 5}));

        Response response = RestAssured.given()
                .baseUri(host + uriTopStudent)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract().response();

        JsonPath jsonPath = response.jsonPath();
        List<Student> topStudents = jsonPath.getList("$", Student.class);

        if (topStudents.size() != 1 || !topStudents.get(0).equals(preparedStudents.get(2)))
            throw new Exception("В ответе некорректный студент, вернулся ответ:" + topStudents);
    }

    //12. get /topStudent код 200 и несколько студентов, если у них всех эта оценка максимальная и при этом они равны по количеству оценок.
    @Test
    public void getTopStudentFewStudentsWithMaxAverageMark() throws Exception {

        //Сначала публиуем студентов. 2 студента с макс средней оценкой, ид=1,2
        postPreparedStudents(new Student(0, "Serg", new Integer[]{3, 3}),
                new Student(1, "Denis", new Integer[]{5, 5, 5}),
                new Student(2, "Max", new Integer[]{5, 5, 5}));

        Response response = RestAssured.given()
                .baseUri(host + uriTopStudent)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract().response();

        JsonPath jsonPath = response.jsonPath();
        List<Student> topStudents = jsonPath.getList("$", Student.class);

        if (topStudents.size() != 2 || (!topStudents.get(0).equals(preparedStudents.get(1)) &&
                !topStudents.get(1).equals(preparedStudents.get(2))))
            throw new Exception("В ответе некорректные студенты, вернулся ответ:" + topStudents);
    }

    @AfterEach
    public void cleanupStudents() {

        // Удаляем студентов после каждого теста
        if (!preparedStudents.isEmpty()) {
            for (Student student : preparedStudents) {
                RestAssured.given().
                        baseUri(host).
                        when()
                        .delete(uriStudent + "/" + student.getId());
            }

            preparedStudents.clear();
        }
    }

    private void postPreparedStudents(Student... students) {
        preparedStudents.addAll(Arrays.asList(students));

        for (Student student : students) {
            RestAssured.given().
                    baseUri(host)
                    .contentType(ContentType.JSON)
                    .body(student)
                    .when()
                    .post(uriStudent)
                    .then()
                    .statusCode(201);
        }
    }
}