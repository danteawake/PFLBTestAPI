package tests.ui;

import api.adapters.CarAdapter;
import api.adapters.LoginAdapter;
import db.CarDBConnection;
import io.qameta.allure.Owner;
import jdk.jfr.Description;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ui.dto.Car;
import ui.dto.CarNotFull;
import ui.dto.User;

import static org.testng.AssertJUnit.assertEquals;

@Log4j2
public class CarTest extends BaseTest {

    private String apiToken; // Поле для хранения токена внутри класса

    @BeforeMethod(description = "Получение токена авторизации для предварительных API-шагов")
    public void setUpApiToken() {
        // Запрашиваем токен перед запуском теста
        apiToken = LoginAdapter.loginApi().getAccessToken();
    }

    @Test(description = "Открытие страницы логина с корректными кредами",
            testName = "Открытие страницы логина")
    @Description("Открытие страницы логина с корректными кредами")
    @Owner("Тощевикова Ольга")
    public void checkOpenedPage() {
        loginPage.openPage().login(
                User.userStandard().getUsername(),
                User.userStandard().getPassword());
    }

    @Test(description = "Сортировка автомобилей",
            testName = "Сортировка автомобилей")
    @Description("Сортировка автомобилей")
    @Owner("Тощевикова Ольга")
    public void checkCarsSorting() {
        carReaAll.openPage()
                .checkOpenedPage()
                .checkElementsOnPage()
                .checkSortingById()
                .checkSortingEngineType2Mark32Model4(2, "Engine Type")
                .checkSortingEngineType2Mark32Model4(3, "Mark")
                .checkSortingEngineType2Mark32Model4(4, "Model")
                .checkSortingByPrice();
    }

    @Test(description = "Создание автомобиля с корректными данными",
            testName = "Создание автомобиля с корректными данными")
    @Description("Создание автомобиля с корректными данными")
    @Owner("Тощевикова Ольга")
    public void checkCreatingCar() {
        loginPage.openPage()
                .login(User.userStandard().getUsername(),
                        User.userStandard().getPassword());
        createNewCarPage.openCreateNewCarPage();
        Car car = new Car("CNG", "Volvo", "S14", 50000.00);
        int carId = createNewCarPage.addNewCar(car);
        CarDBConnection connection = new CarDBConnection();
        connection.connect();
        Assert.assertEquals(connection.selectCreatedCar(carId), 1);
        log.info("Id созданного автомобиля найден в таблице БД car");
        CarAdapter.deleteCar(carId);                                   //Удаляем созданный автомобиль
        assertEquals(0, connection.deleted(carId));
        log.info("Автомобиль с id {} успешно удален", carId);
        connection.close();
    }

    @Test(description = "Создание автомобиля не со всеми полями",
            testName = "Создание автомобиля не со всеми полями")
    @Description("Создание автомобиля не со всеми полями")
    @Owner("Тощевикова Ольга")
    public void checkCreatingCarWithNotAllFields() {
        loginPage.openPage()
                .login(User.userStandard().getUsername(),
                        User.userStandard().getPassword());
        createNewCarPage.openCreateNewCarPage();
        CarNotFull carNotFull = new CarNotFull("CNG", "Volvo", "S14");
        createNewCarPage.createCarWithNotAllFields(carNotFull);
    }
}
