package fintrack_monolith.statement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

import fintrack_monolith.account.AccountService;
import fintrack_monolith.customer.CustomerService;
import fintrack_monolith.transaction.Transaction;
import fintrack_monolith.transaction.TransactionService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AccountStatementService {
	
	private final TransactionService transactionService;
	private final AccountService accountService;
	private final CustomerService customerService;
	
	public AccountStatementService(TransactionService transactionService,
								   AccountService accountService,
								   CustomerService customerService) {
		this.transactionService = transactionService;
		this.accountService = accountService;
		this.customerService = customerService;
	}
	
	 public record AccountStatement(LocalDateTime txnTime, String txDesc, BigDecimal amount, String ccyCode, BigDecimal balance) {}
	
	public List<AccountStatement> generateAccStatement(String accountNumber){
		log.info("Inside generateAccStatement for " + accountNumber);
		
		List<Transaction> transactions = transactionService.getTransactionsByAcc(accountNumber);
		
		return transactions.stream().map(txn -> {
			boolean isDebit = accountNumber.equals(txn.getDebitAccount());
			String description = buildDescription(txn, accountNumber, isDebit);
			
			BigDecimal balance;
			
			if(isDebit)
				balance = txn.getDrUpdBal();
			else
				balance = txn.getCrUpdBal();
			
			return new AccountStatement(txn.getTxnTime(), description, txn.getAmount() , txn.getCcyCode(), balance);
		}).toList();
		
	}
	
	private String resolveCustomerName(String accountNumber) {
		String customerId = accountService.getAccountByAccountNum(accountNumber).getCustomerId();
		var customer = customerService.getCustomerByCustId(customerId);
		return customer.getFirstname() + " " + customer.getLastname();
	}
	
	public String buildDescription(Transaction transaction, String accountNumber, boolean isDebit) {
		char txType = transaction.getTxnType();
		
		String result = switch(txType) {
							case 'W' -> "Withdrawal";
							case 'D' -> "Deposit";
							case 'R' -> "Reversal";
							case 'T' -> {
								if(isDebit) {
									String creditAcc = transaction.getCreditAccount();
									yield "Sent to " + resolveCustomerName(creditAcc) + " - " + creditAcc;
								}
								else {
									String debitAcc = transaction.getDebitAccount();
									yield "Received from " + resolveCustomerName(debitAcc) + " - " + debitAcc;
								}
							}
							default -> String.valueOf(txType);
						};
		
		return result;
	}
	
}
