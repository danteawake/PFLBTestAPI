package tests.ui;

import db.HouseDBConnection;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import lombok.extern.log4j.Log4j2;
import org.testng.annotations.Test;
import ui.pages.ReadHousePage;

import java.util.Collections;
import java.util.List;

import static org.testng.Assert.*;

@Log4j2
@Feature("Houses UI")
@Story("Read House")
@Owner("Лямкина Татьяна")
public class ReadHousesTest extends BaseTest {

    @Test(priority = 1, description = "Проверка, что на странице есть пустые поля")
    @Description("Проверка, что на странице есть пустые поля")
    public void checkFieldsIsEmpty() {
        loginPage
                .openPage()
                .login(testUsername, testPassword);
        readHousePage
                .openPageOneById()
                .clickRead(138);
        assertTrue(readHousePage.hasEmptyFields(),
                "Пустых полей нет");
    }

    @Test(priority = 2, description = "Проверка, что на странице нет пустых полей")
    @Description("Проверка, что на странице нет пустых полей")
    public void checkFieldsIsNotEmpty() {
        loginPage
                .openPage()
                .login(testUsername, testPassword);
        readHousePage
                .openPageOneById()
                .clickRead(1);
        assertFalse(readHousePage.hasEmptyFields(),
                "Имеются пустые поля на странице");
    }

    @Test(priority = 3, description = "Обновление страницы через УЭ Reload")
    @Description("Обновление страницы через УЭ Reload")
    public void checkReloadButton() {
        loginPage
                .openPage()
                .login(testUsername, testPassword);
        readHousePage.openPageAll();
        assertFalse(readHousePage.buttonIsWorked(),
                "Управляющий элемент Reload не работает");
    }

    @Test(priority = 4, description = "Сравнение данных о жильцах с ReadAllHousesPage и ReadOneByIDPage")
    @Description("Сравнение данных о жильцах с ReadAllHousesPage и ReadOneByIDPage")
    public void checkingTheDataWithTheReadAllPage() {
        Integer id = 1;
        loginPage
                .openPage()
                .login(testUsername, testPassword);
        readHousePage
                .openPageOneById()
                .clickRead(id);
        List<String> lodgersReadOneByIDPageSaved = ReadHousePage.lodgersReadOneByIDPage();
        readHousePage.openPageAll();
        assertEquals(lodgersReadOneByIDPageSaved,
                ReadHousePage.lodgersReadAllHousePage(id),
                "Данные о жильцах не совпадают");
    }

    @Test(priority = 5, description = "Сравнение жильцов по именам с таблицы БД и ReadOneByIDPage")
    @Description("Сравнение жильцов по именам с таблицы БД и ReadOneByIDPage")
    public void checkingTheNameWithTheOneByIDPage() {
        HouseDBConnection connection = new HouseDBConnection();
        connection.connect();
        int id = 1;
        loginPage
                .openPage()
                .login(testUsername, testPassword);
        readHousePage
                .openPageOneById()
                .clickRead(id);
        List<String> lodgersNameSaved = ReadHousePage.lodgersNameOneByIDPage();
        List<String> lodgersFromDB = connection.getUsersFromHouse(id);
        Collections.sort(lodgersFromDB); //сортировка перед сравнением
        Collections.sort(lodgersNameSaved);
        assertEquals(lodgersFromDB,
                lodgersNameSaved,
                "Данные о жильцах не совпадают");
        connection.close();
    }
}
