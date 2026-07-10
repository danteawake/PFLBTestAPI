package tests.api;

import api.adapters.HouseAdapter;
import api.models.house.HouseRequest;
import api.models.house.HouseResponse;
import com.github.javafaker.Faker;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

@Slf4j
public class HouseApiTest extends BaseAPITest {

    private static final Faker faker = new Faker();

    @Test(description = "CRUD тест для объекта House")
    @Feature("Houses API")
    @Story("CRUD тест Houses")
    @Owner("Лямкина Татьяна")
    public void checkCRUDHouse() {
        log.info("=== CRUD House ===");

        HouseRequest createRequest = generateHouse(true, true);
        HouseRequest updateRequest = generateHouse(false, false);

        log.info("Создание дома");
        HouseResponse createdHouse = HouseAdapter.createHouse(createRequest);
        Integer id = createdHouse.getId();
        assertHouse(createdHouse, createRequest);

        log.info("Получение дома");
        HouseAdapter.getHouse200(id);

        log.info("Обновление дома");
        HouseResponse updatedHouse = HouseAdapter.updateHouse(id, updateRequest);
        assertHouse(updatedHouse, updateRequest);

        log.info("Удаление дома");
        HouseAdapter.deleteHouse(id);
        HouseAdapter.deleteHouse404(id);
        HouseAdapter.getHouse204(id);
    }

    private HouseRequest generateHouse(boolean warmParking, boolean coveredParking) {

        HouseRequest.HouseParkingPlace parkingPlace =
                HouseRequest.HouseParkingPlace.builder()
                        .isWarm(warmParking)
                        .isCovered(coveredParking)
                        .placesCount(faker.number().numberBetween(1, 10))
                        .build();

        return HouseRequest.builder()
                .floorCount(faker.number().numberBetween(1, 30))
                .price(faker.number().randomDouble(1, 10, 100000))
                .parkingPlaces(List.of(parkingPlace))
                .lodgers(List.of())
                .build();
    }

    private void assertHouse(HouseResponse actual, HouseRequest expected) {
        assertEquals(actual.getFloorCount(), expected.getFloorCount(),
                "Количество этажей не совпадает");

        assertEquals(actual.getPrice(), expected.getPrice(),
                "Цена не совпадает");
    }
}
