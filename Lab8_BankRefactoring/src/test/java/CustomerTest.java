import org.junit.jupiter.api.Test;







import static org.junit.jupiter.api.Assertions.assertEquals;

public class CustomerTest {

     @Test
     public void testWithdrawPersonWithNormalAccount() throws Exception {
         Account account = getAccountByTypeAndMoney(false, 34.0);
         Customer customer = getPersonCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(24.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawPersonWithNormalAccountAndOverdraft() throws Exception {
         Account account = getAccountByTypeAndMoney(false, -10.0);
         Customer customer = getPersonCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(-22.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawPersonWithPremiumAccount() throws Exception {
         Account account = getAccountByTypeAndMoney(true, 34.0);
         Customer customer = getPersonCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(24.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawPersonWithPremiumAccountAndOverdraft() throws Exception {
         Account account = getAccountByTypeAndMoney(true, -10.0);
         Customer customer = getPersonCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(-21.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawCompanyWithNormalAccount() throws Exception {
         Account account = getAccountByTypeAndMoney(false, 34);
         Customer customer = getCompanyCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(24.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawCompanyWithNormalAccountAndOverdraft() throws Exception {






         Account account = getAccountByTypeAndMoney(false, -10);
         Customer customer = getCompanyCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(-21.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawCompanyWithPremiumAccount() throws Exception {
         Account account = getAccountByTypeAndMoney(true, 34);
         Customer customer = getCompanyCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(24.0, account.getMoney(), 1e-9);
     }

     @Test
     public void testWithdrawCompanyWithPremiumAccountAndOverdraft() throws Exception {
         Account account = getAccountByTypeAndMoney(true, -10);
         Customer customer = getCompanyCustomer(account);
         customer.withdraw(10, "EUR");
         assertEquals(-20.25, account.getMoney(), 1e-9);
     }

     @Test
     public void testPrintCustomerDaysOverdrawn() throws Exception {
         Customer customer = getPersonWithAccount(false);
         assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Days Overdrawn: 9", customer.printCustomerDaysOverdrawn());
     }

     @Test
     public void testPrintCustomerMoney() throws Exception {
         Customer customer = getPersonWithAccount(false);
         assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Money: 34.0", customer.printCustomerMoney());
     }

     @Test
     public void testPrintCustomerAccountNormal() throws Exception {
         Customer customer = getPersonWithAccount(false);
         assertEquals("Account: IBAN: RO023INGB434321431241, Money: 34.0, Account type: normal", customer.printCustomerAccount());
     }

     @Test
     public void testPrintCustomerAccountPremium() throws Exception {
         Customer customer = getPersonWithAccount(true);
         assertEquals("Account: IBAN: RO023INGB434321431241, Money: 34.0, Account type: premium", customer.printCustomerAccount());
     }







     private Customer getPersonWithAccount(boolean premium) {
         AccountType accountType = new AccountType(premium);
         Account account = new Account(accountType, 9);
         Customer customer = getPersonCustomer(account);
         account.setIban("RO023INGB434321431241");
         account.setMoney(34.0);
         account.setCurrency("EUR");
         return customer;
     }

     private Account getAccountByTypeAndMoney(boolean premium, double money) {
         AccountType accountType = new AccountType(premium);
         Account account = new Account(accountType, 9);
         account.setIban("RO023INGB434321431241");
         account.setMoney(money);
         account.setCurrency("EUR");
         return account;
     }

     private Customer getPersonCustomer(Account account) {
         Customer customer = new Customer("danix", "dan", "dan@mail.com", CustomerType.PERSON, account);
         account.setCustomer(customer);
         return customer;
     }

     private Customer getCompanyCustomer(Account account) {
         Customer customer = new Customer("company", "company@mail.com", account, 0.50);
         account.setCustomer(customer);
         return customer;
     }
}
