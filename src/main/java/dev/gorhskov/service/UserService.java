package dev.gorhskov.service;

import dev.gorhskov.model.Account;
import dev.gorhskov.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserService {

    private int idCounter;
    private final Map<Integer, User> userMap;

    @Autowired
    private AccountService accountService;

    public UserService() {
        this.userMap = new HashMap<>();
        this.idCounter = 1;
    }

    public User createUser(String login) {
        // Проверка на уникальность логина
        for (User user : userMap.values()) {
            if (user.getLogin().equalsIgnoreCase(login)) {
                return null; // Пользователь с таким логином уже существует
            }
        }

        User user = new User(idCounter++, login);
        userMap.put(user.getId(), user);

        // Создаем дефолтный счет для пользователя
        Account account = accountService.createAccount(user.getId());
        user.getAccountList().add(account);

        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userMap.values());
    }

    public User getUserById(int id) {
        return userMap.get(id);
    }

    public boolean isUserExists(int userId) {
        return userMap.containsKey(userId);
    }

    public Optional<User> findUserById(int id) {
        return Optional.ofNullable(userMap.get(id));
    }
}
