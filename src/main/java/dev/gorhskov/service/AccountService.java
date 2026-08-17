package dev.gorhskov.service;

import dev.gorhskov.AccountProperties;
import dev.gorhskov.model.Account;
import dev.gorhskov.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class AccountService {

    private int idCounter;
    private final Map<Integer, Account> accountMap;
    private final AccountProperties accountProperties;

    @Autowired
    private UserService userService;

    public AccountService(AccountProperties accountProperties) {
        this.idCounter = 1;
        this.accountMap = new HashMap<>();
        this.accountProperties = accountProperties;
    }

    public Account createAccount(int userId) {
        if (!userService.isUserExists(userId)) {
            return null;
        }

        Account account = new Account(
                idCounter++,
                userId,
                accountProperties.getDefaultAmount()
        );
        accountMap.put(account.getId(), account);
        return account;
    }

    public Optional<Account> findAccountById(Integer id) {
        return Optional.ofNullable(accountMap.get(id));
    }

    public Account getAccountById(int id) {
        return accountMap.get(id);
    }

    public boolean deposit(Integer accountId, Integer amount) {
        if (amount <= 0) {
            return false;
        }
        Account account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Аккаунт с id=" + accountId + " не существует"));
        account.setMoneyAmount(account.getMoneyAmount() + amount);
        System.out.println("Пополнено " + amount + " на счет " + accountId +
                ". Новый баланс: " + account.getMoneyAmount());
        return true;
    }

    public boolean withdraw(Integer accountId, Integer amount) {
        if (amount <= 0) {
            return false;
        }
        Account account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Аккаунт с id=" + accountId + " не существует"));

        if (amount > account.getMoneyAmount()) {
            throw new IllegalArgumentException(
                    "Ошибка: недостаточно средств на счете id=" + accountId +
                            ", сумма на счете=" + account.getMoneyAmount() +
                            ", запрошено на снятие=" + amount
            );
        }
        account.setMoneyAmount(account.getMoneyAmount() - amount);
        System.out.println("Снято " + amount + " со счета " + accountId +
                ". Новый баланс: " + account.getMoneyAmount());
        return true;
    }

    public TransferResult transfer(int sourceAccountId, int targetAccountId, int amount) {
        if (amount <= 0) {
            return new TransferResult(false, "Сумма должна быть положительной");
        }

        Account source = accountMap.get(sourceAccountId);
        Account target = accountMap.get(targetAccountId);

        if (source == null) {
            return new TransferResult(false, "Счет отправителя не найден");
        }
        if (target == null) {
            return new TransferResult(false, "Счет получателя не найден");
        }

        if (source.getMoneyAmount() < amount) {
            return new TransferResult(false,
                    "Ошибка: недостаточно средств на счете id=" + sourceAccountId +
                            ", сумма на счете=" + source.getMoneyAmount() +
                            ", запрошено на перевод=" + amount);
        }

        boolean sameUser = source.getUserId() == target.getUserId();
        double commissionRate = sameUser ? 0 : accountProperties.getTransferCommission();
        int commission = (int) Math.round(amount * commissionRate);
        int recipientAmount = amount - commission;

        source.setMoneyAmount(source.getMoneyAmount() - amount);
        target.setMoneyAmount(target.getMoneyAmount() + recipientAmount);

        return new TransferResult(true, sameUser, amount, commission, recipientAmount);
    }

    public boolean closeAccount(int accountId) {
        Account account = accountMap.get(accountId);
        if (account == null) {
            return false;
        }

        User user = userService.getUserById(account.getUserId());
        if (user == null) {
            return false;
        }

        if (user.getAccountList().size() <= 1) {
            return false;
        }

        int remainingBalance = account.getMoneyAmount();

        // Удаляем счет из списка пользователя
        user.getAccountList().remove(account);

        // Перенос остатка на первый счет
        if (remainingBalance > 0 && !user.getAccountList().isEmpty()) {
            Account firstAccount = user.getAccountList().get(0);
            firstAccount.setMoneyAmount(firstAccount.getMoneyAmount() + remainingBalance);
        }

        accountMap.remove(accountId);
        System.out.println("Счет " + accountId + " закрыт. Остаток " + remainingBalance +
                " переведен на счет " + user.getAccountList().get(0).getId());
        return true;
    }

    public List<Account> getUserAccounts(Integer userId) {
        return accountMap.values().stream()
                .filter(ac -> userId.equals(ac.getUserId()))
                .toList();
    }

    public Account getFirstAccountForUser(int userId) {
        User user = userService.getUserById(userId);
        if (user == null || user.getAccountList().isEmpty()) {
            return null;
        }
        return user.getAccountList().get(0);
    }

    public static class TransferResult {
        private final boolean success;
        private final boolean sameUser;
        private final int amount;
        private final int commission;
        private final int recipientAmount;
        private final String errorMessage;

        public TransferResult(boolean success, boolean sameUser, int amount, int commission, int recipientAmount) {
            this.success = success;
            this.sameUser = sameUser;
            this.amount = amount;
            this.commission = commission;
            this.recipientAmount = recipientAmount;
            this.errorMessage = null;
        }

        public TransferResult(boolean success, String errorMessage) {
            this.success = success;
            this.sameUser = false;
            this.amount = 0;
            this.commission = 0;
            this.recipientAmount = 0;
            this.errorMessage = errorMessage;
        }

        public boolean isSuccess() {
            return success;
        }

        public boolean isSameUser() {
            return sameUser;
        }

        public int getAmount() {
            return amount;
        }

        public int getCommission() {
            return commission;
        }

        public int getRecipientAmount() {
            return recipientAmount;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}