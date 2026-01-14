package Service.Impl;

import Domain.Account;
import Domain.Customer;
import Domain.Transaction;
import Domain.Type;
import Repository.AccountRepository;
import Repository.CustomerRepository;
import Repository.TransactionRepository;
import Service.BankService;
import Util.Validation;
import exception.AccountNotFoundException;
import exception.InsufficientFoundsException;
import exception.ValidateException;

import javax.naming.Name;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankService_Impl implements BankService {
    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final Validation<String> validationName = name ->{
        if (name == null || name.isBlank()) throw new ValidateException("Name is require");
    };
    private final Validation<String> validationemail = email ->{
        if (email == null || !email.contains("@")) throw new ValidateException("email is require");
    };
    private final Validation<String> validationType = type ->{
        if (type == null || !(type.equalsIgnoreCase("SAVING") || type.equalsIgnoreCase("CURRENT")))
            throw new ValidateException("Type must be saving and current");
    };
    private final Validation<Double> validationAmountPositive = amount ->{
        if (amount == null || amount<0)
            throw new ValidateException("Please enter valid amount");
    };

    @Override
    public String openAccount(String name, String email, String accountType) {
        validationName.validate((name));
        validationemail.validate((email));
        validationType.validate((accountType));


        String customerId= UUID.randomUUID().toString();
        //create customer
        Customer c = new Customer(customerId,name,email);
        customerRepository.save(c);
        // Change Later -> 10+1 = AC11
//        String accountNumber=UUID.randomUUID().toString();
        String accountNumber = getAccountNumber();

        Account account = new Account(accountNumber,customerId, (double) 0,accountType);
        accountRepository.save(account);
        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        validationAmountPositive.validate(amount);
        Account account=accountRepository.findByNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found : "+accountNumber));
        account.setBalance(account.getBalance() + amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(),
        Type.Deposit,account.getAccountNumber(),amount,LocalDateTime.now(),note);
        transactionRepository.add(transaction);


    }

    @Override
    public void Withdraw(String accountNumber, Double amount, String note) {
        validationAmountPositive.validate(amount);
        Account account=accountRepository.findByNumber(accountNumber)
                .orElseThrow(()->new AccountNotFoundException("Account not found : "+accountNumber));
        if (account.getBalance().compareTo(amount)<0)
            throw new InsufficientFoundsException("Insufficient Balance");
        account.setBalance(account.getBalance() - amount);
        Transaction transaction = new Transaction(UUID.randomUUID().toString(),
                Type.Deposit,account.getAccountNumber(),amount,LocalDateTime.now(),note);
        transactionRepository.add(transaction);

    }

    @Override
    public void transfer(String fromAcc, String toAcc, Double amount, String note) {
        validationAmountPositive.validate(amount);
        if (fromAcc.equals(toAcc))
            throw new RuntimeException("Cannot transfer to your own account");
        Account from=accountRepository.findByNumber(fromAcc)
                .orElseThrow(()->new AccountNotFoundException("Account not found : "+fromAcc));
        Account to=accountRepository.findByNumber(toAcc)
                .orElseThrow(()->new RuntimeException("Account not found : "+toAcc));
        if (from.getBalance().compareTo(amount)<0)
            throw new RuntimeException("Insufficient Balance");

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

//        Transaction fromtransaction = new Transaction(UUID.randomUUID().toString(),
//                Type.Deposit,from.getAccountNumber(),amount,LocalDateTime.now(),note);
//        transactionRepository.add(fromtransaction);
        transactionRepository.add(new Transaction(UUID.randomUUID().toString(),Type.Transfer_OUT,
                from.getAccountNumber(),amount,LocalDateTime.now(),note));

        transactionRepository.add(new Transaction(UUID.randomUUID().toString(),Type.Transfer_IN,
                to.getAccountNumber(),amount,LocalDateTime.now(),note));


    }

    @Override
    public List<Transaction> getStatement(String account) {
        return transactionRepository.findByAccount(account).stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountByName(String q) {
        String query = (q==null)? "" : q.toLowerCase();
//        List<Account> result = new ArrayList<>();
//        for (Customer c : customerRepository.findAll() )
//            if (c.getName().toLowerCase().contains(query))
//                result.addAll(accountRepository.findByCustomerId(c.getId()));
//        result.sort(Comparator.comparing(Account::getAccountNumber));
//        return result;
        return customerRepository.findAll().stream()
                .filter(c->c.getName().toLowerCase().contains(query))
                .flatMap(c->accountRepository
                        .findByCustomerId(c.getId()).stream())
                .sorted(Comparator.comparing(Account::getAccountNumber)).collect(Collectors.toList());

    };

    private String getAccountNumber() {
        int size = accountRepository.findAll().size()+1;
        return String.format("AC%06d",size);
    }
}
