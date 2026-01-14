package App;

import Service.BankService;
import Service.Impl.BankService_Impl;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankService_Impl();
        boolean running = true;
        System.out.println("    Welcome to console based Banking Application ");
        while (running){
            System.out.println("      1) Open Account");
            System.out.println("      2) Deposit");
            System.out.println("      3) Withdraw");
            System.out.println("      4) Transfer");
            System.out.println("      5) Account Statement");
            System.out.println("      6) List Account");
            System.out.println("      7) Search Account By Customer Name");
            System.out.println("      0) Exit");
            System.out.print("CHOOSE :) ");
            String choice = scanner.nextLine().trim();
//            System.out.println("CHOICE :) "+choice);
            switch (choice){
                case "1" -> openAccount(scanner , bankService);
                case "2" -> deposit(scanner,bankService);
                case "3" -> withdraw(scanner,bankService);
                case "4" -> transfer(scanner,bankService);
                case "5" -> statement(scanner,bankService);
                case "6" -> listAccounts(scanner,bankService);
                case "7" -> searchAccount(scanner,bankService);
                case "0" -> running=false;
            }

        }


    }

    private static void openAccount(Scanner scanner , BankService bankService) {
        System.out.println("Customer name : ");
        String name=scanner.nextLine().trim();
        System.out.println("Customer email : ");
        String email=scanner.nextLine().trim();
        System.out.println("Account Type (Saving/Current) : ");
        String type= scanner.nextLine().trim();
        System.out.println(type);
        System.out.println("Initial deposit (optional , blank for 0) : ");
        String amountStr=scanner.nextLine().trim();
        if (amountStr.isBlank())amountStr="0";
        Double initial = Double.valueOf(amountStr);
       String accountNumber= bankService.openAccount(name,email,type);
       if(initial>0)
           bankService.deposit(accountNumber,initial,"INITIAL DEPOSIT");
        System.out.println("Account Opened : "+ accountNumber);
        //SAVE

    }

    private static void deposit(Scanner scanner,BankService bankService) {
        System.out.println("Account Number ");
        String accountNumber= scanner.nextLine().trim();
        System.out.println("Amount ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber,amount,"Deposit");
        System.out.println("Deposited");

    }

    private static void withdraw(Scanner scanner,BankService bankService) {
        System.out.println("Account Number ");
        String accountNumber= scanner.nextLine().trim();
        System.out.println("Amount ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.Withdraw(accountNumber,amount,"Withdraw");
        System.out.println("Withdraw");
    }

    private static void transfer(Scanner scanner,BankService bankService) {
        System.out.println("From Account: ");
        String from= scanner.nextLine().trim();
        System.out.println("To Account: ");
        String to = scanner.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(from,to,amount,"Withdraw");
    }

    private static void statement(Scanner scanner,BankService bankService) {
        System.out.println("Account Number: ");
        String account= scanner.nextLine().trim();
        bankService.getStatement(account).forEach(t->{
            System.out.println(t.getTimestamp()+" | " +t.getType()+" | " +t.getAmount()+" | "+t.getNote());
        });

    }

    private static void listAccounts(Scanner scanner,BankService bankService) {
        bankService.listAccounts().forEach(a->{
            System.out.println(a.getAccountNumber()+ " | " + a.getAccountType() + " | " +
                    a.getBalance() );
        });
    }

    private static void searchAccount(Scanner scanner,BankService bankService) {
        System.out.println("Customer name contains: ");
        String q = scanner.nextLine().trim();
        bankService.searchAccountByName(q).forEach(account ->
                System.out.println(account.getAccountNumber()+" | "+account.getAccountType()+
                        " | "+account.getBalance()));

    }
}
