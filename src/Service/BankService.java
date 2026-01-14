package Service;

import Domain.Account;
import Domain.Transaction;

import java.util.List;

public interface BankService {
    String openAccount(String name,String email,String accountType);
    List<Account> listAccounts();

    void deposit(String accountNumber, Double amount, String note);

    void Withdraw(String accountNumber, Double amount, String withdraw);

    void transfer(String from, String to, Double amount, String withdraw);


    List<Transaction> getStatement(String account);

    List<Account> searchAccountByName(String q);
}
