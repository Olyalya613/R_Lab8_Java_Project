
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class WithdrawalMatrixTest {
    static Account account(boolean premium, double balance) {
        Account a = new Account(new AccountType(premium), 9);
        a.setCurrency("EUR"); a.setMoney(balance); a.setIban("TEST");
        return a;
    }
    static Customer customer(CustomerType type, Account a) {
        return type == CustomerType.COMPANY
            ? new Customer("Company", "mail", a, .5)
            : new Customer("Name", "Surname", "mail", type, a);
    }

    @ParameterizedTest
    @CsvSource({"PERSON,false,34,10,24","PERSON,false,-10,10,-22",
      "PERSON,true,34,10,24","PERSON,true,-10,10,-21",
      "COMPANY,false,34,10,24","COMPANY,false,-10,10,-21",
      "COMPANY,true,34,10,24","COMPANY,true,-10,10,-20.25",
      "PERSON,false,0,10,-10","PERSON,true,0,10,-10",
      "COMPANY,false,0,10,-10","COMPANY,true,0,10,-10",
      "PERSON,false,-10,0,-10","PERSON,true,-10,0,-10",
      "COMPANY,false,-10,0,-10","COMPANY,true,-10,0,-10",
      "PERSON,false,-10,-10,2","PERSON,true,-10,-10,1",
      "COMPANY,false,-10,-10,1","COMPANY,true,-10,-10,0.25"})
    void balances(CustomerType type, boolean premium, double start, double amount, double expected) {
        Account a = account(premium, start);
        customer(type,a).withdraw(amount,"EUR");
        assertEquals(expected,a.getMoney(),1e-9);
    }

    @ParameterizedTest
    @CsvSource({"PERSON,false,34","PERSON,true,-10","COMPANY,false,-10","COMPANY,true,34"})
    void wrongCurrencyPreservesBalance(CustomerType type,boolean premium,double start) {
        Account a=account(premium,start);
        RuntimeException ex=assertThrows(RuntimeException.class,()->customer(type,a).withdraw(10,"USD"));
        assertEquals("Can't extract withdraw USD",ex.getMessage());
        assertEquals(start,a.getMoney(),0);
    }

    @ParameterizedTest
    @CsvSource({"true,0,14.5","true,7,14.5","true,8,15.5","false,0,4.5","false,7,16.75","false,8,18.5"})
    void bankChargeBoundaries(boolean premium,int days,double expected) {
        assertEquals(expected,new Account(new AccountType(premium),days).bankcharge(),1e-9);
    }

    @Test void companyDescriptionsPreserveLiteralNullSurname() {
        Account a=account(true,34);Customer c=customer(CustomerType.COMPANY,a);a.setCustomer(c);
        assertEquals("Company null Account: IBAN: TEST, Money: 34.0",c.printCustomerMoney());
        assertEquals("Company null Account: IBAN: TEST, Days Overdrawn: 9",c.printCustomerDaysOverdrawn());
        assertEquals("Account: IBAN: TEST, Money: 34.0, Account type: premium",c.printCustomerAccount());
        assertEquals("Company mail",a.printCustomer());
    }

    @Test void mutableCustomerTypeIsRespected() {
        Account a=account(true,-10);
        Customer c=customer(CustomerType.COMPANY,a);
        c.setCustomerType(CustomerType.PERSON);
        c.withdraw(10,"EUR");
        assertEquals(-21,a.getMoney(),1e-9);
    }

    @Test void nullTypeStillThrowsEvenForPositiveBalance() {
        Account a=account(true,34);Customer c=customer(CustomerType.PERSON,a);
        c.setCustomerType(null);
        assertThrows(NullPointerException.class,()->c.withdraw(10,"EUR"));
        assertEquals(34,a.getMoney(),0);
    }
}
