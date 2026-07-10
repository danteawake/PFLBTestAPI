package db;

import lombok.extern.slf4j.Slf4j;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class HouseDBConnection extends BaseDBConnection {

    public int deleted(int houseId) {
        try {
            // создание объекта PreparedStatement для текущего соединения
            // запрос считает количество записей в таблице house, id равен переданному значению
            // используем запрос с "?" защищает от SQL-инъекций
            PreparedStatement preparedStatement = connection.prepareStatement("select COUNT (id)\n" +
                    "from house\n" +
                    "where id=?");
            // подставляем значение houseId на место первого знака вопроса в запросе
            // setInt указывает что значение должно быть целое число
            preparedStatement.setInt(1, houseId);
            // выполняем запрос и получаем набор строк из базы - объект ResultSet
            ResultSet rs = preparedStatement.executeQuery();
            // ставим курсор ResultSet на первую строку
            rs.next();
            // получаем значение из первой колонки и сохраняем в переменную count
            int count = rs.getInt(1);
            // возвращаем полученное количество - "0" если дома с таким ID нет и "1" если есть
            return count;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getUsersFromHouse(int houseId) {
        List<String> users = new ArrayList<>();
        try {
            String query = """
                    SELECT first_name FROM person WHERE house_id = ?""";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, houseId);
            ResultSet rs = preparedStatement.executeQuery();

            while (rs.next()) {
                String firstName = rs.getString("first_name");
                users.add(firstName);
                log.info("Найден пользователь: {} в доме: {}", firstName, houseId);
            }

            if (users.isEmpty()) {
                log.warn("В доме {} не найдены пользователи", houseId);
            } else {
                log.info("Всего найдено {} пользователей в доме: {}", users.size(), houseId);
            }
            return users;
        } catch (SQLException e) {
            log.error("Ошибка при получении списка пользователей", e);
            throw new RuntimeException("Ошибка при получении списка пользователей", e);
        }
    }
}
