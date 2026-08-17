package dev.gorhskov.console;

import dev.gorhskov.model.Account;
import dev.gorhskov.model.User;
import dev.gorhskov.service.AccountService;
import dev.gorhskov.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleListener {

    private final UserService userService;
    private final AccountService accountService;
    private final Scanner scanner;
    private boolean running;

    @Autowired
    public ConsoleListener(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    @PostConstruct
    public void start() {
        System.out.println("MiniBank запущен. Введите EXIT для выхода.");
        System.out.println("Доступные команды: USER_CREATE, SHOW_ALL_USERS, ACCOUNT_CREATE, " +
                "ACCOUNT_DEPOSIT, ACCOUNT_WITHDRAW, ACCOUNT_TRANSFER, ACCOUNT_CLOSE, EXIT");

        while (running) {
            System.out.println("\nВведите команду:");
            String command = scanner.nextLine().trim().toUpperCase();
            handleCommand(command);
        }
        scanner.close();
    }

    private void handleCommand(String command) {
        switch (command) {
            case "USER_CREATE":
                handleUserCreate();
                break;
            case "SHOW_ALL_USERS":
                handleShowAllUsers();
                break;
            case "ACCOUNT_CREATE":
                handleAccountCreate();
                break;
            case "ACCOUNT_DEPOSIT":
                handleAccountDeposit();
                break;
            case "ACCOUNT_WITHDRAW":
                handleAccountWithdraw();
                break;
            case "ACCOUNT_TRANSFER":
                handleAccountTransfer();
                break;
            case "ACCOUNT_CLOSE":
                handleAccountClose();
                break;
            case "EXIT":
                handleExit();
                break;
            default:
                System.out.println("Неизвестная команда: " + command);
                break;
        }
    }

    private void handleUserCreate() {
        System.out.println("Введите логин:");
        String login = scanner.nextLine().trim();
        if (login.isEmpty()) {
            System.out.println("Ошибка: логин не может быть пустым");
            return;
        }
        User user = userService.createUser(login);
        if (user == null) {
            System.out.println("Ошибка: пользователь с логином '" + login + "' уже существует");
        } else {
            System.out.println("Пользователь создан: " + user);
        }
    }

    private void handleShowAllUsers() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("В системе нет пользователей");
        } else {
            users.forEach(System.out::println);
        }
    }

    private void handleAccountCreate() {
        System.out.println("Введите id пользователя:");
        int userId = readInt();
        if (userId == -1) return;
        Account account = accountService.createAccount(userId);
        if (account == null) {
            System.out.println("Ошибка: пользователь с id " + userId + " не найден");
        } else {
            System.out.println("Счет создан: " + account);
        }
    }

    private void handleAccountDeposit() {
        System.out.println("Введите id счета:");
        int accountId = readInt();
        if (accountId == -1) return;
        System.out.println("Введите сумму:");
        int amount = readInt();
        if (amount == -1) return;
        if (amount <= 0) {
            System.out.println("Ошибка: сумма должна быть положительной");
            return;
        }
        try {
            accountService.deposit(accountId, amount);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleAccountWithdraw() {
        System.out.println("Введите id счета:");
        int accountId = readInt();
        if (accountId == -1) return;
        System.out.println("Введите сумму:");
        int amount = readInt();
        if (amount == -1) return;
        if (amount <= 0) {
            System.out.println("Ошибка: сумма должна быть положительной");
            return;
        }
        try {
            accountService.withdraw(accountId, amount);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleAccountTransfer() {
        System.out.println("Введите id счета отправителя:");
        int sourceId = readInt();
        if (sourceId == -1) return;
        System.out.println("Введите id счета получателя:");
        int targetId = readInt();
        if (targetId == -1) return;
        System.out.println("Введите сумму:");
        int amount = readInt();
        if (amount == -1) return;
        if (amount <= 0) {
            System.out.println("Ошибка: сумма должна быть положительной");
            return;
        }

        AccountService.TransferResult result = accountService.transfer(sourceId, targetId, amount);
        if (result.isSuccess()) {
            if (result.isSameUser()) {
                System.out.println("Перевод выполнен со счета " + sourceId +
                        " на счет " + targetId + ". Сумма: " + amount +
                        " (без комиссии, один пользователь)");
            } else {
                System.out.println("Перевод выполнен со счета " + sourceId +
                        " на счет " + targetId + ". Сумма: " + amount +
                        ", комиссия: " + result.getCommission() +
                        ", получатель получил: " + result.getRecipientAmount());
            }
        } else {
            System.out.println("Ошибка: " + result.getErrorMessage());
        }
    }

    private void handleAccountClose() {
        System.out.println("Введите id счета для закрытия:");
        int accountId = readInt();
        if (accountId == -1) return;

        Account account = accountService.getAccountById(accountId);
        if (account == null) {
            System.out.println("Ошибка: счет с id " + accountId + " не найден");
            return;
        }

        if (accountService.closeAccount(accountId)) {
            Account firstAccount = accountService.getFirstAccountForUser(account.getUserId());
            if (firstAccount != null) {
                System.out.println("Счет " + accountId + " закрыт. Остаток " +
                        account.getMoneyAmount() + " переведен на счет " + firstAccount.getId());
            }
        } else {
            System.out.println("Ошибка: невозможно закрыть счет. У пользователя только один счет");
        }
    }

    private void handleExit() {
        System.out.println("MiniBank остановлен.");
        running = false;
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число");
            return -1;
        }
    }
}